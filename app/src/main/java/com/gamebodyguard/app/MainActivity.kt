package com.gamebodyguard.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.gamebodyguard.app.ui.model.AppItemUiModel
import com.gamebodyguard.app.ui.model.GuardStatus
import com.gamebodyguard.app.ui.model.HomeUiState
import com.gamebodyguard.app.ui.model.PermissionItemUiModel
import com.gamebodyguard.app.ui.model.PermissionKey
import com.gamebodyguard.app.ui.model.PermissionState
import com.gamebodyguard.app.ui.model.PerfProfile
import com.gamebodyguard.app.ui.model.SettingsUiState
import com.gamebodyguard.app.ui.navigation.AppNavHost
import com.gamebodyguard.app.ui.navigation.UiActions
import com.gamebodyguard.app.ui.onboarding.OnboardingScreen
import com.gamebodyguard.app.ui.overlay.GameOverlayHost
import com.gamebodyguard.app.ui.theme.GameBodyguardTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("gamebodyguard", MODE_PRIVATE)

        setContent {
            var onboardingDone by remember { mutableStateOf(prefs.getBoolean("onboarding_done", false)) }
            var permissionTick by remember { mutableIntStateOf(0) }
            var home by remember { mutableStateOf(HomeUiState()) }
            var settings by remember { mutableStateOf(SettingsUiState()) }
            var apps by remember { mutableStateOf(previewApps()) }
            val permissions = remember(permissionTick) { permissionStates() }

            val actions = remember {
                object : UiActions {
                    override fun toggleGuard() {
                        home = home.copy(status = GuardStatus.ACTIVE, fps = 120f, frozenCount = 3, refreshRate = 120f, temperatureC = 36)
                    }
                    override fun restoreAll() {
                        home = home.copy(status = GuardStatus.IDLE, fps = 0f, frozenCount = 0, refreshRate = 0f)
                        apps = apps.map { it.copy(isFrozen = false) }
                    }
                    override fun toggleOverlay() {
                        val next = !home.hudVisible
                        home = home.copy(hudVisible = next)
                        if (next) GameOverlayHost.show(application) else GameOverlayHost.hide()
                    }
                    override fun selectProfile(profile: PerfProfile) {
                        home = home.copy(profile = profile, fixedPerformance = profile == PerfProfile.PERFORMANCE)
                    }
                    override fun setFixedPerformance(enabled: Boolean) {
                        home = home.copy(fixedPerformance = enabled)
                    }
                    override fun setPrecompile(enabled: Boolean) {
                        home = home.copy(precompile = enabled)
                    }
                    override fun setDnd(enabled: Boolean) {
                        home = home.copy(dnd = enabled)
                    }
                    override fun toggleFreeze(packageName: String, frozen: Boolean) {
                        apps = apps.map { if (it.packageName == packageName) it.copy(isFrozen = frozen) else it }
                    }
                    override fun requestPermission(key: PermissionKey) {
                        requestPermissionInternal(key)
                        permissionTick++
                    }
                    override fun setDynamicColor(enabled: Boolean) {
                        settings = settings.copy(dynamicColor = enabled)
                    }
                    override fun setDarkMode(enabled: Boolean) {
                        settings = settings.copy(darkMode = enabled)
                    }
                    override fun setAutoTrigger(enabled: Boolean) {
                        settings = settings.copy(autoTrigger = enabled)
                    }
                    override fun setAutoRestore(enabled: Boolean) {
                        settings = settings.copy(autoRestore = enabled)
                    }
                    override fun setTempGuard(enabled: Boolean) {
                        settings = settings.copy(tempGuard = enabled)
                    }
                }
            }

            GameBodyguardTheme(
                darkTheme = settings.darkMode,
                dynamicColor = settings.dynamicColor,
            ) {
                if (onboardingDone) {
                    AppNavHost(
                        homeState = home,
                        settingsState = settings,
                        apps = apps,
                        permissions = permissions,
                        actions = actions,
                    )
                } else {
                    OnboardingScreen(
                        permissions = permissions,
                        onRequestPermission = { key ->
                            requestPermissionInternal(key)
                            permissionTick++
                        },
                        onComplete = {
                            prefs.edit().putBoolean("onboarding_done", true).apply()
                            onboardingDone = true
                        },
                    )
                }
            }
        }
    }

    private fun requestPermissionInternal(key: PermissionKey) {
        when (key) {
            PermissionKey.OVERLAY -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
            PermissionKey.NOTIFICATION -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
            }
            PermissionKey.AUTOSTART, PermissionKey.BATTERY -> {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            }
        }
    }

    private fun previewApps(): List<AppItemUiModel> = listOf(
        AppItemUiModel("com.gamebodyguard.app", "游戏保镖", null, false, false, true),
        AppItemUiModel("com.example.demo.game", "示例游戏", null, false, false, true),
        AppItemUiModel("com.example.social", "示例社交", null, false, false, false, 412),
        AppItemUiModel("com.example.news", "示例资讯", null, false, false, false, 186),
        AppItemUiModel("com.android.systemui", "系统界面", null, true, false, true),
    )

    private fun permissionStates(): List<PermissionItemUiModel> {
        val overlay = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(this) else true
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return listOf(
            PermissionItemUiModel(PermissionKey.AUTOSTART, PermissionState.MANUAL),
            PermissionItemUiModel(PermissionKey.BATTERY, PermissionState.MANUAL),
            PermissionItemUiModel(PermissionKey.OVERLAY, if (overlay) PermissionState.GRANTED else PermissionState.MISSING),
            PermissionItemUiModel(PermissionKey.NOTIFICATION, if (notification) PermissionState.GRANTED else PermissionState.MISSING),
        )
    }
}
