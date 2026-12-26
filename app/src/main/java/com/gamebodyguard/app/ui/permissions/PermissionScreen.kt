package com.gamebodyguard.app.ui.permissions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebodyguard.app.ui.component.IosActionRow
import com.gamebodyguard.app.ui.component.IosLargeTitle
import com.gamebodyguard.app.ui.component.IosSection
import com.gamebodyguard.app.ui.model.PermissionItemUiModel
import com.gamebodyguard.app.ui.model.PermissionKey
import com.gamebodyguard.app.ui.model.PermissionState
import com.gamebodyguard.app.ui.theme.IosGreen
import com.gamebodyguard.app.ui.theme.IosMint
import com.gamebodyguard.app.ui.theme.IosOrange
import com.gamebodyguard.app.ui.theme.IosSecondary

@Composable
fun PermissionScreen(
    items: List<PermissionItemUiModel>,
    onRequest: (PermissionKey) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Spacer(Modifier.height(18.dp))
        IosLargeTitle("权限", "四项权限共同保证后台守护与游戏上层菜单")
        IosSection(title = "权限状态", footer = "MIUI / HyperOS 省电策略需设为无限制，并锁定最近任务卡片。") {
            items.forEach { item ->
                val (title, subtitle, icon) = when (item.key) {
                    PermissionKey.AUTOSTART -> Triple("自启动", "开机及进程回收后拉起守护服务", Icons.Filled.PowerSettingsNew)
                    PermissionKey.BATTERY -> Triple("后台豁免（MIUI 专属）", "省电策略无限制 + 后台弹出界面 + 任务锁定", Icons.Filled.Lock)
                    PermissionKey.OVERLAY -> Triple("悬浮窗", "在每个游戏之上显示软件菜单与 HUD", Icons.Filled.Shield)
                    PermissionKey.NOTIFICATION -> Triple("通知权限", "常驻提示「游戏保镖正在后台运行」", Icons.Filled.Notifications)
                }
                val (label, color) = when (item.state) {
                    PermissionState.GRANTED -> "已开启" to IosGreen
                    PermissionState.MISSING -> "待开启" to IosOrange
                    PermissionState.MANUAL -> "需手动核对" to IosOrange
                }
                IosActionRow(
                    title = title,
                    subtitle = subtitle,
                    icon = icon,
                    trailing = label,
                    trailingColor = color,
                    onClick = { onRequest(item.key) },
                )
            }
        }
        Text(
            "MIUI / HyperOS：设置 → 应用管理 → 游戏保镖 → 省电策略「无限制」；自启动「开启」；后台弹出界面「允许」；最近任务长按卡片「锁定」。",
            fontSize = 12.sp,
            color = IosSecondary,
            modifier = Modifier.padding(horizontal = 20.dp),
            lineHeight = 18.sp,
        )
    }
}
