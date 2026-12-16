package com.defaultwallpaper.app.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import com.defaultwallpaper.app.data.Wallpaper

/** 小组件数据同步 —— 保存当前壁纸并触发桌面小组件刷新 */
object WidgetUpdater {
    suspend fun sync(context: Context, w: Wallpaper) {
        WidgetDataStore.save(context, w)
        try {
            DailyWallpaperWidget().updateAll(context)
        } catch (e: Exception) { }
    }
}
