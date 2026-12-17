package com.defaultwallpaper.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.defaultwallpaper.app.data.Wallpaper

/** 壁纸网格卡片 —— 照片 App 风格：方形缩略图 + 动态角标 + 收藏心形 */
@Composable
fun WallpaperCard(
    w: Wallpaper,
    favorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable { onClick() },
    ) {
        AsyncImage(
            model = w.thumbUrl(),
            contentDescription = w.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // 动态壁纸角标
        if (w.isDynamic) {
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.padding(8.dp).align(Alignment.BottomStart),
            ) {
                Row(
                    Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Icon(
                        Icons.Filled.PlayArrow, null,
                        Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        "动态",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
        // 收藏按钮
        IconButton(
            onClick = onFavorite,
            modifier = Modifier
                .padding(4.dp)
                .align(Alignment.TopEnd)
                .size(36.dp),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
            ),
        ) {
            Icon(
                Icons.Filled.Favorite,
                contentDescription = "收藏",
                tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp),
            )
        }
        // 底部标题遮罩
        Box(
            Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .heightIn(max = 40.dp),
        )
        Text(
            w.title,
            style = MaterialTheme.typography.labelSmall,
            color = androidx.compose.ui.graphics.Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .fillMaxWidth(),
        )
    }
}
