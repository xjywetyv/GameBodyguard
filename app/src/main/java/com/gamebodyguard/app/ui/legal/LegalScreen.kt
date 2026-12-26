package com.gamebodyguard.app.ui.legal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.theme.IosBackground
import com.gamebodyguard.app.ui.theme.IosBlue
import com.gamebodyguard.app.ui.theme.IosCard
import com.gamebodyguard.app.ui.theme.IosLabel
import com.gamebodyguard.app.ui.theme.IosSecondary

@Composable
fun LegalScreen(
    assetName: String = "LEGAL_NOTICES.md",
    title: String = stringResource(R.string.legal_title),
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lines = remember(assetName) {
        runCatching {
            context.assets.open(assetName).bufferedReader().use { it.readLines() }
        }.getOrDefault(emptyList())
    }

    Column(modifier = Modifier.fillMaxWidth().background(IosBackground)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.clickable(onClick = onBack).padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = IosBlue)
                Spacer(Modifier.width(2.dp))
                Text("返回", fontSize = 16.sp, color = IosBlue)
            }
            Spacer(Modifier.weight(1f))
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = IosLabel)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
            items(lines) { line ->
                LegalLine(line = line)
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun LegalLine(line: String) {
    when {
        line.startsWith("# ") -> Text(
            line.removePrefix("# "),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = IosLabel,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        line.startsWith("## ") -> Text(
            line.removePrefix("## "),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = IosBlue,
            modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
        )
        line.startsWith("### ") -> Text(
            line.removePrefix("### "),
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = IosLabel,
            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
        )
        line.startsWith("> ") -> Text(
            line.removePrefix("> "),
            fontSize = 13.sp,
            color = IosBlue,
            modifier = Modifier
                .fillMaxWidth()
                .background(IosCard, RoundedCornerShape(12.dp))
                .padding(12.dp),
        )
        line.isBlank() -> Spacer(Modifier.height(6.dp))
        else -> Text(line, fontSize = 13.sp, color = IosSecondary, lineHeight = 20.sp)
    }
}
