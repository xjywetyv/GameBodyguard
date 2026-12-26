package com.gamebodyguard.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DoNotDisturb
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.component.PreferenceGroup
import com.gamebodyguard.app.ui.component.PreferenceSwitch
import com.gamebodyguard.app.ui.component.StatusHeader
import com.gamebodyguard.app.ui.model.GuardStatus
import com.gamebodyguard.app.ui.model.HomeUiState
import com.gamebodyguard.app.ui.model.PerfProfile
import com.gamebodyguard.app.ui.theme.Accent
import com.gamebodyguard.app.ui.theme.CardShape
import com.gamebodyguard.app.ui.theme.Danger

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
    val statusLabel = when (state.status) {
        GuardStatus.ACTIVE -> stringResource(R.string.status_active)
        GuardStatus.DEGRADED -> stringResource(R.string.status_degraded)
        GuardStatus.IDLE -> stringResource(R.string.status_idle)
    }
    val shizukuLabel = if (state.shizukuReady) {
        stringResource(R.string.status_shizuku_ready)
    } else {
        stringResource(R.string.status_shizuku_off)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        StatusHeader(
            state = state,
            statusLabel = statusLabel,
            shizukuLabel = shizukuLabel,
            frozenLabel = stringResource(R.string.metric_frozen),
            refreshLabel = stringResource(R.string.metric_refresh),
            tempLabel = stringResource(R.string.metric_temp),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = if (state.status == GuardStatus.ACTIVE) onRestoreAll else onToggleGuard,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = CardShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.status == GuardStatus.ACTIVE) Danger else Accent,
                    contentColor = if (state.status == GuardStatus.ACTIVE) androidx.compose.ui.graphics.Color.White
                    else androidx.compose.ui.graphics.Color(0xFF04241F),
                ),
            ) {
                androidx.compose.material3.Icon(
                    if (state.status == GuardStatus.ACTIVE) Icons.Filled.Restore else Icons.Filled.Shield,
                    contentDescription = null,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (state.status == GuardStatus.ACTIVE) stringResource(R.string.action_restore_all)
                    else stringResource(R.string.action_start_guard),
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        OutlinedButton(
            onClick = onToggleOverlay,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = CardShape,
        ) {
            androidx.compose.material3.Icon(Icons.Filled.Tune, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                if (state.hudVisible) stringResource(R.string.action_hide_overlay)
                else stringResource(R.string.action_overlay),
            )
        }

        if (!state.shizukuReady) {
            Surface(shape = CardShape, color = MaterialTheme.colorScheme.errorContainer) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text(
                        stringResource(R.string.status_shizuku_off),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    androidx.compose.material3.TextButton(onClick = onOpenPermissions) {
                        Text(stringResource(R.string.perm_guide))
                    }
                }
            }
        }

        Text(
            stringResource(R.string.section_profiles),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileChip(PerfProfile.LIGHT, R.string.profile_light, state.profile, onProfileChange, Modifier.weight(1f))
            ProfileChip(PerfProfile.BALANCED, R.string.profile_balanced, state.profile, onProfileChange, Modifier.weight(1f))
            ProfileChip(PerfProfile.PERFORMANCE, R.string.profile_performance, state.profile, onProfileChange, Modifier.weight(1f))
        }

        PreferenceGroup(stringResource(R.string.section_performance)) {
            PreferenceSwitch(
                title = stringResource(R.string.perf_fixed),
                subtitle = "cmd power · 42°C 自动退让",
                icon = Icons.Filled.Bolt,
                checked = state.fixedPerformance,
                onCheckedChange = onFixedPerformanceChange,
            )
            PreferenceSwitch(
                title = stringResource(R.string.perf_precompile),
                subtitle = "speed-profile",
                icon = Icons.Filled.ColorLens,
                checked = state.precompile,
                onCheckedChange = onPrecompileChange,
            )
            PreferenceSwitch(
                title = stringResource(R.string.perf_dnd),
                icon = Icons.Filled.DoNotDisturb,
                checked = state.dnd,
                onCheckedChange = onDndChange,
            )
            PreferenceSwitch(
                title = stringResource(R.string.perf_hud),
                icon = Icons.Filled.Tune,
                checked = state.hudVisible,
                onCheckedChange = { onToggleOverlay() },
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ProfileChip(
    profile: PerfProfile,
    labelRes: Int,
    selected: PerfProfile,
    onSelect: (PerfProfile) -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterChip(
        selected = profile == selected,
        onClick = { onSelect(profile) },
        label = { Text(stringResource(labelRes), modifier = Modifier.fillMaxWidth()) },
        modifier = modifier,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Accent,
            selectedLabelColor = androidx.compose.ui.graphics.Color(0xFF04241F),
        ),
    )
}
