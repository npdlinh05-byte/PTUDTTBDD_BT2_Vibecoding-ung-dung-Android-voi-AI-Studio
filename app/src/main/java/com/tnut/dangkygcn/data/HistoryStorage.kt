package com.tnut.dangkygcn.data

import android.content.Context
import com.tnut.dangkygcn.model.GcnConstants
import com.tnut.dangkygcn.model.GcnResponse
import org.json.JSONArray

class HistoryStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadHistory(): List<GcnResponse> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    add(GcnResponse.fromStorageJson(item))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveHistory(items: List<GcnResponse>) {
        val limited = items.take(MAX_HISTORY_ITEMS)
        val array = JSONArray()
        limited.forEach { array.put(it.toStorageJson()) }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    fun loadWebhookUrl(): String {
        return prefs.getString(KEY_WEBHOOK_URL, GcnConstants.DEFAULT_WEBHOOK_URL)
            ?.ifBlank { GcnConstants.DEFAULT_WEBHOOK_URL }
            ?: GcnConstants.DEFAULT_WEBHOOK_URL
    }

    fun saveWebhookUrl(url: String) {
        prefs.edit().putString(KEY_WEBHOOK_URL, url.trim()).apply()
    }

    fun loadSimulationMode(): Boolean {
        return prefs.getBoolean(KEY_SIMULATION_MODE, false)
    }

    fun saveSimulationMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SIMULATION_MODE, enabled).apply()
    }

    companion object {
        private const val PREFS_NAME = "tnut_gcn_prefs"
        private const val KEY_HISTORY = "registration_history"
        private const val KEY_WEBHOOK_URL = "webhook_url"
        private const val KEY_SIMULATION_MODE = "simulation_mode"
        private const val MAX_HISTORY_ITEMS = 30
    }
}
