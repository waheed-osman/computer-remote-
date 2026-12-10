package com.example.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.PcApiClient
import com.example.PcRemoteUiState
import com.example.PcShortcut
import com.example.R
import com.example.RemoteViewMode
import com.example.TapMarker
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun RemoteScreenView(
  uiState: PcRemoteUiState,
  onBack: () -> Unit,
  onSwitchMode: (RemoteViewMode) -> Unit,
  onDesktopClick: (normalizedX: Float, normalizedY: Float, isRightClick: Boolean) -> Unit,
  onScreenCursorDrag: (deltaNormX: Float, deltaNormY: Float, dxPixels: Float, dyPixels: Float) -> Unit,
  onTrackpadScroll: (Int) -> Unit,
  onMouseButton: (button: String, doubleClick: Boolean) -> Unit,
  onSendTypedText: (String) -> Unit,
  onSensitivityChange: (Float) -> Unit,
  onToggleQuickMouseOverlay: () -> Unit,
  onSendShortcut: (PcShortcut) -> Unit,
  onRefreshFrame: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  Column(
    modifier = modifier.fillMaxSize().background(VoidObsidian),
  ) {
    // Top Header + Mode Switcher
    Surface(
      color = SlateCard,
      border = BorderStroke(1.dp, SlateBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f),
          ) {
            IconButton(
              onClick = onBack,
              modifier = Modifier.size(48.dp).testTag("remote_back_button"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "العودة للرئيسية",
                tint = TextPrimary,
              )
            }
            Column {
              Text(
                text = "شاشة الكمبيوتر والتحكم",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                  text =
                    when (uiState.remoteViewMode) {
                      RemoteViewMode.SCREEN_STREAM -> uiState.settings.screenStreamUrl
                      RemoteViewMode.MOUSE_TOUCHPAD ->
                        "${uiState.settings.localIp}:${uiState.settings.port} (Mouse & Control)"
                      RemoteViewMode.WEB_CONTROL_PANEL -> uiState.settings.webPanelUrl
                    },
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 11.sp,
                  color = TextSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }

          if (uiState.remoteViewMode == RemoteViewMode.SCREEN_STREAM ||
            uiState.remoteViewMode == RemoteViewMode.MOUSE_TOUCHPAD
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color =
                if (uiState.currentFrame != null) EmeraldOnline.copy(alpha = 0.16f)
                else SlateCardElevated,
              border =
                BorderStroke(
                  1.dp,
                  if (uiState.currentFrame != null) EmeraldOnline.copy(alpha = 0.5f)
                  else SlateBorder,
                ),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Box(
                  modifier =
                    Modifier
                      .size(8.dp)
                      .clip(CircleShape)
                      .background(
                        if (uiState.currentFrame != null) EmeraldOnline else AmberWarning
                      )
                )
                Text(
                  text =
                    when {
                      uiState.currentFrame != null && uiState.isMjpegStream -> "بث MJPEG"
                      uiState.currentFrame != null -> "بث حي"
                      else -> "في الانتظار"
                    },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (uiState.currentFrame != null) EmeraldOnline else AmberWarning,
                )
              }
            }
          }
        }

        // Mode Switcher Row
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          ModeToggleButton(
            selected = uiState.remoteViewMode == RemoteViewMode.SCREEN_STREAM,
            label = stringResource(R.string.mode_screen_stream),
            icon = Icons.Rounded.DesktopWindows,
            onClick = { onSwitchMode(RemoteViewMode.SCREEN_STREAM) },
            modifier = Modifier.weight(1f).testTag("mode_screen_stream_button"),
          )
          ModeToggleButton(
            selected = uiState.remoteViewMode == RemoteViewMode.MOUSE_TOUCHPAD,
            label = stringResource(R.string.mode_mouse_control),
            icon = Icons.Rounded.Mouse,
            onClick = { onSwitchMode(RemoteViewMode.MOUSE_TOUCHPAD) },
            modifier = Modifier.weight(1.1f).testTag("mode_mouse_touchpad_button"),
          )
          ModeToggleButton(
            selected = uiState.remoteViewMode == RemoteViewMode.WEB_CONTROL_PANEL,
            label = stringResource(R.string.mode_web_panel),
            icon = Icons.Rounded.Language,
            onClick = { onSwitchMode(RemoteViewMode.WEB_CONTROL_PANEL) },
            modifier = Modifier.weight(0.95f).testTag("mode_web_panel_button"),
          )
        }
      }
    }

    // Center Interactive Viewport
    Box(
      modifier = Modifier.weight(1f).fillMaxWidth(),
    ) {
      when (uiState.remoteViewMode) {
        RemoteViewMode.SCREEN_STREAM,
        RemoteViewMode.MOUSE_TOUCHPAD -> {
          val isMouseCursorActive =
            uiState.remoteViewMode == RemoteViewMode.MOUSE_TOUCHPAD ||
              uiState.showQuickMouseOverlay

          Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
              InteractiveScreenStreamCanvas(
                bitmap = uiState.currentFrame,
                streamStatusMessage = uiState.streamStatusMessage,
                streamUrl = uiState.settings.screenStreamUrl,
                isRefreshingFrame = uiState.isRefreshingFrame,
                isMouseCursorActive = isMouseCursorActive,
                cursorNormalizedX = uiState.cursorNormalizedX,
                cursorNormalizedY = uiState.cursorNormalizedY,
                tapMarker = uiState.tapMarker,
                onDesktopClick = onDesktopClick,
                onScreenCursorDrag = onScreenCursorDrag,
                onRefreshFrame = onRefreshFrame,
                onSwitchToWebPanel = { onSwitchMode(RemoteViewMode.WEB_CONTROL_PANEL) },
              )

              if (uiState.remoteViewMode == RemoteViewMode.SCREEN_STREAM) {
                androidx.compose.animation.AnimatedVisibility(
                  visible = uiState.showQuickMouseOverlay,
                  enter = fadeIn(),
                  exit = fadeOut(),
                  modifier = Modifier.align(Alignment.BottomCenter),
                ) {
                  QuickMouseOverlayCard(
                    onMouseButton = onMouseButton,
                    onTrackpadScroll = onTrackpadScroll,
                    onClose = onToggleQuickMouseOverlay,
                  )
                }
              }
            }

            if (uiState.remoteViewMode == RemoteViewMode.MOUSE_TOUCHPAD) {
              MouseControlDock(
                mouseSensitivity = uiState.mouseSensitivity,
                isSendingText = uiState.isSendingText,
                activeShortcut = uiState.activeShortcut,
                onSensitivityChange = onSensitivityChange,
                onTrackpadScroll = onTrackpadScroll,
                onMouseButton = onMouseButton,
                onSendTypedText = onSendTypedText,
                onSendShortcut = onSendShortcut,
              )
            }
          }
        }
        RemoteViewMode.WEB_CONTROL_PANEL -> {
          WebControlPanelView(
            baseUrl = uiState.settings.webPanelUrl,
          )
        }
      }
    }

    // Floating / Bottom Quick Shortcuts Toolbar
    Surface(
      color = SlateCard,
      border = BorderStroke(1.dp, SlateBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 12.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (uiState.remoteViewMode == RemoteViewMode.SCREEN_STREAM) {
            ShortcutActionButton(
              label = if (uiState.showQuickMouseOverlay) "إخفاء الماوس" else "زر الماوس",
              icon = Icons.Rounded.Mouse,
              isLoading = false,
              accentColor = ElectricCyan,
              containerColor =
                if (uiState.showQuickMouseOverlay) DeepCyanContainer else SlateCardElevated,
              onClick = onToggleQuickMouseOverlay,
              testTag = "toggle_quick_mouse_overlay_button",
            )
          }
          ShortcutActionButton(
            label = stringResource(R.string.shortcut_refresh),
            icon = Icons.Rounded.Refresh,
            isLoading = uiState.activeShortcut == PcShortcut.REFRESH_SCREEN,
            accentColor = ElectricCyan,
            onClick = { onSendShortcut(PcShortcut.REFRESH_SCREEN) },
            testTag = "shortcut_refresh_button",
          )
          ShortcutActionButton(
            label = stringResource(R.string.shortcut_enter),
            icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
            isLoading = uiState.activeShortcut == PcShortcut.ENTER,
            accentColor = Color(0xFF38BDF8),
            onClick = { onSendShortcut(PcShortcut.ENTER) },
            testTag = "shortcut_enter_button",
          )
          ShortcutActionButton(
            label = stringResource(R.string.shortcut_alt_tab),
            icon = Icons.Rounded.Tab,
            isLoading = uiState.activeShortcut == PcShortcut.ALT_TAB,
            accentColor = Color(0xFFA78BFA),
            onClick = { onSendShortcut(PcShortcut.ALT_TAB) },
            testTag = "shortcut_alt_tab_button",
          )
          ShortcutActionButton(
            label = stringResource(R.string.shortcut_start_server),
            icon = Icons.Rounded.PlayCircle,
            isLoading = uiState.activeShortcut == PcShortcut.START_LOCAL_SERVER,
            accentColor = EmeraldOnline,
            onClick = { onSendShortcut(PcShortcut.START_LOCAL_SERVER) },
            testTag = "shortcut_start_server_button",
          )
          ShortcutActionButton(
            label = stringResource(R.string.shortcut_close_window),
            icon = Icons.Rounded.Close,
            isLoading = uiState.activeShortcut == PcShortcut.CLOSE_WINDOW,
            accentColor = CrimsonDanger,
            containerColor = CrimsonContainer.copy(alpha = 0.65f),
            onClick = { onSendShortcut(PcShortcut.CLOSE_WINDOW) },
            testTag = "shortcut_close_window_button",
          )
        }
      }
    }
  }
}

