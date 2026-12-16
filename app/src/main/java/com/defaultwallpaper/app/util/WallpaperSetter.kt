package com.defaultwallpaper.app.util

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import com.defaultwallpaper.app.data.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 原生“设为壁纸”：通过 WallpaperManager 设置系统桌面壁纸 */
object WallpaperSetter {
    suspend fun set(ctx: Context, w: Wallpaper): Boolean = withContext(Dispatchers.IO) {
        try {
            val bitmap = Downloader.bitmap(ctx, w) ?: return@withContext false
            val manager = WallpaperManager.getInstance(ctx)
            manager.setBitmap(bitmap)
            true
        } catch (e: Exception) { false }
    }
}
