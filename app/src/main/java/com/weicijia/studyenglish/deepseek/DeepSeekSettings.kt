package com.weicijia.studyenglish.deepseek

import android.content.Context

class DeepSeekSettings(context: Context) {
    private val prefs = context.getSharedPreferences("deepseek_settings", Context.MODE_PRIVATE)

    fun getApiKey(): String = prefs.getString(KEY_API_KEY, "").orEmpty()

    fun saveApiKey(apiKey: String) {
        prefs.edit().putString(KEY_API_KEY, apiKey.trim()).apply()
    }

    companion object {
        private const val KEY_API_KEY = "api_key"
    }
}
