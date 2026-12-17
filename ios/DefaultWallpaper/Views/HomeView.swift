import SwiftUI

struct HomeView: View {
    @EnvironmentObject var state: AppState
    @State private var all: [Wallpaper] = []
    @State private var filter = 0
    @State private var query = ""
    @State private var selected: Wallpaper?
    @State private var showMarket = false
    @State private var toast = ""

    private let filters = ["全部", "静态", "动态"]

    private var visible: [Wallpaper] {
        var arr = all
        switch filter {
        case 1: arr = arr.filter { !$0.isDynamic }
        case 2: arr = arr.filter { $0.isDynamic }
        default: break
        }
        if !query.isEmpty {
            let q = query.lowercased()
            arr = arr.filter { w in
                w.title.lowercased().contains(q) ||
                w.copyright.lowercased().contains(q) ||
                (markets.first { $0.code == w.market }?.label.contains(query) ?? false)
            }
        }
        return arr
    }

    private let columns = [GridItem(.flexible(), spacing: 2), GridItem(.flexible(), spacing: 2)]

    var body: some View {
        ScrollView {
            LazyVGrid(columns: columns, spacing: 2) {
                ForEach(visible) { w in
                    NavigationLink(value: w) {
                        WallpaperTile(wallpaper: w)
                    }
                    .buttonStyle(.plain)
                }
            }
        }
        .background(Color(uiColor: .systemGroupedBackground))
        .navigationDestination(for: Wallpaper.self) { w in DetailView(wallpaper: w) }
        .navigationTitle("壁纸")
        .navigationBarTitleDisplayMode(.large)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Menu {
                    Button { showMarket = true } label: {
                        Label("地区：\(markets.first { $0.code == state.market }?.label ?? "中国")", systemImage: "globe")
                    }
                    Button { refresh() } label: { Label("刷新今日壁纸", systemImage: "arrow.clockwise") }
                } label: {
                    Image(systemName: "ellipsis.circle")
                }
            }
        }
        .searchable(text: $query, prompt: "搜索壁纸")
        .safeAreaInset(edge: .top) {
            Picker("筛选", selection: $filter) {
                ForEach(0..<filters.count, id: \.self) { i in Text(filters[i]).tag(i) }
            }
            .pickerStyle(.segmented)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)
            .background(Color(uiColor: .systemGroupedBackground))
        }
        .overlay(alignment: .bottom) {
            if !toast.isEmpty {
                Text(toast).font(.subheadline).padding(.horizontal, 16).padding(.vertical, 10)
                    .background(.regularMaterial, in: Capsule())
                    .padding(.bottom, 20).transition(.move(edge: .bottom))
                    .onAppear { DispatchQueue.main.asyncAfter(deadline: .now() + 2) { toast = "" } }
            }
        }
        .sheet(isPresented: $showMarket) {
            MarketSheet(current: state.market) { code in state.market = code; showMarket = false; load() }
        }
        .onAppear { load() }
        .onChange(of: state.market) { _, _ in load() }
    }

    private func load() {
        all = WallpaperRepository.shared.forMarket(state.market)
    }
    private func refresh() {
        WallpaperRepository.shared.refresh(state.market) { online in
            DispatchQueue.main.async {
                if !online.isEmpty {
                    all = online + WallpaperRepository.shared.forMarket(state.market)
                    toast = "已获取 \(online.count) 张今日壁纸"
                } else { toast = "网络不可用，显示内置壁纸" }
            }
        }
    }
}

/// 原生网格卡片（照片 App 风格：方形缩略图 + 角标）
struct WallpaperTile: View {
    let wallpaper: Wallpaper
    var body: some View {
        ZStack(alignment: .bottomLeading) {
            WallpaperImage(wallpaper: wallpaper)
                .aspectRatio(1, contentMode: .fill)
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .clipped()
            if wallpaper.isDynamic {
                Label("动态", systemImage: "play.fill")
                    .font(.caption2.weight(.semibold))
                    .padding(.horizontal, 8).padding(.vertical, 4)
                    .background(.ultraThinMaterial, in: Capsule())
                    .padding(8)
            }
        }
    }
}

/// 通用壁纸图片（本地 bundle / 远程）
struct WallpaperImage: View {
    let wallpaper: Wallpaper
    var body: some View {
        Group {
            if let url = wallpaper.thumbURL(), url.isFileURL {
                if let ui = UIImage(contentsOfFile: url.path) {
                    Image(uiImage: ui).resizable()
                } else { placeholder }
            } else if let url = wallpaper.thumbURL() {
                AsyncImage(url: url) { phase in
                    switch phase {
                    case .success(let img): img.resizable()
                    default: placeholder
                    }
                }
            } else { placeholder }
        }
    }
    private var placeholder: some View {
        Rectangle().fill(Color.secondary.opacity(0.15)).overlay(Image(systemName: "photo"))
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
