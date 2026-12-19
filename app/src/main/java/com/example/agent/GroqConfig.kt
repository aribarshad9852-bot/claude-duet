package com.example.agent

import android.content.Context

/**
 * On-device configuration for third-party inference.
 *
 * The API key is stored only in this app's private storage and is sent nowhere
 * except to the Groq API on the user's own requests. No Google/Firebase account
 * is involved.
 */
class GroqConfig(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun apiKey(): String = prefs.getString(KEY_API_KEY, "").orEmpty()

    fun modelId(): String =
        prefs.getString(KEY_MODEL, "").orEmpty().ifBlank { DEFAULT_MODEL }

    fun hasApiKey(): Boolean = apiKey().isNotBlank()

    /** Owner display name for the single local profile. */
    fun ownerName(): String =
        prefs.getString(KEY_OWNER_NAME, "").orEmpty().ifBlank { DEFAULT_OWNER_NAME }

    fun save(apiKey: String, modelId: String) {
        prefs.edit()
            .putString(KEY_API_KEY, apiKey.trim())
            .putString(KEY_MODEL, modelId.trim().ifBlank { DEFAULT_MODEL })
            .apply()
    }

    fun clear() {
        prefs.edit().remove(KEY_API_KEY).apply()
    }

    companion object {
        const val DEFAULT_MODEL = "qwen/qwen3.8-27b"
        const val DEFAULT_OWNER_NAME = "Arib Owner"
        const val CHAT_COMPLETIONS_URL = "https://api.groq.com/openai/v1/chat/completions"
        const val MODELS_URL = "https://api.groq.com/openai/v1/models"

        private const val PREFS_NAME = "duet_groq_inference"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_MODEL = "model_id"
        private const val KEY_OWNER_NAME = "owner_name"
    }
}