@Composable
private fun ModeToggleButton(
  selected: Boolean,
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    modifier = modifier.height(48.dp),
    shape = RoundedCornerShape(14.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = if (selected) DeepCyanContainer else VoidObsidian,
        contentColor = if (selected) ElectricCyan else TextSecondary,
      ),
    border =
      BorderStroke(
        width = 1.dp,
        color = if (selected) ElectricCyan.copy(alpha = 0.7f) else SlateBorder,
      ),
    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
  ) {
    Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontSize = 12.sp,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun InteractiveScreenStreamCanvas(
  bitmap: Bitmap?,
  streamStatusMessage: String?,
  streamUrl: String,
  isRefreshingFrame: Boolean,
  isMouseCursorActive: Boolean,
  cursorNormalizedX: Float,
  cursorNormalizedY: Float,
  tapMarker: TapMarker?,
  onDesktopClick: (normalizedX: Float, normalizedY: Float, isRightClick: Boolean) -> Unit,
  onScreenCursorDrag: (deltaNormX: Float, deltaNormY: Float, dxPixels: Float, dyPixels: Float) -> Unit,
  onRefreshFrame: () -> Unit,
  onSwitchToWebPanel: () -> Unit,
) {
  var scale by remember { mutableFloatStateOf(1f) }
  var offsetX by remember { mutableFloatStateOf(0f) }
  var offsetY by remember { mutableFloatStateOf(0f) }
  var containerSize by remember { mutableStateOf(IntSize.Zero) }
  val density = LocalDensity.current

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(Color(0xFF04070E))
        .onSizeChanged { containerSize = it },
    contentAlignment = Alignment.Center,
  ) {
    if (bitmap != null) {
      val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }
      val bmpW = bitmap.width.toFloat().coerceAtLeast(1f)
      val bmpH = bitmap.height.toFloat().coerceAtLeast(1f)

      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
          modifier =
            Modifier
              .fillMaxSize()
              .pointerInput(containerSize, bmpW, bmpH, isMouseCursorActive, scale, offsetX, offsetY) {
                if (isMouseCursorActive) {
                  detectDragGestures { change, dragAmount ->
                    change.consume()
                    if (containerSize.width > 0 && containerSize.height > 0) {
                      val boxW = containerSize.width.toFloat()
                      val boxH = containerSize.height.toFloat()
                      val fitScale = min(boxW / bmpW, boxH / bmpH)
                      val renderedW = (bmpW * fitScale * scale).coerceAtLeast(1f)
                      val renderedH = (bmpH * fitScale * scale).coerceAtLeast(1f)
                      onScreenCursorDrag(
                        dragAmount.x / renderedW,
                        dragAmount.y / renderedH,
                        dragAmount.x,
                        dragAmount.y,
                      )
                    }
                  }
                } else {
                  detectTransformGestures { _, pan, zoom, _ ->
                    val newScale = (scale * zoom).coerceIn(1f, 4f)
                    scale = newScale
                    if (newScale <= 1.01f) {
                      offsetX = 0f
                      offsetY = 0f
                    } else {
                      val maxPanX = (containerSize.width * (newScale - 1f)) / 2f
                      val maxPanY = (containerSize.height * (newScale - 1f)) / 2f
                      offsetX = (offsetX + pan.x).coerceIn(-maxPanX, maxPanX)
                      offsetY = (offsetY + pan.y).coerceIn(-maxPanY, maxPanY)
                    }
                  }
                }
              }
              .pointerInput(containerSize, bmpW, bmpH, scale, offsetX, offsetY) {
                fun mapTapToDesktop(tapX: Float, tapY: Float): Pair<Float, Float>? {
                  if (containerSize.width <= 0 || containerSize.height <= 0) return null
                  val boxW = containerSize.width.toFloat()
                  val boxH = containerSize.height.toFloat()
                  val cx = boxW / 2f
                  val cy = boxH / 2f
                  val unscaledX = cx + (tapX - cx - offsetX) / scale
                  val unscaledY = cy + (tapY - cy - offsetY) / scale

                  val fitScale = min(boxW / bmpW, boxH / bmpH)
                  val renderedW = bmpW * fitScale
                  val renderedH = bmpH * fitScale
                  val left = (boxW - renderedW) / 2f
                  val top = (boxH - renderedH) / 2f

                  val normX = (unscaledX - left) / renderedW
                  val normY = (unscaledY - top) / renderedH
                  return if (normX in 0f..1f && normY in 0f..1f) {
                    normX to normY
                  } else {
                    null
                  }
                }

                detectTapGestures(
                  onTap = { tapOffset ->
                    mapTapToDesktop(tapOffset.x, tapOffset.y)?.let { (nx, ny) ->
                      onDesktopClick(nx, ny, false)
                    }
                  },
                  onLongPress = { tapOffset ->
                    mapTapToDesktop(tapOffset.x, tapOffset.y)?.let { (nx, ny) ->
                      onDesktopClick(nx, ny, true)
                    }
                  },
                )
              },
          contentAlignment = Alignment.Center,
        ) {
          Image(
            bitmap = imageBitmap,
            contentDescription = "شاشة الكمبيوتر الحية",
            contentScale = ContentScale.Fit,
            modifier =
              Modifier
                .fillMaxSize()
                .graphicsLayer {
                  scaleX = scale
                  scaleY = scale
                  translationX = offsetX
                  translationY = offsetY
                },
          )

          // Visible Virtual Mouse Cursor drawn directly over the live PC screen
          if (isMouseCursorActive && containerSize.width > 0 && containerSize.height > 0) {
            val boxW = containerSize.width.toFloat()
            val boxH = containerSize.height.toFloat()
            val fitScale = min(boxW / bmpW, boxH / bmpH)
            val renderedW = bmpW * fitScale
            val renderedH = bmpH * fitScale
            val left = (boxW - renderedW) / 2f
            val top = (boxH - renderedH) / 2f
            val unscaledCursorX = left + cursorNormalizedX * renderedW
            val unscaledCursorY = top + cursorNormalizedY * renderedH
            val cursorScreenX = boxW / 2f + (unscaledCursorX - boxW / 2f) * scale + offsetX
            val cursorScreenY = boxH / 2f + (unscaledCursorY - boxH / 2f) * scale + offsetY
            val tipOffsetPx = with(density) { 3.dp.toPx() }

            DesktopMouseCursorPointer(
              modifier =
                Modifier
                  .align(Alignment.TopStart)
                  .offset {
                    IntOffset(
                      x = (cursorScreenX - tipOffsetPx).roundToInt(),
                      y = (cursorScreenY - tipOffsetPx).roundToInt(),
                    )
                  }
                  .testTag("desktop_mouse_cursor"),
            )
          }

          // Visual Click Crosshair Marker mapped to screen coordinates
          if (tapMarker != null && containerSize.width > 0 && containerSize.height > 0) {
            val boxW = containerSize.width.toFloat()
            val boxH = containerSize.height.toFloat()
            val fitScale = min(boxW / bmpW, boxH / bmpH)
            val renderedW = bmpW * fitScale
            val renderedH = bmpH * fitScale
            val left = (boxW - renderedW) / 2f
            val top = (boxH - renderedH) / 2f
            val unscaledMarkerX = left + tapMarker.xFraction * renderedW
            val unscaledMarkerY = top + tapMarker.yFraction * renderedH
            val markerScreenX = boxW / 2f + (unscaledMarkerX - boxW / 2f) * scale + offsetX
            val markerScreenY = boxH / 2f + (unscaledMarkerY - boxH / 2f) * scale + offsetY
            val markerSizePx = with(density) { 36.dp.toPx() }

            Box(
              modifier =
                Modifier
                  .align(Alignment.TopStart)
                  .offset {
                    IntOffset(
                      x = (markerScreenX - markerSizePx / 2f).roundToInt(),
                      y = (markerScreenY - markerSizePx / 2f).roundToInt(),
                    )
                  }
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(
                    if (tapMarker.isRightClick) AmberWarning.copy(alpha = 0.25f)
                    else ElectricCyan.copy(alpha = 0.25f)
                  )
                  .border(
                    2.dp,
                    if (tapMarker.isRightClick) AmberWarning else ElectricCyan,
                    CircleShape,
                  )
            )
          }
        }
      }

      // Top overlay hint & zoom reset chip
      Row(
        modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = VoidObsidian.copy(alpha = 0.82f),
          border = BorderStroke(1.dp, SlateBorder),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.TouchApp,
              contentDescription = null,
              tint = ElectricCyan,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text =
                if (isMouseCursorActive) "اسحب على الشاشة لتحريك الماوس • انقر للضغط"
                else "انقر للضغط • اضغط مطولاً لليمين • اسحب للتكبير",
              style = MaterialTheme.typography.labelSmall,
              color = TextSecondary,
            )
          }
        }

        AnimatedVisibility(visible = scale > 1.05f, enter = fadeIn(), exit = fadeOut()) {
          Surface(
            onClick = {
              scale = 1f
              offsetX = 0f
              offsetY = 0f
            },
            shape = RoundedCornerShape(10.dp),
            color = DeepCyanContainer,
            border = BorderStroke(1.dp, ElectricCyan),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.ZoomOutMap,
                contentDescription = "إعادة ضبط التكبير",
                tint = ElectricCyan,
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "1x",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = ElectricCyan,
              )
            }
          }
        }
      }

      // Coordinate Feedback Pill
      AnimatedVisibility(
        visible = tapMarker != null,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp),
      ) {
        tapMarker?.let { marker ->
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = VoidObsidian.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
          ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text =
                  "${if (marker.isRightClick) "Right Click" else "Click"}  X:${marker.pixelX}  Y:${marker.pixelY}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = ElectricCyan,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              )
            }
          }
        }
      }
    } else {
      // Waiting / Empty Stream State
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          modifier =
            Modifier
              .size(72.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(SlateCard)
              .border(1.dp, SlateBorder, RoundedCornerShape(20.dp)),
          contentAlignment = Alignment.Center,
        ) {
          if (isRefreshingFrame) {
            CircularProgressIndicator(
              modifier = Modifier.size(30.dp),
              color = ElectricCyan,
              strokeWidth = 2.5.dp,
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.DesktopWindows,
              contentDescription = null,
              tint = ElectricCyan,
              modifier = Modifier.size(36.dp),
            )
          }
        }

        Text(
          text = "في انتظار بث شاشة Windows 11",
          style = MaterialTheme.typography.titleLarge,
          color = TextPrimary,
          textAlign = TextAlign.Center,
        )

        Text(
          text =
            streamStatusMessage
              ?: "يعرض هذا القسم بث MJPEG أو صور سطح المكتب المباشرة من سيرفر الويندوز للتحكم بالحسابات وبرامج بدء التشغيل.",
          style = MaterialTheme.typography.bodyMedium,
          color = TextSecondary,
          textAlign = TextAlign.Center,
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, SlateBorder),
          ) {
            Text(
              text = streamUrl,
              fontFamily = JetBrainsMonoFontFamily,
              fontSize = 12.sp,
              color = ElectricCyan,
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
          }
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Button(
            onClick = onRefreshFrame,
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = DeepCyanContainer,
                contentColor = ElectricCyan,
              ),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
            modifier = Modifier.height(48.dp).testTag("refresh_stream_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Refresh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("تحديث الصورة")
          }

          OutlinedButton(
            onClick = onSwitchToWebPanel,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, SlateBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
            modifier = Modifier.height(48.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Language,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("فتح لوحة الويب")
          }
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun WebControlPanelView(baseUrl: String) {
  val normalizedBase = remember(baseUrl) { PcApiClient.normalizeHttpUrl(baseUrl, baseUrl).trimEnd('/') }
  var currentUrl by remember(normalizedBase) { mutableStateOf(normalizedBase) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var pageLoading by remember { mutableStateOf(true) }
  var webError by remember { mutableStateOf<String?>(null) }

  Column(modifier = Modifier.fillMaxSize()) {
    // Quick URL & WebView Controls Strip
    Surface(
      color = Color(0xFF0A101E),
      border = BorderStroke(1.dp, SlateBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = { webViewRef?.goBack() },
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = "رجوع في المتصفح",
            tint = TextPrimary,
          )
        }
        IconButton(
          onClick = {
            webError = null
            webViewRef?.reload()
          },
          modifier = Modifier.size(48.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = "إعادة تحميل الصفحة",
            tint = ElectricCyan,
          )
        }

        val quickRoutes =
          listOf(
            "الرئيسية" to normalizedBase,
            "الحسابات" to "$normalizedBase/accounts",
            "بدء التشغيل" to "$normalizedBase/startup",
            "حالة السيرفر" to "$normalizedBase/status",
          )

        quickRoutes.forEach { (label, targetUrl) ->
          val selected = currentUrl == targetUrl
          FilterChip(
            selected = selected,
            onClick = {
              webError = null
              currentUrl = targetUrl
              webViewRef?.loadUrl(targetUrl)
            },
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
            colors =
              FilterChipDefaults.filterChipColors(
                selectedContainerColor = DeepCyanContainer,
                selectedLabelColor = ElectricCyan,
                containerColor = SlateCard,
                labelColor = TextSecondary,
              ),
            border =
              FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selected,
                borderColor = SlateBorder,
                selectedBorderColor = ElectricCyan,
              ),
          )
        }
      }
    }

    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
      AndroidView(
        factory = { context ->
          WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.setSupportZoom(true)
            settings.builtInZoomControls = true
            settings.displayZoomControls = false
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
            setBackgroundColor(android.graphics.Color.parseColor("#070B14"))
            webViewClient =
              object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                  pageLoading = true
                  webError = null
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                  pageLoading = false
                }

                override fun onReceivedError(
                  view: WebView?,
                  request: WebResourceRequest?,
                  error: WebResourceError?,
                ) {
                  if (request?.isForMainFrame == true) {
                    pageLoading = false
                    webError =
                      "تعذر تحميل لوحة التحكم (${error?.description ?: "السيرفر غير متصل"})"
                  }
                }
              }
            loadUrl(currentUrl)
            webViewRef = this
          }
        },
        update = { webView ->
          webViewRef = webView
        },
        modifier = Modifier.fillMaxSize().testTag("remote_webview"),
      )

      if (pageLoading) {
        CircularProgressIndicator(
          modifier = Modifier.align(Alignment.Center),
          color = ElectricCyan,
        )
      }

      if (webError != null) {
        Surface(
          modifier = Modifier.align(Alignment.Center).padding(24.dp),
          shape = RoundedCornerShape(18.dp),
          color = SlateCard,
          border = BorderStroke(1.dp, CrimsonBorderForWeb),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = webError.orEmpty(),
              style = MaterialTheme.typography.bodyLarge,
              color = TextPrimary,
              textAlign = TextAlign.Center,
            )
            Button(
              onClick = {
                webError = null
                webViewRef?.loadUrl(currentUrl)
              },
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = DeepCyanContainer,
                  contentColor = ElectricCyan,
                ),
            ) {
              Text("إعادة المحاولة")
            }
          }
        }
      }
    }
  }
}

private val CrimsonBorderForWeb = Color(0xFF991B1B)

@Composable
private fun ShortcutActionButton(
  label: String,
  icon: ImageVector,
  isLoading: Boolean,
  accentColor: Color,
  containerColor: Color = SlateCardElevated,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    enabled = !isLoading,
    shape = RoundedCornerShape(14.dp),
    color = containerColor,
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
    modifier = Modifier.height(48.dp).testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      if (isLoading) {
        CircularProgressIndicator(
          modifier = Modifier.size(16.dp),
          color = accentColor,
          strokeWidth = 2.dp,
        )
      } else {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = accentColor,
          modifier = Modifier.size(18.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary,
        maxLines = 1,
      )
    }
  }
}
