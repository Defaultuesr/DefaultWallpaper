package com.defaultwallpaper.app.ui

import android.app.Activity
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.defaultwallpaper.app.MainViewModel
import com.defaultwallpaper.app.data.Wallpaper
import com.defaultwallpaper.app.ui.components.VideoPlayer
import com.defaultwallpaper.app.util.Downloader
import com.defaultwallpaper.app.util.WallpaperSetter
import kotlinx.coroutines.launch

/** 壁纸详情/全屏预览页 —— 原生全屏 + 底部操作面板 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    w: Wallpaper,
    vm: MainViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val favorites by vm.favorites.collectAsState()
    val favorite = w.id in favorites

    // 进入全屏（隐藏状态栏）—— 原生 Window 标志
    LaunchedEffect(Unit) {
        val activity = context as? Activity ?: return@LaunchedEffect
        activity.window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
    }
    DisposableEffect(Unit) {
        onDispose {
            val activity = context as? Activity ?: return@onDispose
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }
    }

    var showSheet by remember { mutableStateOf(true) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { showSheet = !showSheet },
    ) {
        // 全屏内容
        if (w.isDynamic) {
            VideoPlayer(uri = w.fullUrl(), modifier = Modifier.fillMaxSize())
        } else {
            AsyncImage(
                model = w.fullUrl(),
                contentDescription = w.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // 顶部返回栏
        AnimatedVisibility(
            visible = showSheet,
            enter = slideInVertically(initialOffsetY = { -it }),
            exit = slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier.align(Alignment.TopStart),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回", tint = Color.White)
                }
                Text(w.title, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        // 底部操作面板
        AnimatedVisibility(
            visible = showSheet,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(w.title, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        w.copyright,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        ActionItem(Icons.Filled.Favorite, if (favorite) "已收藏" else "收藏", if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) {
                            vm.toggleFavorite(w.id)
                        }
                        ActionItem(Icons.Filled.Download, "下载", MaterialTheme.colorScheme.onSurface) {
                            scope.launch {
                                val uri = Downloader.download(context, w)
                                vm.showToast(if (uri != null) "已保存到相册" else "下载失败，请重试")
                            }
                        }
                        ActionItem(Icons.Filled.Wallpaper, "设为壁纸", MaterialTheme.colorScheme.onSurface) {
                            scope.launch {
                                val ok = WallpaperSetter.set(context, w)
                                vm.showToast(if (ok) "壁纸已设置" else "动态壁纸暂不支持直接设置")
                            }
                        }
                        ActionItem(Icons.Filled.Share, "分享", MaterialTheme.colorScheme.onSurface) {
                            vm.showToast("分享功能开发中")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onClick() }) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(56.dp),
        ) {
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Icon(icon, label, tint = tint, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}
