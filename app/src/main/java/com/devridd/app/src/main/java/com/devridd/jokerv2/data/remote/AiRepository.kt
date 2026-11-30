
package com.devridd.jokerv2.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
            ?: error("API Key Gemini belum diatur.")

        val url = URL(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent"
        )

        val body = JSONObject()
            .put(
                "contents",
                org.json.JSONArray().put(
                    JSONObject().put(
                        "parts",
                        org.json.JSONArray().put(
                            JSONObject().put("text", question)
                        )
                    )
                )
            )

        val response = request(
            url = url,
            method = "POST",
            body = body,
            headers = mapOf("x-goog-api-key" to key)
        )

        return response
            .getJSONObject("candidates")
            .getJSONObject(0.toString())
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
    }

    private fun askOpenAI(question: String): String {
        val key = apiKeyProvider("OpenAI")
            ?: error("API Key OpenAI belum diatur.")

        val body = JSONObject()
            .put("model", "gpt-4o-mini")
            .put(
                "messages",
                org.json.JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("content", question)
                )
            )

        val response = request(
            url = URL("https://api.openai.com/v1/chat/completions"),
            method = "POST",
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
        method: String,
        body: JSONObject,
        headers: Map<String, String>
    ): JSONObject {
        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method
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

            val text = stream.bufferedReader().use {
                it.readText()
            }

            if (status !in 200..299) {
                error("Permintaan AI gagal ($status): $text")
            }

            return JSONObject(text)
        } finally {
            connection.disconnect()
        }
    }
}
