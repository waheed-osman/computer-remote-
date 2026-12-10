package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RemoteScreenView
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDanger
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.PcRemoteTheme
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidObsidian

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val darkBarColor = VoidObsidian.toArgb()
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(darkBarColor),
      navigationBarStyle = SystemBarStyle.dark(SlateSurface.toArgb()),
    )
    setContent {
      PcRemoteTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          PcRemoteApp()
        }
      }
    }
  }
}

private data class NavTabItem(
  val screen: AppScreen,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

@Composable
fun PcRemoteApp(viewModel: PcRemoteViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  val navItems =
    listOf(
      NavTabItem(
        screen = AppScreen.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_dashboard_tab",
      ),
      NavTabItem(
        screen = AppScreen.REMOTE_SCREEN,
        labelRes = R.string.nav_remote_screen,
        selectedIcon = Icons.Rounded.DesktopWindows,
        unselectedIcon = Icons.Outlined.DesktopWindows,
        testTag = "nav_remote_tab",
      ),
      NavTabItem(
        screen = AppScreen.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Rounded.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings_tab",
      ),
    )

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 700.dp

    if (useRail) {
      Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
          containerColor = SlateSurface,
          contentColor = TextPrimary,
          modifier =
            Modifier
              .fillMaxHeight()
              .windowInsetsPadding(WindowInsets.statusBars)
              .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
          navItems.forEach { item ->
            val selected = uiState.currentScreen == item.screen
            NavigationRailItem(
              selected = selected,
              onClick = { viewModel.navigateTo(item.screen) },
              icon = {
                Icon(
                  imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                  contentDescription = stringResource(item.labelRes),
                )
              },
              label = { Text(stringResource(item.labelRes)) },
              colors =
                NavigationRailItemDefaults.colors(
                  selectedIconColor = ElectricCyan,
                  selectedTextColor = ElectricCyan,
                  indicatorColor = DeepCyanContainer,
                  unselectedIconColor = TextSecondary,
                  unselectedTextColor = TextSecondary,
                ),
              modifier = Modifier.testTag(item.testTag),
            )
          }
        }

        Scaffold(
          containerColor = VoidObsidian,
          contentWindowInsets = WindowInsets.statusBars,
        ) { innerPadding ->
          PcRemoteScreenHost(
            uiState = uiState,
            viewModel = viewModel,
            modifier =
              Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars),
          )
        }
      }
    } else {
      Scaffold(
        containerColor = VoidObsidian,
        contentWindowInsets = WindowInsets.statusBars,
        bottomBar = {
          Surface(
            color = SlateSurface,
            border = BorderStroke(1.dp, SlateBorder),
          ) {
            NavigationBar(
              containerColor = SlateSurface,
              contentColor = TextPrimary,
              windowInsets = WindowInsets.navigationBars,
            ) {
              navItems.forEach { item ->
                val selected = uiState.currentScreen == item.screen
                NavigationBarItem(
                  selected = selected,
                  onClick = { viewModel.navigateTo(item.screen) },
                  icon = {
                    Icon(
                      imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                      contentDescription = stringResource(item.labelRes),
                    )
                  },
                  label = {
                    Text(
                      text = stringResource(item.labelRes),
                      style = MaterialTheme.typography.labelMedium,
                    )
                  },
                  colors =
                    NavigationBarItemDefaults.colors(
                      selectedIconColor = ElectricCyan,
                      selectedTextColor = ElectricCyan,
                      indicatorColor = DeepCyanContainer,
                      unselectedIconColor = TextSecondary,
                      unselectedTextColor = TextSecondary,
                    ),
                  modifier = Modifier.testTag(item.testTag),
                )
              }
            }
          }
        },
      ) { innerPadding ->
        PcRemoteScreenHost(
          uiState = uiState,
          viewModel = viewModel,
          modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
      }
    }
  }
}

@Composable
private fun PcRemoteScreenHost(
  uiState: PcRemoteUiState,
  viewModel: PcRemoteViewModel,
  modifier: Modifier = Modifier,
) {
  Box(modifier = modifier) {
    AnimatedContent(
      targetState = uiState.currentScreen,
      transitionSpec = {
        fadeIn() togetherWith fadeOut()
      },
      label = "screenHost",
    ) { screen ->
      when (screen) {
        AppScreen.DASHBOARD -> {
          DashboardScreen(
            uiState = uiState,
            onCheckHealth = viewModel::refreshServerHealth,
            onWakeOnLan = viewModel::sendWakeOnLan,
            onOpenRemoteScreen = { viewModel.openRemoteScreenInMode(RemoteViewMode.SCREEN_STREAM) },
            onOpenMouseControl = { viewModel.openRemoteScreenInMode(RemoteViewMode.MOUSE_TOUCHPAD) },
            onRequestShutdown = viewModel::requestShutdownConfirmation,
            onConfirmShutdown = viewModel::confirmShutdown,
            onDismissShutdown = viewModel::dismissShutdownConfirmation,
            onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
          )
        }
        AppScreen.REMOTE_SCREEN -> {
          RemoteScreenView(
            uiState = uiState,
            onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
            onSwitchMode = viewModel::setRemoteViewMode,
            onDesktopClick = viewModel::sendDesktopClick,
            onScreenCursorDrag = viewModel::onScreenCursorDrag,
            onTrackpadScroll = viewModel::onTrackpadScroll,
            onMouseButton = viewModel::sendMouseButton,
            onSendTypedText = viewModel::sendTypedText,
            onSensitivityChange = viewModel::setMouseSensitivity,
            onToggleQuickMouseOverlay = viewModel::toggleQuickMouseOverlay,
            onSendShortcut = viewModel::sendShortcut,
            onRefreshFrame = viewModel::refreshSingleFrame,
          )
        }
        AppScreen.SETTINGS -> {
          SettingsScreen(
            currentSettings = uiState.settings,
            onSaveSettings = viewModel::saveSettings,
            onResetDefaults = viewModel::resetDefaultSettings,
            onBack = { viewModel.navigateTo(AppScreen.DASHBOARD) },
          )
        }
      }
    }

    // Floating Action Feedback Banner
    AnimatedVisibility(
      visible = uiState.feedback != null,
      enter = slideInVertically { -it } + fadeIn(),
      exit = slideOutVertically { -it } + fadeOut(),
      modifier =
        Modifier
          .align(Alignment.TopCenter)
          .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
      uiState.feedback?.let { feedback ->
        val borderColor = if (feedback.isSuccess) EmeraldOnline else CrimsonDanger
        val bgColor = if (feedback.isSuccess) EmeraldContainer else CrimsonContainer
        Surface(
          onClick = viewModel::clearFeedback,
          shape = RoundedCornerShape(16.dp),
          color = bgColor,
          border = BorderStroke(1.dp, borderColor),
          shadowElevation = 6.dp,
          modifier = Modifier.fillMaxWidth().testTag("action_feedback_banner"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector =
                if (feedback.isSuccess) Icons.Rounded.CheckCircle
                else Icons.Rounded.ErrorOutline,
              contentDescription = null,
              tint = if (feedback.isSuccess) EmeraldOnline else Color(0xFFFCA5A5),
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = feedback.message,
              style = MaterialTheme.typography.bodyMedium,
              color = TextPrimary,
              modifier = Modifier.weight(1f),
            )
          }
        }
      }
    }
  }
}
