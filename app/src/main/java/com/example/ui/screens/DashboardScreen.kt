package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Mouse
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.PcRemoteUiState
import com.example.R
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonBorder
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldContainer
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
fun DashboardScreen(
  uiState: PcRemoteUiState,
  onCheckHealth: () -> Unit,
  onWakeOnLan: () -> Unit,
  onOpenRemoteScreen: () -> Unit,
  onOpenMouseControl: () -> Unit,
  onRequestShutdown: () -> Unit,
  onConfirmShutdown: () -> Unit,
  onDismissShutdown: () -> Unit,
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val scrollState = rememberScrollState()
  var showWolGuideDialog by remember { mutableStateOf(false) }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color(0xFF0A1122), VoidObsidian, VoidObsidian)
          )
        ),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 680.dp)
          .fillMaxSize()
          .verticalScroll(scrollState)
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Top Command Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "وحدة التحكم بالكمبيوتر",
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector =
                if (uiState.networkInfo.isLanConnected) Icons.Rounded.Wifi
                else Icons.Rounded.WifiOff,
              contentDescription = uiState.networkInfo.transportLabel,
              tint =
                if (uiState.networkInfo.isLanConnected) EmeraldOnline else AmberWarning,
              modifier = Modifier.size(16.dp),
            )
            Text(
              text = uiState.networkInfo.transportLabel,
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            if (uiState.networkInfo.localWifiIp != null) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                  text = "(${uiState.networkInfo.localWifiIp})",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 12.sp,
                  color = TextMuted,
                )
              }
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = SlateCard,
          border = BorderStroke(1.dp, SlateBorder),
        ) {
          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.size(48.dp).testTag("header_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = stringResource(R.string.nav_settings),
              tint = ElectricCyan,
            )
          }
        }
      }

      // Server Connection Status Card
      ConnectionStatusCard(
        uiState = uiState,
        onCheckHealth = onCheckHealth,
      )

      // Target Endpoint Telemetry Strip
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SlateCard.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, SlateBorder),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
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
            ) {
              Icon(
                imageVector = Icons.Rounded.Router,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp),
              )
              Text(
                text = "بيانات الجهاز المستهدف",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
              )
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = DeepCyanContainer,
              border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
            ) {
              CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                  text = "Windows 11",
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 11.sp,
                  color = ElectricCyan,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            TelemetryMiniChip(
              label = "MAC",
              value = uiState.settings.macAddress,
              modifier = Modifier.weight(1.25f),
            )
            TelemetryMiniChip(
              label = "البث الشبكي",
              value = uiState.settings.broadcastIp,
              modifier = Modifier.weight(0.95f),
            )
          }
        }
      }

      // Primary Hero Action 1: Wake-on-LAN
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.65f)),
      ) {
        Button(
          onClick = onWakeOnLan,
          enabled = !uiState.isSendingWol,
          shape = RoundedCornerShape(22.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = DeepCyanContainer,
              contentColor = TextPrimary,
              disabledContainerColor = DeepCyanContainer.copy(alpha = 0.6f),
            ),
          contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
          modifier =
            Modifier
              .fillMaxWidth()
              .background(
                Brush.horizontalGradient(
                  colors = listOf(Color(0xFF0A3A4F), Color(0xFF0B243D))
                ),
                shape = RoundedCornerShape(22.dp),
              )
              .testTag("wake_on_lan_button"),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
              modifier = Modifier.weight(1f),
            ) {
              Box(
                modifier =
                  Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ElectricCyan.copy(alpha = 0.16f))
                    .border(1.dp, ElectricCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
              ) {
                if (uiState.isSendingWol) {
                  CircularProgressIndicator(
                    modifier = Modifier.size(26.dp),
                    color = ElectricCyan,
                    strokeWidth = 2.5.dp,
                  )
                } else {
                  Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(30.dp),
                  )
                }
              }

              Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "تشغيل الكمبيوتر",
                  style = MaterialTheme.typography.titleLarge,
                  color = TextPrimary,
                )
                Text(
                  text = "إرسال حزمة Magic Packet عبر UDP (منفذ 9 و 7)",
                  style = MaterialTheme.typography.bodyMedium,
                  color = ElectricCyan.copy(alpha = 0.85f),
                )
              }
            }
          }
        }
      }

      // Wake-on-LAN Setup & Wireless Alternatives Tip Row
      Surface(
        onClick = { showWolGuideDialog = true },
        shape = RoundedCornerShape(14.dp),
        color = SlateCard.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth().testTag("wol_guide_button"),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.HelpOutline,
            contentDescription = null,
            tint = AmberWarning,
            modifier = Modifier.size(20.dp),
          )
          Text(
            text = "دليل تشغيل الكمبيوتر عن بُعد والحلول بدون كابل طويل",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Primary Hero Action 2: Remote Screen & Accounts
      Button(
        onClick = onOpenRemoteScreen,
        shape = RoundedCornerShape(22.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = SlateCardElevated,
            contentColor = TextPrimary,
          ),
        border = BorderStroke(1.dp, SlateBorder),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        modifier = Modifier.fillMaxWidth().testTag("open_remote_screen_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1E3A5F)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.DesktopWindows,
              contentDescription = null,
              tint = Color(0xFF38BDF8),
              modifier = Modifier.size(28.dp),
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = stringResource(R.string.action_open_screen),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            Text(
              text = "بث سطح المكتب، التحكم بالماوس، واختيار الحسابات وبرامج بدء التشغيل",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }

          Icon(
            imageVector = Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = Color(0xFF38BDF8),
          )
        }
      }

      // Primary Hero Action 2B: Wireless Mouse & PC Control
      Button(
        onClick = onOpenMouseControl,
        shape = RoundedCornerShape(22.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = SlateCardElevated,
            contentColor = TextPrimary,
          ),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f)),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        modifier = Modifier.fillMaxWidth().testTag("open_mouse_control_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(DeepCyanContainer)
                .border(1.dp, ElectricCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Mouse,
              contentDescription = null,
              tint = ElectricCyan,
              modifier = Modifier.size(28.dp),
            )
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = stringResource(R.string.action_open_mouse),
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
            )
            Text(
              text = "لوحة لمس لتحريك الماوس، النقر والتمرير، الكيبورد، الصوت وقفل الجهاز",
              style = MaterialTheme.typography.bodyMedium,
              color = TextSecondary,
            )
          }

          Icon(
            imageVector = Icons.Rounded.Mouse,
            contentDescription = null,
            tint = ElectricCyan,
          )
        }
      }

      // Primary Hero Action 3: Red Shutdown Button
      Button(
        onClick = onRequestShutdown,
        enabled = !uiState.isSendingShutdown,
        shape = RoundedCornerShape(22.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = CrimsonContainer,
            contentColor = Color.White,
            disabledContainerColor = CrimsonContainer.copy(alpha = 0.6f),
          ),
        border = BorderStroke(1.5.dp, CrimsonDanger),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
        modifier = Modifier.fillMaxWidth().testTag("shutdown_pc_button"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CrimsonDanger.copy(alpha = 0.22f))
                .border(1.dp, CrimsonDanger.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
          ) {
            if (uiState.isSendingShutdown) {
              CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                strokeWidth = 2.5.dp,
              )
            } else {
              Icon(
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = null,
                tint = Color(0xFFFCA5A5),
                modifier = Modifier.size(28.dp),
              )
            }
          }

          Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            Text(
              text = stringResource(R.string.action_shutdown_pc),
              style = MaterialTheme.typography.titleLarge,
              color = Color(0xFFFEE2E2),
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = "${uiState.settings.shutdownMethod.label} • ${uiState.settings.shutdownUrl}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = Color(0xFFFCA5A5),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))
    }
  }

  // Shutdown Confirmation Dialog
  if (uiState.showShutdownConfirmDialog) {
    AlertDialog(
      onDismissRequest = onDismissShutdown,
      containerColor = SlateCard,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      icon = {
        Box(
          modifier =
            Modifier
              .size(52.dp)
              .clip(CircleShape)
              .background(CrimsonContainer)
              .border(1.dp, CrimsonDanger, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = CrimsonDanger,
            modifier = Modifier.size(28.dp),
          )
        }
      },
      title = {
        Text(
          text = stringResource(R.string.shutdown_dialog_title),
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = stringResource(R.string.shutdown_dialog_message),
            style = MaterialTheme.typography.bodyLarge,
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = VoidObsidian,
            border = BorderStroke(1.dp, CrimsonBorder),
          ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = "${uiState.settings.shutdownMethod.label} ${uiState.settings.shutdownUrl}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                color = Color(0xFFFCA5A5),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = onConfirmShutdown,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = CrimsonDanger,
              contentColor = Color.White,
            ),
          modifier = Modifier.testTag("confirm_shutdown_button"),
        ) {
          Text(text = stringResource(R.string.confirm_shutdown))
        }
      },
      dismissButton = {
        TextButton(
          onClick = onDismissShutdown,
          modifier = Modifier.testTag("cancel_shutdown_button"),
        ) {
          Text(text = stringResource(R.string.cancel), color = TextSecondary)
        }
      },
    )
  }

  // Wake-on-LAN Wireless Alternatives & Windows 11 Setup Dialog
  if (showWolGuideDialog) {
    AlertDialog(
      onDismissRequest = { showWolGuideDialog = false },
      containerColor = SlateCard,
      titleContentColor = TextPrimary,
      textContentColor = TextSecondary,
      title = {
        Text(
          text = "كيف يعمل التشغيل عن بُعد بدون كابل طويل؟",
          style = MaterialTheme.typography.titleLarge,
        )
      },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "1. كروت الواي فاي العادية تنقطع عنها الكهرباء عند إغلاق الجهاز (Shutdown)، لذلك تعمل خاصية Wake-on-LAN أساساً عبر منفذ Ethernet.",
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = "2. الحل الأسهل بدون تمديد كابل من الراوتر: ضع مقوي شبكة (Wi-Fi Extender) بجانب الكمبيوتر ووصّل بينهما بكابل LAN قصير جداً.",
            style = MaterialTheme.typography.bodyMedium,
            color = ElectricCyan,
          )
          Text(
            text = "3. بديل لاسلكي 100%: استخدم قابساً ذكياً (Smart Plug) مع تفعيل Restore on AC Power Loss في BIOS ليقلع الجهاز فور تشغيل الكهرباء.",
            style = MaterialTheme.typography.bodyMedium,
          )
          Text(
            text = "4. في Windows 11: أوقف (Fast Startup / بدء التشغيل السريع) من خيارات الطاقة، وفعّل Wake on Magic Packet في خصائص كارت الشبكة، وتأكد من تفعيل Wake on LAN في BIOS.",
            style = MaterialTheme.typography.bodyMedium,
          )
        }
      },
      confirmButton = {
        Button(
          onClick = { showWolGuideDialog = false },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = DeepCyanContainer,
              contentColor = ElectricCyan,
            ),
        ) {
          Text("فهمت")
        }
      },
    )
  }
}

