package com.defaultwallpaper.app.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.defaultwallpaper.app.MainActivity
import com.defaultwallpaper.app.R

/** 原生桌面小组件 —— Jetpack Glance 实现 */
class DailyWallpaperWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val data by WidgetDataStore.data(context).collectAsState(
                initial = WidgetDataStore.Data("每日壁纸", "点击浏览今日精选", "", "", false)
            )
            WidgetContent(context, data)
        }
    }

    @Composable
    private fun WidgetContent(context: Context, data: WidgetDataStore.Data) {
        val bitmap = WidgetImageCache.get(context, data.image)
        val openIntent = actionStartActivity(Intent(context, MainActivity::class.java))
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .clickable(openIntent)
                .background(R.drawable.widget_bg),
            contentAlignment = Alignment.BottomStart,
        ) {
            if (bitmap != null) {
                Image(
                    provider = ImageProvider(bitmap),
                    contentDescription = data.title,
                    modifier = GlanceModifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            } else {
                Box(modifier = GlanceModifier.fillMaxSize().background(R.drawable.widget_gradient)) {}
            }
            Column(
                modifier = GlanceModifier.fillMaxWidth().padding(12.dp),
            ) {
                Text(
                    text = "每日壁纸",
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 11.sp, fontWeight = FontWeight.Medium),
                )
                Spacer(GlanceModifier.height(2.dp))
                Text(
                    text = data.title,
                    style = TextStyle(color = ColorProvider(Color.White), fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
                Text(
                    text = data.copyright,
                    style = TextStyle(color = ColorProvider(Color(0xE6FFFFFF.toInt())), fontSize = 9.sp),
                    maxLines = 1,
                )
            }
        }
    }
}

class DailyWallpaperWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = DailyWallpaperWidget()
}
