package com.defaultwallpaper.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.defaultwallpaper.app.MainViewModel
import com.defaultwallpaper.app.data.Wallpaper

/** 小组件页面 —— 预览舞台 + 我的小组件 + 添加目录 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetsScreen(vm: MainViewModel) {
    val all by vm.all.collectAsState()
    val myWidgets by vm.myWidgets.collectAsState()
    val hero = all.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("小组件") })
        },
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 预览舞台
            item {
                Text("预览", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainer),
                ) {
                    if (hero != null) {
                        AsyncImage(
                            model = hero!!.thumbUrl(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            Modifier.fillMaxSize().background(
                                Brush.verticalGradient(listOf(Color.Black.copy(0.35f), Color.Black.copy(0.6f)))
                            )
                        )
                    }
                    Row(
                        Modifier.padding(20.dp).align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        // 小尺寸组件预览：时钟
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(0.5f),
                            modifier = Modifier.size(96.dp),
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Text("12:00", color = Color.White, style = MaterialTheme.typography.titleMedium)
                                Text("每日壁纸", color = Color.White.copy(0.8f), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        // 中尺寸组件预览：壁纸卡片
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(0.5f),
                            modifier = Modifier.size(150.dp),
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text("今日精选", color = Color.White, style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(8.dp))
                                if (hero != null) {
                                    AsyncImage(
                                        model = hero!!.thumbUrl(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(12.dp)),
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    hero?.title ?: "",
                                    color = Color.White.copy(0.9f),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // 说明
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.Info, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "长按桌面空白处 → 小组件 → 找到「每日壁纸」并添加到桌面。这是原生桌面小组件，会每天自动更新。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }

            // 我的小组件
            item {
                Spacer(Modifier.height(6.dp))
                Text("我的小组件 (${myWidgets.size})", style = MaterialTheme.typography.titleMedium)
            }
            if (myWidgets.isEmpty()) {
                item {
                    Text(
                        "还没有添加，从下方目录添加吧",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(myWidgets.toList()) { id ->
                    val w = all.find { it.id == id }
                    ListItem(
                        headlineContent = { Text(w?.title ?: id) },
                        supportingContent = { Text("每日更新 · ${w?.source ?: ""}") },
                        leadingContent = {
                            if (w != null) AsyncImage(model = w.thumbUrl(), null, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)), contentScale = ContentScale.Crop)
                            else Icon(Icons.Filled.Widgets, null)
                        },
                        trailingContent = {
                            IconButton(onClick = { vm.removeWidget(id) }) { Icon(Icons.Filled.Delete, "移除") }
                        },
                    )
                }
            }

            // 添加目录
            item {
                Spacer(Modifier.height(6.dp))
                Text("添加小组件", style = MaterialTheme.typography.titleMedium)
            }
            items(listOf("小 · 时钟壁纸", "中 · 今日精选", "大 · 壁纸画廊")) { name ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Widgets, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name, style = MaterialTheme.typography.titleSmall)
                            Text("每日自动更新的原生小组件", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(onClick = { vm.addWidget(name) }, shape = RoundedCornerShape(20.dp)) {
                            Text("添加")
                        }
                    }
                }
            }
        }
    }
}
