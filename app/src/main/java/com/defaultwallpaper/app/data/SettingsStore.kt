package com.defaultwallpaper.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ds by preferencesDataStore(name = "dw_settings")

/** 使用 DataStore 持久化所有用户偏好（原生实现） */
class SettingsStore(private val app: Context) {

    companion object {
        val SEED = intPreferencesKey("seed")
        val DARK = booleanPreferencesKey("dark")
        val MARKET = stringPreferencesKey("market")
        val FAVORITES = stringSetPreferencesKey("favorites")
        val FULLSCREEN = booleanPreferencesKey("fullscreen")
        val SLIDESHOW = booleanPreferencesKey("slideshow")
        val MY_WIDGETS = stringSetPreferencesKey("my_widgets")
    }

    val seed: Flow<Int> = app.ds.data.map { it[SEED] ?: 0 }
    val dark: Flow<Boolean> = app.ds.data.map { it[DARK] ?: false }
    val market: Flow<String> = app.ds.data.map { it[MARKET] ?: "zh-CN" }
    val favorites: Flow<Set<String>> = app.ds.data.map { it[FAVORITES] ?: emptySet() }
    val fullscreen: Flow<Boolean> = app.ds.data.map { it[FULLSCREEN] ?: false }
    val slideshow: Flow<Boolean> = app.ds.data.map { it[SLIDESHOW] ?: false }
    val myWidgets: Flow<Set<String>> = app.ds.data.map { it[MY_WIDGETS] ?: emptySet() }

    suspend fun setSeed(v: Int) = app.ds.edit { it[SEED] = v }
    suspend fun setDark(v: Boolean) = app.ds.edit { it[DARK] = v }
    suspend fun setMarket(v: String) = app.ds.edit { it[MARKET] = v }
    suspend fun setFullscreen(v: Boolean) = app.ds.edit { it[FULLSCREEN] = v }
    suspend fun setSlideshow(v: Boolean) = app.ds.edit { it[SLIDESHOW] = v }

    suspend fun toggleFavorite(id: String) = app.ds.edit { p ->
        val cur = p[FAVORITES] ?: emptySet()
        p[FAVORITES] = if (id in cur) cur - id else cur + id
    }

    suspend fun addWidget(id: String) = app.ds.edit { p ->
        p[MY_WIDGETS] = (p[MY_WIDGETS] ?: emptySet()) + id
    }

    suspend fun removeWidget(id: String) = app.ds.edit { p ->
        p[MY_WIDGETS] = (p[MY_WIDGETS] ?: emptySet()) - id
    }
}
