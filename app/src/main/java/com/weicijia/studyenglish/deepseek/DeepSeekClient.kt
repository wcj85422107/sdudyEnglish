package com.weicijia.studyenglish.deepseek

import java.io.IOException
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL

class DeepSeekClient {
    fun cleanDraftVocabulary(
        apiKey: String,
        prompt: String
    ): List<DeepSeekDraftItem> {
        require(apiKey.isNotBlank()) { "请先填写 DeepSeek API key。" }

        val payload = JSONObject().apply {
            put("model", "deepseek-chat")
            put("temperature", 0.1)
            put("max_tokens", 4000)
            put(
                "response_format",
                JSONObject().apply {
                    put("type", "json_object")
                }
            )
            put(
                "messages",
                JSONArray().apply {
                    put(
                        JSONObject().apply {
                            put("role", "user")
                            put("content", prompt)
                        }
                    )
                }
            )
        }

        repeat(2) { attempt ->
            try {
                return requestOnce(apiKey, payload.toString())
            } catch (error: Exception) {
                val isTimeout = error is SocketTimeoutException ||
                    (error is IOException && error.message?.contains("timed out", ignoreCase = true) == true)
                if (!isTimeout || attempt == 1) {
                    if (isTimeout) {
                        throw IllegalStateException("DeepSeek 请求超时，请重试一次。", error)
                    }
                    throw error
                }
                Thread.sleep(800)
            }
        }
        error("DeepSeek 请求失败")
    }

    private fun requestOnce(apiKey: String, bodyPayload: String): List<DeepSeekDraftItem> {
        val connection = (URL("https://api.deepseek.com/chat/completions").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = 30_000
            readTimeout = 120_000
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer $apiKey")
        }
        return runCatching {
            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(bodyPayload)
            }

            val responseCode = connection.responseCode
            val body = (if (responseCode in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()

            if (responseCode !in 200..299) {
                throw IllegalStateException(parseErrorMessage(body).ifBlank { "DeepSeek 请求失败（$responseCode）" })
            }

            parseItems(body)
        }.also {
            connection.disconnect()
        }.getOrThrow()
    }

    private fun parseItems(body: String): List<DeepSeekDraftItem> {
        val content = JSONObject(body)
            .getJSONArray("choices")
            .optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content")
            .orEmpty()
        require(content.isNotBlank()) { "DeepSeek 返回了空结果，请重试一次。" }

        val items = JSONObject(content).optJSONArray("items") ?: JSONArray()
        return buildList {
            for (index in 0 until items.length()) {
                val item = items.optJSONObject(index) ?: continue
                val term = item.optString("term").trim()
                if (term.isBlank()) continue
                add(
                    DeepSeekDraftItem(
                        term = term,
                        translation = item.optString("translation").trim(),
                        alternativeTranslation = item.optString("alternativeTranslation").trim(),
                        partOfSpeech = item.optString("partOfSpeech").trim(),
                        ipa = item.optString("ipa").trim(),
                        exampleSentence = item.optString("exampleSentence").trim(),
                        note = item.optString("note").trim()
                    )
                )
            }
        }.also { require(it.isNotEmpty()) { "DeepSeek 没有返回可用词条。" } }
    }

    private fun parseErrorMessage(body: String): String {
        if (body.isBlank()) return ""
        return runCatching {
            JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
        }.getOrDefault("")
    }
}
