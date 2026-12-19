package com.example.agent.connectors

import android.content.Context

/**
 * Device-private store for optional user-entered connector endpoints and API tokens.
 * Secrets stay strictly on device (never uploaded to shared Firestore documents).
 */
class ConnectorSecretStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveEndpoint(connectorId: String, value: String) {
        prefs.edit().putString("ep_$connectorId", value.trim()).apply()
    }

    fun getEndpoint(connectorId: String): String =
        prefs.getString("ep_$connectorId", "").orEmpty()

    fun saveToken(connectorId: String, token: String) {
        prefs.edit().putString("tk_$connectorId", token.trim()).apply()
    }

    fun getToken(connectorId: String): String =
        prefs.getString("tk_$connectorId", "").orEmpty()

    fun hasConfiguredCredentials(connectorId: String): Boolean =
        getEndpoint(connectorId).isNotBlank() || getToken(connectorId).isNotBlank()

    fun clearConnector(connectorId: String) {
        prefs.edit()
            .remove("ep_$connectorId")
            .remove("tk_$connectorId")
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "claude_duet_connector_secrets"
    }
}
