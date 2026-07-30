package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanPrimary
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.VioletSecondary
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodeStudioScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLanguage by remember { mutableStateOf("Kotlin") }
    var selectedAction by remember { mutableStateOf("Yarat") }
    var codeRequestText by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()

    val languages = listOf("Kotlin", "Python", "JavaScript", "HTML/CSS", "SQL", "Java", "TypeScript", "C++")
    val actions = listOf(
        "⚡ Yarat" to "Aşağıdakı tələbə uyğun kod yaz və izah et:",
        "🐛 Debug" to "Aşağıdakı koddakı xətaları tap, düzəlt və xətanın səbəbini izah et:",
        "🚀 Refaktor" to "Aşağıdakı kodu daha təmiz, oxunaqlı və effektiv şəkildə refaktor et:",
        "📖 İzah Et" to "Aşağıdakı kodu addım-addım aydın şəkildə izah et:"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NexAI Code Studio", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp)
        ) {
            // Action Mode Selector
            Text(
                text = "Kod Rejimi Seçin",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(actions) { (label, _) ->
                    FilterChip(
                        selected = selectedAction == label,
                        onClick = { selectedAction = label },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VioletSecondary.copy(alpha = 0.25f),
                            selectedLabelColor = VioletSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Programming Language Selector
            Text(
                text = "Proqramlaşdırma Dili",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(languages) { lang ->
                    FilterChip(
                        selected = selectedLanguage == lang,
                        onClick = { selectedLanguage = lang },
                        label = { Text(lang, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPrimary.copy(alpha = 0.25f),
                            selectedLabelColor = CyanPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Code / Prompt Input Area
            OutlinedTextField(
                value = codeRequestText,
                onValueChange = { codeRequestText = it },
                label = { Text("Kod sorğusu və ya Kod parçası...") },
                placeholder = {
                    Text(
                        when (selectedAction) {
                            "🐛 Debug" -> "Xətası olan kodu buraya yapışdırın..."
                            "🚀 Refaktor" -> "Refaktor ediləcək kodu buraya yapışdırın..."
                            "📖 İzah Et" -> "Anlamaq istədiyiniz kodu buraya yapışdırın..."
                            else -> "Məsələn: Room Database istifadə edərək SQLite CRUD repository yaz..."
                        },
                        fontSize = 13.sp
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .testTag("code_studio_input_field"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VioletSecondary
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val actionPrefix = actions.find { it.first == selectedAction }?.second ?: ""
                    val fullPrompt = """
                        [KOD STUDIO TƏLƏBİ]
                        Dil: $selectedLanguage
                        Rejim: $selectedAction
                        
                        $actionPrefix
                        
                        ```$selectedLanguage
                        $codeRequestText
                        ```
                    """.trimIndent()

                    // Ensure high reasoning model is selected
                    viewModel.selectModel("gemini-3.1-pro-preview")
                    viewModel.sendMessage(fullPrompt)
                    viewModel.setScreen(com.example.ui.viewmodel.AppScreen.CHAT)
                },
                enabled = codeRequestText.isNotBlank() && !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("code_studio_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = VioletSecondary)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.Code, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Kod Əmrini İcra Et (Pro 3.1)",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}
