package com.aistudio.romaniandaily.social

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

enum class BuddyStatus(val raw: String) {
    PENDING_OUT("PENDING_OUT"),
    PENDING_IN("PENDING_IN"),
    ACCEPTED("ACCEPTED");

    companion object {
        fun fromRaw(raw: String): BuddyStatus =
            entries.firstOrNull { it.raw == raw } ?: PENDING_OUT
    }
}

enum class NotificationKind(val raw: String) {
    NUDGE("NUDGE"),
    DAY_DONE("DAY_DONE"),
    STREAK("STREAK"),
    CHEER("CHEER"),
    FRIEND_REQUEST("FRIEND_REQUEST"),
    FRIEND_ACCEPTED("FRIEND_ACCEPTED");

    companion object {
        fun fromRaw(raw: String): NotificationKind =
            entries.firstOrNull { it.raw == raw } ?: NUDGE
    }
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val friendCode: String = "",
    val currentDay: Int = 1,
    val learnedWordsCount: Int = 0,
    val streak: Int = 0,
    val petName: String = "",
    val petEmoji: String = "🐾",
    val petLevel: Int = 1,
    val lastActiveDate: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FriendCodeDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val friendCode: String = "",
    val displayName: String = "",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Buddy(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val buddyUid: String = "",
    val displayName: String = "",
    val friendCode: String = "",
    val status: String = BuddyStatus.PENDING_OUT.raw,
    val shareNotifications: Boolean = true,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val statusEnum: BuddyStatus get() = BuddyStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class FriendNotification(
    @DocumentId val id: String = "",
    val recipientUid: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val kind: String = NotificationKind.NUDGE.raw,
    val message: String = "",
    val seen: Boolean = false,
    val createdAt: Timestamp? = null
) {
    val kindEnum: NotificationKind get() = NotificationKind.fromRaw(kind)
}

data class LocalProgressSnapshot(
    val displayName: String,
    val currentDay: Int,
    val learnedWordsCount: Int,
    val streak: Int,
    val petName: String,
    val petEmoji: String,
    val petLevel: Int,
    val lastActiveDate: String
)

sealed interface SocialUiState {
    data object Loading : SocialUiState
    data class Success(
        val myProfile: PublicProfile? = null,
        val buddies: List<Buddy> = emptyList(),
        val buddyProfiles: Map<String, PublicProfile> = emptyMap(),
        val notifications: List<FriendNotification> = emptyList()
    ) : SocialUiState
    data class Error(val message: String) : SocialUiState
}
