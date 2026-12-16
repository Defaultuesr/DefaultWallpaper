package com.defaultwallpaper.app.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** 壁纸数据仓库：读取内置 assets 数据 + 在线 Bing 刷新 */
class WallpaperRepository(private val app: Context) {

    /** 去除 web 版遗留的 "assets/" 前缀，映射到 android_asset 根 */
    private fun assetPath(p: String): String = p.removePrefix("assets/")

    private fun readAsset(name: String): String =
        app.assets.open(name).bufferedReader().use { it.readText() }

    private fun parseItems(json: String): List<Wallpaper> {
        val arr = JSONArray(json)
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val type = if (o.optString("type") == "dynamic") Wallpaper.Type.DYNAMIC else Wallpaper.Type.STATIC
            val local = o.optBoolean("local", true)
            val thumb = o.optString("thumb", "")
            val full = o.optString("full", thumb)
            Wallpaper(
                id = o.optString("id", "w$i"),
                type = type,
                title = o.optString("title", ""),
                copyright = o.optString("copyright", ""),
                date = o.optString("date", ""),
                market = o.optString("market", "global"),
                source = o.optString("source", "Bing"),
                thumb = assetPath(thumb),
                full = assetPath(full),
                remote = o.optString("remote", ""),
                urlbase = o.optString("urlbase", ""),
                local = local,
            )
        }
    }

    /** 内置静态壁纸 + 动态壁纸（默认集合） */
    suspend fun builtIn(): List<Wallpaper> = withContext(Dispatchers.IO) {
        parseItems(readAsset("data/items.json"))
    }

    /** 全部多地区壁纸（54 张本地缩略图） */
    suspend fun marketWallpapers(): List<Wallpaper> = withContext(Dispatchers.IO) {
        parseItems(readAsset("data/market_wallpapers.json"))
    }

    /** 按地区组合：该地区壁纸 + 全部动态壁纸 */
    suspend fun forMarket(market: String): List<Wallpaper> = withContext(Dispatchers.IO) {
        val builtIn = builtIn()
        val dynamics = builtIn.filter { it.isDynamic }
        val marketItems = marketWallpapers().filter { it.market == market }
        // zh-CN 额外并入内置静态壁纸（高清大图更清晰）
        val statics = if (market == "zh-CN") builtIn.filter { !it.isDynamic } else emptyList()
        (statics + marketItems + dynamics).distinctBy { it.id }
    }

    /** 在线刷新：把 Bing 最新壁纸转为 Wallpaper（远程 URL） */
    suspend fun refresh(market: String): List<Wallpaper> = withContext(Dispatchers.IO) {
        BingApi.fetch(market).map { img ->
            Wallpaper(
                id = "online_${img.startdate}_${img.urlbase.hashCode()}",
                type = Wallpaper.Type.STATIC,
                title = img.title,
                copyright = img.copyright,
                date = img.startdate,
                market = market,
                source = "Bing 在线",
                thumb = BingApi.fullImageUrl(img.urlbase, "800x480"),
                full = BingApi.fullImageUrl(img.urlbase, "1920x1080"),
                remote = BingApi.fullImageUrl(img.urlbase, "1920x1080"),
                urlbase = img.urlbase,
                local = false,
            )
        }
    }
}
