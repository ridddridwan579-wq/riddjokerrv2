
package com.devridd.jokerv2.data.model

data class AppStatistics(
    val answers: Int = 0,
    val sessions: Int = 0,
    val scans: Int = 0,
    val errors: Int = 0
)

data class AiMessage(
    val id: String,
    val question: String,
    val answer: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class ScanResult(
    val text: String,
    val language: String = "id"
)

enum class AiProvider {
    GEMINI,
    OPENAI
}
