package com.defaultwallpaper.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import android.graphics.Color as AndroidColor

/** 从种子 hex 提取色相 [0,360] */
private fun hueOf(hex: String): Float {
    val c = AndroidColor.parseColor(hex)
    val hsv = FloatArray(3)
    AndroidColor.RGBToHSV(
        AndroidColor.red(c), AndroidColor.green(c), AndroidColor.blue(c), hsv
    )
    return hsv[0]
}

private fun tone(h: Float, s: Float, l: Float) = Color.hsl(h, s, l)

/** 基于种子色相生成浅色 M3 配色（Material You 风格） */
fun lightSchemeFor(seedIndex: Int): ColorScheme {
    val h = hueOf(SEEDS[seedIndex % SEEDS.size])
    return lightColorScheme(
        primary = tone(h, 0.45f, 0.40f),
        onPrimary = tone(h, 0.10f, 0.98f),
        primaryContainer = tone(h, 0.55f, 0.90f),
        onPrimaryContainer = tone(h, 0.40f, 0.18f),
        secondary = tone(h + 20, 0.18f, 0.42f),
        onSecondary = tone(h + 20, 0.08f, 0.98f),
        secondaryContainer = tone(h + 20, 0.30f, 0.90f),
        onSecondaryContainer = tone(h + 20, 0.18f, 0.20f),
        tertiary = tone(h + 65, 0.32f, 0.45f),
        onTertiary = tone(h + 65, 0.08f, 0.98f),
        tertiaryContainer = tone(h + 65, 0.40f, 0.91f),
        onTertiaryContainer = tone(h + 65, 0.25f, 0.20f),
        error = tone(6f, 0.70f, 0.45f),
        onError = tone(6f, 0.10f, 0.98f),
        errorContainer = tone(6f, 0.80f, 0.93f),
        onErrorContainer = tone(6f, 0.50f, 0.18f),
        background = tone(h, 0.06f, 0.98f),
        onBackground = tone(h, 0.10f, 0.12f),
        surface = tone(h, 0.06f, 0.98f),
        onSurface = tone(h, 0.10f, 0.12f),
        surfaceVariant = tone(h, 0.10f, 0.92f),
        onSurfaceVariant = tone(h, 0.10f, 0.32f),
        outline = tone(h, 0.08f, 0.55f),
        outlineVariant = tone(h, 0.08f, 0.82f),
        inverseSurface = tone(h, 0.08f, 0.18f),
        inverseOnSurface = tone(h, 0.06f, 0.95f),
        inversePrimary = tone(h, 0.45f, 0.80f),
    )
}

/** 基于种子色相生成深色 M3 配色 */
fun darkSchemeFor(seedIndex: Int): ColorScheme {
    val h = hueOf(SEEDS[seedIndex % SEEDS.size])
    return darkColorScheme(
        primary = tone(h, 0.55f, 0.80f),
        onPrimary = tone(h, 0.45f, 0.16f),
        primaryContainer = tone(h, 0.45f, 0.28f),
        onPrimaryContainer = tone(h, 0.40f, 0.90f),
        secondary = tone(h + 20, 0.22f, 0.80f),
        onSecondary = tone(h + 20, 0.18f, 0.16f),
        secondaryContainer = tone(h + 20, 0.20f, 0.28f),
        onSecondaryContainer = tone(h + 20, 0.18f, 0.90f),
        tertiary = tone(h + 65, 0.35f, 0.82f),
        onTertiary = tone(h + 65, 0.30f, 0.16f),
        tertiaryContainer = tone(h + 65, 0.32f, 0.30f),
        onTertiaryContainer = tone(h + 65, 0.28f, 0.92f),
        error = tone(6f, 0.75f, 0.78f),
        onError = tone(6f, 0.55f, 0.18f),
        errorContainer = tone(6f, 0.60f, 0.30f),
        onErrorContainer = tone(6f, 0.50f, 0.90f),
        background = tone(h, 0.06f, 0.09f),
        onBackground = tone(h, 0.06f, 0.90f),
        surface = tone(h, 0.06f, 0.10f),
        onSurface = tone(h, 0.06f, 0.90f),
        surfaceVariant = tone(h, 0.08f, 0.18f),
        onSurfaceVariant = tone(h, 0.10f, 0.75f),
        outline = tone(h, 0.08f, 0.50f),
        outlineVariant = tone(h, 0.08f, 0.30f),
        inverseSurface = tone(h, 0.06f, 0.90f),
        inverseOnSurface = tone(h, 0.06f, 0.12f),
        inversePrimary = tone(h, 0.55f, 0.45f),
    )
}
