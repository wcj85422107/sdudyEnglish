package com.weicijia.studyenglish.dictionary

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class FreeDictionaryClient {
    suspend fun lookup(term: String): FreeDictionaryEntry? = withContext(Dispatchers.IO) {
        val normalized = term.trim()
        if (normalized.isBlank()) return@withContext null

        val encoded = URLEncoder.encode(normalized, Charsets.UTF_8.name())
        val url = URL("https://api.dictionaryapi.dev/api/v2/entries/en/$encoded")
        val connection = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8_000
            readTimeout = 8_000
            setRequestProperty("Accept", "application/json")
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) return@withContext null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseEntry(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseEntry(body: String): FreeDictionaryEntry? {
        val root = JSONArray(body)
        if (root.length() == 0) return null
        val item = root.optJSONObject(0) ?: return null

        val word = item.optString("word")
        val phonetic = item.optString("phonetic")
        val origin = item.optString("origin")
        val phonetics = item.optJSONArray("phonetics")
        val meanings = item.optJSONArray("meanings")

        return FreeDictionaryEntry(
            word = word,
            phonetic = phonetic,
            origin = origin,
            pronunciations = parsePronunciations(phonetics),
            meanings = parseMeanings(meanings)
        )
    }

    private fun parsePronunciations(array: JSONArray?): List<PronunciationVariant> {
        if (array == null) return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val audioUrl = normalizeAudioUrl(item.optString("audio"))
                val phonetic = item.optString("text")
                if (audioUrl.isBlank() && phonetic.isBlank()) continue

                add(
                    PronunciationVariant(
                        label = detectAccent(audioUrl, index),
                        phonetic = phonetic,
                        audioUrl = audioUrl
                    )
                )
            }
        }.deduplicatePronunciations()
    }

    private fun parseMeanings(array: JSONArray?): List<DictionaryMeaning> {
        if (array == null) return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val meaning = array.optJSONObject(index) ?: continue
                val definitions = meaning.optJSONArray("definitions")
                add(
                    DictionaryMeaning(
                        partOfSpeech = meaning.optString("partOfSpeech"),
                        definitions = parseDefinitions(definitions)
                    )
                )
            }
        }.filter { it.definitions.isNotEmpty() }
    }

    private fun parseDefinitions(array: JSONArray?): List<DictionaryDefinition> {
        if (array == null) return emptyList()
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val definition = item.optString("definition")
                val example = item.optString("example")
                if (definition.isBlank()) continue
                add(
                    DictionaryDefinition(
                        definition = definition,
                        example = example
                    )
                )
            }
        }
    }

    private fun normalizeAudioUrl(url: String): String {
        return when {
            url.isBlank() -> ""
            url.startsWith("//") -> "https:$url"
            else -> url
        }
    }

    private fun detectAccent(audioUrl: String, index: Int): String {
        val normalized = audioUrl.lowercase()
        return when {
            "_gb_" in normalized || "-gb" in normalized || "_uk_" in normalized || "-uk" in normalized -> "英式发音"
            "_us_" in normalized || "-us" in normalized -> "美式发音"
            index == 0 -> "发音"
            else -> "发音 ${index + 1}"
        }
    }

    private fun List<PronunciationVariant>.deduplicatePronunciations(): List<PronunciationVariant> {
        return distinctBy { "${it.label}|${it.phonetic}|${it.audioUrl}" }
    }
}
