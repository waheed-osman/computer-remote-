package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.KeyboardReturn
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.PcShortcut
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

/**
 * Draws a crisp Windows-style pointer arrow directly on top of the live PC screen,
 * with a cyan halo at the hot-spot tip (0, 0) for instant visibility on light or dark desktops.
 */
@Composable
fun DesktopMouseCursorPointer(modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.size(32.dp)) {
    val w = size.width
    val h = size.height

    // Soft cyan beacon at pointer tip (top-left hot spot)
    drawCircle(
      color = ElectricCyan.copy(alpha = 0.28f),
      radius = w * 0.22f,
      center = androidx.compose.ui.geometry.Offset(w * 0.12f, h * 0.12f),
    )

    val arrowPath =
      Path().apply {
        moveTo(w * 0.10f, h * 0.08f)
        lineTo(w * 0.10f, h * 0.84f)
        lineTo(w * 0.34f, h * 0.64f)
        lineTo(w * 0.50f, h * 0.94f)
        lineTo(w * 0.64f, h * 0.87f)
        lineTo(w * 0.48f, h * 0.58f)
        lineTo(w * 0.78f, h * 0.56f)
        close()
      }

    // Dark outline for contrast on white Windows Explorer windows
    drawPath(
      path = arrowPath,
      color = Color(0xFF070B14),
      style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    // Bright cyan-white cursor body
    drawPath(
      path = arrowPath,
      color = Color(0xFFF8FAFC),
    )
    // Crisp cyan inner accent border
    drawPath(
      path = arrowPath,
      color = ElectricCyan,
      style = Stroke(width = 1.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
  }
}

private enum class DockDrawerTab {
  NONE,
  KEYBOARD,
  CONTROLS,
  SPEED,
}

/**
 * Compact Mouse & PC Control dock placed cleanly BELOW the live PC screen (never hiding it).
 */
@Composable
fun MouseControlDock(
  mouseSensitivity: Float,
  isSendingText: Boolean,
  activeShortcut: PcShortcut?,
  onSensitivityChange: (Float) -> Unit,
  onTrackpadScroll: (Int) -> Unit,
  onMouseButton: (button: String, doubleClick: Boolean) -> Unit,
  onSendTypedText: (String) -> Unit,
  onSendShortcut: (PcShortcut) -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeDrawer by remember { mutableStateOf(DockDrawerTab.NONE) }
  var textToSend by remember { mutableStateOf("") }

  Surface(
    modifier = modifier.fillMaxWidth(),
    color = SlateCard,
    border = BorderStroke(1.dp, SlateBorder),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // 1. Primary Mouse Buttons + Scroll Row (always 1 tap, never obscures desktop)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        MouseClickButton(
          label = "زر أيسر",
          onClick = { onMouseButton("left", false) },
          accentColor = ElectricCyan,
          modifier = Modifier.weight(1.1f).testTag("mouse_left_click_button"),
        )
        MouseClickButton(
          label = "دبل كليك",
          onClick = { onMouseButton("left", true) },
          accentColor = EmeraldOnline,
          modifier = Modifier.weight(1f).testTag("mouse_double_click_button"),
        )
        MouseClickButton(
          label = "زر أيمن",
          onClick = { onMouseButton("right", false) },
          accentColor = AmberWarning,
          modifier = Modifier.weight(1.1f).testTag("mouse_right_click_button"),
        )
        ScrollIconButton(
          icon = Icons.Rounded.KeyboardArrowUp,
          description = "تمرير للأعلى",
          onClick = { onTrackpadScroll(3) },
          testTag = "scroll_up_button",
        )
        ScrollIconButton(
          icon = Icons.Rounded.KeyboardArrowDown,
          description = "تمرير للأسفل",
          onClick = { onTrackpadScroll(-3) },
          testTag = "scroll_down_button",
        )
      }

      // 2. Compact Drawer Toggles Row
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        DockDrawerChip(
          selected = activeDrawer == DockDrawerTab.KEYBOARD,
          label = "كيبورد ونص",
          icon = Icons.Rounded.Keyboard,
          onClick = {
            activeDrawer =
              if (activeDrawer == DockDrawerTab.KEYBOARD) DockDrawerTab.NONE
              else DockDrawerTab.KEYBOARD
          },
        )
        DockDrawerChip(
          selected = activeDrawer == DockDrawerTab.CONTROLS,
          label = "الأسهم والصوت والنظام",
          icon = Icons.Rounded.Tune,
          onClick = {
            activeDrawer =
              if (activeDrawer == DockDrawerTab.CONTROLS) DockDrawerTab.NONE
              else DockDrawerTab.CONTROLS
          },
        )
        DockDrawerChip(
          selected = activeDrawer == DockDrawerTab.SPEED,
          label = "سرعة الماوس",
          icon = Icons.Rounded.Speed,
          onClick = {
            activeDrawer =
              if (activeDrawer == DockDrawerTab.SPEED) DockDrawerTab.NONE
              else DockDrawerTab.SPEED
          },
        )
      }

      // 3. Expandable Keyboard Drawer
      AnimatedVisibility(visible = activeDrawer == DockDrawerTab.KEYBOARD) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedTextField(
              value = textToSend,
              onValueChange = { textToSend = it },
              singleLine = true,
              placeholder = {
                Text(
                  text = "اكتب نصاً لإرساله للكمبيوتر…",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TextMuted,
                )
              },
              textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
              shape = RoundedCornerShape(12.dp),
              colors =
                OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = ElectricCyan,
                  unfocusedBorderColor = SlateBorder,
                  focusedContainerColor = VoidObsidian,
                  unfocusedContainerColor = VoidObsidian,
                  cursorColor = ElectricCyan,
                ),
              modifier = Modifier.weight(1f).testTag("pc_text_input"),
            )

            Button(
              onClick = {
                if (textToSend.isNotBlank()) {
                  onSendTypedText(textToSend)
                  textToSend = ""
                }
              },
              enabled = !isSendingText && textToSend.isNotBlank(),
              shape = RoundedCornerShape(12.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = DeepCyanContainer,
                  contentColor = ElectricCyan,
                ),
              border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
              contentPadding = PaddingValues(horizontal = 14.dp),
              modifier = Modifier.height(52.dp).testTag("send_text_button"),
            ) {
              if (isSendingText) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  color = ElectricCyan,
                  strokeWidth = 2.dp,
                )
              } else {
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.Send,
                  contentDescription = "إرسال النص",
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            CompactControlKey(
              label = "ابدأ",
              icon = Icons.Rounded.Window,
              isLoading = activeShortcut == PcShortcut.WIN_KEY,
              onClick = { onSendShortcut(PcShortcut.WIN_KEY) },
              modifier = Modifier.weight(1f),
            )
            CompactControlKey(
              label = "Esc",
              icon = null,
              isLoading = activeShortcut == PcShortcut.ESC,
              onClick = { onSendShortcut(PcShortcut.ESC) },
              modifier = Modifier.weight(1f),
            )
            CompactControlKey(
              label = "مسافة",
              icon = Icons.Rounded.SpaceBar,
              isLoading = activeShortcut == PcShortcut.SPACE,
              onClick = { onSendShortcut(PcShortcut.SPACE) },
              modifier = Modifier.weight(1f),
            )
            CompactControlKey(
              label = "حذف",
              icon = Icons.AutoMirrored.Rounded.Backspace,
              isLoading = activeShortcut == PcShortcut.BACKSPACE,
              onClick = { onSendShortcut(PcShortcut.BACKSPACE) },
              modifier = Modifier.weight(1f),
            )
            CompactControlKey(
              label = "Enter",
              icon = Icons.AutoMirrored.Rounded.KeyboardReturn,
              isLoading = activeShortcut == PcShortcut.ENTER,
              onClick = { onSendShortcut(PcShortcut.ENTER) },
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // 4. Expandable Arrows, Volume & System Drawer
      AnimatedVisibility(visible = activeDrawer == DockDrawerTab.CONTROLS) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          // Arrow Keys
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = VoidObsidian,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.weight(1f),
          ) {
            Column(
              modifier = Modifier.padding(8.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              ArrowKeyButton(
                icon = Icons.Rounded.KeyboardArrowUp,
                description = "سهم أعلى",
                onClick = { onSendShortcut(PcShortcut.ARROW_UP) },
              )
              Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ArrowKeyButton(
                  icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  description = "سهم يمين",
                  onClick = { onSendShortcut(PcShortcut.ARROW_RIGHT) },
                )
                ArrowKeyButton(
                  icon = Icons.Rounded.KeyboardArrowDown,
                  description = "سهم أسفل",
                  onClick = { onSendShortcut(PcShortcut.ARROW_DOWN) },
                )
                ArrowKeyButton(
                  icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                  description = "سهم يسار",
                  onClick = { onSendShortcut(PcShortcut.ARROW_LEFT) },
                )
              }
            }
          }

          // Volume & System Controls
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = VoidObsidian,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.weight(1.1f),
          ) {
            Column(
              modifier = Modifier.padding(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                ArrowKeyButton(
                  icon = Icons.AutoMirrored.Rounded.VolumeUp,
                  description = "رفع الصوت",
                  onClick = { onSendShortcut(PcShortcut.VOLUME_UP) },
                  modifier = Modifier.weight(1f),
                )
                ArrowKeyButton(
                  icon = Icons.AutoMirrored.Rounded.VolumeDown,
                  description = "خفض الصوت",
                  onClick = { onSendShortcut(PcShortcut.VOLUME_DOWN) },
                  modifier = Modifier.weight(1f),
                )
                ArrowKeyButton(
                  icon = Icons.AutoMirrored.Rounded.VolumeOff,
                  description = "كتم الصوت",
                  onClick = { onSendShortcut(PcShortcut.VOLUME_MUTE) },
                  modifier = Modifier.weight(1f),
                )
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                SystemQuickButton(
                  label = "قفل",
                  icon = Icons.Rounded.Lock,
                  accent = AmberWarning,
                  onClick = { onSendShortcut(PcShortcut.LOCK_PC) },
                  modifier = Modifier.weight(1f),
                )
                SystemQuickButton(
                  label = "سكون",
                  icon = Icons.Rounded.Bedtime,
                  accent = Color(0xFF38BDF8),
                  onClick = { onSendShortcut(PcShortcut.SLEEP_PC) },
                  modifier = Modifier.weight(1f),
                )
                SystemQuickButton(
                  label = "إعادة",
                  icon = Icons.Rounded.RestartAlt,
                  accent = CrimsonDanger,
                  onClick = { onSendShortcut(PcShortcut.RESTART_PC) },
                  modifier = Modifier.weight(1f),
                )
              }
            }
          }
        }
      }

      // 5. Expandable Mouse Speed Drawer
      AnimatedVisibility(visible = activeDrawer == DockDrawerTab.SPEED) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "سرعة المؤشر",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
          Slider(
            value = mouseSensitivity,
            onValueChange = onSensitivityChange,
            valueRange = 0.8f..3.5f,
            colors =
              SliderDefaults.colors(
                thumbColor = ElectricCyan,
                activeTrackColor = ElectricCyan,
                inactiveTrackColor = SlateBorder,
              ),
            modifier = Modifier.weight(1f),
          )
          Text(
            text = "${String.format(java.util.Locale.US, "%.1f", mouseSensitivity)}x",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            color = ElectricCyan,
          )
        }
      }
    }
  }
}

