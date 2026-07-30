package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.VoicePulseOrb
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.VioletSecondary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceChatScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isListening by viewModel.speechToTextManager.isListening.collectAsState()
    val isSpeaking by viewModel.textToSpeechManager.isSpeaking.collectAsState()
    val recognizedText by viewModel.speechToTextManager.recognizedText.collectAsState()
    val rmsDb by viewModel.speechToTextManager.rmsDb.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorState by viewModel.speechToTextManager.errorState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NexAI Voice Studio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Status Header
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when {
                        isListening -> "🎙️ Eşidirəm... Danışın"
                        isLoading -> "⚡ Düşünürəm..."
                        isSpeaking -> "🔊 Danışıram..."
                        else -> "Səsli Rejim Hazırdır"
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        isListening -> CyanPrimary
                        isSpeaking -> VioletSecondary
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mikrofon düyməsini sıxın və istədiyiniz sualı səsli verin.",
                    fontSize = 13.sp,
                    color = Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )
            }

            // Central Glowing Pulsing Orb
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(vertical = 32.dp)
            ) {
                VoicePulseOrb(
                    isListening = isListening,
                    isSpeaking = isSpeaking,
                    rmsDb = rmsDb
                )
            }

            // Recognized Speech / AI Response Transcript Preview
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 100.dp, max = 180.dp),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val displayMessage = when {
                        recognizedText.isNotBlank() -> "« $recognizedText »"
                        errorState != null -> "⚠️ $errorState"
                        else -> "Danışığınız burada görünəcək..."
                    }
                    Text(
                        text = displayMessage,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        color = if (recognizedText.isNotBlank()) MaterialTheme.colorScheme.onSurface else Color(0xFF94A3B8)
                    )
                }
            }

            // Voice Control Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Stop Speaking button
                IconButton(
                    onClick = { viewModel.stopSpeaking() },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF334155))
                ) {
                    Icon(
                        Icons.Default.VolumeOff,
                        contentDescription = "Stop Speech",
                        tint = Color.White
                    )
                }

                // Main Microphone Toggle Button
                IconButton(
                    onClick = {
                        if (isListening) {
                            viewModel.speechToTextManager.stopListening()
                        } else {
                            viewModel.speechToTextManager.startListening(languageCode = "az-AZ") { text ->
                                viewModel.sendMessage(text)
                            }
                        }
                    },
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(if (isListening) Color(0xFFEF4444) else CyanPrimary)
                        .testTag("voice_mic_button")
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Microphone",
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Keyboard mode switch
                IconButton(
                    onClick = { viewModel.setScreen(com.example.ui.viewmodel.AppScreen.CHAT) },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF334155))
                ) {
                    Icon(
                        Icons.Default.Keyboard,
                        contentDescription = "Switch to Text",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
