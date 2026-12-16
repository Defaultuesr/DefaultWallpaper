import SwiftUI

struct ContentView: View {
    @State private var tab = 0
    @StateObject private var store = AppState.shared

    var body: some View {
        TabView(selection: $tab) {
            NavigationStack { HomeView() }
                .tabItem { Label("壁纸", systemImage: "photo.stack") }.tag(0)
            NavigationStack { WidgetsView() }
                .tabItem { Label("小组件", systemImage: "square.grid.2x2") }.tag(1)
            NavigationStack { SettingsView() }
                .tabItem { Label("设置", systemImage: "gearshape") }.tag(2)
        }
        .environmentObject(store)
        .onAppear { WidgetBridge.syncLatest() }
    }
}

/// 全局状态（收藏、地区、设置）
class AppState: ObservableObject {
    static let shared = AppState()
    @Published var favorites: Set<String> = [] {
        didSet { UserDefaults.standard.set(Array(favorites), forKey: "favorites") }
    }
    @Published var market: String = UserDefaults.standard.string(forKey: "market") ?? "zh-CN" {
        didSet { UserDefaults.standard.set(market, forKey: "market") }
    }
    @Published var showFavoritesOnly = false

    init() {
        if let arr = UserDefaults.standard.array(forKey: "favorites") as? [String] {
            favorites = Set(arr)
        }
    }

    func toggleFavorite(_ id: String) {
        if favorites.contains(id) { favorites.remove(id) } else { favorites.insert(id) }
    }
}
