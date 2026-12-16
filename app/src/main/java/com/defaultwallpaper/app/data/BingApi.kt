package com.defaultwallpaper.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** Bing 每日壁纸 API（原生 OkHttp，直接访问，无 CORS 限制） */
object BingApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    data class BingImage(
        val urlbase: String,
        val title: String,
        val copyright: String,
        val startdate: String,
        val copyrightlink: String,
    )

    suspend fun fetch(market: String, n: Int = 7): List<BingImage> = withContext(Dispatchers.IO) {
        val url = "https://www.bing.com/HPImageArchive.aspx?format=js&idx=0&n=$n&mkt=$market"
        val req = Request.Builder().url(url).header("User-Agent", "Mozilla/5.0").build()
        val body = client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext emptyList()
            resp.body?.string().orEmpty()
        }
        val arr = JSONObject(body).optJSONArray("images") ?: return@withContext emptyList()
        (0 until arr.length()).mapNotNull { i ->
            val o = arr.getJSONObject(i)
            val ub = o.optString("urlbase", "")
            if (ub.isEmpty()) null else BingImage(
                urlbase = ub,
                title = o.optString("title", ""),
                copyright = o.optString("copyright", ""),
                startdate = o.optString("startdate", ""),
                copyrightlink = o.optString("copyrightlink", ""),
            )
        }
    }

    fun fullImageUrl(urlbase: String, resolution: String = "1920x1080") =
        "https://www.bing.com${urlbase}_$resolution.jpg"
}
