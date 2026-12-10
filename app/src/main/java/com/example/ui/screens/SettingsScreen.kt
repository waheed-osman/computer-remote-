package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Http
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.HttpRequestMethod
import com.example.PcSettings
import com.example.R
import com.example.WolHelper
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

@Composable
fun SettingsScreen(
  currentSettings: PcSettings,
  onSaveSettings: (PcSettings) -> Unit,
  onResetDefaults: () -> PcSettings,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler { onBack() }

  var macAddress by remember(currentSettings) { mutableStateOf(currentSettings.macAddress) }
  var localIp by remember(currentSettings) { mutableStateOf(currentSettings.localIp) }
  var portText by remember(currentSettings) { mutableStateOf(currentSettings.port.toString()) }
  var broadcastIp by remember(currentSettings) { mutableStateOf(currentSettings.broadcastIp) }
  var shutdownUrl by remember(currentSettings) { mutableStateOf(currentSettings.shutdownUrl) }
  var screenStreamUrl by remember(currentSettings) { mutableStateOf(currentSettings.screenStreamUrl) }
  var webPanelUrl by remember(currentSettings) { mutableStateOf(currentSettings.webPanelUrl) }
  var shutdownMethod by remember(currentSettings) { mutableStateOf(currentSettings.shutdownMethod) }
  var screenWidthText by
    remember(currentSettings) { mutableStateOf(currentSettings.remoteScreenWidth.toString()) }
  var screenHeightText by
    remember(currentSettings) { mutableStateOf(currentSettings.remoteScreenHeight.toString()) }

  val isMacValid = WolHelper.isValidMacAddress(macAddress)
  val isIpValid = WolHelper.isValidIpv4(localIp)
  val isBroadcastValid = WolHelper.isValidIpv4(broadcastIp)
  val parsedPort = portText.toIntOrNull()?.takeIf { it in 1..65535 }

  Box(
    modifier = modifier.fillMaxSize().background(VoidObsidian),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier =
        Modifier
          .widthIn(max = 680.dp)
          .fillMaxSize()
          .imePadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.size(48.dp).testTag("settings_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "رجوع",
            tint = TextPrimary,
          )
        }
        Column {
          Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
          )
          Text(
            text = "تُحفظ الإعدادات محلياً على جهازك وتُستخدم في جميع الأوامر",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
          )
        }
      }

      // Section 1: Wake-on-LAN & Local Network
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          SectionTitle(
            title = "إعدادات الشبكة و Wake-on-LAN",
            icon = Icons.Rounded.Lan,
          )

          LtrMonoTextField(
            value = macAddress,
            onValueChange = { raw -> macAddress = WolHelper.formatMacAddress(raw) },
            label = "عنوان MAC Address للكمبيوتر",
            placeholder = "AA:BB:CC:DD:EE:FF",
            isError = macAddress.isNotEmpty() && !isMacValid,
            supportingText =
              if (isMacValid) "صيغة MAC صالحة وجاهزة للتشغيل"
              else "أدخل 12 خانة سداسية عشري (سيتم تنسيقها تلقائياً)",
            keyboardOptions =
              KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                keyboardType = KeyboardType.Ascii,
              ),
            testTag = "mac_address_input",
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            LtrMonoTextField(
              value = localIp,
              onValueChange = { localIp = it.filter { c -> c.isDigit() || c == '.' } },
              label = "عنوان IP المحلي",
              placeholder = "192.168.1.10",
              isError = localIp.isNotEmpty() && !isIpValid,
              supportingText = if (isIpValid) null else "صيغة IP غير صالحة",
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
              modifier = Modifier.weight(1.6f),
              testTag = "local_ip_input",
            )

            LtrMonoTextField(
              value = portText,
              onValueChange = { portText = it.filter(Char::isDigit).take(5) },
              label = "المنفذ (Port)",
              placeholder = "5000",
              isError = portText.isNotEmpty() && parsedPort == null,
              supportingText = if (parsedPort == null) "1 - 65535" else null,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f),
              testTag = "port_input",
            )
          }

          LtrMonoTextField(
            value = broadcastIp,
            onValueChange = { broadcastIp = it.filter { c -> c.isDigit() || c == '.' } },
            label = "عنوان البث الشبكي (Broadcast IP)",
            placeholder = "192.168.1.255",
            isError = broadcastIp.isNotEmpty() && !isBroadcastValid,
            supportingText = "الافتراضي عادةً هو 192.168.1.255",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            testTag = "broadcast_ip_input",
          )

          // Auto-fill URLs helper button
          OutlinedButton(
            onClick = {
              val safeIp = localIp.trim().ifEmpty { "192.168.1.10" }
              val safePort = parsedPort ?: 5000
              val octets = safeIp.split('.')
              if (octets.size == 4) {
                broadcastIp = "${octets[0]}.${octets[1]}.${octets[2]}.255"
              }
              shutdownUrl = "http://$safeIp:$safePort/shutdown"
              screenStreamUrl = "http://$safeIp:$safePort/screen"
              webPanelUrl = "http://$safeIp:$safePort"
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("autofill_urls_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.AutoFixHigh,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("توليد الروابط وعنوان البث تلقائياً من IP والمنفذ")
          }
        }
      }

      // Section 2: HTTP Server Endpoints
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          SectionTitle(
            title = "روابط التحكم وبث الشاشة",
            icon = Icons.Rounded.Http,
          )

          LtrMonoTextField(
            value = shutdownUrl,
            onValueChange = { shutdownUrl = it },
            label = "رابط الإغلاق المباشر (Shutdown URL)",
            placeholder = "http://192.168.1.10:5000/shutdown",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            testTag = "shutdown_url_input",
          )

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
                imageVector = Icons.Rounded.PowerSettingsNew,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "نوع طلب الإغلاق HTTP:",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
              )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              HttpRequestMethod.entries.forEach { method ->
                val selected = shutdownMethod == method
                FilterChip(
                  selected = selected,
                  onClick = { shutdownMethod = method },
                  label = {
                    Text(
                      text = method.label,
                      fontFamily = JetBrainsMonoFontFamily,
                      fontSize = 12.sp,
                    )
                  },
                  colors =
                    FilterChipDefaults.filterChipColors(
                      selectedContainerColor = DeepCyanContainer,
                      selectedLabelColor = ElectricCyan,
                      containerColor = VoidObsidian,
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

          LtrMonoTextField(
            value = screenStreamUrl,
            onValueChange = { screenStreamUrl = it },
            label = "رابط بث الشاشة (MJPEG / Image URL)",
            placeholder = "http://192.168.1.10:5000/screen",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            testTag = "screen_stream_url_input",
          )

          LtrMonoTextField(
            value = webPanelUrl,
            onValueChange = { webPanelUrl = it },
            label = "رابط لوحة التحكم WebView (Control Panel URL)",
            placeholder = "http://192.168.1.10:5000",
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
            testTag = "web_panel_url_input",
          )
        }
      }

      // Section 3: Remote Screen Resolution for Mouse Mapping
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SlateCard,
        border = BorderStroke(1.dp, SlateBorder),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          SectionTitle(
            title = "دقة شاشة الكمبيوتر (لإحداثيات الماوس)",
            icon = Icons.Rounded.ScreenshotMonitor,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            LtrMonoTextField(
              value = screenWidthText,
              onValueChange = { screenWidthText = it.filter(Char::isDigit).take(4) },
              label = "العرض (Width)",
              placeholder = "1920",
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f),
            )
            LtrMonoTextField(
              value = screenHeightText,
              onValueChange = { screenHeightText = it.filter(Char::isDigit).take(4) },
              label = "الارتفاع (Height)",
              placeholder = "1080",
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f),
            )
          }
        }
      }

      // Save & Reset Action Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Button(
          onClick = {
            onSaveSettings(
              PcSettings(
                macAddress = macAddress,
                localIp = localIp,
                port = parsedPort ?: 5000,
                broadcastIp = broadcastIp,
                shutdownUrl = shutdownUrl,
                screenStreamUrl = screenStreamUrl,
                webPanelUrl = webPanelUrl,
                shutdownMethod = shutdownMethod,
                remoteScreenWidth = screenWidthText.toIntOrNull() ?: 1920,
                remoteScreenHeight = screenHeightText.toIntOrNull() ?: 1080,
              )
            )
          },
          shape = RoundedCornerShape(16.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor = ElectricCyan,
              contentColor = VoidObsidian,
            ),
          contentPadding = PaddingValues(vertical = 14.dp),
          modifier = Modifier.weight(1.7f).height(54.dp).testTag("save_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Save,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.settings_save),
            style = MaterialTheme.typography.titleMedium,
          )
        }

        OutlinedButton(
          onClick = {
            val defaults = onResetDefaults()
            macAddress = defaults.macAddress
            localIp = defaults.localIp
            portText = defaults.port.toString()
            broadcastIp = defaults.broadcastIp
            shutdownUrl = defaults.shutdownUrl
            screenStreamUrl = defaults.screenStreamUrl
            webPanelUrl = defaults.webPanelUrl
            shutdownMethod = defaults.shutdownMethod
            screenWidthText = defaults.remoteScreenWidth.toString()
            screenHeightText = defaults.remoteScreenHeight.toString()
          },
          shape = RoundedCornerShape(16.dp),
          border = BorderStroke(1.dp, SlateBorder),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
          modifier = Modifier.weight(1f).height(54.dp).testTag("reset_settings_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.RestartAlt,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("افتراضي")
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun SectionTitle(
  title: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = ElectricCyan,
      modifier = Modifier.size(20.dp),
    )
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = TextPrimary,
    )
  }
}

