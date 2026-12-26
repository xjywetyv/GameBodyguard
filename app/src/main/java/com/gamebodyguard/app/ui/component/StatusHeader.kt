package com.gamebodyguard.app.ui.component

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebodyguard.app.ui.model.GuardStatus
import com.gamebodyguard.app.ui.model.HomeUiState
import com.gamebodyguard.app.ui.theme.Accent
import com.gamebodyguard.app.ui.theme.AccentDeep
import com.gamebodyguard.app.ui.theme.CardShape
import com.gamebodyguard.app.ui.theme.TileShape
import com.gamebodyguard.app.ui.theme.Danger
import com.gamebodyguard.app.ui.theme.Warning

@Composable
fun StatusHeader(
    state: HomeUiState,
    statusLabel: String,
    shizukuLabel: String,
    frozenLabel: String,
    refreshLabel: String,
    tempLabel: String,
    modifier: Modifier = Modifier,
) {
    val statusColor = when (state.status) {
        GuardStatus.ACTIVE -> Accent
        GuardStatus.DEGRADED -> Warning
        GuardStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            AccentDeep.copy(alpha = 0.16f),
                            androidx.compose.ui.graphics.Color.Transparent,
                        ),
                    ),
                )
                .padding(20.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(statusColor, CircleShape),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        statusLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        shizukuLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (state.shizukuReady) Accent else Danger,
                    )
                }
                Spacer(Modifier.height(20.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        if (state.fps > 0f) "%.0f".format(state.fps) else "--",
                        fontSize = 52.sp,
                        lineHeight = 52.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "FPS",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCell(frozenLabel, "${state.frozenCount}", Modifier.weight(1f))
                    MetricCell(refreshLabel, if (state.refreshRate > 0f) "%.0f Hz".format(state.refreshRate) else "--", Modifier.weight(1f))
                    MetricCell(tempLabel, if (state.temperatureC > 0) "${state.temperatureC}°C" else "--", Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun MetricCell(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = TileShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}
