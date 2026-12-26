package com.gamebodyguard.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gamebodyguard.app.ui.component.IosActionRow
import com.gamebodyguard.app.ui.component.IosLargeTitle
import com.gamebodyguard.app.ui.component.IosSection
import com.gamebodyguard.app.ui.component.IosToggleRow
import com.gamebodyguard.app.ui.model.SettingsUiState

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onDynamicColorChange: (Boolean) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onAutoTriggerChange: (Boolean) -> Unit,
    onAutoRestoreChange: (Boolean) -> Unit,
    onTempGuardChange: (Boolean) -> Unit,
    onOpenLegal: () -> Unit,
    onOpenLicense: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Spacer(Modifier.height(18.dp))
        IosLargeTitle("设置", "外观、保护策略与法律信息")

        IosSection(title = "外观与显示") {
            IosToggleRow("深色模式", state.darkMode, onDarkModeChange, icon = Icons.Filled.DarkMode)
            IosToggleRow("动态取色", state.dynamicColor, onDynamicColorChange, icon = Icons.Filled.AutoMode)
        }

        IosSection(title = "保护策略") {
            IosToggleRow("进入游戏自动执行方案", state.autoTrigger, onAutoTriggerChange, icon = Icons.Filled.PlayArrow)
            IosToggleRow("退出游戏自动恢复", state.autoRestore, onAutoRestoreChange, icon = Icons.Filled.Restore)
            IosToggleRow("高温自动退回均衡档", state.tempGuard, onTempGuardChange, subtitle = "42°C 持续 30 秒", icon = Icons.Filled.Thermostat)
        }

        IosSection(title = "关于") {
            IosActionRow("用户行为准则与免责声明", onOpenLegal, subtitle = "版本 0.1.0-alpha", icon = Icons.Filled.Info)
            IosActionRow("许可协议 GB-NC-1.0", onOpenLicense, subtitle = "PolyForm NC 1.0.0 + 附加条款", icon = Icons.Filled.GppGood)
        }
    }
}
