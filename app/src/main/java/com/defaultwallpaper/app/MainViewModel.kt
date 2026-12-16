package com.defaultwallpaper.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.defaultwallpaper.app.data.Market
import com.defaultwallpaper.app.data.Markets
import com.defaultwallpaper.app.data.SettingsStore
import com.defaultwallpaper.app.data.Wallpaper
import com.defaultwallpaper.app.data.WallpaperRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/** 应用全局 ViewModel —— 管理壁纸列表、筛选、收藏、设置等所有状态 */
class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = WallpaperRepository(app)
    private val settings = SettingsStore(app)

    val seed = settings.seed.stateIn(viewModelScope, SharingStarted.Eagerly, 0)
    val dark = settings.dark.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val market = settings.market.stateIn(viewModelScope, SharingStarted.Eagerly, "zh-CN")
    val favorites = settings.favorites.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())
    val fullscreen = settings.fullscreen.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val slideshow = settings.slideshow.stateIn(viewModelScope, SharingStarted.Eagerly, false)
    val myWidgets = settings.myWidgets.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private val _all = MutableStateFlow<List<Wallpaper>>(emptyList())
    val all: StateFlow<List<Wallpaper>> = _all.asStateFlow()

    private val _filter = MutableStateFlow(Filter.ALL)
    val filter: StateFlow<Filter> = _filter.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _toast = MutableSharedFlow<String>()
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    /** 组合后的可见列表 */
    val visible: StateFlow<List<Wallpaper>> = combine(
        _all, _filter, _query, favorites, market
    ) { list, f, q, favs, mkt ->
        var arr = list
        arr = when (f) {
            Filter.ALL -> arr
            Filter.STATIC -> arr.filter { !it.isDynamic }
            Filter.DYNAMIC -> arr.filter { it.isDynamic }
            Filter.FAVORITE -> arr.filter { it.id in favs }
        }
        if (q.isNotBlank()) {
            val k = q.trim()
            arr = arr.filter {
                it.title.contains(k, true) || it.copyright.contains(k, true) ||
                    it.source.contains(k, true) ||
                    Markets.ALL.find { mk -> mk.code == it.market }?.label?.contains(k, true) == true ||
                    (k == "动态" && it.isDynamic)
            }
        }
        arr
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            market.collect { mkt -> loadMarket(mkt) }
        }
    }

    suspend fun loadMarket(mkt: String) {
        _loading.value = true
        val list = repo.forMarket(mkt)
        _all.value = list
        _loading.value = false
    }

    fun refreshFromBing() = viewModelScope.launch {
        val mkt = market.value
        _loading.value = true
        val online = repo.refresh(mkt)
        if (online.isNotEmpty()) {
            val base = repo.forMarket(mkt).filter { !it.id.startsWith("online_") }
            _all.value = online + base
            _toast.emit("已从 Bing 获取 ${online.size} 张今日壁纸")
        } else {
            _toast.emit("网络不可用，显示内置壁纸")
        }
        _loading.value = false
    }

    fun setFilter(f: Filter) { _filter.value = f }
    fun setQuery(q: String) { _query.value = q }
    fun setMarket(code: String) = viewModelScope.launch { settings.setMarket(code) }
    fun setSeed(v: Int) = viewModelScope.launch { settings.setSeed(v) }
    fun setDark(v: Boolean) = viewModelScope.launch { settings.setDark(v) }
    fun setFullscreen(v: Boolean) = viewModelScope.launch { settings.setFullscreen(v) }
    fun setSlideshow(v: Boolean) = viewModelScope.launch { settings.setSlideshow(v) }
    fun toggleFavorite(id: String) = viewModelScope.launch { settings.toggleFavorite(id) }
    fun addWidget(id: String) = viewModelScope.launch { settings.addWidget(id); _toast.emit("已添加小组件") }
    fun removeWidget(id: String) = viewModelScope.launch { settings.removeWidget(id); _toast.emit("已移除小组件") }
    fun showToast(msg: String) = viewModelScope.launch { _toast.emit(msg) }

    enum class Filter { ALL, STATIC, DYNAMIC, FAVORITE }
}
