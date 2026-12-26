package com.gamebodyguard.app.ui.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebodyguard.app.ui.component.IosBadge
import com.gamebodyguard.app.ui.component.IosLargeTitle
import com.gamebodyguard.app.ui.component.IosPrimaryButton
import com.gamebodyguard.app.ui.component.IosSection
import com.gamebodyguard.app.ui.model.PermissionItemUiModel
import com.gamebodyguard.app.ui.model.PermissionKey
import com.gamebodyguard.app.ui.model.PermissionState
import com.gamebodyguard.app.ui.theme.IosBackground
import com.gamebodyguard.app.ui.theme.IosBlue
import com.gamebodyguard.app.ui.theme.IosCyan
import com.gamebodyguard.app.ui.theme.IosGreen
import com.gamebodyguard.app.ui.theme.IosLabel
import com.gamebodyguard.app.ui.theme.IosMint
import com.gamebodyguard.app.ui.theme.IosOrange
import com.gamebodyguard.app.ui.theme.IosSecondary
import com.gamebodyguard.app.ui.theme.IosCard
import kotlinx.coroutines.delay

@Composable
fun OnboardingScreen(
    permissions: List<PermissionItemUiModel>,
    onRequestPermission: (PermissionKey) -> Unit,
    onComplete: () -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var secondsLeft by remember { mutableIntStateOf(5) }

    LaunchedEffect(step) {
        if (step == 2) {
            secondsLeft = 5
            for (s in 5 downTo 1) {
                delay(1000L)
                secondsLeft = s - 1
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IosBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(IosBlue.copy(alpha = 0.24f), Color.Transparent),
                        radius = 620f,
                    ),
                ),
        )
        Column(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                label = "onboarding_step",
            ) { current ->
                when (current) {
                    0 -> WelcomeStep()
                    1 -> PermissionStep(permissions, onRequestPermission)
                    else -> ConductStep(secondsLeft)
                }
            }
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == step) 22.dp else 7.dp, 7.dp)
                                .background(
                                    if (index == step) IosBlue else IosSecondary.copy(alpha = 0.4f),
                                    CircleShape,
                                ),
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                when (step) {
                    0 -> IosPrimaryButton("开始设置", onClick = { step = 1 })
                    1 -> IosPrimaryButton("继续", onClick = { step = 2 })
                    else -> IosPrimaryButton(
                        text = if (secondsLeft > 0) "请阅读守则 · ${secondsLeft}s" else "我已阅读并同意 · 进入应用",
                        enabled = secondsLeft == 0,
                        onClick = onComplete,
                        containerColor = IosMint,
                        contentColor = Color(0xFF062012),
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(110.dp))
        Box(
            modifier = Modifier
                .size(92.dp)
                .background(Brush.linearGradient(listOf(IosBlue, IosCyan)), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(46.dp), tint = Color.White)
        }
        Spacer(Modifier.height(28.dp))
        Text("游戏保镖", fontSize = 38.sp, fontWeight = FontWeight.Bold, color = IosLabel)
        Spacer(Modifier.height(8.dp))
        Text(
            "让每一帧，都稳如磐石",
            fontSize = 17.sp,
            color = IosSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(36.dp))
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureRow("后台冻结", "精准停用无关进程，游戏时减少争抢", IosBlue)
            FeatureRow("性能调度", "刷新率锁定与官方性能模式，温度护栏兜底", IosMint)
            FeatureRow("悬浮菜单", "游戏上层随时呼出，音乐与快捷控制一体", IosOrange)
        }
    }
}

@Composable
private fun FeatureRow(title: String, desc: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(IosCard, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = IosLabel)
            Spacer(Modifier.height(2.dp))
            Text(desc, fontSize = 12.sp, color = IosSecondary)
        }
    }
}

@Composable
private fun PermissionStep(
    items: List<PermissionItemUiModel>,
    onRequest: (PermissionKey) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(56.dp))
        IosLargeTitle("开启必要权限", "用于后台守护、游戏上层菜单与状态提示")
        Spacer(Modifier.height(24.dp))
        IosSection(title = "权限清单", footer = "自启动与后台豁免需在系统设置中手动开启；未开启时对应功能将自动降级。") {
            items.forEach { item ->
                PermissionRow(item = item, onRequest = onRequest)
            }
        }
    }
}

@Composable
private fun PermissionRow(item: PermissionItemUiModel, onRequest: (PermissionKey) -> Unit) {
    val (title, subtitle, icon) = when (item.key) {
        PermissionKey.AUTOSTART -> Triple("自启动", "允许在开机及进程回收后拉起守护服务", Icons.Filled.PowerSettingsNew)
        PermissionKey.BATTERY -> Triple("后台豁免（MIUI 专属）", "省电策略无限制，保证后台持续存活", Icons.Filled.Lock)
        PermissionKey.OVERLAY -> Triple("悬浮窗", "在每个游戏之上显示软件菜单与 HUD", Icons.Filled.Shield)
        PermissionKey.NOTIFICATION -> Triple("通知权限", "常驻提示「游戏保镖正在后台运行」", Icons.Filled.Notifications)
    }
    val (label, color) = when (item.state) {
        PermissionState.GRANTED -> "已开启" to IosGreen
        PermissionState.MISSING -> "待开启" to IosOrange
        PermissionState.MANUAL -> "需手动核对" to IosOrange
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(IosCard)
            .clickable(onClick = { onRequest(item.key) })
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = IosBlue)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = IosLabel)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, fontSize = 12.sp, color = IosSecondary)
            Spacer(Modifier.height(6.dp))
            IosBadge(label, color)
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, modifier = Modifier.size(18.dp), tint = IosSecondary)
    }
}

@Composable
private fun ConductStep(secondsLeft: Int) {
    val context = LocalContext.current
    val lines = remember {
        runCatching {
            context.assets.open("LEGAL_NOTICES.md").bufferedReader().use { it.readLines() }
        }.getOrDefault(emptyList())
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Spacer(Modifier.height(56.dp))
        IosLargeTitle("用户行为准则", "请阅读并用 5 秒确认后进入应用")
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(IosCard, androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(lines) { line ->
                when {
                    line.startsWith("# ") -> Text(
                        line.removePrefix("# "),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = IosLabel,
                    )
                    line.startsWith("## ") -> Text(
                        line.removePrefix("## "),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = IosBlue,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    line.startsWith("### ") -> Text(
                        line.removePrefix("### "),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = IosLabel,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    line.isBlank() -> Spacer(Modifier.height(4.dp))
                    else -> Text(line, fontSize = 13.sp, color = IosSecondary, lineHeight = 19.sp)
                }
            }
        }
        if (secondsLeft > 0) {
            Spacer(Modifier.height(8.dp))
            Text(
                "阅读倒计时 ${secondsLeft}s",
                fontSize = 12.sp,
                color = IosSecondary,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
        }
    }
}
