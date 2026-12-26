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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.component.PreferenceGroup
import com.gamebodyguard.app.ui.component.PreferenceLink
import com.gamebodyguard.app.ui.component.PreferenceSwitch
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )

        PreferenceGroup(stringResource(R.string.settings_appearance)) {
            PreferenceSwitch(
                title = stringResource(R.string.settings_dynamic_color),
                icon = Icons.Filled.AutoMode,
                checked = state.dynamicColor,
                onCheckedChange = onDynamicColorChange,
            )
            PreferenceSwitch(
                title = stringResource(R.string.settings_dark_mode),
                icon = Icons.Filled.DarkMode,
                checked = state.darkMode,
                onCheckedChange = onDarkModeChange,
            )
        }

        PreferenceGroup(stringResource(R.string.settings_guard)) {
            PreferenceSwitch(
                title = stringResource(R.string.settings_auto_trigger),
                icon = Icons.Filled.PlayArrow,
                checked = state.autoTrigger,
                onCheckedChange = onAutoTriggerChange,
            )
            PreferenceSwitch(
                title = stringResource(R.string.settings_auto_restore),
                icon = Icons.Filled.Restore,
                checked = state.autoRestore,
                onCheckedChange = onAutoRestoreChange,
            )
            PreferenceSwitch(
                title = stringResource(R.string.settings_temp_guard),
                subtitle = "42°C",
                icon = Icons.Filled.Thermostat,
                checked = state.tempGuard,
                onCheckedChange = onTempGuardChange,
            )
        }

        PreferenceGroup(stringResource(R.string.settings_about)) {
            PreferenceLink(
                title = stringResource(R.string.settings_legal),
                subtitle = stringResource(R.string.settings_version),
                icon = Icons.Filled.Info,
                onClick = onOpenLegal,
            )
            PreferenceLink(
                title = stringResource(R.string.settings_license),
                subtitle = "PolyForm NC 1.0.0 + Additional Terms",
                icon = Icons.Filled.GppGood,
                onClick = onOpenLicense,
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}
