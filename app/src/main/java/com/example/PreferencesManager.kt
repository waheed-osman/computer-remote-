package com.example

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class HttpRequestMethod(val label: String) {
  POST("POST"),
  GET("GET"),
}

data class PcSettings(
  val macAddress: String = "AA:BB:CC:DD:EE:FF",
  val localIp: String = "192.168.1.10",
  val port: Int = 5000,
  val broadcastIp: String = "192.168.1.255",
  val shutdownUrl: String = "http://192.168.1.10:5000/shutdown",
  val screenStreamUrl: String = "http://192.168.1.10:5000/screen",
  val webPanelUrl: String = "http://192.168.1.10:5000",
  val shutdownMethod: HttpRequestMethod = HttpRequestMethod.POST,
  val remoteScreenWidth: Int = 1920,
  val remoteScreenHeight: Int = 1080,
) {
  val baseUrl: String
    get() = "http://${localIp.trim()}:$port"
}

/**
 * Manages local persistence of PC network and endpoint settings via SharedPreferences,
 * exposing a reactive StateFlow for Compose UI layers.
 */
class PreferencesManager(context: Context) {

  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private val _settings = MutableStateFlow(loadSettings())
  val settings: StateFlow<PcSettings> = _settings.asStateFlow()

  fun getCurrentSettings(): PcSettings = _settings.value

  fun saveSettings(newSettings: PcSettings) {
    val sanitizedMac = WolHelper.formatMacAddress(newSettings.macAddress).ifEmpty { "AA:BB:CC:DD:EE:FF" }
    val sanitizedIp = newSettings.localIp.trim().ifEmpty { "192.168.1.10" }
    val sanitizedPort = newSettings.port.coerceIn(1, 65535)
    val sanitizedBroadcast = newSettings.broadcastIp.trim().ifEmpty { "192.168.1.255" }
    val sanitizedShutdownUrl =
      newSettings.shutdownUrl.trim().ifEmpty { "http://$sanitizedIp:$sanitizedPort/shutdown" }
    val sanitizedScreenUrl =
      newSettings.screenStreamUrl.trim().ifEmpty { "http://$sanitizedIp:$sanitizedPort/screen" }
    val sanitizedWebPanelUrl =
      newSettings.webPanelUrl.trim().ifEmpty { "http://$sanitizedIp:$sanitizedPort" }

    val cleaned =
      newSettings.copy(
        macAddress = sanitizedMac,
        localIp = sanitizedIp,
        port = sanitizedPort,
        broadcastIp = sanitizedBroadcast,
        shutdownUrl = sanitizedShutdownUrl,
        screenStreamUrl = sanitizedScreenUrl,
        webPanelUrl = sanitizedWebPanelUrl,
        remoteScreenWidth = newSettings.remoteScreenWidth.coerceIn(640, 7680),
        remoteScreenHeight = newSettings.remoteScreenHeight.coerceIn(480, 4320),
      )

    prefs
      .edit()
      .putString(KEY_MAC_ADDRESS, cleaned.macAddress)
      .putString(KEY_LOCAL_IP, cleaned.localIp)
      .putInt(KEY_PORT, cleaned.port)
      .putString(KEY_BROADCAST_IP, cleaned.broadcastIp)
      .putString(KEY_SHUTDOWN_URL, cleaned.shutdownUrl)
      .putString(KEY_SCREEN_STREAM_URL, cleaned.screenStreamUrl)
      .putString(KEY_WEB_PANEL_URL, cleaned.webPanelUrl)
      .putString(KEY_SHUTDOWN_METHOD, cleaned.shutdownMethod.name)
      .putInt(KEY_SCREEN_WIDTH, cleaned.remoteScreenWidth)
      .putInt(KEY_SCREEN_HEIGHT, cleaned.remoteScreenHeight)
      .apply()

    _settings.value = cleaned
  }

  fun resetToDefaults(): PcSettings {
    val defaults = PcSettings()
    saveSettings(defaults)
    return defaults
  }

  private fun loadSettings(): PcSettings {
    val defaultSettings = PcSettings()
    val methodName = prefs.getString(KEY_SHUTDOWN_METHOD, defaultSettings.shutdownMethod.name)
    val method =
      runCatching { HttpRequestMethod.valueOf(methodName ?: HttpRequestMethod.POST.name) }
        .getOrDefault(HttpRequestMethod.POST)

    return PcSettings(
      macAddress = prefs.getString(KEY_MAC_ADDRESS, defaultSettings.macAddress) ?: defaultSettings.macAddress,
      localIp = prefs.getString(KEY_LOCAL_IP, defaultSettings.localIp) ?: defaultSettings.localIp,
      port = prefs.getInt(KEY_PORT, defaultSettings.port),
      broadcastIp = prefs.getString(KEY_BROADCAST_IP, defaultSettings.broadcastIp) ?: defaultSettings.broadcastIp,
      shutdownUrl = prefs.getString(KEY_SHUTDOWN_URL, defaultSettings.shutdownUrl) ?: defaultSettings.shutdownUrl,
      screenStreamUrl =
        prefs.getString(KEY_SCREEN_STREAM_URL, defaultSettings.screenStreamUrl)
          ?: defaultSettings.screenStreamUrl,
      webPanelUrl = prefs.getString(KEY_WEB_PANEL_URL, defaultSettings.webPanelUrl) ?: defaultSettings.webPanelUrl,
      shutdownMethod = method,
      remoteScreenWidth = prefs.getInt(KEY_SCREEN_WIDTH, defaultSettings.remoteScreenWidth),
      remoteScreenHeight = prefs.getInt(KEY_SCREEN_HEIGHT, defaultSettings.remoteScreenHeight),
    )
  }

  companion object {
    private const val PREFS_NAME = "pc_remote_control_prefs"
    private const val KEY_MAC_ADDRESS = "mac_address"
    private const val KEY_LOCAL_IP = "local_ip"
    private const val KEY_PORT = "port"
    private const val KEY_BROADCAST_IP = "broadcast_ip"
    private const val KEY_SHUTDOWN_URL = "shutdown_url"
    private const val KEY_SCREEN_STREAM_URL = "screen_stream_url"
    private const val KEY_WEB_PANEL_URL = "web_panel_url"
    private const val KEY_SHUTDOWN_METHOD = "shutdown_method"
    private const val KEY_SCREEN_WIDTH = "screen_width"
    private const val KEY_SCREEN_HEIGHT = "screen_height"
  }
}
