package com.gamebodyguard.app.ui.apps

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.model.AppFilter
import com.gamebodyguard.app.ui.model.AppItemUiModel
import com.gamebodyguard.app.ui.theme.Accent
import com.gamebodyguard.app.ui.theme.TileShape

@Composable
fun AppListScreen(
    apps: List<AppItemUiModel>,
    onToggleFreeze: (String, Boolean) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(AppFilter.ALL) }

    val visible = remember(apps, query, filter) {
        apps.filter { app ->
            val matchQuery = query.isBlank() ||
                app.label.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            val matchFilter = when (filter) {
                AppFilter.ALL -> true
                AppFilter.USER -> !app.isSystem
                AppFilter.SYSTEM -> app.isSystem
                AppFilter.FROZEN -> app.isFrozen
            }
            matchQuery && matchFilter
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.apps_search)) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            shape = TileShape,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppFilterChip(AppFilter.ALL, R.string.apps_all, filter) { filter = it }
            AppFilterChip(AppFilter.USER, R.string.apps_user, filter) { filter = it }
            AppFilterChip(AppFilter.SYSTEM, R.string.apps_system, filter) { filter = it }
            AppFilterChip(AppFilter.FROZEN, R.string.apps_frozen, filter) { filter = it }
        }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(visible, key = { it.packageName }) { app ->
                AppRow(app = app, onToggleFreeze = onToggleFreeze)
            }
        }
    }
}

@Composable
private fun AppFilterChip(
    target: AppFilter,
    labelRes: Int,
    current: AppFilter,
    onSelect: (AppFilter) -> Unit,
) {
    FilterChip(
        selected = target == current,
        onClick = { onSelect(target) },
        label = { Text(stringResource(labelRes)) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Accent,
            selectedLabelColor = androidx.compose.ui.graphics.Color(0xFF04241F),
        ),
    )
}

@Composable
private fun AppRow(
    app: AppItemUiModel,
    onToggleFreeze: (String, Boolean) -> Unit,
) {
    Surface(shape = TileShape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = app.icon,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(app.label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1)
                Text(
                    app.packageName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                if (app.isProtected) {
                    Text(
                        stringResource(R.string.apps_protected),
                        style = MaterialTheme.typography.labelSmall,
                        color = Accent,
                    )
                } else if (app.isFrozen) {
                    Text(
                        stringResource(R.string.apps_frozen_tag),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
            Switch(
                checked = app.isFrozen,
                onCheckedChange = { onToggleFreeze(app.packageName, it) },
                enabled = !app.isProtected,
            )
        }
    }
}
