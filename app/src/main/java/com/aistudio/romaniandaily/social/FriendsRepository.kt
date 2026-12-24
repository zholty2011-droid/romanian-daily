package com.aistudio.romaniandaily.social

import android.content.Context
import com.aistudio.romaniandaily.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

class FriendsRepository(context: Context) {
    private val db: FirebaseFirestore =
        FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))

    private val random = SecureRandom()
    private val codeAlphabet = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("Войдите через Google, чтобы использовать раздел «Друзья».")

    private fun safeName(raw: String, fallback: String = "Ученик"): String {
        val trimmed = raw.trim().replace(Regex("\\s+"), " ")
        return (if (trimmed.isBlank()) fallback else trimmed).take(50)
    }

    private fun safeEmoji(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.isEmpty()) "🐾" else trimmed.take(4)
    }

    private fun generateFriendCode(): String =
        buildString(6) {
            repeat(6) {
                append(codeAlphabet[random.nextInt(codeAlphabet.length)])
            }
        }

    fun normalizeFriendCode(raw: String): String =
        raw.trim().uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(6)

    private fun isValidFriendCode(code: String): Boolean =
        code.length == 6 && code.all { it in 'A'..'Z' || it in '0'..'9' }

    fun observeMyProfile(): Flow<PublicProfile?> {
        val uid = requireUserId()
        val path = "public_profiles/$uid"
        return db.collection("public_profiles").document(uid)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(
                    PublicProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { e ->
                if (e is CancellationException && e !is FirebaseFirestoreException) throw e
                handleFirestoreError(e, OperationType.GET, path)
                throw e
            }
    }

    fun observeBuddies(): Flow<List<Buddy>> {
        val uid = requireUserId()
        val path = "users/$uid/buddies"
        return db.collection("users").document(uid).collection("buddies")
            .snapshots()
            .map { qs ->
                qs.documents.mapNotNull { doc ->
                    doc.toObject(
                        Buddy::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }.sortedWith(
                    compareBy<Buddy>(
                        {
                            when (it.statusEnum) {
                                BuddyStatus.PENDING_IN -> 0
                                BuddyStatus.ACCEPTED -> 1
                                BuddyStatus.PENDING_OUT -> 2
                            }
                        },
                        { it.displayName.lowercase() }
                    )
                )
            }
            .catch { e ->
                if (e is CancellationException && e !is FirebaseFirestoreException) throw e
                handleFirestoreError(e, OperationType.LIST, path)
                throw e
            }
    }

    fun observeBuddyProfile(buddyUid: String): Flow<PublicProfile?> {
        val path = "public_profiles/$buddyUid"
        return db.collection("public_profiles").document(buddyUid)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(
                    PublicProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { e ->
                if (e is CancellationException && e !is FirebaseFirestoreException) throw e
                handleFirestoreError(e, OperationType.GET, path)
                emit(null)
            }
    }

    fun observeNotifications(): Flow<List<FriendNotification>> {
        val uid = requireUserId()
        val path = "users/$uid/notifications"
        return db.collection("users").document(uid).collection("notifications")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map { qs ->
                qs.documents.mapNotNull { doc ->
                    doc.toObject(
                        FriendNotification::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException && e !is FirebaseFirestoreException) throw e
                handleFirestoreError(e, OperationType.LIST, path)
                throw e
            }
    }

    suspend fun ensureProfileAndCode(snapshot: LocalProgressSnapshot): Result<PublicProfile> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val profileRef = db.collection("public_profiles").document(uid)
        val profilePath = "public_profiles/$uid"
        return try {
            val existing = profileRef.get().await()
            if (existing.exists()) {
                val profile = existing.toObject(
                    PublicProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                if (profile != null) {
                    // Имя, которое ученик выбрал сам, важнее имени из Google
                    syncMyProgress(snapshot.copy(displayName = profile.displayName), currentProfile = profile)
                    return Result.success(
                        profile.copy(
                            currentDay = snapshot.currentDay.coerceIn(1, 500),
                            learnedWordsCount = snapshot.learnedWordsCount.coerceIn(0, 20000),
                            streak = snapshot.streak.coerceIn(0, 10000),
                            petName = snapshot.petName.take(40),
                            petEmoji = safeEmoji(snapshot.petEmoji),
                            petLevel = snapshot.petLevel.coerceIn(1, 500),
                            lastActiveDate = snapshot.lastActiveDate.take(20)
                        )
                    )
                }
            }

            val cleanName = safeName(
                snapshot.displayName.ifBlank {
                    Firebase.auth.currentUser?.displayName.orEmpty()
                }
            )
            var chosenCode: String? = null
            repeat(6) {
                if (chosenCode != null) return@repeat
                val candidate = generateFriendCode()
                val codeSnap = db.collection("friend_codes").document(candidate).get().await()
                if (!codeSnap.exists()) {
                    chosenCode = candidate
                }
            }
            val code = chosenCode ?: return Result.failure(
                IllegalStateException("Не удалось сгенерировать уникальный код. Попробуйте ещё раз.")
            )

            val codeRef = db.collection("friend_codes").document(code)
            val batch = db.batch()
            batch.set(
                profileRef,
                mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "friendCode" to code,
                    "currentDay" to snapshot.currentDay.coerceIn(1, 500),
                    "learnedWordsCount" to snapshot.learnedWordsCount.coerceIn(0, 20000),
                    "streak" to snapshot.streak.coerceIn(0, 10000),
                    "petName" to snapshot.petName.take(40),
                    "petEmoji" to safeEmoji(snapshot.petEmoji),
                    "petLevel" to snapshot.petLevel.coerceIn(1, 500),
                    "lastActiveDate" to snapshot.lastActiveDate.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                codeRef,
                mapOf(
                    "userId" to uid,
                    "friendCode" to code,
                    "displayName" to cleanName,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            val created = profileRef.get().await().toObject(
                PublicProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: PublicProfile(
                id = uid,
                userId = uid,
                displayName = cleanName,
                friendCode = code,
                currentDay = snapshot.currentDay.coerceIn(1, 500),
                learnedWordsCount = snapshot.learnedWordsCount.coerceIn(0, 20000),
                streak = snapshot.streak.coerceIn(0, 10000),
                petName = snapshot.petName.take(40),
                petEmoji = safeEmoji(snapshot.petEmoji),
                petLevel = snapshot.petLevel.coerceIn(1, 500),
                lastActiveDate = snapshot.lastActiveDate.take(20)
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun syncMyProgress(
        snapshot: LocalProgressSnapshot,
        currentProfile: PublicProfile? = null
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val path = "public_profiles/$uid"
        return try {
            val cleanName = safeName(snapshot.displayName)
            val updates = mapOf(
                "displayName" to cleanName,
                "currentDay" to snapshot.currentDay.coerceIn(1, 500),
                "learnedWordsCount" to snapshot.learnedWordsCount.coerceIn(0, 20000),
                "streak" to snapshot.streak.coerceIn(0, 10000),
                "petName" to snapshot.petName.take(40),
                "petEmoji" to safeEmoji(snapshot.petEmoji),
                "petLevel" to snapshot.petLevel.coerceIn(1, 500),
                "lastActiveDate" to snapshot.lastActiveDate.take(20),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("public_profiles").document(uid).update(updates).await()
            val existingCode = currentProfile?.friendCode
            if (!existingCode.isNullOrBlank() &&
                isValidFriendCode(existingCode) &&
                currentProfile.displayName != cleanName
            ) {
                db.collection("friend_codes").document(existingCode)
                    .update("displayName", cleanName)
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(newName: String, friendCode: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val cleanName = safeName(newName)
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Введите имя."))
        }
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (isValidFriendCode(friendCode)) {
                batch.update(
                    db.collection("friend_codes").document(friendCode),
                    "displayName",
                    cleanName
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "public_profiles/$uid")
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequestByCode(
        rawCode: String,
        myDisplayName: String,
        myFriendCode: String
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val code = normalizeFriendCode(rawCode)
        if (!isValidFriendCode(code)) {
            return Result.failure(IllegalArgumentException("Введите 6-значный код друга (буквы A–Z и цифры)."))
        }
        val codePath = "friend_codes/$code"
        return try {
            val codeSnap = db.collection("friend_codes").document(code).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("Код $code не найден. Проверьте написание."))
            }
            val codeDoc = codeSnap.toObject(FriendCodeDoc::class.java)
                ?: return Result.failure(IllegalStateException("Не удалось прочитать данные кода."))

            val targetUid = codeDoc.userId
            if (targetUid == uid) {
                return Result.failure(IllegalArgumentException("Нельзя добавить собственный код."))
            }
            val myBuddyRef = db.collection("users").document(uid).collection("buddies").document(targetUid)
            val existingBuddy = myBuddyRef.get().await()
            if (existingBuddy.exists()) {
                val status = BuddyStatus.fromRaw(existingBuddy.getString("status").orEmpty())
                val msg = when (status) {
                    BuddyStatus.ACCEPTED -> "${codeDoc.displayName} уже в вашем списке друзей."
                    BuddyStatus.PENDING_OUT -> "Запрос пользователю ${codeDoc.displayName} уже отправлен."
                    BuddyStatus.PENDING_IN -> "${codeDoc.displayName} уже отправил вам запрос — примите его ниже."
                }
                return Result.failure(IllegalStateException(msg))
            }

            val cleanMyName = safeName(myDisplayName)
            val cleanTargetName = safeName(codeDoc.displayName, "Друг")
            val targetBuddyRef = db.collection("users").document(targetUid).collection("buddies").document(uid)
            val targetNotifRef = db.collection("users").document(targetUid).collection("notifications").document()

            // Старая запись о нас (после отмены или удаления) не даёт отправить запрос снова
            deleteQuietly(targetBuddyRef)

            val batch = db.batch()
            batch.set(
                myBuddyRef,
                mapOf(
                    "ownerUid" to uid,
                    "buddyUid" to targetUid,
                    "displayName" to cleanTargetName,
                    "friendCode" to code,
                    "status" to BuddyStatus.PENDING_OUT.raw,
                    "shareNotifications" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                targetBuddyRef,
                mapOf(
                    "ownerUid" to targetUid,
                    "buddyUid" to uid,
                    "displayName" to cleanMyName,
                    "friendCode" to myFriendCode,
                    "status" to BuddyStatus.PENDING_IN.raw,
                    "shareNotifications" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                targetNotifRef,
                mapOf(
                    "recipientUid" to targetUid,
                    "senderUid" to uid,
                    "senderName" to cleanMyName,
                    "kind" to NotificationKind.FRIEND_REQUEST.raw,
                    "message" to "$cleanMyName хочет учиться румынскому вместе с вами!".take(200),
                    "seen" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(cleanTargetName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, codePath)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(buddy: Buddy, myDisplayName: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val path = "users/$uid/buddies/${buddy.buddyUid}"
        return try {
            val cleanMyName = safeName(myDisplayName)
            val myBuddyRef = db.collection("users").document(uid).collection("buddies").document(buddy.buddyUid)
            val senderBuddyRef = db.collection("users").document(buddy.buddyUid).collection("buddies").document(uid)
            val senderNotifRef = db.collection("users").document(buddy.buddyUid).collection("notifications").document()

            val batch = db.batch()
            batch.update(
                myBuddyRef,
                mapOf(
                    "status" to BuddyStatus.ACCEPTED.raw,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                senderBuddyRef,
                mapOf(
                    "status" to BuddyStatus.ACCEPTED.raw,
                    "displayName" to cleanMyName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                senderNotifRef,
                mapOf(
                    "recipientUid" to buddy.buddyUid,
                    "senderUid" to uid,
                    "senderName" to cleanMyName,
                    "kind" to NotificationKind.FRIEND_ACCEPTED.raw,
                    "message" to "$cleanMyName принял(а) ваш запрос! Теперь вы видите прогресс друг друга.".take(200),
                    "seen" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun deleteQuietly(ref: DocumentReference) {
        try {
            ref.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Записи может уже не быть
        }
    }

    suspend fun declineOrRemoveBuddy(buddy: Buddy): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val path = "users/$uid/buddies/${buddy.buddyUid}"
        return try {
            db.collection("users").document(uid).collection("buddies").document(buddy.buddyUid)
                .delete()
                .await()
            // Дружба, запрос или его отмена убираются у обоих: иначе друга нельзя добавить снова
            deleteQuietly(
                db.collection("users").document(buddy.buddyUid).collection("buddies").document(uid)
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleShareNotifications(buddyUid: String, enabled: Boolean): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val path = "users/$uid/buddies/$buddyUid"
        return try {
            db.collection("users").document(uid).collection("buddies").document(buddyUid)
                .update(
                    mapOf(
                        "shareNotifications" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendPeerNotification(
        buddyUid: String,
        myDisplayName: String,
        kind: NotificationKind,
        message: String
    ): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val cleanName = safeName(myDisplayName)
        val cleanMsg = message.trim().take(200).ifBlank { "Пора позаниматься румынским!" }
        val notifRef = db.collection("users").document(buddyUid).collection("notifications").document()
        return try {
            notifRef.set(
                mapOf(
                    "recipientUid" to buddyUid,
                    "senderUid" to uid,
                    "senderName" to cleanName,
                    "kind" to kind.raw,
                    "message" to cleanMsg,
                    "seen" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, notifRef.path)
            Result.failure(e)
        }
    }

    suspend fun broadcastLessonMilestone(
        myDisplayName: String,
        kind: NotificationKind,
        message: String,
        acceptedBuddies: List<Buddy>
    ): Int {
        var sentCount = 0
        acceptedBuddies
            .filter { it.statusEnum == BuddyStatus.ACCEPTED && it.shareNotifications }
            .forEach { buddy ->
                val res = sendPeerNotification(buddy.buddyUid, myDisplayName, kind, message)
                if (res.isSuccess) sentCount++
            }
        return sentCount
    }

    suspend fun markNotificationSeen(notifId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val path = "users/$uid/notifications/$notifId"
        return try {
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update("seen", true)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNotification(notifId: String): Result<Unit> {
        val uid = try {
            requireUserId()
        } catch (e: IllegalStateException) {
            return Result.failure(e)
        }
        val path = "users/$uid/notifications/$notifId"
        return try {
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
