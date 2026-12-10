package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Window
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun MouseControlPanel(
  mouseSensitivity: Float,
  isSendingText: Boolean,
  activeShortcut: PcShortcut?,
  onSensitivityChange: (Float) -> Unit,
  onTrackpadMove: (Float, Float) -> Unit,
  onTrackpadScroll: (Int) -> Unit,
  onMouseButton: (button: String, doubleClick: Boolean) -> Unit,
  onSendTypedText: (String) -> Unit,
  onSendShortcut: (PcShortcut) -> Unit,
  modifier: Modifier = Modifier,
) {
  var textToSend by remember { mutableStateOf("") }
  var scrollAccumulator by remember { mutableFloatStateOf(0f) }

  Column(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // 1. Touchpad + Vertical Scroll Strip
    Row(
      modifier = Modifier.fillMaxWidth().height(230.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Main Trackpad Surface
      Box(
        modifier =
          Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(20.dp))
            .background(
              Brush.radialGradient(
                colors = listOf(Color(0xFF12213B), Color(0xFF0A1222))
              )
            )
            .border(1.5.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .drawBehind {
              val step = 28.dp.toPx()
              val dotColor = Color(0xFF1F3559)
              var x = step
              while (x < size.width) {
                var y = step
                while (y < size.height) {
                  drawCircle(color = dotColor, radius = 1.6f, center = Offset(x, y))
                  y += step
                }
                x += step
              }
            }
            .pointerInput(Unit) {
              detectDragGestures { change, dragAmount ->
                change.consume()
                onTrackpadMove(dragAmount.x, dragAmount.y)
              }
            }
            .pointerInput(Unit) {
              detectTapGestures(
                onTap = { onMouseButton("left", false) },
                onDoubleTap = { onMouseButton("left", true) },
                onLongPress = { onMouseButton("right", false) },
              )
            }
            .testTag("mouse_trackpad_surface"),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.padding(16.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(ElectricCyan.copy(alpha = 0.14f))
                .border(1.dp, ElectricCyan.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Mouse,
              contentDescription = null,
              tint = ElectricCyan,
              modifier = Modifier.size(26.dp),
            )
          }
          Text(
            text = "لوحة الماوس اللاسلكية",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
          )
          Text(
            text = "اسحب لتحريك المؤشر • نقرة لليسار • نقرتان دبل كليك • ضغطة مطولة لليمين",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
          )
        }
      }

      // Vertical Scroll Wheel Strip
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
        modifier =
          Modifier
            .width(56.dp)
            .fillMaxHeight()
            .pointerInput(Unit) {
              detectDragGestures { change, dragAmount ->
                change.consume()
                scrollAccumulator += dragAmount.y
                if (scrollAccumulator > 28f) {
                  scrollAccumulator = 0f
                  onTrackpadScroll(-2)
                } else if (scrollAccumulator < -28f) {
                  scrollAccumulator = 0f
                  onTrackpadScroll(2)
                }
              }
            }
            .testTag("mouse_scroll_strip"),
      ) {
        Column(
          modifier = Modifier.fillMaxSize().padding(vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween,
        ) {
          IconButton(
            onClick = { onTrackpadScroll(3) },
            modifier = Modifier.size(48.dp).testTag("scroll_up_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowUp,
              contentDescription = "تمرير للأعلى",
              tint = ElectricCyan,
            )
          }
          Text(
            text = "تمرير",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
          )
          IconButton(
            onClick = { onTrackpadScroll(-3) },
            modifier = Modifier.size(48.dp).testTag("scroll_down_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.KeyboardArrowDown,
              contentDescription = "تمرير للأسفل",
              tint = ElectricCyan,
            )
          }
        }
      }
    }

    // 2. Left / Double / Right Click Physical-Style Mouse Buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      MouseClickButton(
        label = "زر أيسر",
        onClick = { onMouseButton("left", false) },
        accentColor = ElectricCyan,
        modifier = Modifier.weight(1.2f).testTag("mouse_left_click_button"),
      )
      MouseClickButton(
        label = "نقر مزدوج",
        onClick = { onMouseButton("left", true) },
        accentColor = Color(0xFF38BDF8),
        modifier = Modifier.weight(1f).testTag("mouse_double_click_button"),
      )
      MouseClickButton(
        label = "زر أيمن",
        onClick = { onMouseButton("right", false) },
        accentColor = AmberWarning,
        modifier = Modifier.weight(1.2f).testTag("mouse_right_click_button"),
      )
    }

    // 3. Mouse Sensitivity Slider
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = SlateCard,
      border = BorderStroke(1.dp, SlateBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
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

    // 4. Keyboard Text Typing & Quick System Keys
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = SlateCard,
      border = BorderStroke(1.dp, SlateBorder),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = "الكتابة ولوحة المفاتيح",
          style = MaterialTheme.typography.titleMedium,
          color = TextPrimary,
        )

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
                text = "اكتب نصاً أو كلمة مرور لإرسالها للكمبيوتر…",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
              )
            },
            textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp),
            shape = RoundedCornerShape(14.dp),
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
            shape = RoundedCornerShape(14.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = DeepCyanContainer,
                contentColor = ElectricCyan,
              ),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
            contentPadding = PaddingValues(horizontal = 14.dp),
            modifier = Modifier.height(54.dp).testTag("send_text_button"),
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

        // Essential PC Keys Row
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

    // 5. Navigation Arrows + Volume + Quick System Power
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Arrow D-Pad Card
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.weight(1f),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "الأسهم",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
          ArrowKeyButton(
            icon = Icons.Rounded.KeyboardArrowUp,
            description = "سهم أعلى",
            onClick = { onSendShortcut(PcShortcut.ARROW_UP) },
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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

      // Volume & Quick System Controls Card
      Surface(
        shape = RoundedCornerShape(18.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.weight(1f),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = "الصوت والنظام",
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
          )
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
}

/**
 * Compact floating touchpad overlay shown over the Live Screen when user taps "زر الماوس".
 */
@Composable
fun QuickMouseOverlayCard(
  onTrackpadMove: (Float, Float) -> Unit,
  onMouseButton: (button: String, doubleClick: Boolean) -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
    shape = RoundedCornerShape(20.dp),
    color = SlateCard.copy(alpha = 0.94f),
    border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.65f)),
    shadowElevation = 10.dp,
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Mouse,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "لوحة الماوس السريعة (تحريك فوق البث)",
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
          )
        }
        Surface(
          onClick = onClose,
          shape = RoundedCornerShape(8.dp),
          color = VoidObsidian,
          border = BorderStroke(1.dp, SlateBorder),
        ) {
          Text(
            text = "إخفاء",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          )
        }
      }

      Box(
        modifier =
          Modifier
            .fillMaxWidth()
            .height(116.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(VoidObsidian.copy(alpha = 0.9f))
            .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
            .pointerInput(Unit) {
              detectDragGestures { change, dragAmount ->
                change.consume()
                onTrackpadMove(dragAmount.x, dragAmount.y)
              }
            }
            .pointerInput(Unit) {
              detectTapGestures(
                onTap = { onMouseButton("left", false) },
                onDoubleTap = { onMouseButton("left", true) },
                onLongPress = { onMouseButton("right", false) },
              )
            }
            .testTag("quick_mouse_overlay_pad"),
        contentAlignment = Alignment.Center,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = ElectricCyan.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp),
          )
          Text(
            text = "اسحب لتحريك الماوس على الشاشة",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        MouseClickButton(
          label = "أيسر",
          onClick = { onMouseButton("left", false) },
          accentColor = ElectricCyan,
          modifier = Modifier.weight(1f),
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
      }
    }
  }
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
    shape = RoundedCornerShape(14.dp),
    colors =
      ButtonDefaults.buttonColors(
        containerColor = SlateCardElevated,
        contentColor = TextPrimary,
      ),
    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
    modifier = modifier.height(50.dp),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      color = accentColor,
      maxLines = 1,
    )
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
    color = VoidObsidian,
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
    color = if (accent == CrimsonDanger) CrimsonContainer.copy(alpha = 0.55f) else VoidObsidian,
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
