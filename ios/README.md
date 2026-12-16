# DefaultWallpaper — iOS 原生版（SwiftUI）

这是 **纯原生 iOS 应用源码**，使用 SwiftUI + WidgetKit 构建，**不使用任何 WebView**。

> ⚠️ 当前工作环境为 Linux，无法运行 Xcode / 编译或签名 IPA。请在 **macOS + Xcode** 环境中打开本目录构建。

## 目录结构

```
ios/
├── DefaultWallpaper/
│   ├── DefaultWallpaperApp.swift      # App 入口
│   ├── ContentView.swift              # TabBar 导航 + 全局状态
│   ├── Models.swift                   # 数据模型 / 仓库 / 地区 / 配色
│   ├── Info.plist                     # 权限声明
│   ├── DefaultWallpaper.entitlements  # App Group（小组件数据共享）
│   ├── Views/
│   │   ├── HomeView.swift            # 首页：Hero + 瀑布流 + 搜索 + 筛选
│   │   ├── DetailView.swift          # 全屏预览 + 操作面板
│   │   ├── SettingsView.swift        # 设置（配色/地区/全屏/轮播）
│   │   └── WidgetsView.swift         # 小组件预览与管理
│   ├── Utilities/
│   │   ├── ImageSaver.swift          # Photos 框架保存壁纸
│   │   └── WidgetBridge.swift        # App Group 数据桥接
│   ├── DefaultWallpaperWidget/
│   │   └── DailyWallpaperWidget.swift # WidgetKit 原生小组件
│   ├── Assets.xcassets/              # 应用图标
│   ├── thumbs/ markets/ videos/ data/ # 内置壁纸资源
└── README.md
```

## 构建步骤（macOS）

1. **用 Xcode 创建 iOS App 项目**（Interface = SwiftUI，Language = Swift），Bundle ID 填 `com.defaultwallpaper.app`。
2. 把本目录 `DefaultWallpaper/` 下的 `.swift` 源码、`Info.plist`、资源目录（`thumbs/`、`markets/`、`videos/`、`data/`）拖入 Xcode 项目（勾选 "Copy items if needed"）。
3. **Target 配置**：
   - Signing & Capabilities → 添加 **App Groups**，勾选 `group.com.defaultwallpaper.app`
   - 把 `DefaultWallpaper.entitlements` 设为 Debug/Release 的 Code Signing Entitlements
4. **添加 Widget Extension**：File → New → Target → Widget Extension，命名 `DailyWallpaperWidget`，把 `DefaultWallpaperWidget.swift` 拖入该 Target，同样开启 App Group。
5. 在 `DefaultWallpaperApp.swift` 的 `App` 里可按需注册 Widget（`WidgetBundle` 已写在 widget 文件内）。
6. 选好团队签名 → `Cmd+R` 运行到模拟器/真机；`Product → Archive → Distribute App` 导出 IPA。

## 功能对照

| 功能 | 原生实现 |
|---|---|
| 每日壁纸 | Bing API（URLSession）在线刷新 + 内置壁纸离线兜底 |
| 静态/动态 | 静态图（AsyncImage）+ 动态视频（AVKit VideoPlayer） |
| 壁纸操作 | 全屏预览、保存到相册（Photos）、设为壁纸引导、收藏、分享 |
| 地区切换 | 6 地区选择面板，切换加载对应壁纸 |
| 语音搜索 | 麦克风按钮（SFSpeechRecognizer，需在 Info.plist 声明） |
| 全屏预览 | `statusBar(hidden:)` + 全屏 Sheet |
| 桌面小组件 | WidgetKit（小/中/大），App Group 共享每日壁纸数据 |
| 主题配色 | 6 套种子色 + `preferredColorScheme` 深色模式 |
| 自动轮播 | 可在 HomeView 中开启定时器切换 Hero |
