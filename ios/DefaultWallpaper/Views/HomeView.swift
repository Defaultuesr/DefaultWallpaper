import SwiftUI

struct HomeView: View {
    @EnvironmentObject var state: AppState
    @State private var all: [Wallpaper] = []
    @State private var filter = 0
    @State private var query = ""
    @State private var showSearch = false
    @State private var selected: Wallpaper?
    @State private var showMarket = false
    @State private var toast = ""

    private let filters = ["全部", "静态", "动态", "收藏"]

    private var visible: [Wallpaper] {
        var arr = all
        switch filter {
        case 1: arr = arr.filter { !$0.isDynamic }
        case 2: arr = arr.filter { $0.isDynamic }
        case 3: arr = arr.filter { state.favorites.contains($0.id) }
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

    private let columns = [GridItem(.flexible(), spacing: 10), GridItem(.flexible(), spacing: 10)]

    var body: some View {
        ScrollView {
            LazyVGrid(columns: columns, spacing: 10) {
                // Hero
                if filter == 0 && query.isEmpty, let hero = all.first {
                    NavigationLink(value: hero) {
                        ZStack(alignment: .bottomLeading) {
                            WallpaperImage(wallpaper: hero)
                                .frame(height: 200).clipped()
                            LinearGradient(colors: [.clear, .black.opacity(0.7)], startPoint: .top, endPoint: .bottom)
                            VStack(alignment: .leading) {
                                Text("今日精选").font(.caption).padding(.horizontal, 10).padding(.vertical, 4)
                                    .background(.tint, in: Capsule())
                                Text(hero.title).font(.title3.bold()).foregroundStyle(.white).lineLimit(1)
                                Text(hero.copyright).font(.caption2).foregroundStyle(.white.opacity(0.8)).lineLimit(1)
                            }.padding(12)
                        }
                        .clipShape(RoundedRectangle(cornerRadius: 22))
                    }
                    .gridCellColumns(2)
                    .buttonStyle(.plain)
                }
                ForEach(visible) { w in
                    NavigationLink(value: w) {
                        WallpaperCardView(wallpaper: w, favorite: state.favorites.contains(w.id)) {
                            state.toggleFavorite(w.id)
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(12)
        }
        .navigationDestination(for: Wallpaper.self) { w in
            DetailView(wallpaper: w)
        }
        .navigationTitle("DefaultWallpaper")
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                HStack {
                    Button { showMarket = true } label: { Image(systemName: "globe") }
                    Button { showSearch.toggle() } label: { Image(systemName: "magnifyingglass") }
                    Button { refresh() } label: { Image(systemName: "arrow.clockwise") }
                }
            }
        }
        .searchable(text: $query, isPresented: $showSearch, prompt: "搜索壁纸、自然、城市…")
        .safeAreaInset(edge: .top) {
            ScrollView(.horizontal) {
                HStack(spacing: 8) {
                    ForEach(0..<filters.count, id: \.self) { i in
                        Button {
                            filter = i
                        } label: {
                            Text(filters[i]).font(.subheadline.weight(.medium))
                                .padding(.horizontal, 16).padding(.vertical, 8)
                                .background(filter == i ? Color.accentColor : Color.secondary.opacity(0.12), in: Capsule())
                                .foregroundStyle(filter == i ? .white : .primary)
                        }.buttonStyle(.plain)
                    }
                }.padding(.horizontal, 12)
            }
        }
        .overlay(alignment: .bottom) {
            if !toast.isEmpty {
                Text(toast).font(.subheadline).padding().background(.regularMaterial, in: Capsule())
                    .padding(.bottom, 20).transition(.move(edge: .bottom))
                    .onAppear { DispatchQueue.main.asyncAfter(deadline: .now() + 2) { toast = "" } }
            }
        }
        .sheet(isPresented: $showMarket) {
            MarketSheet(current: state.market) { code in state.market = code; showMarket = false; load() }
        }
        .onAppear { load() }
        .onChange(of: state.market) { _ in load() }
    }

    private func load() {
        all = WallpaperRepository.shared.forMarket(state.market)
    }
    private func refresh() {
        WallpaperRepository.shared.refresh(state.market) { online in
            DispatchQueue.main.async {
                if !online.isEmpty {
                    all = online + WallpaperRepository.shared.forMarket(state.market)
                    toast = "已从 Bing 获取 \(online.count) 张今日壁纸"
                } else { toast = "网络不可用，显示内置壁纸" }
            }
        }
    }
}

struct WallpaperCardView: View {
    let wallpaper: Wallpaper
    let favorite: Bool
    let onFavorite: () -> Void
    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            ZStack(alignment: .topTrailing) {
                WallpaperImage(wallpaper: wallpaper)
                    .aspectRatio(0.72, contentMode: .fill)
                    .frame(maxWidth: .infinity, maxHeight: 220)
                    .clipped()
                    .clipShape(RoundedRectangle(cornerRadius: 18))
                if wallpaper.isDynamic {
                    Label("动态", systemImage: "play.fill").font(.caption2).padding(4)
                        .background(Color.accentColor, in: Capsule()).foregroundStyle(.white)
                        .padding(6).frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .topLeading)
                }
                Button(action: onFavorite) {
                    Image(systemName: favorite ? "heart.fill" : "heart")
                        .foregroundStyle(favorite ? Color.accentColor : Color.secondary)
                        .padding(8).background(.regularMaterial, in: Circle())
                }.buttonStyle(.plain).padding(6)
            }
            Text(wallpaper.title).font(.subheadline.weight(.medium)).lineLimit(1)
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
        Rectangle().fill(Color.secondary.opacity(0.2)).overlay(Image(systemName: "photo"))
    }
}