@Composable
private fun LtrMonoTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  modifier: Modifier = Modifier,
  isError: Boolean = false,
  supportingText: String? = null,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  testTag: String = "",
) {
  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelLarge,
      color = TextSecondary,
    )
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
      OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        isError = isError,
        placeholder = {
          Text(
            text = placeholder,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 13.sp,
            color = TextMuted,
          )
        },
        textStyle =
          TextStyle(
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 14.sp,
            color = TextPrimary,
          ),
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(14.dp),
        colors =
          OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricCyan,
            unfocusedBorderColor = SlateBorder,
            errorBorderColor = CrimsonDanger,
            focusedContainerColor = VoidObsidian,
            unfocusedContainerColor = VoidObsidian,
            cursorColor = ElectricCyan,
          ),
        modifier =
          Modifier.fillMaxWidth().let { base ->
            if (testTag.isNotEmpty()) base.testTag(testTag) else base
          },
      )
    }
    if (supportingText != null) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        if (!isError && supportingText.contains("صالحة")) {
          Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldOnline,
            modifier = Modifier.size(14.dp),
          )
        }
        Text(
          text = supportingText,
          style = MaterialTheme.typography.labelSmall,
          color = if (isError) CrimsonDanger else if (supportingText.contains("صالحة")) EmeraldOnline else TextMuted,
        )
      }
    }
  }
}
