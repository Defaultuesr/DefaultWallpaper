package com.defaultwallpaper.app.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import com.defaultwallpaper.app.data.Wallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** 原生壁纸下载：MediaStore 写入公共 Pictures/Movies 目录，兼容 Android 10+ 分区存储 */
object Downloader {

    /** 下载壁纸到系统相册，返回保存后的 Uri（成功）/ null（失败） */
    suspend fun download(ctx: Context, w: Wallpaper): Uri? = withContext(Dispatchers.IO) {
        try {
            if (w.isDynamic) {
                val bytes = if (w.local) ctx.assets.open(w.full).readBytes()
                else fetchBytes(w.remote) ?: return@withContext null
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, "DW_${w.id}.mp4")
                    put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Movies/DefaultWallpaper")
                }
                val uri = ctx.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext null
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                uri
            } else {
                val bitmap: Bitmap? = if (w.local) {
                    loadBitmap(ctx, "file:///android_asset/${w.full}")
                } else {
                    loadBitmap(ctx, w.remote.ifEmpty { w.full })
                }
                if (bitmap == null) return@withContext null
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "DW_${w.id}.jpg")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/DefaultWallpaper")
                }
                val uri = ctx.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return@withContext null
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                }
                uri
            }
        } catch (e: Exception) { null }
    }

    /** 读取壁纸 bitmap（用于“设为壁纸”） */
    suspend fun bitmap(ctx: Context, w: Wallpaper): Bitmap? = withContext(Dispatchers.IO) {
        if (w.isDynamic) return@withContext null
        try {
            if (w.local) loadBitmap(ctx, "file:///android_asset/${w.full}")
            else loadBitmap(ctx, w.remote.ifEmpty { w.full })
        } catch (e: Exception) { null }
    }

    private suspend fun loadBitmap(ctx: Context, url: String): Bitmap? {
        val req = ImageRequest.Builder(ctx).data(url).build()
        val result = ctx.imageLoader.execute(req)
        return if (result is coil.request.SuccessResult) result.drawable.toBitmap() else null
    }

    private fun fetchBytes(url: String): ByteArray? = try {
        val client = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).build()
        val req = Request.Builder().url(url).header("User-Agent", "Mozilla/5.0").build()
        client.newCall(req).execute().use { it.body?.bytes() }
    } catch (e: Exception) { null }
}
