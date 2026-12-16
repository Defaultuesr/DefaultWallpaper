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
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.defaultwallpaper.app.MainViewModel
import com.defaultwallpaper.app.data.Wallpaper
import com.defaultwallpaper.app.ui.components.WallpaperCard
import com.defaultwallpaper.app.ui.components.VideoPlayer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    vm: MainViewModel,
    onWallpaperClick: (Wallpaper) -> Unit,
) {
    val context = LocalContext.current
    val visible by vm.visible.collectAsState()
    val all by vm.all.collectAsState()
    val filter by vm.filter.collectAsState()
    val query by vm.query.collectAsState()
    val favorites by vm.favorites.collectAsState()
    val loading by vm.loading.collectAsState()
    val marketCode by vm.market.collectAsState()

    var searchOpen by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()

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

    val hero = all.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("DefaultWallpaper", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "每日精选 · ${com.defaultwallpaper.app.data.Markets.of(marketCode).label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    // 刷新
                    IconButton(onClick = { vm.refreshFromBing() }) {
                        Icon(Icons.Filled.Refresh, "刷新")
                    }
                    // 语音搜索
                    IconButton(onClick = {
                        if (context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        ) startSpeech(context, speechLauncher)
                        else requestPerm.launch(Manifest.permission.RECORD_AUDIO)
                    }) {
                        Icon(Icons.Filled.Mic, "语音搜索")
                    }
                    // 搜索展开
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
                    placeholder = { Text("搜索壁纸、自然、城市…") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) IconButton(onClick = { vm.setQuery("") }) {
                            Icon(Icons.Filled.Close, "清除")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            if (loading && all.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                Column(Modifier.weight(1f)) {
                    // Hero 今日精选
                    if (query.isBlank() && filter == MainViewModel.Filter.ALL && hero != null) {
                        HeroCard(hero!!, onClick = { onWallpaperClick(hero!!) })
                    }

                    // 筛选 chips
                    Row(
                        Modifier.horizontalScroll(scroll).padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilterChip("全部", filter == MainViewModel.Filter.ALL) { vm.setFilter(MainViewModel.Filter.ALL) }
                        FilterChip("静态", filter == MainViewModel.Filter.STATIC) { vm.setFilter(MainViewModel.Filter.STATIC) }
                        FilterChip("动态", filter == MainViewModel.Filter.DYNAMIC) { vm.setFilter(MainViewModel.Filter.DYNAMIC) }
                        FilterChip("收藏", filter == MainViewModel.Filter.FAVORITE) { vm.setFilter(MainViewModel.Filter.FAVORITE) }
                    }

                    // 结果数
                    Text(
                        "${visible.size} 张壁纸" + if (query.isNotBlank()) " · 搜索「$query」" else "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    )

                    // 瀑布流网格
                    LazyVerticalStaggeredGrid(
                        columns = StaggeredGridCells.Fixed(2),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalItemSpacing = 10.dp,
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
}

@Composable
private fun HeroCard(w: Wallpaper, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(28.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(200.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp),
    ) {
        Box(Modifier.fillMaxSize()) {
            AsyncImage(
                model = w.thumbUrl(),
                contentDescription = w.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f)),
                        startY = 80f,
                    )
                )
            )
            Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(50),
                modifier = Modifier.padding(14.dp).align(Alignment.TopStart),
            ) {
                Text(
                    "今日精选",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Text(w.title, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    w.copyright,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) ({ Icon(Icons.Filled.Check, null, Modifier.size(16.dp)) }) else null,
        shape = RoundedCornerShape(20.dp),
    )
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
