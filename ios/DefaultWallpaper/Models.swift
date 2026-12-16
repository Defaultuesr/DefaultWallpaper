import Foundation
import SwiftUI

/// 壁纸数据模型（静态 + 动态统一抽象）
struct Wallpaper: Identifiable, Codable, Hashable {
    let id: String
    let type: String          // "static" / "dynamic"
    let title: String
    let copyright: String
    let date: String
    let market: String
    let source: String
    let thumb: String
    let full: String
    let remote: String
    let local: Bool

    var isDynamic: Bool { type == "dynamic" }

    /// Bundle 内资源 URL 或远程 URL
    func thumbURL() -> URL? {
        if local {
            let name = thumb.replacingOccurrences(of: "assets/", with: "")
            return Bundle.main.url(forResource: name, withExtension: nil)
        }
        return URL(string: thumb)
    }
    func fullURL() -> URL? {
        if local {
            let name = full.replacingOccurrences(of: "assets/", with: "")
            return Bundle.main.url(forResource: name, withExtension: nil)
        }
        return URL(string: full.isEmpty ? remote : full)
    }
}

/// 地区定义
struct Market: Identifiable, Hashable {
    let code: String
    let label: String
    let flag: String
    let desc: String
    var id: String { code }
}

let markets: [Market] = [
    Market(code: "zh-CN", label: "中国", flag: "🇨🇳", desc: "中文 · 中国大陆"),
    Market(code: "en-US", label: "美国", flag: "🇺🇸", desc: "English · United States"),
    Market(code: "ja-JP", label: "日本", flag: "🇯🇵", desc: "日本語 · 日本"),
    Market(code: "en-GB", label: "英国", flag: "🇬🇧", desc: "English · United Kingdom"),
    Market(code: "de-DE", label: "德国", flag: "🇩🇪", desc: "Deutsch · Deutschland"),
    Market(code: "fr-FR", label: "法国", flag: "🇫🇷", desc: "Français · France"),
]

/// 6 套种子配色
let seedColors: [Color] = [
    Color(hex: "#6750A4"), Color(hex: "#00639B"),
    Color(hex: "#5B5FC7"), Color(hex: "#3F6B5E"),
    Color(hex: "#9C4146"), Color(hex: "#7D5260"),
]

extension Color {
    init(hex: String) {
        let h = hex.trimmingCharacters(in: .alphanumerics.inverted)
        var v: UInt64 = 0
        Scanner(string: h).scanHexInt64(&v)
        self.init(
            red: Double((v >> 16) & 0xFF) / 255,
            green: Double((v >> 8) & 0xFF) / 255,
            blue: Double(v & 0xFF) / 255
        )
    }
}

/// 壁纸数据仓库
class WallpaperRepository {
    static let shared = WallpaperRepository()

    func builtIn() -> [Wallpaper] {
        guard let url = Bundle.main.url(forResource: "data/items", withExtension: "json"),
              let data = try? Data(contentsOf: url),
              let arr = try? JSONDecoder().decode([Wallpaper].self, from: data) else { return [] }
        return arr
    }

    func marketWallpapers() -> [Wallpaper] {
        guard let url = Bundle.main.url(forResource: "data/market_wallpapers", withExtension: "json"),
              let data = try? Data(contentsOf: url),
              let arr = try? JSONDecoder().decode([Wallpaper].self, from: data) else { return [] }
        return arr
    }

    func forMarket(_ market: String) -> [Wallpaper] {
        let builtIn = self.builtIn()
        let dynamics = builtIn.filter { $0.isDynamic }
        let marketItems = marketWallpapers().filter { $0.market == market }
        let statics = market == "zh-CN" ? builtIn.filter { !$0.isDynamic } : []
        return (statics + marketItems + dynamics)
    }

    /// Bing 在线刷新
    func refresh(_ market: String, completion: @escaping ([Wallpaper]) -> Void) {
        let urlStr = "https://www.bing.com/HPImageArchive.aspx?format=js&idx=0&n=7&mkt=\(market)"
        guard let url = URL(string: urlStr) else { completion([]); return }
        URLSession.shared.dataTask(with: url) { data, _, _ in
            guard let data = data,
                  let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
                  let images = json["images"] as? [[String: Any]] else { completion([]); return }
            let result = images.compactMap { img -> Wallpaper? in
                guard let ub = img["urlbase"] as? String else { return nil }
                let remote = "https://www.bing.com\(ub)_1920x1080.jpg"
                return Wallpaper(
                    id: "online_\(img["startdate"] as? String ?? "")_\(ub.hash)",
                    type: "static",
                    title: img["title"] as? String ?? "",
                    copyright: img["copyright"] as? String ?? "",
                    date: img["startdate"] as? String ?? "",
                    market: market, source: "Bing 在线",
                    thumb: "https://www.bing.com\(ub)_800x480.jpg",
                    full: remote, remote: remote, local: false
                )
            }
            completion(result)
        }.resume()
    }
}
