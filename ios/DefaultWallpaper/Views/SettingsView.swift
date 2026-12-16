import SwiftUI

struct SettingsView: View {
    @AppStorage("seed") private var seed = 0
    @AppStorage("dark") private var dark = false
    @AppStorage("fullscreen") private var fullscreen = false
    @AppStorage("slideshow") private var slideshow = false
    @EnvironmentObject var state: AppState
    @State private var showMarketInfo = false

    var body: some View {
        List {
            Section("外观") {
                Toggle("深色主题", isOn: $dark)
                VStack(alignment: .leading, spacing: 10) {
                    Text("主题配色").font(.subheadline)
                    HStack(spacing: 12) {
                        ForEach(0..<seedColors.count, id: \.self) { i in
                            Button {
                                seed = i
                            } label: {
                                Circle()
                                    .fill(seedColors[i])
                                    .frame(width: 36, height: 36)
                                    .overlay {
                                        if seed == i {
                                            Circle().stroke(.primary, lineWidth: 3).padding(-3)
                                        }
                                    }
                            }.buttonStyle(.plain)
                        }
                    }
                }
            }
            Section("壁纸") {
                HStack {
                    Label("壁纸地区", systemImage: "globe")
                    Spacer()
                    Picker("", selection: $state.market) {
                        ForEach(markets) { m in
                            Text("\(m.flag) \(m.label)").tag(m.code)
                        }
                    }.pickerStyle(.menu)
                }
                Toggle("自动轮播", isOn: $slideshow)
            }
            Section("通用") {
                Toggle("沉浸式全屏", isOn: $fullscreen)
                Button { /* 清除缓存 */ } label: { Label("清除缓存", systemImage: "trash") }
            }
            Section("关于") {
                Button { showMarketInfo = true } label: {

                    HStack {
                        Label("关于 DefaultWallpaper", systemImage: "info.circle")
                        Spacer()
                        Text("版本 2.0").foregroundStyle(.secondary)
                    }
                }
                HStack {
                    Label("壁纸来源", systemImage: "link")
                    Spacer()
                    Text("Bing · Pexels").foregroundStyle(.secondary)
                }
            }
        }
        .navigationTitle("设置")
        .sheet(isPresented: $showMarketInfo) {
            AboutView()
        }
    }
}

struct AboutView: View {
    var body: some View {
        VStack(spacing: 16) {
            Image(systemName: "photo.stack").font(.system(size: 56)).foregroundStyle(Color.accentColor)
            Text("DefaultWallpaper").font(.title.bold())
            Text("每日精美壁纸 · 原生 SwiftUI 版\n版本 2.0").multilineTextAlignment(.center)
            Text("Bing · Pexels").font(.caption).foregroundStyle(.secondary)
        }.padding()
    }
}
