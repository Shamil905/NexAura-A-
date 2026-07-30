package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.VioletSecondary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedModel by viewModel.selectedModel.collectAsState()
    val isApiKeyPresent = BuildConfig.GEMINI_API_KEY.isNotBlank() && BuildConfig.GEMINI_API_KEY != "MY_GEMINI_API_KEY"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tənzimləmələr və Haqqında", fontWeight = FontWeight.Bold) },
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // API Key Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isApiKeyPresent) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = "Key Status",
                            tint = if (isApiKeyPresent) Color(0xFF10B981) else Color(0xFFF59E0B)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isApiKeyPresent) "Gemini API Açarı Qoşulub" else "Gemini API Açarı Quraşdırılmayıb",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isApiKeyPresent)
                            "API açarı AI Studio tərəfindən idarə olunur və sorğularınız işləkdir."
                        else
                            "AI Studio UI-də Secrets panelinə keçərək GEMINI_API_KEY əlavə edin.",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8)
                    )
                }
            }

            // Model Selection Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Varsayılan AI Modeli", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Gemini 3.5 Flash", fontWeight = FontWeight.SemiBold)
                            Text(text = "Sürətli söhbət, şəkil və gündəlik suallar", fontSize = 12.sp, color = Color(0xFF94A3B8))
                        }
                        RadioButton(
                            selected = selectedModel == "gemini-3.5-flash",
                            onClick = { viewModel.selectModel("gemini-3.5-flash") },
                            colors = RadioButtonDefaults.colors(selectedColor = CyanPrimary)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF334155))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Gemini 3.1 Pro", fontWeight = FontWeight.SemiBold)
                            Text(text = "Dərin məntiq, kod yazma və riyazi xətalar", fontSize = 12.sp, color = Color(0xFF94A3B8))
                        }
                        RadioButton(
                            selected = selectedModel == "gemini-3.1-pro-preview",
                            onClick = { viewModel.selectModel("gemini-3.1-pro-preview") },
                            colors = RadioButtonDefaults.colors(selectedColor = VioletSecondary)
                        )
                    }
                }
            }

            // App Information
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "NexAI Haqqında", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Versiya: 1.0.0 (Build 2026)", fontSize = 13.sp, color = Color(0xFF94A3B8))
                    Text(text = "Memarlıq: Clean MVVM + Room Database + Gemini REST API", fontSize = 13.sp, color = Color(0xFF94A3B8))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "İşlənilən texnologiyalar: Jetpack Compose, Coroutines, SpeechRecognizer, TextToSpeech, Room KSP.", fontSize = 12.sp, color = Color(0xFF64748B))
                }
            }
        }
    }
}
