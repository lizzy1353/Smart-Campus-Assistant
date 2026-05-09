package com.elizabeth.smartcampusassistant.ui.chatscreen

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Announcement
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.elizabeth.smartcampusassistant.data.ChatViewModel
import com.elizabeth.smartcampusassistant.models.Message
import com.elizabeth.smartcampusassistant.models.MessageTypes
import com.elizabeth.smartcampusassistant.ui.theme.SmartCampusAssistantTheme
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.animation.core.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items

enum class MessageType {
    CHAT, ANNOUNCEMENT
}

@Composable
fun StudentChatScreen(
    navController: NavHostController,
    receiverId: String? = null,
    viewModel: ChatViewModel = viewModel()
) {
    val messages by viewModel.messages.collectAsState()
    val p2pMessages by viewModel.p2pMessages.collectAsState()
    val isSending by viewModel.isSending.collectAsState()
    val error by viewModel.error.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val isTypingMap by viewModel.isTyping.collectAsState()

    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: "anonymous"
    val currentUserName = currentUser?.displayName ?: "Student"

    val isP2P = !receiverId.isNullOrEmpty() && receiverId != "all"

    LaunchedEffect(receiverId) {
        if (!receiverId.isNullOrEmpty() && receiverId != "all") {
            viewModel.listenForP2PMessages(receiverId)
            viewModel.markAllAsRead(receiverId)
        }
    }

    StudentChatContent(
        messages = if (isP2P) p2pMessages else messages,
        isSending = isSending,
        error = error,
        userRole = userRole,
        currentUserId = currentUserId,
        isTypingMap = isTypingMap,
        onBackClick = { navController.popBackStack() },
                onSendMessage = { text, type ->
                    viewModel.sendMessage(
                        text = text,
                        senderId = currentUserId,
                        senderName = currentUserName,
                        receiverId = if (receiverId == "all") "" else (receiverId ?: ""),
                        type = if (type == MessageType.ANNOUNCEMENT) MessageTypes.ANNOUNCEMENT else MessageTypes.CHAT
                    )
                },
        onDismissError = { viewModel.clearError() },
        onTyping = { viewModel.setTypingStatus(it) },
        chatTitle = if (isP2P) "Direct Chat" else "Campus Chat"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentChatContent(
    messages: List<Message>,
    isSending: Boolean,
    error: String?,
    userRole: String,
    currentUserId: String,
    isTypingMap: Map<String, Boolean>,
    onBackClick: () -> Unit,
    onSendMessage: (String, MessageType) -> Unit,
    onDismissError: () -> Unit,
    onTyping: (Boolean) -> Unit = {},
    chatTitle: String = "Campus Chat"
) {
    var messageText by remember { mutableStateOf("") }
    var isAnnouncementMode by remember { mutableStateOf(false) }
    var showEmojiSelector by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    // Handle back button to close emoji selector
    if (showEmojiSelector) {
        BackHandler {
            showEmojiSelector = false
        }
    }

    // Handle typing status
    LaunchedEffect(messageText) {
        if (messageText.isNotEmpty()) {
            onTyping(true)
            delay(3000)
            onTyping(false)
        } else {
            onTyping(false)
        }
    }

    LaunchedEffect(userRole) {
        if (userRole != "ADMIN") isAnnouncementMode = false
    }

    val listState = rememberLazyListState()
    
    // Auto-scroll when messages update
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Auto-scroll when emoji selector opens
    LaunchedEffect(showEmojiSelector) {
        if (showEmojiSelector && messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { 
                    Column {
                        Text(
                            chatTitle, 
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = if (userRole == "ADMIN") "Admin Mode" else "Student Community",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (userRole == "ADMIN") {
                        IconButton(onClick = { isAnnouncementMode = !isAnnouncementMode }) {
                            Icon(
                                Icons.AutoMirrored.Filled.Announcement,
                                contentDescription = "Announcement Mode",
                                tint = if (isAnnouncementMode) MaterialTheme.colorScheme.tertiaryContainer else Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    scrolledContainerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            ChatInputBar(
                messageText = messageText,
                isAnnouncementMode = isAnnouncementMode,
                showEmojiSelector = showEmojiSelector,
                onEmojiToggle = { 
                    showEmojiSelector = !showEmojiSelector
                    if (showEmojiSelector) focusManager.clearFocus()
                },
                onMessageChange = { messageText = it },
                onSendMessage = {
                    if (messageText.isNotBlank()) {
                        onSendMessage(
                            messageText,
                            if (isAnnouncementMode) MessageType.ANNOUNCEMENT else MessageType.CHAT
                        )
                        messageText = ""
                        showEmojiSelector = false
                    }
                },
                isSending = isSending
            )
        }
    ) { padding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(MaterialTheme.colorScheme.surface)
        ) {
            if (messages.isEmpty()) {
                EmptyChatPlaceholder()
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages, key = { it.id }) { message ->
                        AnimatedVisibility(
                            visible = true,
                            enter = slideInHorizontally(
                                initialOffsetX = { if (message.senderId == currentUserId) it else -it }
                            ) + fadeIn(),
                            modifier = Modifier.animateItem(
                                fadeInSpec = null,
                                fadeOutSpec = null,
                                placementSpec = spring()
                            )
                        ) {
                            MessageItem(
                                message = message,
                                isCurrentUser = message.senderId == currentUserId,
                                onProfileClick = {
                                    // Potentially navigate to this user's profile
                                }
                            )
                        }
                    }
                    
                    val typingUsers = isTypingMap.filter { it.key != currentUserId && it.value }
                    if (typingUsers.isNotEmpty()) {
                        item {
                            TypingIndicator()
                        }
                    }
                }
            }

            error?.let {
                ErrorMessage(it, onDismissError, Modifier.align(Alignment.TopCenter))
            }
        }
    }
}

@Composable
fun EmptyChatPlaceholder() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Mood,
            contentDescription = null,
            modifier = Modifier.size(64.dp).alpha(0.3f),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "No messages yet. Start the conversation!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun MessageItem(
    message: Message,
    isCurrentUser: Boolean,
    onProfileClick: () -> Unit = {}
) {
    val isAnnouncement = message.messageType == "ANNOUNCEMENT"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = when {
            isAnnouncement -> Arrangement.Center
            isCurrentUser -> Arrangement.End
            else -> Arrangement.Start
        },
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isCurrentUser && !isAnnouncement) {
            if (message.senderProfileImageUrl.isNotEmpty()) {
                AsyncImage(
                    model = message.senderProfileImageUrl,
                    contentDescription = "Profile picture",
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { onProfileClick() },
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clickable { onProfileClick() },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.padding(4.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            modifier = Modifier.weight(1f, fill = false),
            horizontalAlignment = when {
                isAnnouncement -> Alignment.CenterHorizontally
                isCurrentUser -> Alignment.End
                else -> Alignment.Start
            }
        ) {
            if (isAnnouncement) {
                AnnouncementBubble(message)
            } else {
                ChatBubble(message, isCurrentUser)
            }
        }
    }
}

@Composable
fun ChatBubble(message: Message, isCurrentUser: Boolean) {
    val bubbleColor = if (isCurrentUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
    val contentColor = if (isCurrentUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
    val shape = RoundedCornerShape(
        topStart = 32.dp, topEnd = 32.dp,
        bottomStart = if (isCurrentUser) 32.dp else 0.dp,
        bottomEnd = if (isCurrentUser) 0.dp else 32.dp
    )

    Column(
        horizontalAlignment = if (isCurrentUser) Alignment.End else Alignment.Start,
        modifier = Modifier.fillMaxWidth(0.85f)
    ) {
        if (!isCurrentUser) {
            Text(
                text = message.senderName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp),
                fontWeight = FontWeight.SemiBold
            )
        }
        Surface(
            color = bubbleColor,
            contentColor = contentColor,
            shape = shape,
            shadowElevation = 0.5.dp,
            tonalElevation = if (isCurrentUser) 0.dp else 1.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 20.sp
                )
                Row(
                    modifier = Modifier.align(Alignment.End).padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatTimestamp(message.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.alpha(0.7f),
                        fontSize = 10.sp
                    )
                    if (isCurrentUser) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = when (message.status) {
                                "READ" -> Icons.Default.DoneAll
                                "DELIVERED" -> Icons.Default.DoneAll
                                else -> Icons.Default.Done
                            },
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = if (message.status == "READ")
                                Color(0xFF34B7F1) 
                            else 
                                contentColor.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TypingIndicator() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(32.dp),
            tonalElevation = 1.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(3) { index ->
                    val infiniteTransition = rememberInfiniteTransition(label = "typing")
                    val alpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600, delayMillis = index * 200),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "dot_alpha"
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha))
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "typing...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun AnnouncementBubble(message: Message) {
    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        shape = RoundedCornerShape(32.dp),
        modifier = Modifier.fillMaxWidth(0.95f),
        tonalElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = MaterialTheme.colorScheme.tertiary,
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.Announcement, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "ANNOUNCEMENT",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(text = message.text, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(
                    text = "Posted by ${message.senderName} • ${formatTimestamp(message.timestamp)}",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.alpha(0.7f).padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
fun ChatInputBar(
    messageText: String,
    isAnnouncementMode: Boolean,
    showEmojiSelector: Boolean,
    onEmojiToggle: () -> Unit,
    onMessageChange: (String) -> Unit,
    onSendMessage: () -> Unit,
    isSending: Boolean
) {
    Column {
        AnimatedVisibility(
            visible = showEmojiSelector,
            enter = expandVertically(expandFrom = Alignment.Bottom) + fadeIn(),
            exit = shrinkVertically(shrinkTowards = Alignment.Bottom) + fadeOut()
        ) {
            EmojiSelector(
                onEmojiSelected = { emoji ->
                    onMessageChange(messageText + emoji)
                }
            )
        }

        Surface(
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = onMessageChange,
                    placeholder = {
                        Text(
                            text = if (isAnnouncementMode) "Post announcement..." else "Type a message...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(32.dp),
                    maxLines = 4,
                    enabled = !isSending,
                    leadingIcon = {
                        IconButton(onClick = onEmojiToggle) {
                            Icon(
                                imageVector = Icons.Default.Mood,
                                contentDescription = "Emojis",
                                tint = if (showEmojiSelector) MaterialTheme.colorScheme.primary 
                                       else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isAnnouncementMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                FloatingActionButton(
                    onClick = { if (messageText.isNotBlank() && !isSending) onSendMessage() },
                    containerColor = if (isAnnouncementMode) {
                        if (messageText.isNotBlank() && !isSending) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                    } else {
                        if (messageText.isNotBlank() && !isSending) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                    },
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier.size(48.dp),
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp)
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmojiSelector(
    onEmojiSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val emojis = listOf(
        "😊", "😂", "🤣", "❤️", "👍", "🙏", "🙌", "🔥", "🥰", "😍",
        "🤔", "😅", "😭", "😢", "😎", "🤩", "✨", "🎉", "💯", "👏",
        "🎓", "📚", "📝", "💻", "🏫", "📍", "🔔", "📅", "🚀", "💡",
        "🤝", "👋", "💪", "🌈", "☀️", "☕", "🍕", "🍔", "⚽", "🎵",
        "📷", "📱", "🏠", "🌟", "💧", "✅", "❌", "⚠️", "🆗", "🆒",
        "🎨", "🎬", "🎤", "🎧", "🎮", "🚲", "🚌", "✈️", "🌍", "🎁"
    )
    
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp), // Height similar to keyboard
        color = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        tonalElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column {
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.outlineVariant)
                    .align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 48.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(emojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(CircleShape)
                            .clickable { onEmojiSelected(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = emoji, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}


@Composable
fun ErrorMessage(message: String, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = modifier.padding(8.dp).fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = message, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onDismiss) { Text("OK") }
        }
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val now = Calendar.getInstance()
    val time = Calendar.getInstance().apply { timeInMillis = timestamp }
    
    return if (now.get(Calendar.DATE) == time.get(Calendar.DATE)) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))
    } else {
        SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(timestamp))
    }
}

@Preview(showBackground = true)
@Composable
fun StudentChatScreenPreview() {
    SmartCampusAssistantTheme {
        StudentChatContent(
            messages = listOf(
                Message(
                    id = "1",
                    text = "Hello class!",
                    senderId = "admin",
                    receiverId = "",
                    senderName = "Admin",
                    senderProfileImageUrl = "",
                    timestamp = System.currentTimeMillis(),
                    messageType = MessageTypes.ANNOUNCEMENT
                ),
                Message(
                    id = "2",
                    text = "Hi everyone!",
                    senderId = "user1",
                    receiverId = "",
                    senderName = "Alice",
                    senderProfileImageUrl = "",
                    timestamp = System.currentTimeMillis() - 10000,
                    messageType = MessageTypes.CHAT
                ),
                Message(
                    id = "3",
                    text = "How are you?",
                    senderId = "user2",
                    receiverId = "",
                    senderName = "Bob",
                    senderProfileImageUrl = "",
                    timestamp = System.currentTimeMillis() - 5000,
                    messageType = MessageTypes.CHAT
                )
            ),
            isSending = false,
            error = null,
            userRole = "STUDENT",
            currentUserId = "user2",
            isTypingMap = emptyMap(),
            onBackClick = {},
            onSendMessage = { _, _ -> },
            onDismissError = {},
            onTyping = {}
        )
    }
}
