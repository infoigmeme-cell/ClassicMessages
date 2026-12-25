package com.parsa.classicmessages

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val IosBlue = Color(0xFF1684D8)
private val IosBlueDark = Color(0xFF0875C9)
private val IosGray = Color(0xFFE5E5EA)
private val IosBackground = Color(0xFFF7F7F7)
private val IosText = Color(0xFF171717)
private val IosSecondary = Color(0xFF8A8A8F)

data class ChatPreview(
    val name: String,
    val message: String,
    val time: String,
    val initials: String
)

data class ChatMessage(val text: String, val outgoing: Boolean)

private val sampleChats = listOf(
    ChatPreview("Alex", "Hey, how are you?", "10:42", "A"),
    ChatPreview("Sarah", "See you tomorrow!", "Yesterday", "S"),
    ChatPreview("Mom", "Don't forget to call me.", "Yesterday", "M"),
    ChatPreview("David", "Thanks for your help.", "Tue", "D"),
    ChatPreview("Office", "Your appointment is confirmed.", "Mon", "O")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        window.statusBarColor = android.graphics.Color.rgb(22, 132, 216)
        window.navigationBarColor = android.graphics.Color.rgb(247, 247, 247)
        window.decorView.systemUiVisibility = 0
        setContent { ClassicMessagesApp() }
    }
}

@Composable
fun ClassicMessagesApp() {
    var selectedChat by remember { mutableStateOf<ChatPreview?>(null) }
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = IosBackground) {
            if (selectedChat == null) {
                InboxScreen(onChatClick = { selectedChat = it })
            } else {
                ConversationScreen(
                    chat = selectedChat!!,
                    onBack = { selectedChat = null }
                )
            }
        }
    }
}

@Composable
fun IosTopBar(
    title: String,
    leftText: String? = null,
    rightText: String? = null,
    onLeft: (() -> Unit)? = null,
    onRight: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(IosBlue)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(Modifier.width(64.dp), contentAlignment = Alignment.CenterStart) {
            if (leftText != null) {
                Text(
                    text = leftText,
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.clickable { onLeft?.invoke() }
                )
            }
        }
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Box(Modifier.width(64.dp), contentAlignment = Alignment.CenterEnd) {
            if (rightText != null) {
                Text(
                    text = rightText,
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.clickable { onRight?.invoke() }
                )
            }
        }
    }
}

@Composable
fun InboxScreen(onChatClick: (ChatPreview) -> Unit) {
    var search by remember { mutableStateOf("") }
    val filtered = sampleChats.filter {
        it.name.contains(search, ignoreCase = true) ||
            it.message.contains(search, ignoreCase = true)
    }

    Column(Modifier.fillMaxSize().background(IosBackground)) {
        IosTopBar(title = "Messages", leftText = "Edit", rightText = "＋")
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                singleLine = true,
                placeholder = { Text("Search", color = IosSecondary) },
                leadingIcon = { Text("⌕", fontSize = 25.sp, color = IosSecondary) },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFE9E9EB),
                    focusedContainerColor = Color(0xFFE9E9EB),
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = IosBlue
                )
            )
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(filtered) { chat ->
                ChatRow(chat = chat, onClick = { onChatClick(chat) })
                HorizontalDivider(
                    modifier = Modifier.padding(start = 76.dp),
                    color = Color(0xFFD8D8DC),
                    thickness = 0.6.dp
                )
            }
        }
    }
}

@Composable
fun ChatRow(chat: ChatPreview, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFFD5D9DE)),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.initials, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(chat.name, color = IosText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(
                chat.message,
                color = IosSecondary,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(chat.time, color = IosSecondary, fontSize = 11.sp)
            Spacer(Modifier.height(8.dp))
            Text("›", color = Color(0xFFC7C7CC), fontSize = 25.sp)
        }
    }
}

@Composable
fun ConversationScreen(chat: ChatPreview, onBack: () -> Unit) {
    val messages = remember {
        mutableStateListOf(
            ChatMessage("Hello! How are you?", true),
            ChatMessage("I'm doing great, thanks!", false),
            ChatMessage("Are we still meeting tomorrow?", true),
            ChatMessage("Of course. See you then.", false)
        )
    }
    var draft by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        IosTopBar(
            title = chat.name,
            leftText = "‹ Messages",
            rightText = "Info",
            onLeft = onBack
        )
        Text(
            "Today 10:42",
            modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
            color = IosSecondary,
            fontSize = 11.sp
        )
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { message ->
                MessageBubble(message)
            }
        }
        Surface(color = Color(0xFFF7F7F7), shadowElevation = 1.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("＋", color = IosBlue, fontSize = 27.sp, modifier = Modifier.padding(horizontal = 5.dp))
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Text Message", color = IosSecondary, fontSize = 14.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = Color.White,
                        focusedContainerColor = Color.White,
                        unfocusedBorderColor = Color(0xFFD1D1D6),
                        focusedBorderColor = IosBlue
                    )
                )
                TextButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            messages.add(ChatMessage(draft.trim(), true))
                            draft = ""
                        }
                    },
                    enabled = draft.isNotBlank()
                ) {
                    Text("Send", color = if (draft.isNotBlank()) IosBlue else IosSecondary)
                }
            }
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.outgoing) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(if (message.outgoing) IosBlue else IosGray)
                .padding(horizontal = 13.dp, vertical = 9.dp)
        ) {
            Text(
                message.text,
                color = if (message.outgoing) Color.White else IosText,
                fontSize = 15.sp
            )
        }
    }
}
