/* ============================================================
   DefaultWallpaper 网站交互逻辑
   ============================================================ */
(() => {
  'use strict';

  const WALLPAPERS = window.WALLPAPERS || [];
  const MARKETS = window.MARKETS || [];
  const GH_RELEASES = 'https://github.com/Defaultuesr/DefaultWallpaper/releases';
  const APK_URL = 'https://github.com/Defaultuesr/DefaultWallpaper/releases/download/v2.1/DefaultWallpaper-v2.1-native.apk';
  const IPA_URL = 'https://github.com/Defaultuesr/DefaultWallpaper/releases/download/v2.1/DefaultWallpaper-v2.1-nowidget.ipa';

  const $ = (s, r = document) => r.querySelector(s);
  const $$ = (s, r = document) => [...r.querySelectorAll(s)];

  const state = {
    filter: 'all',
    query: '',
    favorites: new Set(JSON.parse(localStorage.getItem('dw_favs') || '[]')),
    seed: +(localStorage.getItem('dw_seed') ?? 0),
    dark: localStorage.getItem('dw_dark') === '1',
    fullscreen: localStorage.getItem('dw_full') !== '0',
    slideshow: localStorage.getItem('dw_slide') === '1',
    heroIndex: 0,
    current: null,
    slideTimer: null,
  };

  const SEED_COLORS = ['#6750A4', '#006A6A', '#8C4A00', '#5B5FBD', '#9C4146', '#3F6E43'];

  /* ---------- Theme ---------- */
  function applyTheme() {
    const root = document.documentElement;
    root.dataset.seed = String(state.seed);
    root.dataset.theme = state.dark ? 'dark' : 'light';
    $('#themeIcon').textContent = state.dark ? 'light_mode' : 'dark_mode';
    localStorage.setItem('dw_seed', String(state.seed));
    localStorage.setItem('dw_dark', state.dark ? '1' : '0');
    renderSeeds();
  }

  function renderSeeds() {
    const grid = $('#seedGrid');
    if (!grid) return;
    grid.innerHTML = SEED_COLORS.map((c, i) =>
      `<button class="seed-swatch ${i === state.seed ? 'is-active' : ''}" data-seed="${i}" style="background:${c}" aria-label="配色 ${i + 1}"></button>`
    ).join('');
  }

  /* ---------- Toast ---------- */
  let toastTimer;
  function toast(msg) {
    const el = $('#toast');
    el.textContent = msg;
    el.classList.add('is-show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.remove('is-show'), 2400);
  }

  /* ---------- Media helpers ---------- */
  const isVideo = w => w && w.type === 'dynamic' && w.video;
  const thumbOf = w => w.thumb || w.full;
  const fullOf = w => w.full || w.thumb;

  /* ---------- Hero ---------- */
  function heroItems() { return WALLPAPERS.filter(w => w.type === 'static'); }

  function renderHero() {
    const items = heroItems();
    if (!items.length) return;
    state.heroIndex = state.heroIndex % items.length;
    const w = items[state.heroIndex];
    const media = $('#heroMedia');
    media.classList.add('is-swap');
    const img = new Image();
    img.onload = () => {
      media.style.backgroundImage = `url("${thumbOf(w)}")`;
      requestAnimationFrame(() => media.classList.remove('is-swap'));
    };
    img.src = thumbOf(w);
    media.style.backgroundImage = `url("${thumbOf(w)}")`;
    $('#heroTitle').textContent = w.title || '每日壁纸';
    $('#heroDesc').textContent = w.copyright || '为你精选今日最美壁纸';
    $('#heroDate').textContent = w.date ? formatDate(w.date) : '今天';
    state.currentHero = w;
    const pager = $('#heroPager');
    pager.innerHTML = items.map((_, i) => `<i class="${i === state.heroIndex ? 'is-active' : ''}"></i>`).join('');
  }

  function formatDate(d) {
    if (/^\d{8}$/.test(d)) return `${d.slice(0, 4)}-${d.slice(4, 6)}-${d.slice(6)}`;
    return d;
  }

  function nextHero() {
    const items = heroItems();
    if (items.length < 2) return;
    state.heroIndex = (state.heroIndex + 1) % items.length;
    renderHero();
  }

  function startSlideshow() {
    clearInterval(state.slideTimer);
    if (state.slideshow) state.slideTimer = setInterval(nextHero, 5000);
  }

  /* ---------- Filtering ---------- */
  function filteredWallpapers() {
    let list = WALLPAPERS.slice();
    if (state.filter === 'favorite') list = list.filter(w => state.favorites.has(w.id));
    else if (state.filter === 'static' || state.filter === 'dynamic') list = list.filter(w => w.type === state.filter);
    else if (MARKETS.some(m => m.code === state.filter)) list = list.filter(w => w.market === state.filter || w.market === 'all');
    if (state.query) {
      const q = state.query.toLowerCase();
      list = list.filter(w =>
        (w.title || '').toLowerCase().includes(q) ||
        (w.copyright || '').toLowerCase().includes(q)
      );
    }
    return list;
  }

  /* ---------- Wallpaper cards ---------- */
  function cardHTML(w, index) {
    const fav = state.favorites.has(w.id);
    const badge = isVideo(w)
      ? `<span class="wall-card__badge"><span class="msym">play_arrow</span>动态</span>`
      : '';
    const video = isVideo(w)
      ? `<video class="wall-card__video" src="${w.video}" muted loop playsinline preload="none"></video>`
      : '';
    const height = 150 + ((index * 47) % 120);
    return `
      <div class="wall-card" data-id="${escapeAttr(w.id)}" style="animation-delay:${Math.min(index * 30, 400)}ms">
        <div class="wall-card__media" style="height:${height}px">
          <img src="${thumbOf(w)}" alt="${escapeAttr(w.title)}" loading="lazy" />
          ${video}${badge}
          <button class="wall-card__fav ${fav ? 'is-fav' : ''}" data-fav="${escapeAttr(w.id)}" aria-label="收藏">
            <span class="msym">favorite</span>
          </button>
        </div>
        <div class="wall-card__info">
          <div class="wall-card__title">${escapeHTML(w.title || '精选壁纸')}</div>
          <div class="wall-card__sub">${escapeHTML((w.copyright || w.market || '').slice(0, 40))}</div>
        </div>
      </div>`;
  }

  function renderGrid() {
    const list = filteredWallpapers();
    const grid = $('#wallGrid');
    grid.innerHTML = list.map(cardHTML).join('');
    $('#wallpaperCount').textContent = `${list.length} 张`;
    $('#emptyState').hidden = list.length > 0;
    // hover 播放动态壁纸
    $$('.wall-card', grid).forEach(card => {
      const v = $('.wall-card__video', card);
      if (!v) return;
      card.addEventListener('mouseenter', () => v.play().catch(() => {}));
      card.addEventListener('mouseleave', () => { v.pause(); v.currentTime = 0; });
    });
  }

  function renderFavorites() {
    const list = WALLPAPERS.filter(w => state.favorites.has(w.id));
    $('#favGrid').innerHTML = list.map(cardHTML).join('');
    $('#favEmpty').hidden = list.length > 0;
    $('#favCount').textContent = list.length ? `已收藏 ${list.length} 张壁纸` : '你喜爱的壁纸都在这里';
  }

  /* ---------- Widget preview images ---------- */
  function renderWidgetPreviews() {
    const imgs = WALLPAPERS.filter(w => w.type === 'static').slice(0, 3);
    $$('.widget-preview__img').forEach((el, i) => {
      if (imgs[i]) el.style.backgroundImage = `url("${fullOf(imgs[i])}")`;
    });
  }

  /* ---------- Detail sheet ---------- */
  function openDetail(w) {
    state.current = w;
    const media = $('#detailMedia');
    media.innerHTML = '';
    if (isVideo(w)) {
      media.innerHTML = `<video src="${w.video}" autoplay muted loop playsinline></video>`;
    } else {
      media.style.backgroundImage = `url("${fullOf(w)}")`;
    }
    $('#detailType').textContent = isVideo(w) ? '动态壁纸' : '静态壁纸';
    $('#detailTitle').textContent = w.title || '精选壁纸';
    $('#detailCopyright').textContent = w.copyright || '';
    updateDetailFav();
    $('#detailBackdrop').hidden = false;
    $('#detailSheet').hidden = false;
  }

  function closeDetail() {
    $('#detailBackdrop').hidden = true;
    $('#detailSheet').hidden = true;
    const v = $('#detailMedia video');
    if (v) v.pause();
    state.current = null;
  }

  function updateDetailFav() {
    if (!state.current) return;
    const fav = state.favorites.has(state.current.id);
    const btn = $('#detailFav');
    btn.classList.toggle('is-fav', fav);
    $('.msym', btn).textContent = fav ? 'favorite' : 'favorite_border';
  }

  /* ---------- Favorites toggle ---------- */
  function toggleFav(id) {
    if (state.favorites.has(id)) state.favorites.delete(id);
    else state.favorites.add(id);
    localStorage.setItem('dw_favs', JSON.stringify([...state.favorites]));
    renderGrid();
    renderFavorites();
    if (state.current && state.current.id === id) updateDetailFav();
    toast(state.favorites.has(id) ? '已加入收藏' : '已取消收藏');
  }

  /* ---------- Download ---------- */
  function downloadWallpaper(w) {
    if (!w) return;
    const url = fullOf(w);
    triggerDownload(url, `DefaultWallpaper_${(w.title || 'wallpaper').replace(/[^\w\u4e00-\u9fa5-]/g, '_')}.jpg`);
    toast('开始下载壁纸');
  }

  function triggerDownload(url, filename) {
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.target = '_blank';
    a.rel = 'noopener';
    document.body.appendChild(a);
    a.click();
    a.remove();
  }

  function openDownloadDialog() {
    $('#downloadBackdrop').hidden = false;
    $('#downloadDialog').hidden = false;
  }
  function closeDownloadDialog() {
    $('#downloadBackdrop').hidden = true;
    $('#downloadDialog').hidden = true;
  }

  /* ---------- Drawer ---------- */
  function openDrawer() { $('#drawerBackdrop').hidden = false; $('#drawer').hidden = false; }
  function closeDrawer() { $('#drawerBackdrop').hidden = true; $('#drawer').hidden = true; }

  /* ---------- Navigation ---------- */
  function navigate(page) {
    $$('.page').forEach(p => p.hidden = (p.id !== `page-${page}`));
    $$('.nav-item').forEach(n => n.classList.toggle('is-active', n.dataset.page === page));
    $('#content').scrollTop = 0;
    closeDrawer();
    if (page === 'favorites') renderFavorites();
    if (page === 'widgets') renderWidgetPreviews();
  }

  /* ---------- Voice search ---------- */
  function voiceSearch() {
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) { toast('当前浏览器不支持语音搜索'); return; }
    try {
      const rec = new SR();
      rec.lang = 'zh-CN';
      rec.onresult = e => {
        const text = e.results[0][0].transcript;
        $('#searchInput').value = text;
        state.query = text;
        renderGrid();
        toast(`搜索：${text}`);
      };
      rec.onerror = () => toast('语音识别失败，请重试');
      rec.start();
      toast('正在聆听…');
    } catch (e) { toast('无法启动语音搜索'); }
  }

  /* ---------- Share ---------- */
  async function shareWallpaper(w) {
    const text = `${w.title} — DefaultWallpaper 每日壁纸`;
    if (navigator.share) {
      try { await navigator.share({ title: 'DefaultWallpaper', text, url: location.href }); return; }
      catch (e) { if (e.name === 'AbortError') return; }
    }
    try { await navigator.clipboard.writeText(`${text} ${location.href}`); toast('链接已复制'); }
    catch (e) { toast('分享失败'); }
  }

  /* ---------- Utilities ---------- */
  function escapeHTML(s) {
    return String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }
  function escapeAttr(s) { return escapeHTML(s); }

  /* ---------- Event bindings ---------- */
  function bindEvents() {
    // top bar
    $('#menuBtn').addEventListener('click', openDrawer);
    $('#themeBtn').addEventListener('click', () => { state.dark = !state.dark; applyTheme(); });
    $('#githubBtn').addEventListener('click', () => window.open('https://github.com/Defaultuesr/DefaultWallpaper', '_blank', 'noopener'));
    $('#searchToggle').addEventListener('click', () => {
      $('#searchWrap').classList.toggle('is-open');
      if ($('#searchWrap').classList.contains('is-open')) $('#searchInput').focus();
    });
    $('#searchClear').addEventListener('click', () => {
      $('#searchInput').value = ''; state.query = ''; renderGrid();
    });
    $('#searchInput').addEventListener('input', e => { state.query = e.target.value.trim(); renderGrid(); });
    $('#voiceBtn').addEventListener('click', voiceSearch);

    // hero
    $('#heroPreview').addEventListener('click', () => { if (state.currentHero) openDetail(state.currentHero); });
    $('#heroDownload').addEventListener('click', () => downloadWallpaper(state.currentHero));
    $('#heroPager').addEventListener('click', e => {
      if (e.target.tagName === 'I') {
        const idx = [...$('#heroPager').children].indexOf(e.target);
        state.heroIndex = idx; renderHero();
      }
    });

    // download app
    $('#downloadAppBtn').addEventListener('click', openDownloadDialog);
    $('#widgetsDownloadBtn').addEventListener('click', openDownloadDialog);
    $('#drawerDownload').addEventListener('click', openDownloadDialog);

    // chips
    $('#chips').addEventListener('click', e => {
      const chip = e.target.closest('.chip');
      if (!chip) return;
      $$('.chip').forEach(c => c.classList.remove('is-active'));
      chip.classList.add('is-active');
      state.filter = chip.dataset.filter;
      renderGrid();
    });

    // grid (delegated)
    $('#wallGrid').addEventListener('click', e => {
      const favBtn = e.target.closest('[data-fav]');
      if (favBtn) { e.stopPropagation(); toggleFav(favBtn.dataset.fav); return; }
      const card = e.target.closest('.wall-card');
      if (!card) return;
      const w = WALLPAPERS.find(x => x.id === card.dataset.id);
      if (w) openDetail(w);
    });
    $('#favGrid').addEventListener('click', e => {
      const favBtn = e.target.closest('[data-fav]');
      if (favBtn) { e.stopPropagation(); toggleFav(favBtn.dataset.fav); return; }
      const card = e.target.closest('.wall-card');
      if (!card) return;
      const w = WALLPAPERS.find(x => x.id === card.dataset.id);
      if (w) openDetail(w);
    });

    // detail sheet
    $('#detailClose').addEventListener('click', closeDetail);
    $('#detailBackdrop').addEventListener('click', closeDetail);
    $('#detailFav').addEventListener('click', () => { if (state.current) toggleFav(state.current.id); });
    $('#detailSet').addEventListener('click', () => toast('请在 App 中使用「设为壁纸」功能'));
    $('#detailShare').addEventListener('click', () => { if (state.current) shareWallpaper(state.current); });
    $('#detailDownload').addEventListener('click', () => downloadWallpaper(state.current));

    // download dialog
    $('#downloadBackdrop').addEventListener('click', closeDownloadDialog);

    // drawer
    $('#drawerBackdrop').addEventListener('click', closeDrawer);
    $$('.drawer__item[data-page]').forEach(b => b.addEventListener('click', () => navigate(b.dataset.page)));

    // nav
    $$('.nav-item').forEach(n => n.addEventListener('click', () => navigate(n.dataset.page)));

    // settings
    $('#seedGrid').addEventListener('click', e => {
      const sw = e.target.closest('.seed-swatch');
      if (!sw) return;
      state.seed = +sw.dataset.seed; applyTheme();
      toast(`已切换配色 ${state.seed + 1}`);
    });
    bindSwitch('#darkSwitch', () => state.dark, v => { state.dark = v; applyTheme(); });
    bindSwitch('#fullSwitch', () => state.fullscreen, v => { state.fullscreen = v; localStorage.setItem('dw_full', v ? '1' : '0'); });
    bindSwitch('#slideSwitch', () => state.slideshow, v => { state.slideshow = v; localStorage.setItem('dw_slide', v ? '1' : '0'); startSlideshow(); });

    // keyboard
    document.addEventListener('keydown', e => {
      if (e.key === 'Escape') { closeDetail(); closeDownloadDialog(); closeDrawer(); }
    });
  }

  function bindSwitch(sel, get, set) {
    const el = $(sel);
    const sync = () => { el.classList.toggle('is-on', get()); el.setAttribute('aria-checked', String(get())); };
    sync();
    el._sync = sync;
    el.addEventListener('click', () => { set(!get()); sync(); });
  }

  /* ---------- Init ---------- */
  function init() {
    applyTheme();
    // sync switches after theme restored
    ['#darkSwitch', '#fullSwitch', '#slideSwitch'].forEach(s => $(s)._sync && $(s)._sync());
    renderHero();
    renderGrid();
    renderFavorites();
    renderWidgetPreviews();
    bindEvents();
    startSlideshow();
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', init);
  else init();
})();
