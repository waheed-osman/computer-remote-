package com.example

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
  DASHBOARD,
  REMOTE_SCREEN,
  SETTINGS,
}

enum class RemoteViewMode {
  SCREEN_STREAM,
  MOUSE_TOUCHPAD,
  WEB_CONTROL_PANEL,
}

data class TapMarker(
  val xFraction: Float,
  val yFraction: Float,
  val pixelX: Int,
  val pixelY: Int,
  val isRightClick: Boolean,
  val timestampMs: Long,
)

data class ActionFeedback(
  val id: Long = System.currentTimeMillis(),
  val message: String,
  val isSuccess: Boolean,
)

data class PcRemoteUiState(
  val currentScreen: AppScreen = AppScreen.DASHBOARD,
  val settings: PcSettings = PcSettings(),
  val networkInfo: NetworkEnvironmentInfo =
    NetworkEnvironmentInfo(
      isLanConnected = false,
      transportLabel = "جاري فحص الشبكة…",
      localWifiIp = null,
    ),
  val isCheckingHealth: Boolean = false,
  val isServerOnline: Boolean? = null,
  val healthMessage: String = "اضغط على فحص الحالة للتحقق من اتصال السيرفر",
  val latencyMs: Long? = null,
  val isSendingWol: Boolean = false,
  val isSendingShutdown: Boolean = false,
  val showShutdownConfirmDialog: Boolean = false,
  val remoteViewMode: RemoteViewMode = RemoteViewMode.SCREEN_STREAM,
  val currentFrame: Bitmap? = null,
  val isMjpegStream: Boolean = false,
  val streamStatusMessage: String? = null,
  val lastFrameTimestampMs: Long? = null,
  val isRefreshingFrame: Boolean = false,
  val activeShortcut: PcShortcut? = null,
  val mouseSensitivity: Float = 1.8f,
  val showQuickMouseOverlay: Boolean = true,
  val cursorNormalizedX: Float = 0.5f,
  val cursorNormalizedY: Float = 0.5f,
  val isSendingText: Boolean = false,
  val tapMarker: TapMarker? = null,
  val feedback: ActionFeedback? = null,
)

class PcRemoteViewModel(application: Application) : AndroidViewModel(application) {

  private val preferencesManager = PreferencesManager(application)

  private val _uiState =
    MutableStateFlow(
      PcRemoteUiState(
        settings = preferencesManager.getCurrentSettings(),
        networkInfo = PcApiClient.inspectNetworkEnvironment(application),
      )
    )
  val uiState: StateFlow<PcRemoteUiState> = _uiState.asStateFlow()

  private var streamJob: Job? = null
  private var feedbackJob: Job? = null
  private var tapMarkerJob: Job? = null
  private var moveFlushJob: Job? = null
  private var pendingDx: Float = 0f
  private var pendingDy: Float = 0f
  private var didWarnMissingMoveEndpoint = false

  init {
    viewModelScope.launch {
      preferencesManager.settings.collect { latestSettings ->
        _uiState.update { it.copy(settings = latestSettings) }
      }
    }
    refreshServerHealth()
  }

  private fun shouldStreamScreen(screen: AppScreen, mode: RemoteViewMode): Boolean {
    return screen == AppScreen.REMOTE_SCREEN &&
      (mode == RemoteViewMode.SCREEN_STREAM || mode == RemoteViewMode.MOUSE_TOUCHPAD)
  }

  fun navigateTo(screen: AppScreen) {
    _uiState.update { it.copy(currentScreen = screen) }
    if (shouldStreamScreen(screen, _uiState.value.remoteViewMode)) {
      startScreenStream()
    } else {
      stopScreenStream()
    }
    if (screen == AppScreen.DASHBOARD) {
      refreshNetworkStatus()
    }
  }

