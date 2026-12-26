package com.gamebodyguard.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.apps.AppListScreen
import com.gamebodyguard.app.ui.home.HomeScreen
import com.gamebodyguard.app.ui.legal.LegalScreen
import com.gamebodyguard.app.ui.model.AppItemUiModel
import com.gamebodyguard.app.ui.model.HomeUiState
import com.gamebodyguard.app.ui.model.PermissionItemUiModel
import com.gamebodyguard.app.ui.model.PermissionKey
import com.gamebodyguard.app.ui.model.PerfProfile
import com.gamebodyguard.app.ui.model.SettingsUiState
import com.gamebodyguard.app.ui.permissions.PermissionScreen
import com.gamebodyguard.app.ui.settings.SettingsScreen
import com.gamebodyguard.app.ui.theme.IosBackground
import io.github.robinpcrd.cupertino.CupertinoNavigationBar
import io.github.robinpcrd.cupertino.CupertinoNavigationBarItem

interface UiActions {
    fun toggleGuard()
    fun restoreAll()
    fun toggleOverlay()
    fun selectProfile(profile: PerfProfile)
    fun setFixedPerformance(enabled: Boolean)
    fun setPrecompile(enabled: Boolean)
    fun setDnd(enabled: Boolean)
    fun toggleFreeze(packageName: String, frozen: Boolean)
    fun requestPermission(key: PermissionKey)
    fun setDynamicColor(enabled: Boolean)
    fun setDarkMode(enabled: Boolean)
    fun setAutoTrigger(enabled: Boolean)
    fun setAutoRestore(enabled: Boolean)
    fun setTempGuard(enabled: Boolean)
}

private object Dest {
    const val HOME = "home"
    const val APPS = "apps"
    const val PERMISSIONS = "permissions"
    const val SETTINGS = "settings"
    const val LEGAL = "legal"
    const val LICENSE = "license"
}

private data class TabItem(val route: String, val labelRes: Int, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Dest.HOME, R.string.nav_home, Icons.Filled.Home),
    TabItem(Dest.APPS, R.string.nav_apps, Icons.Filled.Apps),
    TabItem(Dest.PERMISSIONS, R.string.nav_permissions, Icons.Filled.Security),
    TabItem(Dest.SETTINGS, R.string.nav_settings, Icons.Filled.Settings),
)

@OptIn(io.github.robinpcrd.cupertino.ExperimentalCupertinoApi::class)
@Composable
fun AppNavHost(
    homeState: HomeUiState,
    settingsState: SettingsUiState,
    apps: List<AppItemUiModel>,
    permissions: List<PermissionItemUiModel>,
    actions: UiActions,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBar = tabs.any { it.route == currentRoute }

    Scaffold(
        containerColor = IosBackground,
        bottomBar = {
            if (showBar) {
                CupertinoNavigationBar {
                    tabs.forEach { tab ->
                        CupertinoNavigationBarItem(
                            selected = tab.route == currentRoute,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.labelRes), fontSize = 10.sp) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Dest.HOME,
            modifier = Modifier.padding(padding),
        ) {
            composable(Dest.HOME) {
                HomeScreen(
                    state = homeState,
                    onToggleGuard = actions::toggleGuard,
                    onRestoreAll = actions::restoreAll,
                    onToggleOverlay = actions::toggleOverlay,
                    onProfileChange = actions::selectProfile,
                    onFixedPerformanceChange = actions::setFixedPerformance,
                    onPrecompileChange = actions::setPrecompile,
                    onDndChange = actions::setDnd,
                    onOpenPermissions = { navController.navigate(Dest.PERMISSIONS) },
                )
            }
            composable(Dest.APPS) {
                AppListScreen(apps = apps, onToggleFreeze = actions::toggleFreeze)
            }
            composable(Dest.PERMISSIONS) {
                PermissionScreen(items = permissions, onRequest = actions::requestPermission)
            }
            composable(Dest.SETTINGS) {
                SettingsScreen(
                    state = settingsState,
                    onDynamicColorChange = actions::setDynamicColor,
                    onDarkModeChange = actions::setDarkMode,
                    onAutoTriggerChange = actions::setAutoTrigger,
                    onAutoRestoreChange = actions::setAutoRestore,
                    onTempGuardChange = actions::setTempGuard,
                    onOpenLegal = { navController.navigate(Dest.LEGAL) },
                    onOpenLicense = { navController.navigate(Dest.LICENSE) },
                )
            }
            composable(Dest.LEGAL) {
                LegalScreen(onBack = navController::navigateUp)
            }
            composable(Dest.LICENSE) {
                LegalScreen(
                    assetName = "LICENSE",
                    title = stringResource(R.string.settings_license),
                    onBack = navController::navigateUp,
                )
            }
        }
    }
}
