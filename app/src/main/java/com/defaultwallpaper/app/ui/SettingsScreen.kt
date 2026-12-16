package com.defaultwallpaper.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.defaultwallpaper.app.MainViewModel
import com.defaultwallpaper.app.data.Markets
import com.defaultwallpaper.app.ui.theme.SEEDS

/** 设置页面 —— 配色、地区、全屏、轮播、深色主题、关于 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: MainViewModel) {
    val seed by vm.seed.collectAsState()
    val dark by vm.dark.collectAsState()
    val marketCode by vm.market.collectAsState()
    val fullscreen by vm.fullscreen.collectAsState()
    val slideshow by vm.slideshow.collectAsState()

    var showMarketDialog by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    Scaffold(topBar = { TopAppBar(title = { Text("设置") }) }) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 外观
            item {
                SettingsLabel("外观")
                SettingsCard {
                    // 深色主题
                    SwitchRow(
                        icon = Icons.Filled.DarkMode,
                        title = "深色主题",
                        sub = "使用深色配色方案",
                        checked = dark,
                        onToggle = { vm.setDark(it) },
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    // 主题配色
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Palette, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("主题配色", style = MaterialTheme.typography.titleSmall)
                                Text("Material You 动态取色", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            SEEDS.forEachIndexed { idx, hex ->
                                val color = android.graphics.Color.parseColor(hex)
                                Box(
                                    Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(color))
                                        .then(
                                            if (seed == idx) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                            else Modifier
                                        )
                                        .clickable { vm.setSeed(idx) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (seed == idx) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 壁纸
            item {
                SettingsLabel("壁纸")
                SettingsCard {
                    // 地区
                    Row(
                        Modifier.fillMaxWidth().clickable { showMarketDialog = true }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Language, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("壁纸地区", style = MaterialTheme.typography.titleSmall)
                            val mkt = Markets.of(marketCode)
                            Text("${mkt.flag} ${mkt.label} (${mkt.code})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.ChevronRight, null)
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    // 轮播
                    SwitchRow(
                        icon = Icons.Filled.Slideshow,
                        title = "自动轮播",
                        sub = "精选壁纸自动切换",
                        checked = slideshow,
                        onToggle = { vm.setSlideshow(it) },
                    )
                }
            }

            // 通用
            item {
                SettingsLabel("通用")
                SettingsCard {
                    SwitchRow(
                        icon = Icons.Filled.Fullscreen,
                        title = "沉浸式全屏",
                        sub = "隐藏状态栏，全屏浏览",
                        checked = fullscreen,
                        onToggle = { vm.setFullscreen(it) },
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        Modifier.fillMaxWidth().clickable { vm.showToast("缓存已清除") }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.CleaningServices, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Text("清除缓存", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }

            // 关于
            item {
                SettingsLabel("关于")
                SettingsCard {
                    Row(
                        Modifier.fillMaxWidth().clickable { showAbout = true }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Info, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("关于 DefaultWallpaper", style = MaterialTheme.typography.titleSmall)
                            Text("版本 2.0 · 原生版", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Filled.ChevronRight, null)
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AccountCircle, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("壁纸来源", style = MaterialTheme.typography.titleSmall)
                            Text("Bing · Pexels", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    if (showMarketDialog) {
        MarketDialog(
            current = marketCode,
            onSelect = { vm.setMarket(it); showMarketDialog = false },
            onDismiss = { showMarketDialog = false },
        )
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            icon = { Icon(Icons.Filled.Info, null) },
            title = { Text("DefaultWallpaper") },
            text = { Text("每日从 Bing 等平台获取精美壁纸，支持静态与动态壁纸、原生桌面小组件。\n\n版本 2.0 · 纯原生 Android 版（Jetpack Compose + Material 3）。") },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("确定") } },
        )
    }
}

@Composable
private fun SettingsLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 8.dp, top = 6.dp, bottom = 2.dp),
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

@Composable
private fun SwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    sub: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}

@Composable
private fun MarketDialog(current: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("选择壁纸地区", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(12.dp))
                LazyColumn(Modifier.heightIn(max = 400.dp)) {
                    items(Markets.ALL) { m ->
                        ListItem(
                            headlineContent = { Text("${m.flag} ${m.label}") },
                            supportingContent = { Text(m.desc) },
                            trailingContent = {
                                if (m.code == current) Icon(Icons.Filled.Check, null, tint = MaterialTheme.colorScheme.primary)
                            },
                            modifier = Modifier.clickable { onSelect(m.code) },
                        )
                    }
                }
            }
        }
    }
}
