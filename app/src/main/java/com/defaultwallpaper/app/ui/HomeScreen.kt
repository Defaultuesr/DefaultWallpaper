package com.defaultwallpaper.app.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.defaultwallpaper.app.MainViewModel
import com.defaultwallpaper.app.data.Wallpaper
import com.defaultwallpaper.app.data.Markets
import com.defaultwallpaper.app.ui.components.WallpaperCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: MainViewModel,
    onWallpaperClick: (Wallpaper) -> Unit,
) {
    val context = LocalContext.current
    val visible by vm.visible.collectAsState()
    val filter by vm.filter.collectAsState()
    val query by vm.query.collectAsState()
    val favorites by vm.favorites.collectAsState()
    val loading by vm.loading.collectAsState()
    val marketCode by vm.market.collectAsState()

    var searchOpen by remember { mutableStateOf(false) }

    // 语音识别
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val texts = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            if (!texts.isNullOrEmpty()) vm.setQuery(texts[0])
        }
    }
    val requestPerm = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startSpeech(context, speechLauncher)
        else vm.showToast("需要麦克风权限才能语音搜索")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "壁纸",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    IconButton(onClick = { vm.refreshFromBing() }) {
                        Icon(Icons.Filled.Refresh, "刷新")
                    }
                    IconButton(onClick = {
                        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        ) startSpeech(context, speechLauncher)
                        else requestPerm.launch(Manifest.permission.RECORD_AUDIO)
                    }) {
                        Icon(Icons.Filled.Mic, "语音搜索")
                    }
                    IconButton(onClick = { searchOpen = !searchOpen }) {
                        Icon(if (searchOpen) Icons.Filled.Close else Icons.Filled.Search, "搜索")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            // 搜索栏
            AnimatedVisibility(visible = searchOpen, enter = fadeIn(), exit = fadeOut()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { vm.setQuery(it) },
                    placeholder = { Text("搜索壁纸") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = { vm.setQuery("") }) {
                            Icon(Icons.Filled.Close, "清除")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            // 分段筛选（原生 Material 3）
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                val items = listOf(
                    "全部" to MainViewModel.Filter.ALL,
                    "静态" to MainViewModel.Filter.STATIC,
                    "动态" to MainViewModel.Filter.DYNAMIC,
                    "收藏" to MainViewModel.Filter.FAVORITE,
                )
                items.forEachIndexed { index, (label, value) ->
                    SegmentedButton(
                        selected = filter == value,
                        onClick = { vm.setFilter(value) },
                        shape = SegmentedButtonDefaults.itemShape(index, items.size),
                    ) { Text(label) }
                }
            }

            // 地区 + 结果数
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${Markets.of(marketCode).label} · ${visible.size} 张",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (loading && visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                // 规整网格（照片 App 风格，非瀑布流）
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(visible, key = { it.id }) { w ->
                        WallpaperCard(
                            w = w,
                            favorite = w.id in favorites,
                            onClick = { onWallpaperClick(w) },
                            onFavorite = { vm.toggleFavorite(w.id) },
                        )
                    }
                }
            }
        }
    }
}

private fun startSpeech(
    context: android.content.Context,
    launcher: androidx.activity.result.ActivityResultLauncher<Intent>,
) {
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "说出要搜索的壁纸关键词")
    }
    try { launcher.launch(intent) } catch (e: Exception) { }
}
