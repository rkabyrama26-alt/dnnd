package com.screenstar.app.ui

import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.screenstar.app.R
import com.screenstar.app.ScreenStarApp
import com.screenstar.app.data.AppConfig
import com.screenstar.app.data.PreferencesManager
import com.screenstar.app.data.StreamRepository
import com.screenstar.app.data.model.EpisodeItem
import com.screenstar.app.data.model.LiveCategory
import com.screenstar.app.data.model.LiveChannel
import com.screenstar.app.data.model.MatchUiItem
import com.screenstar.app.data.model.NewsUiItem
import com.screenstar.app.data.model.VodItem
import com.screenstar.app.databinding.ActivityMainBinding
import com.screenstar.app.player.ExternalPlayerHelper
import com.screenstar.app.player.PlayerOverlayController
import com.screenstar.app.player.StreamPlayerManager
import com.screenstar.app.ui.adapter.CategoryAdapter
import com.screenstar.app.ui.adapter.ChannelAdapter
import com.screenstar.app.ui.adapter.EpisodeRow
import com.screenstar.app.ui.adapter.EpisodesAdapter
import com.screenstar.app.ui.adapter.MatchAdapter
import com.screenstar.app.ui.adapter.NewsAdapter
import com.screenstar.app.ui.adapter.VodAdapter
import com.screenstar.app.ui.dialog.SettingsDialogs
import com.screenstar.app.util.Localization
import com.screenstar.app.util.ThemeManager
import com.screenstar.app.util.ThemePalette
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var prefs: PreferencesManager
    private lateinit var repository: StreamRepository

    private lateinit var chPlayerManager: StreamPlayerManager
    private lateinit var vodPlayerManager: StreamPlayerManager
    private lateinit var chOverlay: PlayerOverlayController
    private lateinit var vodOverlay: PlayerOverlayController

    private var currentLang: String = "ar"
    private var currentPalette: ThemePalette = ThemeManager.DEFAULT

    // Channels state
    private var categories: List<LiveCategory> = emptyList()
    private var allChannels: List<LiveChannel> = emptyList()
    private val categoryChannelsCache = mutableMapOf<String, List<LiveChannel>>()
    private var favoritesMap = linkedMapOf<String, LiveChannel>()
    private var currentCategoryId = "all"
    private var activeStreamId: String? = null
    private var channelsLoaded = false
    private var channelsLoading = false

    // Schedule & News state
    private var scheduleLoaded = false
    private var cachedMatches: List<MatchUiItem> = emptyList()
    private var newsLoaded = false
    private var cachedNews: List<NewsUiItem> = emptyList()

    // VOD state
    private var vodMovies: List<VodItem> = emptyList()
    private var vodSeries: List<VodItem> = emptyList()
    private var vodItems: List<VodItem> = emptyList()
    private var vodLoaded = false
    private var vodLoading = false
    private var currentVodFilter = "series"
    private var currentEpisodesSeriesName = ""
    private var currentEpisodesMap: Map<String, List<EpisodeItem>> = emptyMap()

    // Fullscreen state
    private var fullscreenTarget: String? = null // "ch" or "vod"
    private var fullscreenSavedLayoutParams: ViewGroup.LayoutParams? = null

    private lateinit var categoryAdapter: CategoryAdapter
    private lateinit var channelAdapter: ChannelAdapter
    private lateinit var matchAdapter: MatchAdapter
    private lateinit var newsAdapter: NewsAdapter
    private lateinit var vodAdapter: VodAdapter
    private lateinit var episodesAdapter: EpisodesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val app = application as ScreenStarApp
        prefs = PreferencesManager(this)
        repository = StreamRepository(app.httpClient, prefs)
        favoritesMap = prefs.getFavorites()

        currentLang = Localization.detectLanguage(prefs.langSetting)
        currentPalette = ThemeManager.paletteFor(prefs.theme)

        setupInsets()
        setupLogoAndMenu()
        setupPlayers()
        setupLists()
        setupSettingsScreen()
        setupBackNavigation()

        applyLanguage()
        applyTheme()

        // Preload channels right after initial frame, matching HTML 100ms preload
        binding.root.postDelayed({ loadChannels() }, 100L)
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootContainer) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            listOf(
                binding.mainMenuContainer,
                binding.channelsView.root,
                binding.scheduleView.root,
                binding.newsView.root,
                binding.vodView.root,
                binding.episodesView.root,
                binding.vodPlayerView.root,
                binding.settingsView.root
            ).forEach { view ->
                view.setPadding(0, bars.top, 0, bars.bottom)
            }
            insets
        }
    }

    private fun setupLogoAndMenu() {
        binding.appLogoImage.load(AppConfig.LOGO_URL)
        binding.cardChannels.setOnClickListener { openChannels() }
        binding.cardSeries.setOnClickListener { openVod() }
        binding.cardSchedule.setOnClickListener { openSchedule() }
        binding.cardNews.setOnClickListener { openNews() }
        binding.cardSettings.setOnClickListener { openSettings() }

        val maxGridPx = (560f * resources.displayMetrics.density).toInt()
        binding.mainMenuContainer.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            val avail = v.width - v.paddingLeft - v.paddingRight
            val targetW = if (avail > maxGridPx) maxGridPx else ViewGroup.LayoutParams.MATCH_PARENT
            val lp = binding.bentoGrid.layoutParams
            if (lp.width != targetW) {
                lp.width = targetW
                binding.bentoGrid.layoutParams = lp
            }
        }
    }

    private fun setupPlayers() {
        val app = application as ScreenStarApp
        chPlayerManager = StreamPlayerManager(this, app.httpClient, isLive = true)
        vodPlayerManager = StreamPlayerManager(this, app.httpClient, isLive = false)

        chOverlay = PlayerOverlayController(
            binding = binding.channelsView.chPlayer,
            playerManager = chPlayerManager,
            isLive = true,
            getStretch = { prefs.chStretch },
            saveStretch = { prefs.chStretch = it },
            onBackClick = {
                if (fullscreenTarget == "ch") exitFullscreen() else closeChannels()
            },
            onToggleFullscreen = { toggleFullscreen("ch") }
        )

        vodOverlay = PlayerOverlayController(
            binding = binding.vodPlayerView.vodPlayer,
            playerManager = vodPlayerManager,
            isLive = false,
            getStretch = { prefs.vodStretch },
            saveStretch = { prefs.vodStretch = it },
            onBackClick = {
                if (fullscreenTarget == "vod") exitFullscreen() else closeVodPlayer()
            },
            onToggleFullscreen = { toggleFullscreen("vod") }
        )
    }

    private fun setupLists() {
        // Channels + Categories
        categoryAdapter = CategoryAdapter { selectCategory(it) }
        binding.channelsView.rvCategories.layoutManager = LinearLayoutManager(this)
        binding.channelsView.rvCategories.adapter = categoryAdapter

        channelAdapter = ChannelAdapter(
            isFavorite = { favoritesMap.containsKey(it) },
            onChannelClick = { playChannel(it, autoplayMuted = false) },
            onFavoriteToggle = { toggleFavorite(it) }
        )
        binding.channelsView.rvChannels.layoutManager = LinearLayoutManager(this)
        binding.channelsView.rvChannels.adapter = channelAdapter

        binding.channelsView.etChSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderChannels()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Schedule
        matchAdapter = MatchAdapter()
        binding.scheduleView.rvSchedule.layoutManager = LinearLayoutManager(this)
        binding.scheduleView.rvSchedule.adapter = matchAdapter
        binding.scheduleView.btnScheduleBack.setOnClickListener { closeSchedule() }

        // News
        newsAdapter = NewsAdapter()
        binding.newsView.rvNews.layoutManager = LinearLayoutManager(this)
        binding.newsView.rvNews.adapter = newsAdapter
        binding.newsView.btnNewsBack.setOnClickListener { closeNews() }

        // VOD Grid (3 columns on phones, 4 columns on >=500dp)
        val widthDp = resources.configuration.screenWidthDp
        val spanCount = when {
            widthDp >= 500 -> 4
            widthDp < 340 -> 2
            else -> 3
        }
        vodAdapter = VodAdapter { onVodItemClick(it) }
        binding.vodView.rvVod.layoutManager = GridLayoutManager(this, spanCount)
        binding.vodView.rvVod.adapter = vodAdapter
        binding.vodView.btnVodBack.setOnClickListener { closeVod() }
        binding.vodView.tabSeries.setOnClickListener { setVodFilter("series") }
        binding.vodView.tabMovies.setOnClickListener { setVodFilter("movie") }
        binding.vodView.btnVodRetry.setOnClickListener { reloadVod() }
        binding.vodView.etVodSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                renderVodGrid()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Episodes
        episodesAdapter = EpisodesAdapter { playEpisode(it) }
        binding.episodesView.rvEpisodes.layoutManager = LinearLayoutManager(this)
        binding.episodesView.rvEpisodes.adapter = episodesAdapter
        binding.episodesView.btnEpisodesBack.setOnClickListener { closeEpisodes() }
    }

    private fun setupSettingsScreen() {
        val sv = binding.settingsView
        sv.btnSettingsBack.setOnClickListener { closeSettings() }
        sv.rowSettingsTheme.setOnClickListener {
            SettingsDialogs.showThemeDialog(this, prefs.theme, currentLang, currentPalette) { chosen ->
                prefs.theme = chosen
                currentPalette = ThemeManager.paletteFor(chosen)
                applyTheme()
            }
        }
        sv.rowSettingsPlayer.setOnClickListener {
            SettingsDialogs.showPlayerModeDialog(this, prefs.playerMode, currentLang, currentPalette) { chosen ->
                prefs.playerMode = chosen
            }
        }
        sv.rowSettingsLanguage.setOnClickListener {
            SettingsDialogs.showLanguageDialog(this, prefs.langSetting, currentLang, currentPalette) { chosen ->
                prefs.langSetting = chosen
                currentLang = Localization.detectLanguage(chosen)
                applyLanguage()
            }
        }
        sv.rowSettingsSupport.setOnClickListener {
            SettingsDialogs.showSupportDialog(this, currentLang, currentPalette)
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when {
                    fullscreenTarget != null -> exitFullscreen()
                    binding.vodPlayerView.root.visibility == View.VISIBLE -> closeVodPlayer()
                    binding.episodesView.root.visibility == View.VISIBLE -> closeEpisodes()
                    binding.vodView.root.visibility == View.VISIBLE -> closeVod()
                    binding.channelsView.root.visibility == View.VISIBLE -> closeChannels()
                    binding.scheduleView.root.visibility == View.VISIBLE -> closeSchedule()
                    binding.newsView.root.visibility == View.VISIBLE -> closeNews()
                    binding.settingsView.root.visibility == View.VISIBLE -> closeSettings()
                    else -> finish()
                }
            }
        })
    }

    private fun applyTheme() {
        val p = currentPalette
        val density = resources.displayMetrics.density

        binding.glowBackground.setThemePalette(p)
        listOf(
            binding.glowCardChannels,
            binding.glowCardSeries,
            binding.glowCardSchedule,
            binding.glowCardNews,
            binding.glowCardSettings
        ).forEach { it.background = ThemeManager.createCardRadialGlow(p) }

        ThemeManager.applyGradientIcon(binding.iconChannels, R.drawable.ic_menu_channels, p)
        ThemeManager.applyGradientIcon(binding.iconSeries, R.drawable.ic_menu_series, p)
        ThemeManager.applyGradientIcon(binding.iconSchedule, R.drawable.ic_menu_schedule, p)
        ThemeManager.applyGradientIcon(binding.iconNews, R.drawable.ic_menu_news, p)
        ThemeManager.applyGradientIcon(binding.iconSettings, R.drawable.ic_menu_settings, p)

        // Settings icons
        val sv = binding.settingsView
        sv.iconBgTheme.background = GradientDrawable().apply {
            setColor(ThemeManager.alphaAccent1(p, 38))
            cornerRadius = 12f * density
        }
        sv.ivSettingsTheme.setColorFilter(p.accent2)

        sv.iconBgPlayer.background = GradientDrawable().apply {
            setColor(ThemeManager.alphaAccent1(p, 38))
            cornerRadius = 12f * density
        }
        sv.ivSettingsPlayer.setColorFilter(p.accent2)

        sv.iconBgLanguage.background = GradientDrawable().apply {
            setColor(Color.argb(51, 41, 161, 217))
            cornerRadius = 12f * density
        }
        sv.ivSettingsLanguage.setColorFilter(Color.parseColor("#29A1D9"))

        sv.iconBgSupport.background = GradientDrawable().apply {
            setColor(ThemeManager.alphaAccent1(p, 38))
            cornerRadius = 12f * density
        }
        sv.ivSettingsSupport.setColorFilter(p.accent2)

        binding.vodView.btnVodRetry.background = ThemeManager.createPillGradient(p, 14f, density)
        binding.episodesView.btnEpisodesRetry.background = ThemeManager.createPillGradient(p, 14f, density)

        chOverlay.applyThemeAndLanguage(p, currentLang)
        vodOverlay.applyThemeAndLanguage(p, currentLang)

        updateVodTabStyles()
        if (allChannels.isNotEmpty()) {
            renderCategories()
            renderChannels()
        }
        if (vodItems.isNotEmpty()) renderVodGrid()
        if (cachedMatches.isNotEmpty()) matchAdapter.submit(cachedMatches, currentLang, p)
        if (cachedNews.isNotEmpty()) newsAdapter.submit(cachedNews, currentLang, p)
    }

    private fun applyLanguage() {
        val dir = if (Localization.isRtl(currentLang)) View.LAYOUT_DIRECTION_RTL else View.LAYOUT_DIRECTION_LTR
        binding.rootContainer.layoutDirection = dir

        binding.titleChannels.text = Localization.t(currentLang, "channels")
        binding.titleSeries.text = Localization.t(currentLang, "series")
        binding.titleSchedule.text = Localization.t(currentLang, "schedule")
        binding.titleNews.text = Localization.t(currentLang, "news")
        binding.titleSettings.text = Localization.t(currentLang, "settings")

        binding.channelsView.etChSearch.hint = Localization.t(currentLang, "search")
        binding.vodView.etVodSearch.hint = Localization.t(currentLang, "search")
        binding.vodView.tabSeries.text = Localization.t(currentLang, "series")
        binding.vodView.tabMovies.text = Localization.t(currentLang, "movies")

        binding.settingsView.tvSettingsTheme.text = Localization.t(currentLang, "theme")
        binding.settingsView.tvSettingsPlayer.text = Localization.t(currentLang, "player")
        binding.settingsView.tvSettingsLanguage.text = Localization.t(currentLang, "language")
        binding.settingsView.tvSettingsSupport.text = Localization.t(currentLang, "technical_support")

        chOverlay.applyThemeAndLanguage(currentPalette, currentLang)
        vodOverlay.applyThemeAndLanguage(currentPalette, currentLang)

        if (allChannels.isNotEmpty()) {
            renderCategories()
            renderChannels()
        }
        if (vodItems.isNotEmpty()) renderVodGrid()
        if (cachedMatches.isNotEmpty()) matchAdapter.submit(cachedMatches, currentLang, currentPalette)
        if (cachedNews.isNotEmpty()) newsAdapter.submit(cachedNews, currentLang, currentPalette)
    }

    // ==================== Channels ====================
    private fun openChannels() {
        binding.channelsView.root.visibility = View.VISIBLE
        chOverlay.hideControlsImmediately()
        if (!channelsLoaded && !channelsLoading) {
            loadChannels()
        } else if (channelsLoaded && activeStreamId == null && allChannels.isNotEmpty()) {
            playChannel(allChannels[0], autoplayMuted = true)
        }
    }

    private fun closeChannels() {
        binding.channelsView.root.visibility = View.GONE
        chPlayerManager.stopAndClear()
        chOverlay.setTitle("—")
        activeStreamId = null
    }

    private fun loadChannels() {
        if (channelsLoaded || channelsLoading) return
        channelsLoading = true
        binding.channelsView.tvCatState.visibility = View.VISIBLE
        binding.channelsView.tvCatState.text = Localization.t(currentLang, "loading")
        binding.channelsView.tvChState.visibility = View.VISIBLE
        binding.channelsView.tvChState.text = Localization.t(currentLang, "loading_channels")

        lifecycleScope.launch {
            runCatching { repository.fetchLiveCategoriesAndStreams() }
                .onSuccess { (cats, streams) ->
                    categories = cats
                    allChannels = streams
                    channelsLoaded = true
                    channelsLoading = false
                    binding.channelsView.tvCatState.visibility = View.GONE
                    binding.channelsView.tvChState.visibility = View.GONE
                    renderCategories()
                    renderChannels()
                    if (binding.channelsView.root.visibility == View.VISIBLE &&
                        activeStreamId == null &&
                        allChannels.isNotEmpty()
                    ) {
                        playChannel(allChannels[0], autoplayMuted = true)
                    }
                }
                .onFailure {
                    channelsLoading = false
                    binding.channelsView.tvCatState.text = Localization.t(currentLang, "error_load")
                    binding.channelsView.tvChState.text = Localization.t(currentLang, "error_load")
                    binding.channelsView.tvChState.setTextColor(Color.parseColor("#FF7777"))
                }
        }
    }

    private fun renderCategories() {
        val list = mutableListOf(
            LiveCategory("__favorites__", Localization.t(currentLang, "favorites")),
            LiveCategory("all", Localization.t(currentLang, "all"))
        )
        list.addAll(categories)
        categoryAdapter.submit(list, currentCategoryId, currentPalette)
    }

    private fun selectCategory(categoryId: String) {
        chOverlay.hideControlsImmediately()
        currentCategoryId = categoryId
        renderCategories()

        if (categoryId == "__favorites__" || categoryId == "all" || categoryChannelsCache.containsKey(categoryId)) {
            renderChannels()
            binding.channelsView.rvChannels.scrollToPosition(0)
            return
        }

        val localFiltered = allChannels.filter { (it.categoryId ?: "").trim() == categoryId.trim() }
        if (localFiltered.isNotEmpty()) {
            renderChannels()
            binding.channelsView.rvChannels.scrollToPosition(0)
            return
        }

        binding.channelsView.tvChState.visibility = View.VISIBLE
        binding.channelsView.tvChState.text = Localization.t(currentLang, "loading_channels")
        lifecycleScope.launch {
            runCatching { repository.fetchCategoryStreams(categoryId) }
                .onSuccess { list ->
                    categoryChannelsCache[categoryId] = list
                    if (currentCategoryId == categoryId) {
                        binding.channelsView.tvChState.visibility = View.GONE
                        renderChannels()
                        binding.channelsView.rvChannels.scrollToPosition(0)
                    }
                }
                .onFailure {
                    if (currentCategoryId == categoryId) {
                        binding.channelsView.tvChState.visibility = View.VISIBLE
                        binding.channelsView.tvChState.text = Localization.t(currentLang, "error_load")
                    }
                }
        }
    }

    private fun renderChannels() {
        var baseList: List<LiveChannel> = when {
            currentCategoryId == "__favorites__" -> favoritesMap.values.toList()
            currentCategoryId == "all" -> allChannels
            categoryChannelsCache.containsKey(currentCategoryId) -> categoryChannelsCache[currentCategoryId].orEmpty()
            else -> allChannels.filter { (it.categoryId ?: "").trim() == currentCategoryId.trim() }
        }

        val query = binding.channelsView.etChSearch.text?.toString()?.trim()?.lowercase().orEmpty()
        if (query.isNotEmpty()) {
            baseList = baseList.filter { ch ->
                val arName = Localization.getArabicChannelName(ch.name).lowercase()
                val orig = (ch.name ?: "").lowercase()
                arName.contains(query) || orig.contains(query)
            }
        }

        if (baseList.isEmpty()) {
            binding.channelsView.tvChState.visibility = View.VISIBLE
            if (currentCategoryId == "__favorites__") {
                binding.channelsView.tvChState.setTextColor(currentPalette.accent1)
                binding.channelsView.tvChState.text = Localization.t(currentLang, "no_favorites")
            } else {
                binding.channelsView.tvChState.setTextColor(Color.parseColor("#9A9A9A"))
                binding.channelsView.tvChState.text = Localization.t(currentLang, "no_content")
            }
        } else {
            binding.channelsView.tvChState.visibility = View.GONE
        }

        channelAdapter.submit(baseList, activeStreamId, currentPalette)
    }

    private fun toggleFavorite(ch: LiveChannel) {
        if (favoritesMap.containsKey(ch.streamId)) {
            favoritesMap.remove(ch.streamId)
        } else {
            favoritesMap[ch.streamId] = ch
        }
        prefs.saveFavorites(favoritesMap)
        renderChannels()
    }

    private fun playChannel(ch: LiveChannel, autoplayMuted: Boolean) {
        chOverlay.hideControlsImmediately()
        activeStreamId = ch.streamId
        val displayTitle = Localization.getArabicChannelName(ch.name)
        chOverlay.setTitle(displayTitle)
        renderChannels()

        val url = AppConfig.liveStreamUrl(ch.streamId)
        if (prefs.playerMode == "external") {
            chPlayerManager.stopAndClear()
            ExternalPlayerHelper.openExternalPlayer(this, url, displayTitle)
            return
        }

        chOverlay.showSpinner()
        chPlayerManager.playUrl(url, muted = autoplayMuted)
    }

    // ==================== Schedule ====================
    private fun openSchedule() {
        binding.scheduleView.root.visibility = View.VISIBLE
        if (!scheduleLoaded) loadSchedule()
    }

    private fun closeSchedule() {
        binding.scheduleView.root.visibility = View.GONE
    }

    private fun loadSchedule() {
        binding.scheduleView.tvScheduleState.visibility = View.VISIBLE
        binding.scheduleView.tvScheduleState.text = Localization.t(currentLang, "loading_matches")
        lifecycleScope.launch {
            runCatching { repository.fetchScheduleMatches() }
                .onSuccess { matches ->
                    scheduleLoaded = true
                    cachedMatches = matches
                    if (matches.isEmpty()) {
                        binding.scheduleView.tvScheduleState.text = Localization.t(currentLang, "no_content")
                    } else {
                        binding.scheduleView.tvScheduleState.visibility = View.GONE
                        matchAdapter.submit(matches, currentLang, currentPalette)
                    }
                }
                .onFailure {
                    binding.scheduleView.tvScheduleState.setTextColor(Color.parseColor("#FF7777"))
                    binding.scheduleView.tvScheduleState.text = Localization.t(currentLang, "error_load")
                }
        }
    }

    // ==================== News ====================
    private fun openNews() {
        binding.newsView.root.visibility = View.VISIBLE
        if (!newsLoaded) loadNews()
    }

    private fun closeNews() {
        binding.newsView.root.visibility = View.GONE
    }

    private fun loadNews() {
        binding.newsView.tvNewsState.visibility = View.VISIBLE
        binding.newsView.tvNewsState.text = Localization.t(currentLang, "loading_news")
        lifecycleScope.launch {
            runCatching { repository.fetchNews() }
                .onSuccess { articles ->
                    newsLoaded = true
                    cachedNews = articles
                    if (articles.isEmpty()) {
                        binding.newsView.tvNewsState.text = Localization.t(currentLang, "no_content")
                    } else {
                        binding.newsView.tvNewsState.visibility = View.GONE
                        newsAdapter.submit(articles, currentLang, currentPalette)
                    }
                }
                .onFailure {
                    binding.newsView.tvNewsState.setTextColor(Color.parseColor("#FF7777"))
                    binding.newsView.tvNewsState.text = Localization.t(currentLang, "error_load")
                }
        }
    }

    // ==================== VOD (Movies & Series) ====================
    private fun openVod() {
        binding.vodView.root.visibility = View.VISIBLE
        if (!vodLoaded && !vodLoading) loadVod()
    }

    private fun closeVod() {
        binding.vodView.root.visibility = View.GONE
    }

    private fun loadVod(forceRefresh: Boolean = false) {
        vodLoading = true
        binding.vodView.vodStateContainer.visibility = View.VISIBLE
        binding.vodView.btnVodRetry.visibility = View.GONE
        binding.vodView.tvVodState.setTextColor(Color.parseColor("#9A9A9A"))
        binding.vodView.tvVodState.text = Localization.t(currentLang, "loading_vod")

        lifecycleScope.launch {
            runCatching { repository.fetchVodData(forceRefresh) }
                .onSuccess { (movies, series) ->
                    vodLoading = false
                    vodLoaded = true
                    vodMovies = movies
                    vodSeries = series
                    if (movies.isEmpty() && series.isEmpty()) {
                        binding.vodView.vodStateContainer.visibility = View.VISIBLE
                        binding.vodView.tvVodState.text = "❌ ${Localization.t(currentLang, "error_load")}\n${Localization.t(currentLang, "error_retry")}"
                        binding.vodView.btnVodRetry.visibility = View.VISIBLE
                        binding.vodView.btnVodRetry.text = Localization.t(currentLang, "retry")
                        return@onSuccess
                    }
                    vodItems = interleaveVod(movies, series).take(AppConfig.MAX_VOD_ITEMS)
                    binding.vodView.vodStateContainer.visibility = View.GONE
                    renderVodGrid()
                    launch { repository.preloadTopSeries(series) }
                }
                .onFailure {
                    vodLoading = false
                    binding.vodView.vodStateContainer.visibility = View.VISIBLE
                    binding.vodView.tvVodState.text = "❌ ${Localization.t(currentLang, "error_load")}"
                    binding.vodView.btnVodRetry.visibility = View.VISIBLE
                    binding.vodView.btnVodRetry.text = Localization.t(currentLang, "retry")
                }
        }
    }

    private fun reloadVod() {
        vodLoaded = false
        vodLoading = false
        vodMovies = emptyList()
        vodSeries = emptyList()
        vodItems = emptyList()
        prefs.clearVodCache()
        loadVod(forceRefresh = true)
    }

    private fun interleaveVod(movies: List<VodItem>, series: List<VodItem>): List<VodItem> {
        val out = mutableListOf<VodItem>()
        val max = maxOf(movies.size, series.size)
        for (i in 0 until max) {
            if (i < movies.size) out.add(movies[i])
            if (i < series.size) out.add(series[i])
        }
        return out
    }

    private fun setVodFilter(filter: String) {
        currentVodFilter = filter
        updateVodTabStyles()
        renderVodGrid()
    }

    private fun updateVodTabStyles() {
        val density = resources.displayMetrics.density
        val activeDrawable = ThemeManager.createPillGradient(currentPalette, 40f, density)
        val isSeries = currentVodFilter == "series"

        binding.vodView.tabSeries.background = if (isSeries) activeDrawable else null
        binding.vodView.tabSeries.setTextColor(if (isSeries) Color.WHITE else Color.parseColor("#8B8B8B"))

        binding.vodView.tabMovies.background = if (!isSeries) activeDrawable else null
        binding.vodView.tabMovies.setTextColor(if (!isSeries) Color.WHITE else Color.parseColor("#8B8B8B"))
    }

    private fun renderVodGrid() {
        var list = vodItems.filter { it.type == currentVodFilter }
        val query = binding.vodView.etVodSearch.text?.toString()?.trim()?.lowercase().orEmpty()
        if (query.isNotEmpty()) {
            list = list.filter { it.title.lowercase().contains(query) }
        }

        if (list.isEmpty() && vodLoaded) {
            binding.vodView.vodStateContainer.visibility = View.VISIBLE
            binding.vodView.btnVodRetry.visibility = View.GONE
            binding.vodView.tvVodState.text = Localization.t(currentLang, "no_content")
        } else if (list.isNotEmpty()) {
            binding.vodView.vodStateContainer.visibility = View.GONE
        }
        vodAdapter.submit(list, currentLang, currentPalette)
    }

    private fun onVodItemClick(item: VodItem) {
        if (item.type == "movie") {
            val url = AppConfig.movieStreamUrl(item.id, item.ext)
            if (prefs.playerMode == "internal") {
                openVodPlayer(url, item.title, "")
            } else {
                ExternalPlayerHelper.openExternalPlayer(this, url, item.title)
            }
        } else {
            openSeriesDetail(item)
        }
    }

    private fun openSeriesDetail(item: VodItem) {
        currentEpisodesSeriesName = item.title
        binding.episodesView.tvEpisodesTitle.text = item.title.ifBlank { Localization.t(currentLang, "series") }
        binding.episodesView.root.visibility = View.VISIBLE

        val cached = repository.getCachedSeriesEpisodes(item.id)
        if (cached != null) {
            renderEpisodes(cached)
            return
        }

        binding.episodesView.episodesStateContainer.visibility = View.VISIBLE
        binding.episodesView.btnEpisodesRetry.visibility = View.GONE
        binding.episodesView.tvEpisodesState.text = Localization.t(currentLang, "loading_episodes")
        episodesAdapter.submit(emptyList(), currentLang, currentPalette)

        lifecycleScope.launch {
            runCatching { repository.fetchSeriesInfo(item.id) }
                .onSuccess { epsMap ->
                    renderEpisodes(epsMap)
                }
                .onFailure {
                    binding.episodesView.episodesStateContainer.visibility = View.VISIBLE
                    binding.episodesView.tvEpisodesState.setTextColor(Color.parseColor("#FF7777"))
                    binding.episodesView.tvEpisodesState.text = Localization.t(currentLang, "error_load")
                    binding.episodesView.btnEpisodesRetry.visibility = View.VISIBLE
                    binding.episodesView.btnEpisodesRetry.text = Localization.t(currentLang, "retry")
                    binding.episodesView.btnEpisodesRetry.setOnClickListener { openSeriesDetail(item) }
                }
        }
    }

    private fun renderEpisodes(episodes: Map<String, List<EpisodeItem>>) {
        currentEpisodesMap = episodes
        val seasons = episodes.keys
            .mapNotNull { it.toIntOrNull()?.to(it) }
            .sortedBy { it.first }
            .map { it.second }

        val rows = mutableListOf<EpisodeRow>()
        for (seasonKey in seasons) {
            val eps = episodes[seasonKey].orEmpty()
            if (eps.isEmpty()) continue
            rows.add(EpisodeRow.SeasonHeader("${Localization.t(currentLang, "season")} $seasonKey"))
            eps.forEach { rows.add(EpisodeRow.Episode(it)) }
        }

        if (rows.isEmpty()) {
            binding.episodesView.episodesStateContainer.visibility = View.VISIBLE
            binding.episodesView.tvEpisodesState.text = Localization.t(currentLang, "no_content")
        } else {
            binding.episodesView.episodesStateContainer.visibility = View.GONE
        }
        episodesAdapter.submit(rows, currentLang, currentPalette)
    }

    private fun closeEpisodes() {
        binding.episodesView.root.visibility = View.GONE
    }

    private fun playEpisode(ep: EpisodeItem) {
        val url = AppConfig.seriesStreamUrl(ep.id, ep.containerExtension ?: "mp4")
        if (prefs.playerMode == "internal") {
            openVodPlayer(url, currentEpisodesSeriesName, ep.title ?: "")
        } else {
            ExternalPlayerHelper.openExternalPlayer(this, url, currentEpisodesSeriesName)
        }
    }

    // ==================== VOD Player ====================
    private fun openVodPlayer(url: String, title: String, subtitle: String) {
        binding.vodPlayerView.root.visibility = View.VISIBLE
        binding.vodPlayerView.tvVodInfoTitle.text = title.ifBlank { "—" }
        binding.vodPlayerView.tvVodInfoSub.text = subtitle
        vodOverlay.setTitle(title)
        vodOverlay.showSpinner()
        vodPlayerManager.playUrl(url, muted = false)
    }

    private fun closeVodPlayer() {
        binding.vodPlayerView.root.visibility = View.GONE
        vodPlayerManager.stopAndClear()
    }

    // ==================== Settings ====================
    private fun openSettings() {
        binding.settingsView.root.visibility = View.VISIBLE
    }

    private fun closeSettings() {
        binding.settingsView.root.visibility = View.GONE
    }

    // ==================== Fullscreen ====================
    private fun toggleFullscreen(target: String) {
        if (fullscreenTarget != null) {
            exitFullscreen()
            return
        }
        fullscreenTarget = target
        val playerView = if (target == "ch") {
            binding.channelsView.chPlayer.root
        } else {
            binding.vodPlayerView.vodPlayer.root
        }

        fullscreenSavedLayoutParams = playerView.layoutParams
        (playerView.parent as? ViewGroup)?.removeView(playerView)
        binding.fullscreenPlayerHost.visibility = View.VISIBLE
        binding.fullscreenPlayerHost.addView(
            playerView,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val controller = WindowInsetsControllerCompat(window, binding.root)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        if (target == "ch") chOverlay.setFullscreenState(true) else vodOverlay.setFullscreenState(true)
    }

    private fun exitFullscreen() {
        val target = fullscreenTarget ?: return
        fullscreenTarget = null

        val playerView = if (target == "ch") {
            binding.channelsView.chPlayer.root
        } else {
            binding.vodPlayerView.vodPlayer.root
        }

        binding.fullscreenPlayerHost.removeView(playerView)
        binding.fullscreenPlayerHost.visibility = View.GONE

        val host = if (target == "ch") {
            binding.channelsView.chPlayerAspectContainer
        } else {
            binding.vodPlayerView.vodPlayerAspectContainer
        }
        val restoredParams = fullscreenSavedLayoutParams ?: ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        fullscreenSavedLayoutParams = null
        host.addView(playerView, restoredParams)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        WindowInsetsControllerCompat(window, binding.root).show(WindowInsetsCompat.Type.systemBars())

        if (target == "ch") chOverlay.setFullscreenState(false) else vodOverlay.setFullscreenState(false)
    }

    override fun onStop() {
        super.onStop()
        if (chPlayerManager.isPlaying()) chPlayerManager.togglePlayPause()
        if (vodPlayerManager.isPlaying()) vodPlayerManager.togglePlayPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        chOverlay.destroy()
        vodOverlay.destroy()
        chPlayerManager.release()
        vodPlayerManager.release()
    }
}
