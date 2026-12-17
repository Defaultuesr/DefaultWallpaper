import SwiftUI

struct FavoritesView: View {
    @EnvironmentObject var state: AppState
    @State private var all: [Wallpaper] = []

    private var favorites: [Wallpaper] {
        all.filter { state.favorites.contains($0.id) }
    }
    private let columns = [GridItem(.flexible(), spacing: 2), GridItem(.flexible(), spacing: 2)]

    var body: some View {
        Group {
            if favorites.isEmpty {
                ContentUnavailableView {
                    Label("暂无收藏", systemImage: "heart")
                } description: {
                    Text("在壁纸详情页点击收藏，即可在这里查看")
                }
            } else {
                ScrollView {
                    LazyVGrid(columns: columns, spacing: 2) {
                        ForEach(favorites) { w in
                            NavigationLink(value: w) {
                                WallpaperTile(wallpaper: w)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .background(Color(uiColor: .systemGroupedBackground))
            }
        }
        .navigationTitle("收藏")
        .navigationBarTitleDisplayMode(.large)
        .navigationDestination(for: Wallpaper.self) { w in DetailView(wallpaper: w) }
        .onAppear { all = WallpaperRepository.shared.forMarket(state.market) }
    }
}