  fun openRemoteScreenInMode(mode: RemoteViewMode) {
    _uiState.update {
      it.copy(
        remoteViewMode = mode,
        currentScreen = AppScreen.REMOTE_SCREEN,
        showQuickMouseOverlay =
          mode == RemoteViewMode.MOUSE_TOUCHPAD || mode == RemoteViewMode.SCREEN_STREAM,
      )
    }
    if (shouldStreamScreen(AppScreen.REMOTE_SCREEN, mode)) {
      startScreenStream()
    } else {
      stopScreenStream()
    }
  }

  fun setRemoteViewMode(mode: RemoteViewMode) {
    _uiState.update {
      it.copy(
        remoteViewMode = mode,
        showQuickMouseOverlay =
          mode == RemoteViewMode.MOUSE_TOUCHPAD || mode == RemoteViewMode.SCREEN_STREAM,
      )
    }
    if (shouldStreamScreen(_uiState.value.currentScreen, mode)) {
      startScreenStream()
    } else {
      stopScreenStream()
    }
  }

  fun toggleQuickMouseOverlay() {
    _uiState.update { it.copy(showQuickMouseOverlay = !it.showQuickMouseOverlay) }
  }

  fun setMouseSensitivity(value: Float) {
    _uiState.update { it.copy(mouseSensitivity = value.coerceIn(0.8f, 3.5f)) }
  }

  fun refreshNetworkStatus() {
    val netInfo = PcApiClient.inspectNetworkEnvironment(getApplication())
    _uiState.update { it.copy(networkInfo = netInfo) }
  }

  fun refreshServerHealth() {
    refreshNetworkStatus()
    val currentSettings = _uiState.value.settings
    viewModelScope.launch {
      _uiState.update {
        it.copy(
          isCheckingHealth = true,
          healthMessage = "جاري فحص السيرفر (${currentSettings.localIp}:${currentSettings.port})…",
        )
      }
      val result = PcApiClient.checkServerHealth(currentSettings)
      _uiState.update {
        it.copy(
          isCheckingHealth = false,
          isServerOnline = result.isOnline,
          healthMessage = result.message,
          latencyMs = result.latencyMs,
        )
      }
    }
  }

  fun sendWakeOnLan() {
    val currentSettings = _uiState.value.settings
    viewModelScope.launch {
      _uiState.update { it.copy(isSendingWol = true) }
      val result =
        WolHelper.sendWakeOnLan(
          context = getApplication(),
          macAddress = currentSettings.macAddress,
          broadcastIp = currentSettings.broadcastIp,
          localIp = currentSettings.localIp,
        )
      _uiState.update { it.copy(isSendingWol = false) }
      showFeedback(result.message, result.success)
    }
  }

  fun requestShutdownConfirmation() {
    _uiState.update { it.copy(showShutdownConfirmDialog = true) }
  }

  fun dismissShutdownConfirmation() {
    _uiState.update { it.copy(showShutdownConfirmDialog = false) }
  }

  fun confirmShutdown() {
    val currentSettings = _uiState.value.settings
    _uiState.update {
      it.copy(showShutdownConfirmDialog = false, isSendingShutdown = true)
    }
    viewModelScope.launch {
      val result = PcApiClient.sendShutdownCommand(currentSettings)
      _uiState.update {
        it.copy(
          isSendingShutdown = false,
          isServerOnline = if (result.success) false else it.isServerOnline,
        )
      }
      showFeedback(result.message, result.success)
    }
  }

  fun startScreenStream() {
    streamJob?.cancel()
    val streamUrl = _uiState.value.settings.screenStreamUrl
    streamJob =
      viewModelScope.launch {
        _uiState.update {
          it.copy(streamStatusMessage = "جاري الاتصال ببث سطح المكتب…")
        }
        PcApiClient.observeScreenStream(streamUrl, pollIntervalMs = 550L).collect { frame ->
          when (frame) {
            is ScreenStreamFrame.Frame -> {
              _uiState.update {
                it.copy(
                  currentFrame = frame.bitmap,
                  isMjpegStream = frame.isMjpeg,
                  lastFrameTimestampMs = frame.timestampMs,
                  streamStatusMessage = null,
                  isServerOnline = true,
                )
              }
            }
            is ScreenStreamFrame.Error -> {
              _uiState.update {
                it.copy(streamStatusMessage = frame.message)
              }
            }
          }
        }
      }
  }

