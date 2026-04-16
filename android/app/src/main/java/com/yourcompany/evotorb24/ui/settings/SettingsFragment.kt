package com.yourcompany.evotorb24.ui.settings

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.yourcompany.evotorb24.databinding.FragmentSettingsBinding
import com.yourcompany.evotorb24.evotor.EvotorSettingsReceiver

/**
 * Экран настроек приложения на кассе Эватор.
 *
 * Настройки могут быть заданы двумя способами:
 * 1. Автоматически — через ЛК Эватор (dev.evotor.ru), настройки
 *    доставляются на устройство через EvotorSettingsReceiver при установке.
 * 2. Вручную — администратор вводит параметры прямо на кассе.
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadSettings()
        binding.btnSave.setOnClickListener { saveSettings() }
        binding.btnCheckConnection.setOnClickListener { checkConnection() }
    }

    private fun loadSettings() {
        val prefs = requireContext().getSharedPreferences(
            EvotorSettingsReceiver.PREFS_NAME, Context.MODE_PRIVATE
        )
        binding.etBackendUrl.setText(
            prefs.getString(EvotorSettingsReceiver.KEY_BACKEND_URL, "")
        )
        binding.etB24Portal.setText(
            prefs.getString(EvotorSettingsReceiver.KEY_B24_PORTAL, "")
        )
        val interval = prefs.getInt(EvotorSettingsReceiver.KEY_SYNC_INTERVAL, 5)
        binding.etSyncInterval.setText(interval.toString())

        // Показываем подсказку об источнике настроек
        val hasEvotorSettings = prefs.contains(EvotorSettingsReceiver.KEY_BACKEND_URL)
        binding.tvSettingsSource.text = if (hasEvotorSettings)
            "Настройки получены из Личного кабинета Эватор"
        else
            "Настройки не заданы. Введите вручную или задайте в ЛК Эватор (dev.evotor.ru)"
    }

    private fun saveSettings() {
        val url = binding.etBackendUrl.text.toString().trim()
        val portal = binding.etB24Portal.text.toString().trim()
        val intervalStr = binding.etSyncInterval.text.toString().trim()

        if (url.isEmpty()) {
            binding.etBackendUrl.error = "Укажите URL сервера"
            return
        }

        val interval = intervalStr.toIntOrNull()?.coerceIn(1, 60) ?: 5

        val prefs = requireContext().getSharedPreferences(
            EvotorSettingsReceiver.PREFS_NAME, Context.MODE_PRIVATE
        )
        prefs.edit()
            .putString(EvotorSettingsReceiver.KEY_BACKEND_URL,
                if (url.endsWith("/")) url else "$url/")
            .putString(EvotorSettingsReceiver.KEY_B24_PORTAL, portal)
            .putInt(EvotorSettingsReceiver.KEY_SYNC_INTERVAL, interval)
            .apply()

        Toast.makeText(requireContext(), "Настройки сохранены", Toast.LENGTH_SHORT).show()
        loadSettings()
    }

    private fun checkConnection() {
        val url = binding.etBackendUrl.text.toString().trim()
        if (url.isEmpty()) {
            Toast.makeText(requireContext(), "Сначала укажите URL сервера", Toast.LENGTH_SHORT).show()
            return
        }
        binding.tvConnectionStatus.text = "Проверка соединения..."
        binding.tvConnectionStatus.visibility = View.VISIBLE

        // Простая проверка через /health endpoint
        Thread {
            val status = try {
                val conn = java.net.URL(
                    (if (url.endsWith("/")) url else "$url/") + "health"
                ).openConnection() as java.net.HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                val code = conn.responseCode
                conn.disconnect()
                if (code == 200) "✓ Сервер доступен (HTTP $code)"
                else "✗ Сервер вернул HTTP $code"
            } catch (e: Exception) {
                "✗ Ошибка подключения: ${e.message}"
            }
            requireActivity().runOnUiThread {
                binding.tvConnectionStatus.text = status
            }
        }.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
