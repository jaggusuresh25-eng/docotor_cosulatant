package com.example.network

import com.example.BuildConfig
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Serializable
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@Serializable
data class Content(
    val parts: List<Part>
)

@Serializable
data class Part(
    val text: String? = null
)

@Serializable
data class GenerationConfig(
    val temperature: Float? = null
)

@Serializable
data class GenerateContentResponse(
    val candidates: List<Candidate>
)

@Serializable
data class Candidate(
    val content: Content
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val json = Json { ignoreUnknownKeys = true }
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

suspend fun askGemini(prompt: String, chatHistory: List<Pair<String, String>> = emptyList()): String = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext "Dear user, the Gemini API Key is currently unconfigured. Please configure it in the Secrets panel in AI Studio to unlock full AI health insights. How can I help you list doctors or simulate some advice locally today?"
    }

    val systemDirective = "You are the MediConsult AI chatbot, an empathetic, highly knowledgeable medical assistant and health advisor. Offer helpful advice, triage tips, and health support, while reminding the user that you are an AI, NOT a doctor, and they should book a consultation with our clinic specialists for formal diagnoses. Keep responses short, direct, caring, and nicely formatted."

    val structuredPrompt = StringBuilder()
    structuredPrompt.append("System Instructions: $systemDirective\n\n")
    if (chatHistory.isNotEmpty()) {
        structuredPrompt.append("Conversation History:\n")
        for (turn in chatHistory) {
            structuredPrompt.append("${turn.first}: ${turn.second}\n")
        }
        structuredPrompt.append("\n")
    }
    structuredPrompt.append("User: $prompt\n")
    structuredPrompt.append("Model: ")

    val request = GenerateContentRequest(
        contents = listOf(
            Content(parts = listOf(Part(text = structuredPrompt.toString())))
        ),
        generationConfig = GenerationConfig(temperature = 0.5f)
    )

    try {
        val response = RetrofitClient.service.generateContent(apiKey, request)
        response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text 
            ?: "I'm having trouble analyzing your query. Please try again or rephrase."
    } catch (e: Exception) {
        "AI Consult offline: ${e.localizedMessage ?: "Connection error"}. Please check your internet connectivity or API keys."
    }
}