  fun stopScreenStream() {
    streamJob?.cancel()
    streamJob = null
  }

  fun refreshSingleFrame() {
    val streamUrl = _uiState.value.settings.screenStreamUrl
    viewModelScope.launch {
      _uiState.update { it.copy(isRefreshingFrame = true) }
      val frameResult = PcApiClient.fetchSingleFrame(streamUrl)
      frameResult
        .onSuccess { bitmap ->
          _uiState.update {
            it.copy(
              isRefreshingFrame = false,
              currentFrame = bitmap,
              lastFrameTimestampMs = System.currentTimeMillis(),
              streamStatusMessage = null,
            )
          }
        }
        .onFailure { err ->
          _uiState.update {
            it.copy(
              isRefreshingFrame = false,
              streamStatusMessage = err.localizedMessage ?: "تعذر تحديث الشاشة",
            )
          }
        }
    }
  }

  fun sendDesktopClick(
    normalizedX: Float,
    normalizedY: Float,
    isRightClick: Boolean = false,
  ) {
    val clampedX = normalizedX.coerceIn(0f, 1f)
    val clampedY = normalizedY.coerceIn(0f, 1f)
    val frame = _uiState.value.currentFrame
    val targetWidth = frame?.width ?: _uiState.value.settings.remoteScreenWidth
    val targetHeight = frame?.height ?: _uiState.value.settings.remoteScreenHeight
    val pixelX = (clampedX * targetWidth).toInt().coerceIn(0, targetWidth)
    val pixelY = (clampedY * targetHeight).toInt().coerceIn(0, targetHeight)

    tapMarkerJob?.cancel()
    _uiState.update {
      it.copy(
        cursorNormalizedX = clampedX,
        cursorNormalizedY = clampedY,
        tapMarker =
          TapMarker(
            xFraction = clampedX,
            yFraction = clampedY,
            pixelX = pixelX,
            pixelY = pixelY,
            isRightClick = isRightClick,
            timestampMs = System.currentTimeMillis(),
          ),
      )
    }
    tapMarkerJob =
      viewModelScope.launch {
        delay(1200L)
        _uiState.update { it.copy(tapMarker = null) }
      }

    val currentSettings = _uiState.value.settings
    viewModelScope.launch {
      val result =
        PcApiClient.sendMouseClick(
          settings = currentSettings,
          xPixel = pixelX,
          yPixel = pixelY,
          normalizedX = clampedX,
          normalizedY = clampedY,
          button = if (isRightClick) "right" else "left",
        )
      if (!result.success) {
        showFeedback(result.message, false)
      }
    }
  }

  fun onScreenCursorDrag(
    deltaNormX: Float,
    deltaNormY: Float,
    dxPixels: Float,
    dyPixels: Float,
  ) {
    val speed = _uiState.value.mouseSensitivity
    _uiState.update { state ->
      state.copy(
        cursorNormalizedX = (state.cursorNormalizedX + deltaNormX * speed).coerceIn(0f, 1f),
        cursorNormalizedY = (state.cursorNormalizedY + deltaNormY * speed).coerceIn(0f, 1f),
      )
    }
    onTrackpadMove(dxPixels, dyPixels)
  }

  fun onTrackpadMove(dxPixels: Float, dyPixels: Float) {
    val speed = _uiState.value.mouseSensitivity
    pendingDx += dxPixels * speed
    pendingDy += dyPixels * speed
    if (moveFlushJob?.isActive == true) return
    moveFlushJob =
      viewModelScope.launch {
        delay(45L)
        val dx = pendingDx.toInt()
        val dy = pendingDy.toInt()
        pendingDx = 0f
        pendingDy = 0f
        if (dx != 0 || dy != 0) {
          val moveResult = PcApiClient.sendMouseMove(_uiState.value.settings, dx, dy)
          if (!moveResult.success && !didWarnMissingMoveEndpoint) {
            didWarnMissingMoveEndpoint = true
            val hint =
              if (moveResult.httpStatusCode == 404) {
                "ملاحظة: سيرفر الكمبيوتر لا يدعم /mouse/move بعد؛ استخدم النقر أو حدّث كود السيرفر من الإعدادات."
              } else {
                moveResult.message
              }
            showFeedback(hint, false)
          }
        }
      }
  }

