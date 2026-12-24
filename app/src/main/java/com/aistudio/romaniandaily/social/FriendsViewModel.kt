package com.aistudio.romaniandaily.social

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FriendsViewModel(
    private val repository: FriendsRepository
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val buddyProfilesFlow = repository.observeBuddies()
        .flatMapLatest { buddies ->
            val accepted = buddies.filter { it.statusEnum == BuddyStatus.ACCEPTED }
            if (accepted.isEmpty()) {
                flowOf(emptyMap())
            } else {
                combine(
                    accepted.map { buddy ->
                        repository.observeBuddyProfile(buddy.buddyUid)
                    }
                ) { profiles ->
                    buildMap {
                        accepted.forEachIndexed { idx, buddy ->
                            profiles.getOrNull(idx)?.let { put(buddy.buddyUid, it) }
                        }
                    }
                }
            }
        }
        .catch { e ->
            if (e is CancellationException && e !is FirebaseFirestoreException) throw e
            emit(emptyMap())
        }

    private val retries = MutableStateFlow(0)

    private val loadedState = combine(
        repository.observeMyProfile(),
        repository.observeBuddies(),
        buddyProfilesFlow,
        repository.observeNotifications()
    ) { myProfile, buddies, buddyProfiles, notifications ->
        SocialUiState.Success(
            myProfile = myProfile,
            buddies = buddies,
            buddyProfiles = buddyProfiles,
            notifications = notifications
        ) as SocialUiState
    }
        .catch { e ->
            val cause = (e as? FirebaseFirestoreException) ?: e.cause as? FirebaseFirestoreException
            if (e is CancellationException && cause == null) throw e
            emit(
                SocialUiState.Error(
                    message = when (cause?.code) {
                        FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                            "Нет доступа к данным. Войдите заново через Google."
                        FirebaseFirestoreException.Code.UNAVAILABLE ->
                            "Нет соединения с сервером. Проверьте интернет."
                        else -> "Не удалось загрузить друзей. Попробуйте ещё раз."
                    }
                )
            )
        }

    // После ошибки подписка завершается, поэтому «Повторить» запускает её заново
    val uiState: StateFlow<SocialUiState> = retries
        .flatMapLatest { loadedState }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SocialUiState.Loading
        )

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun retry(snapshot: LocalProgressSnapshot) {
        retries.value++
        ensureProfile(snapshot)
    }

    fun ensureProfile(snapshot: LocalProgressSnapshot) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.ensureProfileAndCode(snapshot)
            _isBusy.value = false
            res.onFailure {
                _statusMessage.value = it.message ?: "Не удалось создать профиль."
            }
        }
    }

    fun syncProgress(snapshot: LocalProgressSnapshot) {
        val current = (uiState.value as? SocialUiState.Success)?.myProfile ?: return
        viewModelScope.launch {
            repository.syncMyProgress(snapshot, currentProfile = current)
        }
    }

    fun renameProfile(newName: String) {
        val current = (uiState.value as? SocialUiState.Success)?.myProfile ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateDisplayName(newName, current.friendCode)
            _isBusy.value = false
            _statusMessage.value = if (res.isSuccess) {
                "Имя обновлено."
            } else {
                res.exceptionOrNull()?.message ?: "Не удалось обновить имя."
            }
        }
    }

    fun addFriendByCode(code: String) {
        val myProfile = (uiState.value as? SocialUiState.Success)?.myProfile ?: run {
            _statusMessage.value = "Подождите, профиль ещё создаётся…"
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.sendFriendRequestByCode(
                rawCode = code,
                myDisplayName = myProfile.displayName,
                myFriendCode = myProfile.friendCode
            )
            _isBusy.value = false
            _statusMessage.value = res.fold(
                onSuccess = { targetName -> "Запрос отправлен: $targetName!" },
                onFailure = { it.message ?: "Не удалось отправить запрос." }
            )
        }
    }

    fun acceptRequest(buddy: Buddy) {
        val myName = (uiState.value as? SocialUiState.Success)?.myProfile?.displayName ?: "Друг"
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.acceptFriendRequest(buddy, myName)
            _isBusy.value = false
            _statusMessage.value = if (res.isSuccess) {
                "Теперь вы учитесь вместе с ${buddy.displayName}!"
            } else {
                res.exceptionOrNull()?.message ?: "Не удалось принять запрос."
            }
        }
    }

    fun declineOrRemove(buddy: Buddy) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.declineOrRemoveBuddy(buddy)
            _isBusy.value = false
            _statusMessage.value = if (res.isSuccess) {
                when (buddy.statusEnum) {
                    BuddyStatus.PENDING_IN -> "Запрос отклонён."
                    BuddyStatus.PENDING_OUT -> "Запрос отменён."
                    BuddyStatus.ACCEPTED -> "${buddy.displayName} удалён из друзей."
                }
            } else {
                res.exceptionOrNull()?.message ?: "Не удалось выполнить действие."
            }
        }
    }

    fun toggleNotifications(buddy: Buddy, enabled: Boolean) {
        viewModelScope.launch {
            val res = repository.toggleShareNotifications(buddy.buddyUid, enabled)
            res.onSuccess {
                _statusMessage.value = if (enabled) {
                    "Уведомления с ${buddy.displayName} включены."
                } else {
                    "Уведомления с ${buddy.displayName} выключены."
                }
            }.onFailure {
                _statusMessage.value = it.message ?: "Не удалось изменить настройку."
            }
        }
    }

    fun sendNudge(buddy: Buddy) {
        val myProfile = (uiState.value as? SocialUiState.Success)?.myProfile ?: return
        viewModelScope.launch {
            val res = repository.sendPeerNotification(
                buddyUid = buddy.buddyUid,
                myDisplayName = myProfile.displayName,
                kind = NotificationKind.NUDGE,
                message = "${myProfile.displayName} напоминает: пора на 5 минут румынского! 🇷🇴"
            )
            _statusMessage.value = res.fold(
                onSuccess = { "Напоминание отправлено: ${buddy.displayName}" },
                onFailure = { err ->
                    val fs = err as? FirebaseFirestoreException
                    if (fs?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        "${buddy.displayName} отключил(а) уведомления от вас."
                    } else {
                        "Не удалось отправить напоминание."
                    }
                }
            )
        }
    }

    fun sendCheer(buddy: Buddy) {
        val myProfile = (uiState.value as? SocialUiState.Success)?.myProfile ?: return
        viewModelScope.launch {
            val res = repository.sendPeerNotification(
                buddyUid = buddy.buddyUid,
                myDisplayName = myProfile.displayName,
                kind = NotificationKind.CHEER,
                message = "${myProfile.displayName} поддерживает тебя: так держать! 🔥"
            )
            _statusMessage.value = res.fold(
                onSuccess = { "Поддержка отправлена: ${buddy.displayName}" },
                onFailure = { err ->
                    val fs = err as? FirebaseFirestoreException
                    if (fs?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                        "${buddy.displayName} отключил(а) уведомления от вас."
                    } else {
                        "Не удалось отправить поддержку."
                    }
                }
            )
        }
    }

    fun markSeen(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationSeen(notifId)
        }
    }

    fun deleteNotification(notifId: String) {
        viewModelScope.launch {
            repository.deleteNotification(notifId)
        }
    }
}
