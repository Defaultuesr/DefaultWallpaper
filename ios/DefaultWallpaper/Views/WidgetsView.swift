import SwiftUI
import WidgetKit

struct WidgetsView: View {
    @EnvironmentObject var state: AppState
    @AppStorage("my_widgets") private var myWidgets: String = ""
    @State private var all: [Wallpaper] = []

    private var added: [String] { myWidgets.isEmpty ? [] : myWidgets.split(separator: "|").map(String.init) }
    private var catalog = ["小 · 时钟壁纸", "中 · 今日精选", "大 · 壁纸画廊"]

    var body: some View {
        List {
            Section("预览") {
                ZStack(alignment: .bottomLeading) {
                    if let hero = all.first, let img = hero.thumbURL(), let ui = UIImage(contentsOfFile: img.path) {
                        Image(uiImage: ui).resizable().scaledToFill().frame(height: 180).clipped()
                    } else {
                        Rectangle().fill(Color.accentColor.opacity(0.3)).frame(height: 180)
                    }
                    LinearGradient(colors: [.clear, .black.opacity(0.65)], startPoint: .top, endPoint: .bottom)
                    HStack(spacing: 12) {
                        VStack(alignment: .leading) {
                            Text("12:00").font(.title3.bold())
                            Text("每日壁纸").font(.caption2)
                        }.padding(12).background(.black.opacity(0.5), in: RoundedRectangle(cornerRadius: 16))
                        VStack(alignment: .leading) {
                            Text("今日精选").font(.caption2)
                            Text(all.first?.title ?? "").font(.footnote.bold()).lineLimit(1)
                        }.padding(12).frame(width: 140).background(.black.opacity(0.5), in: RoundedRectangle(cornerRadius: 16))
                    }.foregroundStyle(.white).padding(12)
                }
                .clipShape(RoundedRectangle(cornerRadius: 22))
                Text("长按桌面空白处添加「每日壁纸」小组件，每天自动更新。")
                    .font(.caption).foregroundStyle(.secondary)
            }
            Section("我的小组件 (\(added.count))") {
                if added.isEmpty {
                    Text("还没有添加，从下方目录添加吧").font(.caption).foregroundStyle(.secondary)
                } else {
                    ForEach(added, id: \.self) { name in
                        HStack {
                            Image(systemName: "square.grid.2x2").foregroundStyle(Color.accentColor)
                            Text(name)
                            Spacer()
                            Button { remove(name) } label: { Image(systemName: "trash").foregroundStyle(.red) }
                        }
                    }
                }
            }
            Section("添加小组件") {
                ForEach(catalog, id: \.self) { name in
                    HStack {
                        Image(systemName: "plus.square").foregroundStyle(Color.accentColor)
                        VStack(alignment: .leading) {
                            Text(name).font(.subheadline)
                            Text("每日自动更新的原生小组件").font(.caption2).foregroundStyle(.secondary)
                        }
                        Spacer()
                        Button("添加") { add(name) }.buttonStyle(.borderedProminent)
                    }
                }
            }
        }
        .navigationTitle("小组件")
        .onAppear { all = WallpaperRepository.shared.forMarket(state.market) }
    }

    private func add(_ name: String) {
        var set = Set(added); set.insert(name)
        myWidgets = set.joined(separator: "|")
        WidgetCenter.shared.reloadAllTimelines()
    }
    private func remove(_ name: String) {
        var set = Set(added); set.remove(name)
        myWidgets = set.joined(separator: "|")
        WidgetCenter.shared.reloadAllTimelines()
    }
}

struct MarketSheet: View {
    let current: String
    let onSelect: (String) -> Void
    @Environment(\.dismiss) private var dismiss
    var body: some View {
        NavigationStack {
            List(markets) { m in
                Button {
                    onSelect(m.code); dismiss()
                } label: {
                    HStack {
                        Text("\(m.flag) \(m.label)")
                        Spacer()
                        Text(m.desc).font(.caption).foregroundStyle(.secondary)
                        if m.code == current { Image(systemName: "checkmark").foregroundStyle(Color.accentColor) }
                    }
                }.buttonStyle(.plain)
            }
            .navigationTitle("选择壁纸地区")
            .toolbar { ToolbarItem(placement: .topBarTrailing) { Button("完成") { dismiss() } } }
        }
    }
}
