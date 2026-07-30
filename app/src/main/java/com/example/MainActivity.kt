package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NexAITheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NexAITheme {
                NexAIApp(viewModel = mainViewModel)
            }
        }
    }
}

@Composable
fun NexAIApp(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val chatSessions by viewModel.chatSessions.collectAsState()
    val activeSessionId by viewModel.activeSessionId.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Drawer Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(CyanPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = "NexAI Logo",
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "NexAI Assistant",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Şəxsi AI Köməkçi",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF334155))

                    // Navigation Items
                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Chat, contentDescription = "Chat") },
                        label = { Text("💬 Söhbət (ChatGPT)") },
                        selected = currentScreen == AppScreen.CHAT,
                        onClick = {
                            viewModel.setScreen(AppScreen.CHAT)
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.testTag("nav_chat_item")
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Mic, contentDescription = "Voice") },
                        label = { Text("🎙️ Səsli Danışıq") },
                        selected = currentScreen == AppScreen.VOICE,
                        onClick = {
                            viewModel.setScreen(AppScreen.VOICE)
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.testTag("nav_voice_item")
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Image, contentDescription = "Vision") },
                        label = { Text("🖼️ Şəkil Analizi") },
                        selected = currentScreen == AppScreen.VISION,
                        onClick = {
                            viewModel.setScreen(AppScreen.VISION)
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.testTag("nav_vision_item")
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Code, contentDescription = "Code") },
                        label = { Text("💻 Kod Studiyası") },
                        selected = currentScreen == AppScreen.CODE_STUDIO,
                        onClick = {
                            viewModel.setScreen(AppScreen.CODE_STUDIO)
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.testTag("nav_code_item")
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Psychology, contentDescription = "Memory") },
                        label = { Text("🧠 Öz Yaddaşı") },
                        selected = currentScreen == AppScreen.MEMORY,
                        onClick = {
                            viewModel.setScreen(AppScreen.MEMORY)
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.testTag("nav_memory_item")
                    )

                    NavigationDrawerItem(
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("⚙️ Tənzimləmələr") },
                        selected = currentScreen == AppScreen.SETTINGS,
                        onClick = {
                            viewModel.setScreen(AppScreen.SETTINGS)
                            coroutineScope.launch { drawerState.close() }
                        },
                        modifier = Modifier.testTag("nav_settings_item")
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF334155))

                    // Chat Sessions History list in Drawer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Söhbət Tarixçəsi",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                        IconButton(
                            onClick = {
                                viewModel.createNewSession()
                                viewModel.setScreen(AppScreen.CHAT)
                                coroutineScope.launch { drawerState.close() }
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "New Session", tint = CyanPrimary)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(chatSessions, key = { it.id }) { session ->
                            val isSelected = session.id == activeSessionId
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) DarkSurfaceVariant else Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp)
                                    .clickable {
                                        viewModel.switchSession(session.id)
                                        viewModel.setScreen(AppScreen.CHAT)
                                        coroutineScope.launch { drawerState.close() }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = if (isSelected) CyanPrimary else Color(0xFF64748B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = session.title,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color(0xFF94A3B8)
                                        )
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteSession(session.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Delete Session",
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    ) {
        val onOpenDrawerAction: () -> Unit = {
            coroutineScope.launch { drawerState.open() }
        }

        when (currentScreen) {
            AppScreen.CHAT -> ChatScreen(viewModel = viewModel, onOpenDrawer = onOpenDrawerAction)
            AppScreen.VOICE -> VoiceChatScreen(viewModel = viewModel, onOpenDrawer = onOpenDrawerAction)
            AppScreen.VISION -> VisionScreen(viewModel = viewModel, onOpenDrawer = onOpenDrawerAction)
            AppScreen.CODE_STUDIO -> CodeStudioScreen(viewModel = viewModel, onOpenDrawer = onOpenDrawerAction)
            AppScreen.MEMORY -> MemoryScreen(viewModel = viewModel, onOpenDrawer = onOpenDrawerAction)
            AppScreen.SETTINGS -> SettingsScreen(viewModel = viewModel, onOpenDrawer = onOpenDrawerAction)
        }
    }
}
