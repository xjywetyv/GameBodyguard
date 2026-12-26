package com.gamebodyguard.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DoNotDisturb
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.component.IosBadge
import com.gamebodyguard.app.ui.component.IosLargeTitle
import com.gamebodyguard.app.ui.component.IosPrimaryButton
import com.gamebodyguard.app.ui.component.IosSection
import com.gamebodyguard.app.ui.component.IosToggleRow
import com.gamebodyguard.app.ui.model.GuardStatus
import com.gamebodyguard.app.ui.model.HomeUiState
import com.gamebodyguard.app.ui.model.PerfProfile
import com.gamebodyguard.app.ui.theme.IosBlue
import com.gamebodyguard.app.ui.theme.IosCard
import com.gamebodyguard.app.ui.theme.IosCardHover
import com.gamebodyguard.app.ui.theme.IosCyan
import com.gamebodyguard.app.ui.theme.IosGreen
import com.gamebodyguard.app.ui.theme.IosLabel
import com.gamebodyguard.app.ui.theme.IosMint
import com.gamebodyguard.app.ui.theme.IosOrange
import com.gamebodyguard.app.ui.theme.IosRed
import com.gamebodyguard.app.ui.theme.IosSecondary
import io.github.robinpcrd.cupertino.CupertinoSegmentedControl
import io.github.robinpcrd.cupertino.CupertinoSegmentedControlTab

@OptIn(io.github.robinpcrd.cupertino.ExperimentalCupertinoApi::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onToggleGuard: () -> Unit,
    onRestoreAll: () -> Unit,
    onToggleOverlay: () -> Unit,
    onProfileChange: (PerfProfile) -> Unit,
    onFixedPerformanceChange: (Boolean) -> Unit,
    onPrecompileChange: (Boolean) -> Unit,
    onDndChange: (Boolean) -> Unit,
    onOpenPermissions: () -> Unit,
) {
    val status = when (state.status) {
        GuardStatus.ACTIVE -> stringResource(R.string.status_active) to IosMint
        GuardStatus.DEGRADED -> stringResource(R.string.status_degraded) to IosOrange
        GuardStatus.IDLE -> stringResource(R.string.status_idle) to IosSecondary
    }
    val shizuku = if (state.shizukuReady) stringResource(R.string.status_shizuku_ready) to IosGreen
    else stringResource(R.string.status_shizuku_off) to IosRed

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Spacer(Modifier.height(18.dp))
        IosLargeTitle("游戏保镖", "后台治理 · 性能调度 · 悬浮控制")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(Brush.linearGradient(listOf(IosBlue.copy(alpha = 0.22f), IosCard)), RoundedCornerShape(22.dp))
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IosBadge(status.first, status.second)
                Spacer(Modifier.weight(1f))
                Text(
                    if (state.shizukuReady) "UID 2000" else "Shizuku 未就绪",
                    fontSize = 12.sp,
                    color = shizuku.second,
                    fontWeight = FontWeight.Medium,
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    if (state.fps > 0f) "%.0f".format(state.fps) else "--",
                    fontSize = 58.sp,
                    lineHeight = 58.sp,
                    fontWeight = FontWeight.Bold,
                    color = IosLabel,
                )
                Spacer(Modifier.width(8.dp))
                Text("FPS", fontSize = 14.sp, color = IosSecondary, modifier = Modifier.padding(bottom = 9.dp))
                Spacer(Modifier.weight(1f))
                Text(
                    if (state.jankRate > 0f) "掉帧 %.1f%%".format(state.jankRate) else "帧率稳定",
                    fontSize = 12.sp,
                    color = IosCyan,
                    modifier = Modifier.padding(bottom = 9.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroMetric("已冻结", "${state.frozenCount}", Modifier.weight(1f))
                HeroMetric("刷新率", if (state.refreshRate > 0f) "%.0f Hz".format(state.refreshRate) else "--", Modifier.weight(1f))
                HeroMetric("温度", if (state.temperatureC > 0) "${state.temperatureC}°" else "--", Modifier.weight(1f))
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            IosPrimaryButton(
                text = if (state.status == GuardStatus.ACTIVE) stringResource(R.string.action_restore_all) else stringResource(R.string.action_start_guard),
                onClick = if (state.status == GuardStatus.ACTIVE) onRestoreAll else onToggleGuard,
                containerColor = if (state.status == GuardStatus.ACTIVE) IosRed else IosBlue,
            )
            IosPrimaryButton(
                text = if (state.hudVisible) stringResource(R.string.action_hide_overlay) else stringResource(R.string.action_overlay),
                onClick = onToggleOverlay,
                containerColor = IosCardHover,
                contentColor = IosLabel,
            )
        }

        if (!state.shizukuReady) {
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                color = IosOrange.copy(alpha = 0.14f),
                onClick = onOpenPermissions,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = IosOrange)
                    Spacer(Modifier.width(10.dp))
                    Text("请先在引导中开启权限与 Shizuku", fontSize = 14.sp, color = IosLabel, modifier = Modifier.weight(1f))
                    Icon(Icons.Filled.Restore, contentDescription = null, tint = IosOrange)
                }
            }
        }

        Column {
            Text(
                stringResource(R.string.section_profiles),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = IosSecondary,
                modifier = Modifier.padding(start = 20.dp, bottom = 8.dp),
            )
            CupertinoSegmentedControl(
                selectedTabIndex = state.profile.ordinal,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                listOf(
                    stringResource(R.string.profile_light),
                    stringResource(R.string.profile_balanced),
                    stringResource(R.string.profile_performance),
                ).forEachIndexed { index, label ->
                    CupertinoSegmentedControlTab(
                        onClick = { onProfileChange(PerfProfile.entries[index]) },
                        isSelected = state.profile.ordinal == index,
                    ) {
                        Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = IosLabel)
                    }
                }
            }
        }

        IosSection(title = stringResource(R.string.section_performance)) {
            IosToggleRow(
                title = stringResource(R.string.perf_fixed),
                subtitle = "cmd power · 42°C 自动退让",
                icon = Icons.Filled.Bolt,
                checked = state.fixedPerformance,
                onCheckedChange = onFixedPerformanceChange,
            )
            IosToggleRow(
                title = stringResource(R.string.perf_precompile),
                subtitle = "speed-profile",
                icon = Icons.Filled.Tune,
                checked = state.precompile,
                onCheckedChange = onPrecompileChange,
            )
            IosToggleRow(
                title = stringResource(R.string.perf_dnd),
                icon = Icons.Filled.DoNotDisturb,
                checked = state.dnd,
                onCheckedChange = onDndChange,
            )
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(IosCardHover.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(label, fontSize = 11.sp, color = IosSecondary)
        Spacer(Modifier.height(3.dp))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = IosLabel)
    }
}
