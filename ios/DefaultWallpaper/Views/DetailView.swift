import SwiftUI
import AVKit

/// 壁纸详情/全屏预览 —— 原生全屏，动态壁纸用 AVPlayer
struct DetailView: View {
    let wallpaper: Wallpaper
    @EnvironmentObject var state: AppState
    @Environment(\.dismiss) private var dismiss
    @State private var showUI = true
    @State private var toast = ""

    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()
            if wallpaper.isDynamic {
                if let url = wallpaper.fullURL() {
                    VideoPlayer(player: AVPlayer(url: url))
                        .scaledToFill().ignoresSafeArea()
                }
            } else if let url = wallpaper.fullURL() {
                AsyncImage(url: url) { phase in
                    if case .success(let img) = phase {
                        img.resizable().scaledToFit()
                    }
                }
            }
            // 点击切换 UI 显示
            Color.clear.contentShape(Rectangle())
                .onTapGesture { withAnimation { showUI.toggle() } }

            if showUI {
                VStack {
                    HStack {
                        Button { dismiss() } label: {
                            Image(systemName: "chevron.left").font(.title2).padding(10)
                                .background(.black.opacity(0.4), in: Circle()).foregroundStyle(.white)
                        }
                        Text(wallpaper.title).foregroundStyle(.white).font(.headline).lineLimit(1)
                        Spacer()
                    }.padding()
                    Spacer()
                    VStack(alignment: .leading, spacing: 12) {
                        Text(wallpaper.title).font(.title2.bold()).foregroundStyle(.white)
                        Text(wallpaper.copyright).font(.caption).foregroundStyle(.white.opacity(0.8)).lineLimit(2)
                        HStack(spacing: 20) {
                            ActionButton(icon: state.favorites.contains(wallpaper.id) ? "heart.fill" : "heart", label: "收藏") {
                                state.toggleFavorite(wallpaper.id)
                            }
                            ActionButton(icon: "square.and.arrow.down", label: "下载") { save() }
                            ActionButton(icon: "photo", label: "设为壁纸") { setWallpaper() }
                            ActionButton(icon: "square.and.arrow.up", label: "分享") { toast = "分享功能开发中" }
                        }
                    }
                    .padding(20)
                    .background(.regularMaterial, in: RoundedRectangle(cornerRadius: 28))
                    .padding()
                }
                .transition(.opacity)
            }
        }
        .statusBar(hidden: true)
        .overlay(alignment: .bottom) {
            if !toast.isEmpty {
                Text(toast).font(.subheadline).padding().background(.regularMaterial, in: Capsule())
                    .padding(.bottom, 140)
                    .onAppear { DispatchQueue.main.asyncAfter(deadline: .now() + 2) { toast = "" } }
            }
        }
    }

    private func save() {
        guard let url = wallpaper.fullURL(), let data = try? Data(contentsOf: url) else {
            toast = "下载失败"; return
        }
        ImageSaver.save(data: data, isVideo: wallpaper.isDynamic) { ok in
            toast = ok ? "已保存到相册" : "下载失败"
        }
    }
    private func setWallpaper() {
        // iOS 无系统级直接设置壁纸 API，引导用户从相册设置
        toast = "已保存到相册，请在设置中设为壁纸"
        save()
    }
}

struct ActionButton: View {
    let icon: String
    let label: String
    let action: () -> Void
    var body: some View {
        Button(action: action) {
            VStack(spacing: 6) {
                Image(systemName: icon).font(.title3).frame(width: 52, height: 52)
                    .background(Color.accentColor.opacity(0.15), in: RoundedRectangle(cornerRadius: 16))
                Text(label).font(.caption2)
            }
        }.buttonStyle(.plain)
    }
}
