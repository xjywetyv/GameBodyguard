package com.gamebodyguard.app.ui.model

enum class GuardStatus { IDLE, ACTIVE, DEGRADED }

enum class PerfProfile { LIGHT, BALANCED, PERFORMANCE }

enum class PermissionState { GRANTED, MISSING, MANUAL }

enum class PermissionKey { AUTOSTART, BATTERY, OVERLAY, NOTIFICATION }

enum class AppFilter { ALL, USER, SYSTEM, FROZEN }

data class HomeUiState(
    val status: GuardStatus = GuardStatus.IDLE,
    val shizukuReady: Boolean = false,
    val shizukuUid: Int = -1,
    val fps: Float = 0f,
    val jankRate: Float = 0f,
    val frozenCount: Int = 0,
    val refreshRate: Float = 0f,
    val temperatureC: Int = 0,
    val profile: PerfProfile = PerfProfile.BALANCED,
    val fixedPerformance: Boolean = false,
    val precompile: Boolean = true,
    val dnd: Boolean = false,
    val hudVisible: Boolean = false,
)

data class AppItemUiModel(
    val packageName: String,
    val label: String,
    val icon: Any?,
    val isSystem: Boolean,
    val isFrozen: Boolean,
    val isProtected: Boolean,
    val memoryMb: Long = 0,
)

data class PermissionItemUiModel(
    val key: PermissionKey,
    val state: PermissionState,
)

data class SettingsUiState(
    val dynamicColor: Boolean = true,
    val darkMode: Boolean = true,
    val autoTrigger: Boolean = true,
    val autoRestore: Boolean = true,
    val tempGuard: Boolean = true,
)
