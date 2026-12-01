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

        try {
            val apiKey = apiKeyProvider(provider)

            if (apiKey.isNullOrBlank()) {
                throw Exception("API Key $provider belum diatur.")
            }

            val result = if (provider.equals("OpenAI", true)) {
                askOpenAI(apiKey, question)
            } else {
                askGemini(apiKey, question)
            }

            Result.success(result)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun askGemini(
        apiKey: String,
        question: String
    ): String {
        val url = URL(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$apiKey"
        )

        val body = JSONObject().apply {
            put(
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
        }

        val response = request(url, body)

        return response
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
    }

    private fun askOpenAI(
        apiKey: String,
        question: String
    ): String {
        val url = URL("https://api.openai.com/v1/chat/completions")

        val body = JSONObject().apply {
            put("model", "gpt-4o-mini")
            put(
                "messages",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put("content", question)
                    }
                )
            )
        }

        val response = request(
            url,
            body,
            apiKey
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
        apiKey: String? = null
    ): JSONObject {

        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 30000
            connection.readTimeout = 30000
            connection.doOutput = true

            connection.setRequestProperty(
                "Content-Type",
                "application/json"
            )

            if (apiKey != null) {
                connection.setRequestProperty(
                    "Authorization",
                    "Bearer $apiKey"
                )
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
                throw Exception("API Error ($status): $responseText")
            }

            return JSONObject(responseText)

        } finally {
            connection.disconnect()
        }
    }
}
