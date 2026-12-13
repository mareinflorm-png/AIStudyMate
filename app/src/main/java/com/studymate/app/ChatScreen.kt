package com.studymate.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ChatMessage(val text: String, val fromUser: Boolean, val time: String)

@Composable
fun ChatScreen(subject: String, onBack: () -> Unit) {
    BackHandler(onBack = onBack)

    val messages = remember { mutableStateListOf<ChatMessage>() }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun now(): String = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())

    fun send(text: String) {
        if (text.isBlank() || loading) return
        messages.add(ChatMessage(text.trim(), true, now()))
        input = ""
        loading = true
        scope.launch {
            // TODO (Week 17): ilisi ani ang tinuod nga Gemini API call
            delay(1200)
            messages.add(
                ChatMessage(
                    "Placeholder reply. Sa Week 17, ang sagot ani gikan na sa Gemini.",
                    false, now()
                )
            )
            loading = false
        }
    }

    LaunchedEffect(messages.size, loading) {
        val last = messages.size + (if (loading) 1 else 0)
        if (last > 0) listState.animateScrollToItem(last)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // ----- Top bar -----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NavyText)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(subject, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyText, maxLines = 1)
                Text("AI Study Assistant", fontSize = 13.sp, color = GreyText)
            }
            Box(
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(10.dp)
                    .background(Color(0xFF2EAD4B), CircleShape)
            )
        }

        // ----- Messages -----
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty() && !loading) {
                item { ChatEmptyState() }
            } else {
                item {
                    Text(
                        "TODAY",
                        fontSize = 12.sp,
                        color = GreyText,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
            items(messages) { msg ->
                if (msg.fromUser) UserBubble(msg) else AiBubble(msg)
            }
            if (loading) {
                item { ThinkingRow() }
            }
            item {
                Text(
                    "Study your way: English, Tagalog, or Bisaya.",
                    fontSize = 12.sp,
                    color = GreyText
                )
            }
        }

        // ----- Quick chips -----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickChip("Explain Simply", Modifier.weight(1f)) { send("Explain this lesson in simple words.") }
            QuickChip("Summarize", Modifier.weight(1f)) { send("Summarize my notes about $subject.") }
            QuickChip("Quiz Me", Modifier.weight(1f)) { send("Generate a multiple-choice practice quiz.") }
        }

        // ----- Input row -----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { /* later: attach notes */ }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.AttachFile, contentDescription = "Attach notes", tint = Navy)
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                label = { Text("Message") },
                placeholder = { Text("Ask something about your lesson...", fontSize = 13.sp) },
                maxLines = 4,
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Navy,
                    unfocusedBorderColor = GreyText,
                    focusedLabelColor = Navy,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = { send(input) },
                enabled = input.isNotBlank() && !loading,
                modifier = Modifier.size(52.dp),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Navy,
                    contentColor = Color.White,
                    disabledContainerColor = Navy.copy(alpha = 0.4f),
                    disabledContentColor = Color.White
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
fun UserBubble(msg: ChatMessage) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(Navy, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(msg.text, color = Color.White, fontSize = 16.sp, lineHeight = 22.sp)
            Spacer(Modifier.height(6.dp))
            Text("${msg.time} · Sent", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
        }
    }
}

@Composable
fun AiBubble(msg: ChatMessage) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = Navy, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("AIStudyMate", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = NavyText)
        }
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(msg.text, color = NavyText, fontSize = 16.sp, lineHeight = 24.sp)
            Spacer(Modifier.height(8.dp))
            Text("${msg.time} · Gemini AI", color = GreyText, fontSize = 11.sp)
        }
    }
}

@Composable
fun ThinkingRow() {
    Row(
        modifier = Modifier
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Navy)
        Spacer(Modifier.width(12.dp))
        Text("AI is thinking...", color = NavyText, fontSize = 14.sp)
    }
}

@Composable
fun ChatEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(20.dp)
    ) {
        Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = Navy)
        Spacer(Modifier.height(12.dp))
        Text("Ask a question or paste your notes to begin.", fontWeight = FontWeight.Bold, color = NavyText)
        Spacer(Modifier.height(4.dp))
        Text("Explain lessons, summarize notes, or practice with a quiz.", fontSize = 14.sp, color = GreyText)
    }
}

@Composable
fun QuickChip(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Navy),
        contentPadding = PaddingValues(horizontal = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
    ) {
        Text(label, fontSize = 12.sp, color = NavyText, maxLines = 1)
    }
}