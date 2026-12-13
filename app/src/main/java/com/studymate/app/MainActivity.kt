package com.studymate.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Cream = Color(0xFFFFF7E3)
val Navy = Color(0xFF1F3A8F)
val NavyText = Color(0xFF1B2A5C)
val GreyText = Color(0xFF6B7A99)
private val IconBgBlue = Color(0xFFE6ECF9)
private val NavPill = Color(0xFFDCE4F7)
private val StarYellow = Color(0xFFFFB400)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                var screen by remember { mutableStateOf("welcome") }
                var chatSubject by remember { mutableStateOf("") }
                when (screen) {
                    "welcome" -> WelcomeScreen(onGetStarted = { screen = "home" })
                    "chat" -> ChatScreen(subject = chatSubject, onBack = { screen = "home" })
                    else -> MainScreen(
                        current = screen,
                        onNavigate = { screen = it },
                        onOpenChat = { chatSubject = it; screen = "chat" }
                    )
                }
            }
        }
    }
}

// ================= WELCOME =================
@Composable
fun WelcomeScreen(onGetStarted: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "AIStudyMate",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = NavyText,
            modifier = Modifier.padding(top = 16.dp)
        )
        Spacer(modifier = Modifier.weight(1f))
        Box(
            modifier = Modifier
                .size(200.dp)
                .background(Navy.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("📖", fontSize = 90.sp)
        }
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            text = "Review smarter with\nyour own notes.",
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium,
            color = NavyText,
            textAlign = TextAlign.Center,
            lineHeight = 36.sp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your personal AI study companion. Understand lessons, create reviewers, and practice quizzes anytime.",
            fontSize = 16.sp,
            color = GreyText,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Get Started", fontSize = 16.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your learning companion, anytime.",
            fontSize = 14.sp,
            color = GreyText
        )
    }
}

// ================= MAIN (bottom nav) =================
data class Subject(
    val name: String,
    val notes: Int,
    val lastStudied: String,
    val icon: ImageVector
)

@Composable
fun MainScreen(
    current: String,
    onNavigate: (String) -> Unit,
    onOpenChat: (String) -> Unit
) {
    Scaffold(
        containerColor = Cream,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                val items = listOf(
                    Triple("home", "Home", Icons.Outlined.Home),
                    Triple("history", "History", Icons.Filled.History),
                    Triple("settings", "Settings", Icons.Outlined.Settings)
                )
                items.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = current == route,
                        onClick = { onNavigate(route) },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 12.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NavyText,
                            selectedTextColor = NavyText,
                            unselectedIconColor = GreyText,
                            unselectedTextColor = GreyText,
                            indicatorColor = NavPill
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (current) {
                "home" -> SubjectsScreen(onSubjectClick = onOpenChat)
                "history" -> StudySpaceScreen(startTab = 0)
                else -> StudySpaceScreen(startTab = 1)
            }
        }
    }
}

@Composable
fun PlaceholderScreen(text: String) {
    Box(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) { Text(text, color = GreyText) }
}

// ================= MY SUBJECTS =================
@Composable
fun SubjectsScreen(onSubjectClick: (String) -> Unit) {
    val subjects = remember {
        mutableStateListOf(
            Subject("Platform Technology", 12, "Today", Icons.Outlined.MenuBook),
            Subject("Database Management", 8, "Yesterday", Icons.Outlined.Storage),
            Subject("Information Assurance and Security", 6, "2 days ago", Icons.Outlined.Shield),
            Subject("Mobile Application Development", 10, "3 days ago", Icons.Outlined.PhoneAndroid)
        )
    }
    var showAddDialog by remember { mutableStateOf(false) }
    var addedName by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 112.dp)
        ) {
            item { HeaderSection() }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("My Subjects", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = NavyText)
                    Text("${subjects.size} subjects", fontSize = 14.sp, color = GreyText)
                }
            }
            if (subjects.isEmpty()) {
                item { EmptySubjectsCard() }
            } else {
                items(subjects) { subject ->
                    SubjectCard(subject, onClick = { onSubjectClick(subject.name) })
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
                .height(56.dp),
            containerColor = Navy,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Add Subject", fontWeight = FontWeight.Medium)
        }
    }

    if (showAddDialog) {
        AddSubjectDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { name ->
                subjects.add(Subject(name, 0, "Just now", Icons.Outlined.MenuBook))
                showAddDialog = false
                addedName = name
            }
        )
    }
    addedName?.let { name ->
        SubjectAddedDialog(name = name, onDone = { addedName = null })
    }
}

@Composable
fun HeaderSection() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text("Hello, Student!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = NavyText)
                Spacer(Modifier.height(4.dp))
                Text("Ready to study today?", fontSize = 14.sp, color = GreyText)
            }
            Box(
                modifier = Modifier.size(48.dp).background(NavPill, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.AccountCircle, contentDescription = "Profile", tint = Navy, modifier = Modifier.size(32.dp))
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy, RoundedCornerShape(12.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Star, contentDescription = null, tint = StarYellow, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text("A little review. A big difference.", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun SubjectCard(subject: Subject, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 72.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(IconBgBlue, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(subject.icon, contentDescription = null, tint = Navy, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(subject.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = NavyText)
                Spacer(Modifier.height(2.dp))
                Text("${subject.notes} saved notes · ${subject.lastStudied}", fontSize = 12.sp, color = GreyText)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = GreyText)
        }
    }
}

@Composable
fun EmptySubjectsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Icon(Icons.Outlined.MenuBook, contentDescription = null, tint = Navy)
            Spacer(Modifier.height(12.dp))
            Text("No subjects yet.", fontWeight = FontWeight.Bold, color = NavyText)
            Spacer(Modifier.height(4.dp))
            Text("Add your first subject to start organizing your study materials.", fontSize = 14.sp, color = GreyText)
        }
    }
}

// ================= DIALOGS =================
@Composable
fun AddSubjectDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("Add a subject", color = NavyText, fontWeight = FontWeight.Medium) },
        text = {
            Column {
                Text("Give your notes a place to call home.", color = NavyText, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Navy,
                        unfocusedBorderColor = GreyText,
                        focusedLabelColor = Navy
                    )
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
                border = BorderStroke(1.dp, Navy),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Cancel", color = Navy) }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onAdd(name.trim()) },
                enabled = name.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) { Text("Add Subject") }
        }
    )
}

@Composable
fun SubjectAddedDialog(name: String, onDone: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDone,
        containerColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        title = { Text("Subject added", color = NavyText, fontWeight = FontWeight.Medium) },
        text = { Text("$name is ready. Add notes and start studying.", color = NavyText, fontSize = 14.sp) },
        confirmButton = {
            Button(
                onClick = onDone,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
            ) { Text("Done") }
        }
    )
}