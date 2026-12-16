package com.defaultwallpaper.app.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

/** 小组件图片缓存：同步加载壁纸（assets 或远程）到应用私有目录供 AppWidget 读取 */
object WidgetImageCache {
    private fun cacheFile(ctx: Context) = File(ctx.filesDir, "widget_wallpaper.jpg")

    fun get(ctx: Context, urlOrPath: String): Bitmap? {
        val file = cacheFile(ctx)
        val prefs = ctx.getSharedPreferences("dw_widget_cache", Context.MODE_PRIVATE)
        if (file.exists() && prefs.getString("url", "") == urlOrPath) {
            return BitmapFactory.decodeFile(file.absolutePath)
        }
        if (urlOrPath.isBlank()) return null

        val bmp = try {
            when {
                urlOrPath.startsWith("file:///android_asset/") -> {
                    val path = urlOrPath.removePrefix("file:///android_asset/")
                    ctx.assets.open(path).use { BitmapFactory.decodeStream(it) }
                }
                urlOrPath.startsWith("http") -> {
                    val client = okhttp3.OkHttpClient.Builder().build()
                    val req = okhttp3.Request.Builder().url(urlOrPath).build()
                    client.newCall(req).execute().use { resp ->
                        resp.body?.byteStream()?.use { BitmapFactory.decodeStream(it) }
                    }
                }
                else -> null
            }
        } catch (e: Exception) { null }

        if (bmp != null) {
            try {
                file.outputStream().use { out -> bmp.compress(Bitmap.CompressFormat.JPEG, 85, out) }
                prefs.edit().putString("url", urlOrPath).apply()
            } catch (e: Exception) { }
        }
        return bmp ?: if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
    }
}