/**
 * Slim 1-row floating Mouse Action Bar shown at the bottom of the live screen when "زر الماوس" is active
 * in Screen Stream mode — keeps the entire PC desktop completely visible.
 */
@Composable
fun QuickMouseOverlayCard(
  onMouseButton: (button: String, doubleClick: Boolean) -> Unit,
  onTrackpadScroll: (Int) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
    shape = RoundedCornerShape(16.dp),
    color = SlateCard.copy(alpha = 0.92f),
    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
    shadowElevation = 8.dp,
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      MouseClickButton(
        label = "أيسر",
        onClick = { onMouseButton("left", false) },
        accentColor = ElectricCyan,
        modifier = Modifier.weight(1f).testTag("quick_mouse_left_button"),
      )
      MouseClickButton(
        label = "دبل كليك",
        onClick = { onMouseButton("left", true) },
        accentColor = EmeraldOnline,
        modifier = Modifier.weight(1f),
      )
      MouseClickButton(
        label = "أيمن",
        onClick = { onMouseButton("right", false) },
        accentColor = AmberWarning,
        modifier = Modifier.weight(1f),
      )
      ScrollIconButton(
        icon = Icons.Rounded.KeyboardArrowUp,
        description = "تمرير لأعلى",
        onClick = { onTrackpadScroll(3) },
        testTag = "quick_scroll_up_button",
      )
      ScrollIconButton(
        icon = Icons.Rounded.KeyboardArrowDown,
        description = "تمرير لأسفل",
        onClick = { onTrackpadScroll(-3) },
        testTag = "quick_scroll_down_button",
      )
    }
  }
}

