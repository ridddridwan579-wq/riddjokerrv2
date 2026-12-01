
package com.devridd.jokerv2.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class AiRepository(
    private val apiKeyProvider: (String) -> String?
) {

    suspend fun ask(
        provider: String,
        question: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            require(question.isNotBlank()) {
                "Pertanyaan tidak boleh kosong."
            }

            when (provider) {
                "Gemini" -> askGemini(question)
                "OpenAI" -> askOpenAI(question)
                else -> error("Provider AI tidak dikenal.")
            }
        }
    }

    private fun askGemini(question: String): String {
        val key = apiKeyProvider("Gemini")
            ?.takeIf { it.isNotBlank() }
            ?: error("API Key Gemini belum diatur.")

        val url = URL(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent"
        )

        val body = JSONObject()
            .put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(
                            JSONObject().put("text", question)
                        )
                    )
                )
            )

        val response = request(
            url = url,
            body = body,
            headers = mapOf("x-goog-api-key" to key)
        )

        return response
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
    }

    private fun askOpenAI(question: String): String {
        val key = apiKeyProvider("OpenAI")
            ?.takeIf { it.isNotBlank() }
            ?: error("API Key OpenAI belum diatur.")

        val body = JSONObject()
            .put("model", "gpt-4o-mini")
            .put(
                "messages",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", question)
                )
            )

        val response = request(
            url = URL("https://api.openai.com/v1/chat/completions"),
            body = body,
            headers = mapOf("Authorization" to "Bearer $key")
        )

        return response
            .getJSONArray("choices")
            .getJSONObject(0)
            .getJSONObject("message")
            .getString("content")
    }

    private fun request(
        url: URL,
        body: JSONObject,
        headers: Map<String, String>
    ): JSONObject {
        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15000
            connection.readTimeout = 90000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            headers.forEach { (name, value) ->
                connection.setRequestProperty(name, value)
            }

            connection.outputStream.use {
                it.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode

            val stream = if (status in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }

            val responseText = stream.bufferedReader().use {
                it.readText()
            }

            if (status !in 200..299) {
                error("Permintaan AI gagal ($status): $responseText")
            }

            return JSONObject(responseText)

        } finally {
            connection.disconnect()
        }
    }
}
