package com.screenstar.app.player

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.screenstar.app.R
import com.screenstar.app.databinding.ViewNativePlayerBinding
import com.screenstar.app.util.Localization
import com.screenstar.app.util.ThemeManager
import com.screenstar.app.util.ThemePalette
import java.util.Locale

class PlayerOverlayController(
    private val binding: ViewNativePlayerBinding,
    private val playerManager: StreamPlayerManager,
    private val isLive: Boolean,
    private val getStretch: () -> Boolean,
    private val saveStretch: (Boolean) -> Unit,
    private val onBackClick: () -> Unit,
    private val onToggleFullscreen: () -> Unit
) {
    private val handler = Handler(Looper.getMainLooper())
    private var controlsVisible = false
    private var isFullscreen = false
    private var isMuted = false
    private var savedVolume = 1f
    private var currentLang = "ar"
    private var palette = ThemeManager.DEFAULT
    private var isSeeking = false

    private val hideRunnable = Runnable {
        if (playerManager.isPlaying()) {
            setControlsVisible(false)
        }
    }

    private val progressRunnable = object : Runnable {
        override fun run() {
            if (!isLive && playerManager.isPlaying()) {
                playerManager.emitProgress()
            }
            handler.postDelayed(this, 500)
        }
    }

    private val qualityAdapter = QualityAdapter { level ->
        playerManager.selectQuality(level.index)
        binding.qualityMenu.visibility = View.GONE
        refreshQualityList()
    }

    init {
        playerManager.attachPlayerView(binding.exoPlayerView)
        playerManager.setStretched(getStretch())

        binding.rvQualityList.layoutManager = LinearLayoutManager(binding.root.context)
        binding.rvQualityList.adapter = qualityAdapter

        if (isLive) {
            binding.seekProgress.visibility = View.GONE
            binding.btnRew10.visibility = View.GONE
            binding.btnFwd10.visibility = View.GONE
            binding.liveBadge.visibility = View.VISIBLE
            binding.tvPlayerTime.text = "● LIVE"
        } else {
            binding.seekProgress.visibility = View.VISIBLE
            binding.btnRew10.visibility = View.VISIBLE
            binding.btnFwd10.visibility = View.VISIBLE
            binding.liveBadge.visibility = View.GONE
            binding.tvPlayerTime.text = "00:00 / 00:00"
        }

        binding.playerContainer.setOnClickListener {
            if (binding.qualityMenu.visibility == View.VISIBLE) {
                binding.qualityMenu.visibility = View.GONE
                return@setOnClickListener
            }
            if (!playerManager.isPlaying()) {
                setControlsVisible(true)
            } else {
                setControlsVisible(!controlsVisible)
            }
        }

        binding.btnPlayerBack.setOnClickListener { onBackClick() }
        binding.btnPlayPause.setOnClickListener {
            playerManager.togglePlayPause()
            resetAutoHide()
        }
        binding.btnBigPlay.setOnClickListener {
            playerManager.togglePlayPause()
            resetAutoHide()
        }
        binding.btnRew10.setOnClickListener {
            playerManager.seekBy(-10_000L)
            resetAutoHide()
        }
        binding.btnFwd10.setOnClickListener {
            playerManager.seekBy(10_000L)
            resetAutoHide()
        }
        binding.btnMute.setOnClickListener {
            isMuted = !isMuted
            playerManager.setMuted(isMuted, savedVolume)
            updateVolumeIcon()
            resetAutoHide()
        }

        binding.seekVolume.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    savedVolume = progress / 100f
                    isMuted = progress == 0
                    playerManager.setVolume(savedVolume)
                    updateVolumeIcon()
                    resetAutoHide()
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        binding.seekProgress.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {}
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                isSeeking = true
                handler.removeCallbacks(hideRunnable)
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                isSeeking = false
                val fraction = (seekBar?.progress ?: 0) / 1000f
                playerManager.seekToFraction(fraction)
                resetAutoHide()
            }
        })

        binding.btnStretch.setOnClickListener {
            val next = !getStretch()
            saveStretch(next)
            playerManager.setStretched(next)
            updateStretchButton(next)
            resetAutoHide()
        }

        binding.btnFullscreen.setOnClickListener {
            onToggleFullscreen()
            resetAutoHide()
        }

        binding.btnQuality.setOnClickListener {
            if (binding.qualityMenu.visibility == View.VISIBLE) {
                binding.qualityMenu.visibility = View.GONE
            } else {
                refreshQualityList()
                binding.qualityMenu.visibility = View.VISIBLE
            }
            resetAutoHide()
        }

        playerManager.setListener(object : StreamPlayerManager.Listener {
            override fun onBufferingChanged(isBuffering: Boolean) {
                binding.playerSpinner.visibility = if (isBuffering) View.VISIBLE else View.GONE
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                val iconRes = if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                binding.btnPlayPause.setImageResource(iconRes)
                binding.btnBigPlay.setImageResource(iconRes)
                binding.btnBigPlay.visibility = if (isPlaying) View.GONE else View.VISIBLE
                if (!isPlaying) {
                    setControlsVisible(true)
                    handler.removeCallbacks(hideRunnable)
                } else {
                    resetAutoHide()
                }
            }

            override fun onProgressChanged(positionMs: Long, durationMs: Long, bufferedMs: Long) {
                if (isLive || isSeeking) return
                if (durationMs > 0) {
                    binding.seekProgress.progress = ((positionMs * 1000L) / durationMs).toInt().coerceIn(0, 1000)
                    binding.seekProgress.secondaryProgress = ((bufferedMs * 1000L) / durationMs).toInt().coerceIn(0, 1000)
                    binding.tvPlayerTime.text = "${formatTime(positionMs / 1000)} / ${formatTime(durationMs / 1000)}"
                }
            }

            override fun onTracksUpdated() {
                refreshQualityList()
            }

            override fun onError() {
                binding.playerSpinner.visibility = View.GONE
            }
        })

        updateStretchButton(getStretch())
        updateVolumeIcon()
        handler.post(progressRunnable)
    }

    fun setTitle(title: String) {
        binding.tvPlayerTitle.text = title.ifBlank { "—" }
    }

    fun showSpinner() {
        binding.playerSpinner.visibility = View.VISIBLE
    }

    fun hideControlsImmediately() {
        setControlsVisible(false)
    }

    fun setFullscreenState(fullscreen: Boolean) {
        isFullscreen = fullscreen
        binding.btnFullscreen.setImageResource(
            if (fullscreen) R.drawable.ic_fullscreen_exit else R.drawable.ic_fullscreen
        )
    }

    fun applyThemeAndLanguage(newPalette: ThemePalette, lang: String) {
        palette = newPalette
        currentLang = lang
        binding.playerSpinner.setThemePalette(palette)
        binding.tvQualityMenuHeader.text = Localization.t(lang, "quality")

        val density = binding.root.resources.displayMetrics.density
        binding.liveBadge.background = GradientDrawable().apply {
            setColor(ThemeManager.alphaAccent1(palette, 46))
            setStroke((1 * density).toInt(), ThemeManager.alphaAccent1(palette, 115))
            cornerRadius = 20 * density
        }
        binding.liveDot.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(palette.accent1)
        }
        if (isLive) {
            binding.tvPlayerTime.setTextColor(palette.accent1)
        }
        binding.seekProgress.progressTintList = ColorStateList.valueOf(palette.accent1)
        binding.seekProgress.thumbTintList = ColorStateList.valueOf(Color.WHITE)
        updateStretchButton(getStretch())
        refreshQualityList()
    }

    private fun updateStretchButton(stretched: Boolean) {
        binding.btnStretch.setColorFilter(if (stretched) palette.accent1 else Color.WHITE)
    }

    private fun updateVolumeIcon() {
        val icon = if (isMuted || savedVolume <= 0f) R.drawable.ic_vol_mute else R.drawable.ic_vol_up
        binding.btnMute.setImageResource(icon)
    }

    private fun setControlsVisible(visible: Boolean) {
        controlsVisible = visible
        binding.playerUiOverlay.visibility = if (visible) View.VISIBLE else View.GONE
        if (!visible) binding.qualityMenu.visibility = View.GONE
    }

    private fun resetAutoHide() {
        handler.removeCallbacks(hideRunnable)
        if (playerManager.isPlaying()) {
            handler.postDelayed(hideRunnable, 3000L)
        }
    }

    private fun refreshQualityList() {
        val levels = mutableListOf(
            QualityLevel(-1, 0, 0, Localization.t(currentLang, "auto"))
        )
        levels.addAll(playerManager.getQualityLevels())
        qualityAdapter.submit(levels, playerManager.getSelectedQualityIndex(), palette)
    }

    private fun formatTime(sec: Long): String {
        val s = sec.coerceAtLeast(0L)
        val h = s / 3600
        val m = (s % 3600) / 60
        val rem = s % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, rem)
        else String.format(Locale.US, "%02d:%02d", m, rem)
    }

    fun destroy() {
        handler.removeCallbacksAndMessages(null)
    }

    private class QualityAdapter(
        private val onClick: (QualityLevel) -> Unit
    ) : RecyclerView.Adapter<QualityAdapter.VH>() {

        private val items = mutableListOf<QualityLevel>()
        private var selectedIndex = -1
        private var palette = ThemeManager.DEFAULT

        fun submit(newItems: List<QualityLevel>, activeIdx: Int, newPalette: ThemePalette) {
            items.clear()
            items.addAll(newItems)
            selectedIndex = activeIdx
            palette = newPalette
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_quality, parent, false)
            return VH(view)
        }

        override fun getItemCount(): Int = items.size

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            val isActive = item.index == selectedIndex
            holder.label.text = item.label
            holder.label.setTextColor(if (isActive) Color.WHITE else Color.parseColor("#E8E8EA"))
            holder.check.visibility = if (isActive) View.VISIBLE else View.INVISIBLE
            holder.check.setColorFilter(palette.accent2)

            if (isActive) {
                val density = holder.root.resources.displayMetrics.density
                holder.root.background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(ThemeManager.alphaAccent1(palette, 82), ThemeManager.alphaAccent2(palette, 51))
                ).apply { cornerRadius = 10 * density }
            } else {
                holder.root.background = null
            }

            holder.root.setOnClickListener { onClick(item) }
        }

        class VH(view: View) : RecyclerView.ViewHolder(view) {
            val root: LinearLayout = view.findViewById(R.id.qualityItemRoot)
            val label: TextView = view.findViewById(R.id.tvQualityLabel)
            val check: ImageView = view.findViewById(R.id.ivQualityCheck)
        }
    }
}
