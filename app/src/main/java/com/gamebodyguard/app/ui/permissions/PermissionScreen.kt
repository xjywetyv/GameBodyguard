package com.gamebodyguard.app.ui.permissions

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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.model.PermissionItemUiModel
import com.gamebodyguard.app.ui.model.PermissionKey
import com.gamebodyguard.app.ui.model.PermissionState
import com.gamebodyguard.app.ui.theme.Accent
import com.gamebodyguard.app.ui.theme.CardShape
import com.gamebodyguard.app.ui.theme.Danger
import com.gamebodyguard.app.ui.theme.Warning

@Composable
fun PermissionScreen(
    items: List<PermissionItemUiModel>,
    onRequest: (PermissionKey) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(R.string.perm_title),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        items.forEach { item ->
            PermissionCard(item = item, onRequest = onRequest)
        }
        Surface(shape = CardShape, color = MaterialTheme.colorScheme.surfaceContainer) {
            Text(
                stringResource(R.string.perm_miui_steps),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PermissionCard(
    item: PermissionItemUiModel,
    onRequest: (PermissionKey) -> Unit,
) {
    val titleRes = when (item.key) {
        PermissionKey.AUTOSTART -> R.string.perm_autostart
        PermissionKey.BATTERY -> R.string.perm_battery
        PermissionKey.OVERLAY -> R.string.perm_overlay
        PermissionKey.NOTIFICATION -> R.string.perm_notification
    }
    val descRes = when (item.key) {
        PermissionKey.AUTOSTART -> R.string.perm_autostart_desc
        PermissionKey.BATTERY -> R.string.perm_battery_desc
        PermissionKey.OVERLAY -> R.string.perm_overlay_desc
        PermissionKey.NOTIFICATION -> R.string.perm_notification_desc
    }
    val (label, color) = when (item.state) {
        PermissionState.GRANTED -> stringResource(R.string.perm_granted) to Accent
        PermissionState.MISSING -> stringResource(R.string.perm_missing) to Danger
        PermissionState.MANUAL -> stringResource(R.string.perm_manual) to Warning
    }
    Surface(shape = CardShape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(titleRes),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(label, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                stringResource(descRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onRequest(item.key) }) {
                    Text(stringResource(R.string.perm_guide))
                    androidx.compose.material3.Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
            }
        }
    }
}
