package com.gamebodyguard.app.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import coil3.compose.AsyncImage
import com.gamebodyguard.app.ui.component.IosLargeTitle
import com.gamebodyguard.app.ui.model.AppFilter
import com.gamebodyguard.app.ui.model.AppItemUiModel
import com.gamebodyguard.app.ui.theme.IosBlue
import com.gamebodyguard.app.ui.theme.IosCard
import com.gamebodyguard.app.ui.theme.IosLabel
import com.gamebodyguard.app.ui.theme.IosMint
import com.gamebodyguard.app.ui.theme.IosOrange
import com.gamebodyguard.app.ui.theme.IosSecondary
import com.gamebodyguard.app.ui.theme.IosSeparator
import io.github.robinpcrd.cupertino.CupertinoSegmentedControl
import io.github.robinpcrd.cupertino.CupertinoSegmentedControlTab
import io.github.robinpcrd.cupertino.CupertinoSwitch

@OptIn(io.github.robinpcrd.cupertino.ExperimentalCupertinoApi::class)
@Composable
fun AppListScreen(
    apps: List<AppItemUiModel>,
    onToggleFreeze: (String, Boolean) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(AppFilter.ALL) }
    val filters = listOf(AppFilter.ALL, AppFilter.USER, AppFilter.SYSTEM, AppFilter.FROZEN)
    val labels = listOf("全部", "用户", "系统", "已冻结")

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

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item {
            Spacer(Modifier.height(18.dp))
            IosLargeTitle("应用", "选择需要冻结或保护的后台程序")
            Spacer(Modifier.height(16.dp))
        }
        item {
            TextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("搜索应用名称或包名", fontSize = 14.sp, color = IosSecondary) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = IosSecondary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = IosCard,
                    unfocusedContainerColor = IosCard,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = IosLabel,
                    unfocusedTextColor = IosLabel,
                    cursorColor = IosBlue,
                ),
            )
            Spacer(Modifier.height(12.dp))
        }
        item {
            CupertinoSegmentedControl(
                selectedTabIndex = filters.indexOf(filter),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                filters.forEachIndexed { index, target ->
                    CupertinoSegmentedControlTab(
                        onClick = { filter = target },
                        isSelected = target == filter,
                    ) {
                        Text(labels[index], fontSize = 12.sp, color = IosLabel, maxLines = 1)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .background(IosSeparator, RoundedCornerShape(16.dp)),
            ) {
                visible.forEachIndexed { index, app ->
                    if (index > 0) {
                        Spacer(Modifier.height(0.6.dp).background(IosSeparator).fillMaxWidth())
                    }
                    AppRow(app = app, onToggleFreeze = onToggleFreeze)
                }
            }
        }
    }
}

@Composable
private fun AppRow(
    app: AppItemUiModel,
    onToggleFreeze: (String, Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(IosCard)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(model = app.icon, contentDescription = null, modifier = Modifier.size(38.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                app.label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = IosLabel,
                maxLines = 1,
            )
            Text(app.packageName, fontSize = 11.sp, color = IosSecondary, maxLines = 1)
            if (app.isProtected) {
                Text("受保护 · 不可冻结", fontSize = 11.sp, color = IosMint)
            } else if (app.isFrozen) {
                Text("已冻结", fontSize = 11.sp, color = IosOrange)
            }
        }
        Spacer(Modifier.width(10.dp))
        CupertinoSwitch(
            checked = app.isFrozen,
            onCheckedChange = { onToggleFreeze(app.packageName, it) },
            enabled = !app.isProtected,
        )
    }
}
