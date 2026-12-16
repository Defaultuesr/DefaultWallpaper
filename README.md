# DefaultWallpaper — 纯原生版（v2.0）

> **不使用 WebView / Capacitor**。Android 采用 Kotlin + Jetpack Compose（Material 3），iOS 采用 SwiftUI + WidgetKit，全部为原生组件构建。

## 架构

| 平台 | 技术栈 | 目录 | 可构建性 |
|---|---|---|---|
| **Android** | Kotlin · Jetpack Compose · Material 3 · Media3 · Glance · WorkManager | `app/` | ✅ 本环境可构建 APK |
| **iOS** | Swift · SwiftUI · AVKit · Photos · WidgetKit | `ios/` | ⚠️ 需 macOS + Xcode 编译签名 |

## Android 功能

- **每日壁纸**：OkHttp 直连 Bing API（无 CORS 限制）在线刷新，54+ 张内置壁纸离线兜底
- **静态 + 动态**：静态高清图 + 6 段视频动态壁纸（Media3 ExoPlayer 原生播放）
- **壁纸操作**：点击 → 全屏预览（原生 Window 全屏）→ 保存相册（MediaStore）/ 设为壁纸（WallpaperManager）/ 收藏 / 分享
- **地区切换**：中/美/日/英/德/法 六地区，切换真正加载对应壁纸
- **语音搜索**：Android SpeechRecognizer 语音输入
- **桌面小组件**：Jetpack Glance 原生小组件（小/中/大自适应），WorkManager 每日刷新
- **Material 3 Expressive**：动态取色、6 套种子配色、大圆角、弹簧按压动效、 expressive 排版
- **设置**：深色主题、主题配色、地区、自动轮播、沉浸式全屏、清除缓存、关于

## Android 构建

```bash
# 环境：JDK 17+、Android SDK 34、Gradle 8.2.1
echo "sdk.dir=/your/android-sdk" > local.properties
./gradlew assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

## iOS 构建

见 [`ios/README.md`](ios/README.md)。源码完整，需在 macOS + Xcode 中打开并签名。

## 数据资源

- `app/src/main/assets/data/items.json` — 内置壁纸（15 条）
- `app/src/main/assets/data/market_wallpapers.json` — 多地区壁纸（54 条）
- `app/src/main/assets/thumbs|markets|videos` — 图片与视频资源

iOS 侧资源在 `ios/DefaultWallpaper/` 下同名复制。
