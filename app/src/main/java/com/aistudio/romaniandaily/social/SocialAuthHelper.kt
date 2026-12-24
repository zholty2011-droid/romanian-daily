package com.aistudio.romaniandaily.social

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.aistudio.romaniandaily.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object SocialAuthHelper {
    private const val TAG = "Auth"

    fun Context?.findActivity(): Activity? {
        var ctx = this
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    suspend fun attemptAutoSignIn(context: Context): FirebaseUser? {
        val current = Firebase.auth.currentUser
        if (current != null) return current

        val activity = context.findActivity() ?: return null
        val clientId = context.getString(R.string.default_web_client_id)
        if (clientId.isBlank()) return null

        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        return try {
            val result = CredentialManager.create(activity).getCredential(activity, request)
            val credential = result.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
                val authCredential = GoogleAuthProvider.getCredential(googleToken.idToken, null)
                Firebase.auth.signInWithCredential(authCredential).await().user
            } else {
                null
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Auto sign-in cancelled", e)
            null
        } catch (e: NoCredentialException) {
            Log.i(TAG, "No authorized Google credential for auto sign-in")
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Auto sign-in skipped", e)
            null
        }
    }

    suspend fun onGoogleSignInClicked(context: Context): Result<FirebaseUser> {
        val activity = context.findActivity()
            ?: return Result.failure(IllegalStateException("Не удалось открыть окно входа Google."))
        val clientId = context.getString(R.string.default_web_client_id)
        if (clientId.isBlank()) {
            return Result.failure(IllegalStateException("Не найден идентификатор клиента Google."))
        }

        val option = GetSignInWithGoogleOption.Builder(clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        return try {
            val result = CredentialManager.create(activity).getCredential(activity, request)
            val credential = result.credential
            if (credential !is CustomCredential ||
                credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                return Result.failure(IllegalStateException("Неподдерживаемый тип учётных данных."))
            }
            val googleToken = GoogleIdTokenCredential.createFrom(credential.data)
            val authCredential = GoogleAuthProvider.getCredential(googleToken.idToken, null)
            val user = Firebase.auth.signInWithCredential(authCredential).await().user
                ?: return Result.failure(IllegalStateException("Не удалось завершить вход."))
            Result.success(user)
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google sign-in cancelled by user", e)
            Result.failure(e)
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No Google account available on device", e)
            Result.failure(IllegalStateException("На устройстве не найден аккаунт Google."))
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Credential manager error", e)
            Result.failure(IllegalStateException("Ошибка входа Google: ${e.message ?: "попробуйте снова"}"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google sign-in failed", e)
            Result.failure(IllegalStateException("Не удалось войти через Google. Проверьте интернет."))
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            try {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(TAG, "Failed to clear credential state", e)
            }
            Firebase.auth.signOut()
        }
    }
}
