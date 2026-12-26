package com.gamebodyguard.app.ui.overlay

import android.app.Application
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.gamebodyguard.app.R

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
            anchor(FxGravity.TOP_CENTER, dy = 48f)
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
    val spring = spring<Dp>(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
    val corner by animateDpAsState(
        targetValue = if (expanded) 28.dp else 50.dp,
        animationSpec = spring,
        label = "island_corner",
    )
    val width by animateDpAsState(
        targetValue = if (expanded) 224.dp else 124.dp,
        animationSpec = spring,
        label = "island_width",
    )

    val shell = Color(0xFF0C0E13)
    val rim = Color(0xFF3A404D)
    val mint = Color(0xFF30D158)
    val cyan = Color(0xFF64D2FF)

    Column(
        modifier = Modifier
            .width(width)
            .clip(RoundedCornerShape(corner))
            .background(shell.copy(alpha = 0.95f))
            .border(0.6.dp, rim, RoundedCornerShape(corner))
            .padding(horizontal = 12.dp, vertical = 9.dp),
    ) {
        Row(
            modifier = Modifier.clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(7.dp).background(mint, CircleShape))
            Spacer(Modifier.width(7.dp))
            androidx.compose.material3.Text(
                if (fps > 0f) "%.0f FPS".format(fps) else "-- FPS",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            Spacer(Modifier.weight(1f))
            androidx.compose.material3.Text(
                "$frozenCount",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = cyan,
            )
        }
        if (expanded) {
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(rim),
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                IslandItem("一键恢复", cyan, onRestoreAll)
                IslandItem("性能档", Color.White, onTogglePerf)
                IslandItem("音乐", Color.White, onToggleMusic)
                IslandItem("勿扰", Color.White, onToggleDnd)
                IslandItem("退出保护", Color(0xFFFF453A), onExitGuard)
                IslandItem("收起", Color(0xFF8E8E93)) { expanded = false }
            }
        }
    }
}

@Composable
private fun IslandItem(label: String, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1C1F27))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Text(label, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = color)
    }
}
