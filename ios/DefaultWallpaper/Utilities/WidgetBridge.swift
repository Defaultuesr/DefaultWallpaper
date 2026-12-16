import Foundation
import WidgetKit

/// 小组件数据桥接 —— 写入 App Group UserDefaults 供 WidgetKit 读取
class WidgetBridge {
    static let suite = "group.com.defaultwallpaper.app"

    func sync(_ wallpaper: Wallpaper) {
        guard let ud = UserDefaults(suiteName: WidgetBridge.suite) else { return }
        let data = try? JSONEncoder().encode(wallpaper)
        ud.set(data, forKey: "latest_wallpaper")
        WidgetCenter.shared.reloadAllTimelines()
    }

    static func syncLatest() {
        let w = WallpaperRepository.shared.forMarket(
            UserDefaults.standard.string(forKey: "market") ?? "zh-CN"
        ).first
        if let w = w { WidgetBridge().sync(w) }
    }
}
