package com.yourcompany.evotorb24.evotor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

/**
 * BroadcastReceiver для получения настроек приложения из Личного кабинета Эватор.
 *
 * Как это работает:
 * 1. Администратор задаёт настройки в ЛК Эватор (dev.evotor.ru):
 *    Приложения → Ваше приложение → Настройки → Параметры
 * 2. При установке или обновлении приложения на кассе Эватор SDK
 *    отправляет Intent с этими настройками.
 * 3. Этот Receiver перехватывает Intent и сохраняет настройки в SharedPreferences.
 * 4. SyncRepository автоматически использует сохранённые настройки.
 *
 * Поддерживаемые параметры (задаются в ЛК Эватор):
 *   - backend_url   : URL backend сервера (например: https://your-server.com/)
 *   - b24_portal    : Домен портала Б24 (например: your.bitrix24.ru)
 *   - sync_interval : Интервал синхронизации в минутах (по умолчанию: 5)
 */
class EvotorSettingsReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "EvotorSettingsReceiver"

        // Action, который Эватор SDK отправляет при обновлении настроек
        const val ACTION_SETTINGS_UPDATED = "ru.evotor.intent.action.SETTINGS_UPDATED"

        // Ключи настроек (должны совпадать с именами параметров в ЛК Эватор)
        const val KEY_BACKEND_URL    = "backend_url"
        const val KEY_B24_PORTAL     = "b24_portal"
        const val KEY_SYNC_INTERVAL  = "sync_interval"

        // SharedPreferences файл (тот же, что использует SyncRepository)
        const val PREFS_NAME = "settings"
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_SETTINGS_UPDATED) return

        Log.d(TAG, "Получены настройки от Эватор ЛК")

        val extras = intent.extras ?: run {
            Log.w(TAG, "Intent не содержит extras — настройки не обновлены")
            return
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        var updated = false

        // backend_url — обязательный параметр
        extras.getString(KEY_BACKEND_URL)?.takeIf { it.isNotBlank() }?.let { url ->
            val normalized = if (url.endsWith("/")) url else "$url/"
            editor.putString(KEY_BACKEND_URL, normalized)
            Log.i(TAG, "backend_url обновлён: $normalized")
            updated = true
        }

        // b24_portal — домен портала Б24 (опционально, для отображения в настройках)
        extras.getString(KEY_B24_PORTAL)?.takeIf { it.isNotBlank() }?.let { portal ->
            editor.putString(KEY_B24_PORTAL, portal)
            Log.i(TAG, "b24_portal обновлён: $portal")
            updated = true
        }

        // sync_interval — интервал синхронизации в минутах
        val syncInterval = extras.getString(KEY_SYNC_INTERVAL)?.toIntOrNull()
            ?: extras.getInt(KEY_SYNC_INTERVAL, 0).takeIf { it > 0 }
        syncInterval?.let { interval ->
            val clamped = interval.coerceIn(1, 60)
            editor.putInt(KEY_SYNC_INTERVAL, clamped)
            Log.i(TAG, "sync_interval обновлён: $clamped мин")
            updated = true
        }

        if (updated) {
            editor.apply()
            Log.i(TAG, "Настройки успешно сохранены")
        } else {
            Log.w(TAG, "Ни один параметр не был обновлён")
        }
    }
}
