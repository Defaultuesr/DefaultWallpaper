package com.defaultwallpaper.app.data

/** 壁纸数据模型 —— 静态壁纸与动态（视频）壁纸统一抽象 */
data class Wallpaper(
    val id: String,
    val type: Type,
    val title: String,
    val copyright: String,
    val date: String,
    val market: String,
    val source: String,
    /** 应用内 assets 相对路径 或 远程 http(s) URL */
    val thumb: String,
    val full: String,
    val remote: String,
    val urlbase: String = "",
    val local: Boolean = true,
) {
    enum class Type { STATIC, DYNAMIC }

    val isDynamic get() = type == Type.DYNAMIC

    fun thumbUrl(): String = if (local) "file:///android_asset/$thumb" else thumb
    fun fullUrl(): String = if (local) "file:///android_asset/$full" else full
}

/** 地区定义 */
data class Market(val code: String, val label: String, val flag: String, val desc: String)

object Markets {
    val ALL = listOf(
        Market("zh-CN", "中国", "🇨🇳", "中文 · 中国大陆"),
        Market("en-US", "美国", "🇺🇸", "English · United States"),
        Market("ja-JP", "日本", "🇯🇵", "日本語 · 日本"),
        Market("en-GB", "英国", "🇬🇧", "English · United Kingdom"),
        Market("de-DE", "德国", "🇩🇪", "Deutsch · Deutschland"),
        Market("fr-FR", "法国", "🇫🇷", "Français · France"),
    )
    fun of(code: String) = ALL.find { it.code == code } ?: ALL[0]
}