@Composable
private fun DockDrawerChip(
  selected: Boolean,
  label: String,
  icon: ImageVector,
  onClick: () -> Unit,
) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    leadingIcon = {
      Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
    },
    label = {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
      )
    },
    colors =
      FilterChipDefaults.filterChipColors(
        selectedContainerColor = DeepCyanContainer,
        selectedLabelColor = ElectricCyan,
        selectedLeadingIconColor = ElectricCyan,
        containerColor = VoidObsidian,
        labelColor = TextSecondary,
        iconColor = TextSecondary,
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

@Composable
private fun MouseClickButton(
  label: String,
  onClick: () -> Unit,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = SlateCardElevated,
        contentColor = TextPrimary,
      ),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
    modifier = modifier.height(48.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      color = accentColor,
      maxLines = 1,
    )
  }
}

@Composable
private fun ScrollIconButton(
  icon: ImageVector,
  description: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = VoidObsidian,
    border = BorderStroke(1.dp, SlateBorder),
    modifier = Modifier.size(48.dp).testTag(testTag),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = description,
        tint = ElectricCyan,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun CompactControlKey(
  label: String,
  icon: ImageVector?,
  isLoading: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    enabled = !isLoading,
    shape = RoundedCornerShape(12.dp),
    color = VoidObsidian,
    border = BorderStroke(1.dp, SlateBorder),
    modifier = modifier.height(48.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = ElectricCyan,
          modifier = Modifier.size(16.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = TextPrimary,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun ArrowKeyButton(
  icon: ImageVector,
  description: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = SlateCardElevated,
    border = BorderStroke(1.dp, SlateBorder),
    modifier = modifier.size(48.dp),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Icon(
        imageVector = icon,
        contentDescription = description,
        tint = ElectricCyan,
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun SystemQuickButton(
  label: String,
  icon: ImageVector,
  accent: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(12.dp),
    color = if (accent == CrimsonDanger) CrimsonContainer.copy(alpha = 0.55f) else SlateCardElevated,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
    modifier = modifier.height(48.dp),
  ) {
    Column(
      modifier = Modifier.fillMaxSize().padding(horizontal = 2.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = label,
        tint = accent,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = TextPrimary,
        maxLines = 1,
      )
    }
  }
}
