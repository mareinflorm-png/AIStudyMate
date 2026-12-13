package com.studymate.app

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val TabBg = Color(0xFFFFF3FA)
private val TabLine = Color(0xFF6B4FBB)

data class StudySession(
    val title: String,
    val preview: String,
    val meta: String,
    val icon: ImageVector
)

// ================= CONTAINER (tabs) =================
@Composable
fun StudySpaceScreen(startTab: Int) {
    var tab by remember { mutableStateOf(startTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            "Your study space",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = NavyText,
            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
        )

        Row(modifier = Modifier.fillMaxWidth().background(TabBg)) {
            listOf("History", "Settings").forEachIndexed { index, label ->
                val selected = tab == index
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable { tab = index }
                        .padding(top = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        label,
                        color = NavyText,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(3.dp)
                            .background(
                                if (selected) TabLine else Color.Transparent,
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (tab == 0) HistoryTab() else SettingsTab()
    }
}

// ================= HISTORY TAB =================
@Composable
fun HistoryTab() {
    var query by remember { mutableStateOf("") }
    val sessions = remember {
        listOf(
            StudySession("Platform Technology", "Can you explain what a sensor is?", "Today · 9:41 AM · Chat", Icons.Outlined.MenuBook),
            StudySession("Database Management", "Primary keys & relationships", "Yesterday · 8:15 PM · Quiz", Icons.Outlined.Storage)
        )
    }
    val filtered = sessions.filter {
        it.title.contains(query, ignoreCase = true) || it.preview.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("Study History", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyText)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search your sessions", color = GreyText) },
            leadingIcon = { Icon(Icons.Filled.Menu, contentDescription = null, tint = NavyText) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                focusedBorderColor = Navy,
                unfocusedBorderColor = Color.Transparent
            )
        )

        Spacer(Modifier.height(16.dp))
        Text("RECENT SESSIONS", fontSize = 12.sp, color = GreyText, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))

        if (filtered.isEmpty()) {
            InfoCard(
                title = "No study history yet.",
                body = "Your previous study sessions will appear here."
            )
        } else {
            filtered.forEach { session ->
                SessionCard(session)
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Bookmarked answers", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NavyText)
            Icon(Icons.Outlined.Bookmark, contentDescription = null, tint = Navy)
        }
        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("What is a sensor?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyText)
                Spacer(Modifier.height(8.dp))
                Text(
                    "A quick guide to how devices detect changes in the world around us.",
                    fontSize = 14.sp,
                    color = GreyText
                )
                Spacer(Modifier.height(8.dp))
                Text("Platform Technology · Saved today", fontSize = 12.sp, color = Navy)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun SessionCard(session: StudySession) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(session.icon, contentDescription = null, tint = NavyText, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(session.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyText)
                Spacer(Modifier.height(2.dp))
                Text(session.preview, fontSize = 13.sp, color = NavyText)
                Spacer(Modifier.height(2.dp))
                Text(session.meta, fontSize = 12.sp, color = GreyText)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = GreyText)
        }
    }
}

@Composable
fun InfoCard(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = Navy)
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, color = NavyText)
            Spacer(Modifier.height(4.dp))
            Text(body, fontSize = 14.sp, color = GreyText)
        }
    }
}

// ================= SETTINGS TAB =================
@Composable
fun SettingsTab() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("aistudymate_prefs", Context.MODE_PRIVATE) }

    var language by remember { mutableStateOf(prefs.getString("language", "English") ?: "English") }
    var apiKey by remember { mutableStateOf(prefs.getString("gemini_api_key", "") ?: "") }
    var reminders by remember { mutableStateOf(prefs.getBoolean("reminders", true)) }
    var langMenuOpen by remember { mutableStateOf(false) }
    var showSaved by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = Navy, modifier = Modifier.size(48.dp))
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("Settings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyText)
                    Text("Student · College learner", fontSize = 13.sp, color = GreyText)
                }
            }

            // Language dropdown
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .clickable { langMenuOpen = true }
                        .heightIn(min = 64.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Language preference", fontSize = 12.sp, color = GreyText)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = Navy, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(language, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = NavyText)
                        }
                    }
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = Navy)
                }
                DropdownMenu(expanded = langMenuOpen, onDismissRequest = { langMenuOpen = false }) {
                    listOf("English", "Tagalog", "Bisaya").forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                language = option
                                langMenuOpen = false
                            }
                        )
                    }
                }
            }

            // Powered by + API key
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = Navy, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Powered by Gemini AI", fontSize = 13.sp, color = GreyText)
            }
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Gemini API key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Navy,
                    unfocusedBorderColor = GreyText,
                    focusedLabelColor = Navy
                )
            )
            Text("Keep your API key private.", fontSize = 12.sp, color = GreyText)

            // Study reminders
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .heightIn(min = 64.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Study reminders", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyText)
                    Text("Notification preference", fontSize = 12.sp, color = GreyText)
                }
                Switch(
                    checked = reminders,
                    onCheckedChange = { reminders = it },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Navy,
                        checkedThumbColor = Color.White
                    )
                )
            }

            // About
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text("About App", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = NavyText)
                Spacer(Modifier.height(6.dp))
                Text("AIStudyMate · Version 1.0.0", fontSize = 13.sp, color = GreyText)
                Text("AI-Powered Study Reviewer Chatbot", fontSize = 13.sp, color = GreyText)
            }
        }

        Button(
            onClick = {
                prefs.edit()
                    .putString("language", language)
                    .putString("gemini_api_key", apiKey)
                    .putBoolean("reminders", reminders)
                    .apply()
                showSaved = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Navy)
        ) {
            Text("Save settings", fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
    }

    if (showSaved) {
        AlertDialog(
            onDismissRequest = { showSaved = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            title = { Text("Settings saved", color = NavyText, fontWeight = FontWeight.Medium) },
            text = { Text("Your study preferences have been saved.", color = NavyText, fontSize = 14.sp) },
            confirmButton = {
                Button(
                    onClick = { showSaved = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy)
                ) { Text("Done") }
            }
        )
    }
}