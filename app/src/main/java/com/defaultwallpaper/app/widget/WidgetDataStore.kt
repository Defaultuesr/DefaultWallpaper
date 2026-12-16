package com.defaultwallpaper.app.widget

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.defaultwallpaper.app.data.Wallpaper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.widgetDs by preferencesDataStore(name = "dw_widget")

object WidgetDataStore {
    private val KEY_TITLE = stringPreferencesKey("w_title")
    private val KEY_COPYRIGHT = stringPreferencesKey("w_copyright")
    private val KEY_IMAGE = stringPreferencesKey("w_image")
    private val KEY_ID = stringPreferencesKey("w_id")
    private val KEY_DYNAMIC = stringPreferencesKey("w_dynamic")

    data class Data(val title: String, val copyright: String, val image: String, val id: String, val dynamic: Boolean)

    suspend fun save(ctx: Context, w: Wallpaper) {
        ctx.widgetDs.edit { p ->
            p[KEY_TITLE] = w.title
            p[KEY_COPYRIGHT] = w.copyright
            // 小组件用远程 URL（AppWidget 无法直接读应用私有 assets，远程图由 Glance 加载）
            p[KEY_IMAGE] = w.remote.ifEmpty { w.thumbUrl() }
            p[KEY_ID] = w.id
            p[KEY_DYNAMIC] = w.isDynamic.toString()
        }
    }

    fun data(ctx: Context): Flow<Data> = ctx.widgetDs.data.map { p: Preferences ->
        Data(
            title = p[KEY_TITLE] ?: "每日壁纸",
            copyright = p[KEY_COPYRIGHT] ?: "点击浏览今日精选",
            image = p[KEY_IMAGE] ?: "",
            id = p[KEY_ID] ?: "",
            dynamic = p[KEY_DYNAMIC]?.toBoolean() ?: false,
        )
    }
}
