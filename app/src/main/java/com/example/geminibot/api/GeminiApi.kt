package com.example.geminibot.api

import com.example.geminibot.modal.GeminiRequest
import com.example.geminibot.modal.GeminiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query



interface GeminiApi {
    @POST("/v1beta/models/gemini-2.5-flash:generateContent")
    suspend fun generateContent(
        @Query("Key") apiKey: String,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>
}