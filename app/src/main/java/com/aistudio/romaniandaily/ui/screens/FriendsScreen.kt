package com.aistudio.romaniandaily.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aistudio.romaniandaily.social.Buddy
import com.aistudio.romaniandaily.social.BuddyStatus
import com.aistudio.romaniandaily.social.FriendNotification
import com.aistudio.romaniandaily.social.FriendsRepository
import com.aistudio.romaniandaily.social.FriendsViewModel
import com.aistudio.romaniandaily.social.LocalProgressSnapshot
import com.aistudio.romaniandaily.social.NotificationKind
import com.aistudio.romaniandaily.social.PublicProfile
import com.aistudio.romaniandaily.social.SocialAuthHelper
import com.aistudio.romaniandaily.social.SocialUiState
import com.aistudio.romaniandaily.ui.components.AppCard
import com.aistudio.romaniandaily.ui.components.IconBadge
import com.aistudio.romaniandaily.ui.components.SectionLabel
import com.aistudio.romaniandaily.ui.components.TopBackButton
import com.aistudio.romaniandaily.ui.theme.AppPalette
import com.aistudio.romaniandaily.social.SocialConfig
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch

@Composable
fun FriendsScreen(
    currentUser: FirebaseUser?,
    localProgress: LocalProgressSnapshot,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var signingIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Кнопка сама растягивается на всю ширину: без ограничения заголовку не остаётся места,
            // он переносится по букве, и шапка вытесняет содержимое за экран
            TopBackButton(onBack = onBack, modifier = Modifier.width(40.dp).testTag("friends_back_button"))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Друзья",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Прогресс и взаимные уведомления",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (currentUser != null) {
                IconButton(
                    onClick = {
                        scope.launch {
                            SocialAuthHelper.signOut(context)
                        }
                    },
                    modifier = Modifier.testTag("friends_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Выйти из Google",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (currentUser == null) {
            val isConfigured = remember { SocialConfig.isAvailable(context) }
            SignedOutFriendsView(
                isConfigured = isConfigured,
                isSigningIn = signingIn,
                errorMessage = if (isConfigured) authError else "В этой сборке раздел «Друзья» ещё не подключён к серверу.",
                onSignInClick = {
                    signingIn = true
                    authError = null
                    scope.launch {
                        val res = SocialAuthHelper.onGoogleSignInClicked(context)
                        signingIn = false
                        res.onFailure { err ->
                            val msg = err.message.orEmpty()
                            if (!msg.contains("cancel", ignoreCase = true)) {
                                authError = msg.ifBlank { "Не удалось войти через Google." }
                            }
                        }
                    }
                }
            )
        } else {
            key(currentUser.uid) {
                val repository = remember(context.applicationContext, currentUser.uid) {
                    FriendsRepository(context.applicationContext)
                }
                val viewModel: FriendsViewModel = viewModel(
                    key = currentUser.uid,
                    factory = viewModelFactory {
                        initializer { FriendsViewModel(repository) }
                    }
                )
                SignedInFriendsContent(
                    viewModel = viewModel,
                    user = currentUser,
                    localProgress = localProgress
                )
            }
        }
    }
}

@Composable
private fun SignedOutFriendsView(
    isConfigured: Boolean,
    isSigningIn: Boolean,
    errorMessage: String?,
    onSignInClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppCard(
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                IconBadge(
                    icon = Icons.Rounded.Group,
                    tint = scheme.primary,
                    background = scheme.primaryContainer,
                    size = 64.dp
                )
                Text(
                    text = "Учитесь румынскому вместе",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = scheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Войдите через Google, чтобы получить личный код друга, выбирать с кем учиться и получать уведомления о прогрессе.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                FeatureBullet(
                    icon = Icons.Rounded.Share,
                    text = "Делитесь своим днём, словами, серией и питомцем"
                )
                FeatureBullet(
                    icon = Icons.Rounded.NotificationsActive,
                    text = "Выбирайте, от кого получать напоминания и поздравления"
                )
                FeatureBullet(
                    icon = Icons.Rounded.Campaign,
                    text = "Отправляйте поддержку и напоминания одним нажатием"
                )

                if (!errorMessage.isNullOrBlank()) {
                    Surface(
                        color = AppPalette.dangerContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage,
                            color = AppPalette.danger,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onSignInClick,
                    enabled = isConfigured && !isSigningIn,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("google_sign_in_button")
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = scheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Входим…", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Войти через Google", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        Text(
            text = "Обычные уроки и весь курс продолжают работать офлайн и без входа.",
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

@Composable
private fun FeatureBullet(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SignedInFriendsContent(
    viewModel: FriendsViewModel,
    user: FirebaseUser,
    localProgress: LocalProgressSnapshot
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    var codeInput by remember { mutableStateOf("") }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameInput by remember { mutableStateOf("") }

    // Create profile + friend code once if not yet present in Firestore.
    LaunchedEffect(user.uid) {
        val fallbackName = localProgress.displayName.ifBlank { user.displayName ?: "Ученик" }
        viewModel.ensureProfile(localProgress.copy(displayName = fallbackName))
    }

    // Keep status banner transient and visible.
    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            kotlinx.coroutines.delay(3500L)
            viewModel.clearStatusMessage()
        }
    }

    when (val state = uiState) {
        is SocialUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Загружаем друзей и прогресс…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        is SocialUiState.Error -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                AppCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppPalette.danger,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { viewModel.retry(localProgress) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("Повторить")
                        }
                    }
                }
            }
        }

        is SocialUiState.Success -> {
            val myProfile = state.myProfile
            val incoming = state.buddies.filter { it.statusEnum == BuddyStatus.PENDING_IN }
            val accepted = state.buddies.filter { it.statusEnum == BuddyStatus.ACCEPTED }
            val outgoing = state.buddies.filter { it.statusEnum == BuddyStatus.PENDING_OUT }
            val unreadCount = state.notifications.count { !it.seen }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                if (!statusMessage.isNullOrBlank()) {
                    item(key = "status_banner") {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = statusMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { viewModel.clearStatusMessage() }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Закрыть сообщение",
                                        modifier = Modifier.size(18.dp),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }

                // My card & friend code
                item(key = "my_profile_card") {
                    MyStudyCard(
                        profile = myProfile,
                        localProgress = localProgress,
                        isBusy = isBusy,
                        onEditName = {
                            renameInput = myProfile?.displayName ?: user.displayName.orEmpty()
                            showRenameDialog = true
                        },
                        onCopyCode = { code ->
                            clipboard.setText(AnnotatedString(code))
                        },
                        onShareCode = { code ->
                            val shareText = "Учу румынский в Romanian Daily! Добавляй меня по коду: $code"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Поделиться кодом друга"))
                        }
                    )
                }

                // Add buddy by code
                item(key = "add_buddy_card") {
                    AddBuddyCard(
                        codeInput = codeInput,
                        isBusy = isBusy,
                        onCodeChange = { raw ->
                            codeInput = raw.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(6)
                        },
                        onSubmit = {
                            viewModel.addFriendByCode(codeInput)
                            codeInput = ""
                        }
                    )
                }

                // Incoming friend requests
                if (incoming.isNotEmpty()) {
                    item(key = "incoming_header") {
                        SectionLabel("Входящие запросы (${incoming.size})")
                    }
                    items(incoming, key = { "in_${it.buddyUid}" }) { buddy ->
                        IncomingRequestCard(
                            buddy = buddy,
                            isBusy = isBusy,
                            onAccept = { viewModel.acceptRequest(buddy) },
                            onDecline = { viewModel.declineOrRemove(buddy) }
                        )
                    }
                }

                // Accepted study buddies
                item(key = "accepted_header") {
                    SectionLabel(
                        if (accepted.isEmpty()) "Мои друзья"
                        else "Учимся вместе (${accepted.size})"
                    )
                }

                if (accepted.isEmpty()) {
                    item(key = "empty_buddies") {
                        AppCard(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Пока нет друзей",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Поделитесь своим 6-значным кодом или введите код друга выше.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(accepted, key = { "acc_${it.buddyUid}" }) { buddy ->
                        AcceptedBuddyCard(
                            buddy = buddy,
                            profile = state.buddyProfiles[buddy.buddyUid],
                            onToggleNotifications = { enabled ->
                                viewModel.toggleNotifications(buddy, enabled)
                            },
                            onNudge = { viewModel.sendNudge(buddy) },
                            onCheer = { viewModel.sendCheer(buddy) },
                            onRemove = { viewModel.declineOrRemove(buddy) }
                        )
                    }
                }

                // Outgoing pending requests
                if (outgoing.isNotEmpty()) {
                    item(key = "outgoing_header") {
                        SectionLabel("Ожидают подтверждения (${outgoing.size})")
                    }
                    items(outgoing, key = { "out_${it.buddyUid}" }) { buddy ->
                        OutgoingRequestCard(
                            buddy = buddy,
                            onCancel = { viewModel.declineOrRemove(buddy) }
                        )
                    }
                }

                // Recent notifications
                item(key = "notifications_header") {
                    SectionLabel(
                        if (unreadCount > 0) "Уведомления ($unreadCount новых)"
                        else "Уведомления"
                    )
                }

                if (state.notifications.isEmpty()) {
                    item(key = "empty_notifications") {
                        AppCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Здесь будут появляться напоминания, поддержка и сообщения о завершённых днях от друзей.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(state.notifications, key = { "notif_${it.id}" }) { notif ->
                        NotificationItemCard(
                            notification = notif,
                            onMarkSeen = { viewModel.markSeen(notif.id) },
                            onDelete = { viewModel.deleteNotification(notif.id) }
                        )
                    }
                }

                item(key = "push_info_note") {
                    Text(
                        text = "Уведомления от друзей приходят мгновенно, пока приложение открыто или проверяется в фоне. Для мгновенных пушей при полностью закрытом приложении требуется настроить Firebase Cloud Messaging в консоли Firebase.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Ваше имя для друзей") },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it.take(40) },
                    label = { Text("Имя") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_friend_profile_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.renameProfile(renameInput)
                        showRenameDialog = false
                    },
                    enabled = renameInput.trim().isNotEmpty(),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRenameDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun MyStudyCard(
    profile: PublicProfile?,
    localProgress: LocalProgressSnapshot,
    isBusy: Boolean,
    onEditName: () -> Unit,
    onCopyCode: (String) -> Unit,
    onShareCode: (String) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val displayName = profile?.displayName ?: localProgress.displayName.ifBlank { "Ученик" }
    val friendCode = profile?.friendCode.orEmpty()
    val day = profile?.currentDay ?: localProgress.currentDay
    val words = profile?.learnedWordsCount ?: localProgress.learnedWordsCount
    val streak = profile?.streak ?: localProgress.streak
    val petEmoji = profile?.petEmoji ?: localProgress.petEmoji
    val petName = (profile?.petName ?: localProgress.petName).ifBlank { "Питомец" }
    val petLevel = profile?.petLevel ?: localProgress.petLevel

    AppCard(
        color = scheme.primaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "МОЙ ПРОФИЛЬ",
                        style = MaterialTheme.typography.labelSmall,
                        color = scheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onEditName,
                    enabled = profile != null && !isBusy,
                    modifier = Modifier.testTag("edit_display_name_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Изменить имя",
                        tint = scheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniStatPill("День", "$day", Modifier.weight(1f))
                MiniStatPill("Слов", "$words", Modifier.weight(1f))
                MiniStatPill("Серия", "$streak", Modifier.weight(1f))
                MiniStatPill("$petEmoji $petName", "Ур. $petLevel", Modifier.weight(1.3f))
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = scheme.surface,
                border = BorderStroke(1.dp, scheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ваш код друга",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant
                        )
                        Text(
                            text = if (friendCode.isBlank()) "••••••" else friendCode,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 3.sp,
                            color = scheme.primary
                        )
                    }
                    IconButton(
                        onClick = { if (friendCode.isNotBlank()) onCopyCode(friendCode) },
                        enabled = friendCode.isNotBlank(),
                        modifier = Modifier.testTag("friend_code_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Копировать код",
                            tint = scheme.primary
                        )
                    }
                    IconButton(
                        onClick = { if (friendCode.isNotBlank()) onShareCode(friendCode) },
                        enabled = friendCode.isNotBlank(),
                        modifier = Modifier.testTag("friend_code_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Поделиться кодом",
                            tint = scheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AddBuddyCard(
    codeInput: String,
    isBusy: Boolean,
    onCodeChange: (String) -> Unit,
    onSubmit: () -> Unit
) {
    AppCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Добавить друга по коду",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = codeInput,
                    onValueChange = onCodeChange,
                    placeholder = { Text("ABC123") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_friend_code_input"),
                    shape = RoundedCornerShape(14.dp)
                )
                Button(
                    onClick = onSubmit,
                    enabled = codeInput.length == 6 && !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("add_friend_submit_button")
                ) {
                    Text("Добавить", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun IncomingRequestCard(
    buddy: Buddy,
    isBusy: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    AppCard(
        color = scheme.secondaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${buddy.displayName} (${buddy.friendCode}) хочет учиться вместе",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = scheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAccept,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("accept_friend_button_${buddy.friendCode}"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Принять", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onDecline,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("decline_friend_button_${buddy.friendCode}"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Отклонить")
                }
            }
        }
    }
}

@Composable
private fun AcceptedBuddyCard(
    buddy: Buddy,
    profile: PublicProfile?,
    onToggleNotifications: (Boolean) -> Unit,
    onNudge: () -> Unit,
    onCheer: () -> Unit,
    onRemove: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    AppCard(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(scheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile?.petEmoji ?: "🐾",
                            fontSize = 22.sp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile?.displayName ?: buddy.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = scheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (profile != null) {
                                "День ${profile.currentDay} · ${profile.learnedWordsCount} слов · 🔥 ${profile.streak}"
                            } else {
                                "Код: ${buddy.friendCode} · загружаем прогресс…"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_buddy_button_${buddy.friendCode}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Удалить друга",
                        tint = scheme.onSurfaceVariant
                    )
                }
            }

            if (profile != null && profile.petName.isNotBlank()) {
                Text(
                    text = "Питомец: ${profile.petEmoji} ${profile.petName} · Ур. ${profile.petLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.primary
                )
            }

            // Toggle mutual study notifications per friend
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = scheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (buddy.shareNotifications) {
                            Icons.Rounded.NotificationsActive
                        } else {
                            Icons.Rounded.NotificationsOff
                        },
                        contentDescription = null,
                        tint = if (buddy.shareNotifications) AppPalette.success else scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Учимся вместе и уведомления",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = buddy.shareNotifications,
                        onCheckedChange = onToggleNotifications,
                        modifier = Modifier.testTag("buddy_notifications_switch")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = onNudge,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("buddy_nudge_button")
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Напомнить", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onCheer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("buddy_cheer_button")
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Поддержать", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun OutgoingRequestCard(buddy: Buddy, onCancel: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    AppCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = buddy.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Text(
                    text = "Код ${buddy.friendCode} · ждём подтверждения",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            TextButton(
                onClick = onCancel,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Отменить")
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    notification: FriendNotification,
    onMarkSeen: () -> Unit,
    onDelete: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val emoji = when (notification.kindEnum) {
        NotificationKind.DAY_DONE -> "🎉"
        NotificationKind.STREAK -> "🔥"
        NotificationKind.CHEER -> "👏"
        NotificationKind.FRIEND_REQUEST -> "👋"
        NotificationKind.FRIEND_ACCEPTED -> "🤝"
        NotificationKind.NUDGE -> "🔔"
    }
    AppCard(
        color = if (notification.seen) scheme.surface else scheme.primaryContainer.copy(alpha = 0.45f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = emoji, fontSize = 22.sp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.senderName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onSurface
                )
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
            if (!notification.seen) {
                IconButton(onClick = onMarkSeen) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = "Отметить прочитанным",
                        tint = scheme.primary
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Удалить уведомление",
                    tint = scheme.onSurfaceVariant
                )
            }
        }
    }
}
