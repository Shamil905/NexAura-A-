package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.BuildConfig
import com.example.data.local.dao.MemoryDao
import com.example.data.remote.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

class GeminiRepository(
    private val memoryDao: MemoryDao,
    private val context: Context
) {
    suspend fun generateContent(
        prompt: String,
        history: List<Content> = emptyList(),
        imageUri: Uri? = null,
        modelName: String = "gemini-3.5-flash",
        customSystemInstruction: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
                return@withContext Result.failure(
                    Exception("Gemini API Açarı tapılmadı! Lütfən AI Studio Secrets panelində GEMINI_API_KEY daxil edin.")
                )
            }

            // Fetch active memory items from database
            val enabledMemories = memoryDao.getEnabledMemories()
            val memoryText = if (enabledMemories.isNotEmpty()) {
                enabledMemories.joinToString("\n") { "- ${it.factKey}: ${it.factValue}" }
            } else {
                "Hələlik istifadəçi haqqında yaddaş yoxdur."
            }

            val defaultSystem = """
                Sən NexAI adlı ağıllı, köməkçi və səmimi şəxsi AI asistansan.
                İstifadəçi ilə Azərbaycan dilində (və ya istifadəçinin danışdığı dildə) səlis, aydın və hörmətlə ünsiyyət qur.
                
                [İSTİFADƏÇİ HAQQINDA YADDAŞ SAXLANILAN MƏLUMATLAR]:
                $memoryText
                
                [TƏLİMATLAR]:
                - İstifadəçinin yaddaşında saxlanılan məlumatları nəzərə al və suallara uyğun cavab ver.
                - Kod yazarkən koda izahat ver, koda başlıq və dil qeyd et (məsələn ```kotlin).
                - Şəkilləri analiz edərkən aydın, dəqiq və ətraflı izahat ver.
                - Cavablarını səlis formatlaşdır.
                ${customSystemInstruction ?: ""}
            """.trimIndent()

            val parts = mutableListOf<Part>()
            if (prompt.isNotBlank()) {
                parts.add(Part(text = prompt))
            }

            // Convert imageUri to base64 if attached
            if (imageUri != null) {
                val base64Image = uriToBase64(imageUri)
                if (base64Image != null) {
                    val mimeType = context.contentResolver.getType(imageUri) ?: "image/jpeg"
                    parts.add(Part(inlineData = InlineData(mimeType = mimeType, data = base64Image)))
                }
            }

            val currentTurnContent = Content(parts = parts, role = "user")
            val fullContents = history + listOf(currentTurnContent)

            val request = GenerateContentRequest(
                contents = fullContents,
                systemInstruction = Content(parts = listOf(Part(text = defaultSystem)))
            )

            val response = RetrofitClient.service.generateContent(
                model = modelName,
                apiKey = apiKey,
                request = request
            )

            val errorMsg = response.error?.message
            if (!errorMsg.isNullOrEmpty()) {
                return@withContext Result.failure(Exception("Gemini Xətası: $errorMsg"))
            }

            val textResult = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (textResult.isNullOrEmpty()) {
                Result.failure(Exception("AI-dan boş cavab gəldi."))
            } else {
                // Auto-detect if AI suggested creating a memory fact
                Result.success(textResult)
            }
        } catch (e: Exception) {
            Result.failure(Exception("Şəbəkə və ya Sistem Xətası: ${e.localizedMessage ?: e.message}"))
        }
    }

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            val byteArrayOutputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, byteArrayOutputStream)
            val byteArray = byteArrayOutputStream.toByteArray()
            Base64.encodeToString(byteArray, Base64.NO_WRAP)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
