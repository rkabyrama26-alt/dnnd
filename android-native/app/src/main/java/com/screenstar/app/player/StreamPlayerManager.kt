package com.screenstar.app.player

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import okhttp3.OkHttpClient

data class QualityLevel(
    val index: Int, // -1 for Auto
    val height: Int,
    val bitrate: Int,
    val label: String,
    val groupIndex: Int = -1,
    val trackIndex: Int = -1
)

@OptIn(UnstableApi::class)
class StreamPlayerManager(
    private val context: Context,
    private val okHttpClient: OkHttpClient,
    private val isLive: Boolean
) {
    interface Listener {
        fun onBufferingChanged(isBuffering: Boolean)
        fun onIsPlayingChanged(isPlaying: Boolean)
        fun onProgressChanged(positionMs: Long, durationMs: Long, bufferedMs: Long)
        fun onTracksUpdated()
        fun onError()
    }

    private var player: ExoPlayer? = null
    private var trackSelector: DefaultTrackSelector? = null
    private var attachedView: PlayerView? = null
    private var listener: Listener? = null
    private var currentQualityIndex: Int = -1
    private val qualityLevels = mutableListOf<QualityLevel>()

    fun setListener(listener: Listener?) {
        this.listener = listener
    }

    private fun isWeakNetwork(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return true
        val caps = cm.getNetworkCapabilities(network) ?: return true
        val downstreamKbps = caps.linkDownstreamBandwidthKbps
        return downstreamKbps in 1..2200
    }

    fun attachPlayerView(playerView: PlayerView) {
        attachedView = playerView
        ensurePlayerCreated()
        playerView.player = player
    }

    private fun ensurePlayerCreated() {
        if (player != null) return

        val weak = isWeakNetwork()
        val adaptiveFactory = AdaptiveTrackSelection.Factory()
        val selector = DefaultTrackSelector(context, adaptiveFactory).apply {
            parameters = buildUponParameters()
                .setMaxVideoBitrate(if (weak) 1_400_000 else Int.MAX_VALUE)
                .setForceLowestBitrate(weak)
                .build()
        }
        trackSelector = selector

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                if (isLive) (if (weak) 4000 else 12000) else (if (weak) 8000 else 25000),
                if (isLive) (if (weak) 15000 else 60000) else (if (weak) 20000 else 90000),
                if (isLive) 1200 else 1500,
                if (isLive) 2500 else 3500
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val bandwidthMeter = DefaultBandwidthMeter.Builder(context)
            .setInitialBitrateEstimate(if (weak) 600_000L else 3_500_000L)
            .build()

        val httpFactory = OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent("ScreenStarNative/1.0 (Android; ExoPlayer)")

        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(httpFactory)

        player = ExoPlayer.Builder(context)
            .setTrackSelector(selector)
            .setLoadControl(loadControl)
            .setBandwidthMeter(bandwidthMeter)
            .setMediaSourceFactory(mediaSourceFactory)
            .build().apply {
                addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        listener?.onBufferingChanged(playbackState == Player.STATE_BUFFERING)
                        if (playbackState == Player.STATE_READY) {
                            emitProgress()
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        listener?.onIsPlayingChanged(isPlaying)
                    }

                    override fun onTracksChanged(tracks: Tracks) {
                        rebuildQualityLevels(tracks)
                        listener?.onTracksUpdated()
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        listener?.onBufferingChanged(false)
                        listener?.onError()
                    }
                })
            }
    }

    fun playUrl(url: String, muted: Boolean = false) {
        ensurePlayerCreated()
        val exo = player ?: return
        currentQualityIndex = -1
        qualityLevels.clear()

        exo.volume = if (muted) 0f else 1f
        val uri = Uri.parse(url)
        val mediaItemBuilder = MediaItem.Builder().setUri(uri)
        if (isLive) {
            mediaItemBuilder.setLiveConfiguration(
                MediaItem.LiveConfiguration.Builder()
                    .setTargetOffsetMs(3000)
                    .setMinPlaybackSpeed(0.97f)
                    .setMaxPlaybackSpeed(1.04f)
                    .build()
            )
        }
        val mediaItem = mediaItemBuilder.build()

        if (url.contains(".m3u8", ignoreCase = true)) {
            val httpFactory = OkHttpDataSource.Factory(okHttpClient)
                .setUserAgent("ScreenStarNative/1.0 (Android; ExoPlayer)")
            val hlsSource = HlsMediaSource.Factory(httpFactory)
                .setAllowChunklessPreparation(true)
                .createMediaSource(mediaItem)
            exo.setMediaSource(hlsSource)
        } else {
            exo.setMediaItem(mediaItem)
        }

        exo.prepare()
        exo.playWhenReady = true
    }

    fun togglePlayPause() {
        val exo = player ?: return
        if (exo.isPlaying) {
            exo.pause()
        } else {
            if (isLive && exo.isCurrentMediaItemLive) {
                exo.seekToDefaultPosition()
            }
            exo.play()
        }
    }

    fun isPlaying(): Boolean = player?.isPlaying == true

    fun seekBy(deltaMs: Long) {
        val exo = player ?: return
        if (isLive) return
        val dur = exo.duration
        val target = (exo.currentPosition + deltaMs).coerceAtLeast(0L)
        exo.seekTo(if (dur != C.TIME_UNSET && dur > 0) target.coerceAtMost(dur) else target)
        emitProgress()
    }

    fun seekToFraction(fraction: Float) {
        val exo = player ?: return
        if (isLive) return
        val dur = exo.duration
        if (dur != C.TIME_UNSET && dur > 0) {
            exo.seekTo((dur * fraction.coerceIn(0f, 1f)).toLong())
            emitProgress()
        }
    }

    fun setVolume(volume: Float) {
        player?.volume = volume.coerceIn(0f, 1f)
    }

    fun getVolume(): Float = player?.volume ?: 1f

    fun setMuted(muted: Boolean, restoreVolume: Float = 1f) {
        player?.volume = if (muted) 0f else restoreVolume.coerceIn(0.05f, 1f)
    }

    fun setStretched(stretched: Boolean) {
        attachedView?.resizeMode = if (stretched) {
            AspectRatioFrameLayout.RESIZE_MODE_FILL
        } else {
            AspectRatioFrameLayout.RESIZE_MODE_FIT
        }
    }

    fun emitProgress() {
        val exo = player ?: return
        val pos = exo.currentPosition.coerceAtLeast(0L)
        val dur = if (exo.duration != C.TIME_UNSET && exo.duration > 0) exo.duration else 0L
        val buf = exo.bufferedPosition.coerceAtLeast(0L)
        listener?.onProgressChanged(pos, dur, buf)
    }

    fun getQualityLevels(): List<QualityLevel> = qualityLevels.toList()
    fun getSelectedQualityIndex(): Int = currentQualityIndex

    fun selectQuality(index: Int) {
        val selector = trackSelector ?: return
        val exo = player ?: return
        currentQualityIndex = index

        val builder = selector.buildUponParameters()
        if (index == -1) {
            builder.clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        } else {
            val selected = qualityLevels.firstOrNull { it.index == index } ?: return
            val groups = exo.currentTracks.groups
            if (selected.groupIndex in groups.indices) {
                val trackGroup = groups[selected.groupIndex].mediaTrackGroup
                builder.setOverrideForType(TrackSelectionOverride(trackGroup, selected.trackIndex))
            }
        }
        selector.parameters = builder.build()
    }

    private fun rebuildQualityLevels(tracks: Tracks) {
        qualityLevels.clear()
        var idx = 0
        tracks.groups.forEachIndexed { gIndex, group ->
            if (group.type == C.TRACK_TYPE_VIDEO) {
                for (tIndex in 0 until group.length) {
                    val format = group.getTrackFormat(tIndex)
                    val h = format.height
                    val br = format.bitrate
                    val label = when {
                        h > 0 -> "${h}p"
                        br > 0 -> "${br / 1000} kbps"
                        else -> "Level ${idx + 1}"
                    }
                    qualityLevels.add(
                        QualityLevel(
                            index = idx,
                            height = h,
                            bitrate = br,
                            label = label,
                            groupIndex = gIndex,
                            trackIndex = tIndex
                        )
                    )
                    idx++
                }
            }
        }
    }

    fun stopAndClear() {
        player?.stop()
        player?.clearMediaItems()
    }

    fun release() {
        attachedView?.player = null
        attachedView = null
        player?.release()
        player = null
        trackSelector = null
    }
}