@Composable
private fun ConnectionStatusCard(
  uiState: PcRemoteUiState,
  onCheckHealth: () -> Unit,
) {
  val isOnline = uiState.isServerOnline
  val statusColor by
    animateColorAsState(
      targetValue =
        when (isOnline) {
          true -> EmeraldOnline
          false -> CrimsonDanger
          null -> AmberWarning
        },
      label = "statusColor",
    )

  val badgeContainer =
    when (isOnline) {
      true -> EmeraldContainer
      false -> CrimsonContainer
      null -> Color(0xFF3A2807)
    }

  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by
    infiniteTransition.animateFloat(
      initialValue = 1f,
      targetValue = if (isOnline == true) 1.45f else 1.15f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(1100, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "pulseScale",
    )

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = SlateCard,
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier =
              Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(badgeContainer),
            contentAlignment = Alignment.Center,
          ) {
            Box(
              modifier =
                Modifier
                  .size(14.dp)
                  .scale(pulseScale)
                  .clip(CircleShape)
                  .background(statusColor.copy(alpha = 0.35f))
            )
            Box(
              modifier =
                Modifier
                  .size(10.dp)
                  .clip(CircleShape)
                  .background(statusColor)
            )
          }

          Column {
            Text(
              text =
                when {
                  uiState.isCheckingHealth -> stringResource(R.string.status_checking)
                  isOnline == true -> stringResource(R.string.status_connected)
                  isOnline == false -> stringResource(R.string.status_disconnected)
                  else -> "حالة السيرفر"
                },
              style = MaterialTheme.typography.titleLarge,
              color = statusColor,
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = "${uiState.settings.localIp}:${uiState.settings.port}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 13.sp,
                color = TextSecondary,
              )
            }
          }
        }

        if (uiState.latencyMs != null && isOnline == true) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = EmeraldContainer,
            border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.4f)),
          ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
              Text(
                text = "${uiState.latencyMs} ms",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldOnline,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      Text(
        text = uiState.healthMessage,
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary,
      )

      OutlinedButton(
        onClick = onCheckHealth,
        enabled = !uiState.isCheckingHealth,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("check_health_button"),
      ) {
        if (uiState.isCheckingHealth) {
          CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = ElectricCyan,
            strokeWidth = 2.dp,
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(text = stringResource(R.string.status_checking))
        } else {
          Icon(
            imageVector = Icons.Rounded.NetworkCheck,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.action_check_status),
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun TelemetryMiniChip(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = VoidObsidian.copy(alpha = 0.7f),
    border = BorderStroke(1.dp, SlateBorder),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Lan,
          contentDescription = null,
          tint = TextMuted,
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
        )
      }
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
          text = value,
          fontFamily = JetBrainsMonoFontFamily,
          fontSize = 11.sp,
          fontWeight = FontWeight.Medium,
          color = TextPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}
