package com.gamebodyguard.app.ui.legal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gamebodyguard.app.R
import com.gamebodyguard.app.ui.theme.TileShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalScreen(
    assetName: String = "LEGAL_NOTICES.md",
    title: String = stringResource(R.string.legal_title),
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lines = remember(assetName) {
        runCatching {
            context.assets.open(assetName).bufferedReader().use { reader ->
                reader.readLines()
            }
        }.getOrDefault(emptyList())
    }

    Column {
        TopAppBar(
            title = { Text(title) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                }
            },
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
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
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 10.dp),
        )
        line.startsWith("## ") -> Text(
            line.removePrefix("## "),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
        )
        line.startsWith("### ") -> Text(
            line.removePrefix("### "),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
        )
        line.startsWith("> ") -> Surface(
            shape = TileShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        ) {
            Text(
                line.removePrefix("> "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(12.dp),
            )
        }
        line.isBlank() -> Spacer(Modifier.height(6.dp))
        else -> Text(
            line,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
        )
    }
}
