package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.database.AppDatabase
import com.example.data.local.entity.ChatMessageEntity
import com.example.data.local.entity.ChatSessionEntity
import com.example.data.local.entity.MemoryEntity
import com.example.data.remote.Content
import com.example.data.remote.Part
import com.example.data.repository.ChatRepository
import com.example.data.repository.GeminiRepository
import com.example.data.repository.MemoryRepository
import com.example.utils.SpeechToTextManager
import com.example.utils.TextToSpeechManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppScreen {
    CHAT, VOICE, VISION, CODE_STUDIO, MEMORY, SETTINGS
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val chatRepository = ChatRepository(database.chatDao())
    private val memoryRepository = MemoryRepository(database.memoryDao())
    private val geminiRepository = GeminiRepository(database.memoryDao(), application)

    val speechToTextManager = SpeechToTextManager(application)
    val textToSpeechManager = TextToSpeechManager(application)

    private val _currentScreen = MutableStateFlow(AppScreen.CHAT)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    val chatSessions: StateFlow<List<ChatSessionEntity>> = chatRepository.allSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<MemoryEntity>> = memoryRepository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentMessages: StateFlow<List<ChatMessageEntity>> = _activeSessionId.flatMapLatest { id ->
        if (id != null) {
            chatRepository.getMessagesForSession(id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private val _selectedModel = MutableStateFlow("gemini-3.5-flash")
    val selectedModel: StateFlow<String> = _selectedModel.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        // Ensure at least one initial session and default memories exist
        viewModelScope.launch {
            chatSessions.first().let { sessions ->
                if (sessions.isEmpty()) {
                    val initialSessionId = UUID.randomUUID().toString()
                    val session = ChatSessionEntity(
                        id = initialSessionId,
                        title = "Söhbət #1",
                        lastMessage = "Salam! Mən NexAI köməkçisiyəm. Sizə necə yardım edə bilərəm?"
                    )
                    chatRepository.insertSession(session)
                    chatRepository.insertMessage(
                        ChatMessageEntity(
                            sessionId = initialSessionId,
                            sender = "AI",
                            content = "Salam! Mən NexAI — sizin şəxsi AI köməkçinizəm. ChatGPT kimi söhbət edə, səsli danışa, şəkilləri analiz edə və kod yazmağınıza kömək edə bilərəm. Yaddaşıma xüsusi qeydlər də əlavə edə bilərsiniz!"
                        )
                    )
                    _activeSessionId.value = initialSessionId
                } else {
                    _activeSessionId.value = sessions.first().id
                }
            }

            memories.first().let { existingMemories ->
                if (existingMemories.isEmpty()) {
                    memoryRepository.insertMemory("İstifadəçi dili", "Azərbaycan dili", "Tercihlər")
                    memoryRepository.insertMemory("Köməkçi stili", "Dostcanlı və Peşəkar Proqramçı", "Texniki")
                }
            }
        }
    }

    fun setScreen(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectModel(model: String) {
        _selectedModel.value = model
    }

    fun setSelectedImageUri(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    fun createNewSession(title: String = "Yeni Söhbət", mode: String = "CHAT") {
        viewModelScope.launch {
            val newId = UUID.randomUUID().toString()
            val newSession = ChatSessionEntity(
                id = newId,
                title = title,
                mode = mode,
                lastMessage = "Söhbət başladı"
            )
            chatRepository.insertSession(newSession)
            _activeSessionId.value = newId

            val welcomeMsg = when (mode) {
                "CODE" -> "💻 **NexAI Kod Studiyasına xoş gəldiniz!**\nKodu yazmaq, xətanı düzəltmək (debug) və ya refaktor etmək üçün tələbi daxil edin."
                "VISION" -> "🖼️ **Şəkil Analiz Rejimi!**\nŞəkil əlavə edin və mənə sual verin: mətni çıxar, obyekti izah et və ya xətanı tap."
                "VOICE" -> "🎙️ **Səsli Danışıq Rejimi!**\nMənimlə səsli danışmaq üçün mikrofon düyməsinə toxunun."
                else -> "Salam! Bu gün sizə necə kömək edə bilərəm?"
            }

            chatRepository.insertMessage(
                ChatMessageEntity(
                    sessionId = newId,
                    sender = "AI",
                    content = welcomeMsg
                )
            )
        }
    }

    fun switchSession(sessionId: String) {
        _activeSessionId.value = sessionId
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            chatRepository.deleteSession(sessionId)
            val remaining = chatSessions.value.filter { it.id != sessionId }
            if (remaining.isNotEmpty()) {
                _activeSessionId.value = remaining.first().id
            } else {
                createNewSession()
            }
        }
    }

    fun sendMessage(promptText: String) {
        val currentSession = _activeSessionId.value ?: return
        if (promptText.isBlank() && _selectedImageUri.value == null) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val imageUri = _selectedImageUri.value
            _selectedImageUri.value = null

            // 1. Insert User Message
            val userMsg = ChatMessageEntity(
                sessionId = currentSession,
                sender = "USER",
                content = promptText,
                imageUri = imageUri?.toString()
            )
            chatRepository.insertMessage(userMsg)

            // Update session lastMessage
            chatRepository.getSessionById(currentSession)?.let { s ->
                chatRepository.updateSession(
                    s.copy(
                        lastMessage = promptText.ifBlank { "Şəkil göndərildi" },
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }

            // 2. Prepare Chat History for Gemini context
            val messageList = chatRepository.getMessagesOnce(currentSession)
            val historyContents = messageList.dropLast(1).map { msg ->
                Content(
                    parts = listOf(Part(text = msg.content)),
                    role = if (msg.sender == "USER") "user" else "model"
                )
            }

            // 3. Call Gemini API
            val result = geminiRepository.generateContent(
                prompt = promptText,
                history = historyContents,
                imageUri = imageUri,
                modelName = _selectedModel.value
            )

            result.onSuccess { aiResponse ->
                val aiMsg = ChatMessageEntity(
                    sessionId = currentSession,
                    sender = "AI",
                    content = aiResponse
                )
                chatRepository.insertMessage(aiMsg)

                chatRepository.getSessionById(currentSession)?.let { s ->
                    chatRepository.updateSession(
                        s.copy(
                            lastMessage = aiResponse.take(60),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }

                // If currently on Voice screen, automatically speak out the answer
                if (_currentScreen.value == AppScreen.VOICE) {
                    textToSpeechManager.speak(aiResponse)
                }
            }.onFailure { err ->
                _errorMessage.value = err.message
                val errorMsg = ChatMessageEntity(
                    sessionId = currentSession,
                    sender = "AI",
                    content = "⚠️ **Xəta baş verdi:** ${err.message}"
                )
                chatRepository.insertMessage(errorMsg)
            }

            _isLoading.value = false
        }
    }

    fun speakText(text: String) {
        textToSpeechManager.speak(text)
    }

    fun stopSpeaking() {
        textToSpeechManager.stop()
    }

    // Memory operations
    fun addMemory(key: String, value: String, category: String = "Şəxsi") {
        viewModelScope.launch {
            memoryRepository.insertMemory(key, value, category)
        }
    }

    fun toggleMemory(memory: MemoryEntity) {
        viewModelScope.launch {
            memoryRepository.updateMemory(memory.copy(isEnabled = !memory.isEnabled))
        }
    }

    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            memoryRepository.deleteMemory(id)
        }
    }

    fun clearAllMemories() {
        viewModelScope.launch {
            memoryRepository.clearAll()
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        speechToTextManager.destroy()
        textToSpeechManager.destroy()
    }
}
