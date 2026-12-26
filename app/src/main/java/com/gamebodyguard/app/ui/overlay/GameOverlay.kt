package com.gamebodyguard.app.ui.overlay

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.theme.Accent
import com.gamebodyguard.app.ui.theme.CardShape
import com.gamebodyguard.app.ui.theme.TileShape
import com.petterp.floatingx.app.AppHost
import com.petterp.floatingx.compose.compose
import com.petterp.floatingx.core.FloatingX
import com.petterp.floatingx.core.FxControl
import com.petterp.floatingx.core.layout.FxAdsorb
import com.petterp.floatingx.core.layout.FxEdge
import com.petterp.floatingx.core.layout.FxGravity
import com.petterp.floatingx.core.storage.FxSpStorage
import com.petterp.floatingx.system.permission.FxPermissionStrategy
import com.petterp.floatingx.system.systemHost

object GameOverlayHost {
    private const val TAG = "gamebodyguard-overlay"

    fun control(): FxControl? = FloatingX.controlOrNull(TAG)

    fun install(app: Application): FxControl {
        control()?.let { return it }
        return FloatingX.install(TAG) {
            compose {
                GameOverlayContent(
                    fps = 0f,
                    frozenCount = 0,
                    onRestoreAll = {},
                    onTogglePerf = {},
                    onToggleMusic = {},
                    onToggleDnd = {},
                    onExitGuard = {},
                )
            }
            anchor(FxGravity.CENTER_END, dy = 120f)
            margin(top = 24f, bottom = 24f)
            adsorb(FxAdsorb.Edges(setOf(FxEdge.START, FxEdge.END)))
            persist(FxSpStorage(app))
            systemHost(app) {
                theme(R.style.Theme_GameBodyguard)
                permission(FxPermissionStrategy.auto())
                fallback(AppHost.builder(app).theme(R.style.Theme_GameBodyguard).build())
            }
        }
    }

    fun show(app: Application) = install(app).show()

    fun hide() = control()?.hide()

    fun cancel() = FloatingX.uninstall(TAG)
}

@Composable
fun GameOverlayContent(
    fps: Float,
    frozenCount: Int,
    onRestoreAll: () -> Unit,
    onTogglePerf: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleDnd: () -> Unit,
    onExitGuard: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        shape = if (expanded) CardShape else TileShape,
        color = Color(0xFF111A1E),
        shadowElevation = 8.dp,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(8.dp).background(Accent, CircleShape),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (fps > 0f) "%.0f FPS".format(fps) else "-- FPS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "$frozenCount",
                    fontSize = 12.sp,
                    color = Accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            if (expanded) {
                Column(
                    modifier = Modifier.padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OverlayAction("一键恢复", onRestoreAll)
                    OverlayAction("性能档", onTogglePerf)
                    OverlayAction("音乐", onToggleMusic)
                    OverlayAction("勿扰", onToggleDnd)
                    OverlayAction("退出保护", onExitGuard)
                    OverlayAction("收起") { expanded = false }
                }
            }
        }
    }
}

@Composable
private fun OverlayAction(label: String, onClick: () -> Unit) {
    Surface(
        shape = TileShape,
        color = Color(0xFF1A282E),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}
