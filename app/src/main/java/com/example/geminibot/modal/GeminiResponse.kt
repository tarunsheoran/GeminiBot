package com.example.geminibot.modal

data class GeminiResponse(
    val candidates: List<Candidate>
)

data class Candidate(
    val content: Content
)