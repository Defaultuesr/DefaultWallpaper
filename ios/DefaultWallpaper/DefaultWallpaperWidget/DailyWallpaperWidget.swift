import SwiftUI
import WidgetKit

/// iOS 原生桌面小组件 —— WidgetKit + SwiftUI
struct DailyWallpaperWidget: Widget {
    let kind = "DailyWallpaperWidget"

    var body: some WidgetConfiguration {
        StaticConfiguration(kind: kind, provider: Provider()) { entry in
            WidgetEntryView(entry: entry)
                .containerBackground(.fill.tertiary, for: .widget)
        }
        .configurationDisplayName("每日壁纸")
        .description("每天一张精美壁纸")
        .supportedFamilies([.systemSmall, .systemMedium, .systemLarge])
    }
}

struct Provider: TimelineProvider {
    func placeholder(in context: Context) -> Entry { Entry(date: .now, wallpaper: nil) }
    func getSnapshot(in context: Context, completion: @escaping (Entry) -> Void) { completion(Entry(date: .now, wallpaper: load())) }
    func getTimeline(in context: Context, completion: @escaping (Timeline<Entry>) -> Void) {
        let entry = Entry(date: .now, wallpaper: load())
        let next = Calendar.current.date(byAdding: .hour, value: 3, to: .now)!
        completion(Timeline(entries: [entry], policy: .after(next)))
    }
    private func load() -> Wallpaper? {
        guard let ud = UserDefaults(suiteName: WidgetBridge.suite),
              let data = ud.data(forKey: "latest_wallpaper"),
              let w = try? JSONDecoder().decode(Wallpaper.self, from: data) else { return nil }
        return w
    }
}

struct Entry: TimelineEntry {
    let date: Date
    let wallpaper: Wallpaper?
}

struct WidgetEntryView: View {
    let entry: Entry
    @Environment(\.widgetFamily) private var family

    var body: some View {
        ZStack(alignment: .bottomLeading) {
            if let w = entry.wallpaper, let url = w.thumbURL(),
               let data = try? Data(contentsOf: url), let ui = UIImage(data: data) {
                Image(uiImage: ui).resizable().scaledToFill()
            } else {
                LinearGradient(colors: [.purple, .indigo], startPoint: .topLeading, endPoint: .bottomTrailing)
            }
            LinearGradient(colors: [.clear, .black.opacity(0.7)], startPoint: .top, endPoint: .bottom)
            VStack(alignment: .leading, spacing: 2) {
                Label("每日壁纸", systemImage: "photo").font(.caption2)
                if let w = entry.wallpaper {
                    Text(w.title).font(family == .systemSmall ? .caption : .headline).bold().lineLimit(1)
                    if family != .systemSmall {
                        Text(w.copyright).font(.caption2).opacity(0.85).lineLimit(2)
                    }
                }
            }.foregroundStyle(.white).padding(12)
        }
    }
}

@main
struct DailyWallpaperWidgetBundle: WidgetBundle {
    var body: some Widget { DailyWallpaperWidget() }
}