  fun onTrackpadScroll(deltaY: Int) {
    val settings = _uiState.value.settings
    viewModelScope.launch {
      val result = PcApiClient.sendMouseScroll(settings, deltaY)
      if (!result.success) {
        showFeedback(result.message, false)
      }
    }
  }

  fun sendMouseButton(button: String, doubleClick: Boolean = false) {
    val state = _uiState.value
    val nx = state.cursorNormalizedX.coerceIn(0f, 1f)
    val ny = state.cursorNormalizedY.coerceIn(0f, 1f)
    val frame = state.currentFrame
    val targetWidth = frame?.width ?: state.settings.remoteScreenWidth
    val targetHeight = frame?.height ?: state.settings.remoteScreenHeight
    val pixelX = (nx * targetWidth).toInt().coerceIn(0, targetWidth)
    val pixelY = (ny * targetHeight).toInt().coerceIn(0, targetHeight)

    tapMarkerJob?.cancel()
    _uiState.update {
      it.copy(
        tapMarker =
          TapMarker(
            xFraction = nx,
            yFraction = ny,
            pixelX = pixelX,
            pixelY = pixelY,
            isRightClick = button == "right",
            timestampMs = System.currentTimeMillis(),
          )
      )
    }
    tapMarkerJob =
      viewModelScope.launch {
        delay(1000L)
        _uiState.update { it.copy(tapMarker = null) }
      }

    viewModelScope.launch {
      val result =
        PcApiClient.sendMouseButtonClick(
          settings = state.settings,
          button = button,
          doubleClick = doubleClick,
          xPixel = pixelX,
          yPixel = pixelY,
          normalizedX = nx,
          normalizedY = ny,
        )
      if (!result.success) {
        showFeedback(result.message, false)
      }
    }
  }

  fun sendTypedText(text: String) {
    if (text.isBlank()) return
    val settings = _uiState.value.settings
    viewModelScope.launch {
      _uiState.update { it.copy(isSendingText = true) }
      val result = PcApiClient.sendTypedText(settings, text)
      _uiState.update { it.copy(isSendingText = false) }
      showFeedback(result.message, result.success)
    }
  }

  fun sendShortcut(shortcut: PcShortcut) {
    val currentSettings = _uiState.value.settings
    viewModelScope.launch {
      _uiState.update { it.copy(activeShortcut = shortcut) }
      val result = PcApiClient.sendShortcut(currentSettings, shortcut)
      if (shortcut == PcShortcut.REFRESH_SCREEN &&
        _uiState.value.remoteViewMode == RemoteViewMode.SCREEN_STREAM
      ) {
        refreshSingleFrame()
      }
      _uiState.update { it.copy(activeShortcut = null) }
      showFeedback(result.message, result.success)
    }
  }

  fun saveSettings(updatedSettings: PcSettings) {
    preferencesManager.saveSettings(updatedSettings)
    showFeedback("تم حفظ الإعدادات بنجاح", true)
    refreshServerHealth()
  }

  fun resetDefaultSettings(): PcSettings {
    val defaults = preferencesManager.resetToDefaults()
    showFeedback("تمت استعادة الإعدادات الافتراضية", true)
    return defaults
  }

  fun clearFeedback() {
    feedbackJob?.cancel()
    _uiState.update { it.copy(feedback = null) }
  }

  private fun showFeedback(message: String, isSuccess: Boolean) {
    feedbackJob?.cancel()
    _uiState.update {
      it.copy(feedback = ActionFeedback(message = message, isSuccess = isSuccess))
    }
    feedbackJob =
      viewModelScope.launch {
        delay(4000L)
        _uiState.update { it.copy(feedback = null) }
      }
  }

  override fun onCleared() {
    super.onCleared()
    stopScreenStream()
  }
}
