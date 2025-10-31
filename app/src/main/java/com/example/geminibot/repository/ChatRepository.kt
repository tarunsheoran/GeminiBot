package com.example.geminibot.repository

import com.example.geminibot.api.NetworkClient
import com.example.geminibot.modal.Content
import com.example.geminibot.modal.GeminiRequest
import com.example.geminibot.modal.Part

class ChatRepository {
    private val geminiApi = NetworkClient.geminiApi

    suspend fun sendMessage(message: String): Result<String> {
        return try {
            val request = GeminiRequest(
                listOf(
                    Content(
                        listOf(
                            Part(text = message))
                    )
                )
            )

            val response = geminiApi.generateContent(
                //Put your API key here
                apiKey = "AIzaSyADHh3Sz_YWXhi_yC0r2rhK_zSQH5pZg0E",
                request = request
            )

            if (response.isSuccessful) {
                val geminiResponse = response.body()
                val reply = geminiResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                Result.success(reply ?: "No response from Gemini")
            } else {
                Result.failure(Exception("API Error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}