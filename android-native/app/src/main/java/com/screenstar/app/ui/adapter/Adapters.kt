package com.screenstar.app.ui.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.screenstar.app.R
import com.screenstar.app.data.AppConfig
import com.screenstar.app.data.model.EpisodeItem
import com.screenstar.app.data.model.LiveCategory
import com.screenstar.app.data.model.LiveChannel
import com.screenstar.app.data.model.MatchUiItem
import com.screenstar.app.data.model.NewsUiItem
import com.screenstar.app.data.model.VodItem
import com.screenstar.app.util.Localization
import com.screenstar.app.util.ThemeManager
import com.screenstar.app.util.ThemePalette
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class CategoryAdapter(
    private val onSelect: (String) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.VH>() {

    private val items = mutableListOf<LiveCategory>()
    private var selectedId = "all"
    private var palette = ThemeManager.DEFAULT

    fun submit(newItems: List<LiveCategory>, activeId: String, newPalette: ThemePalette) {
        items.clear()
        items.addAll(newItems)
        selectedId = activeId
        palette = newPalette
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val cat = items[position]
        val id = cat.categoryId ?: ""
        val isFav = id == "__favorites__"
        val isActive = id == selectedId

        holder.name.text = cat.categoryName ?: "---"
        holder.heart.visibility = if (isFav) View.VISIBLE else View.GONE
        holder.divider.visibility = if (isFav) View.VISIBLE else View.GONE
        holder.divider.setBackgroundColor(ThemeManager.alphaAccent1(palette, 38))

        if (isFav) {
            holder.heart.setTextColor(if (isActive) Color.WHITE else palette.accent1)
            holder.name.setTextColor(if (isActive) Color.WHITE else palette.accent1)
        } else {
            holder.name.setTextColor(if (isActive) Color.WHITE else Color.parseColor("#9A9A9A"))
        }

        if (isActive) {
            val colors = if (isFav) {
                intArrayOf(ThemeManager.alphaAccent1(palette, 140), Color.argb(90, 0, 0, 0))
            } else {
                intArrayOf(ThemeManager.alphaAccent1(palette, 90), ThemeManager.alphaAccent2(palette, 56))
            }
            holder.root.background = GradientDrawable(GradientDrawable.Orientation.TL_BR, colors)
        } else {
            holder.root.background = null
        }

        holder.root.setOnClickListener { onSelect(id) }
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val root: LinearLayout = v.findViewById(R.id.catRoot)
        val heart: TextView = v.findViewById(R.id.tvCatFavHeart)
        val name: TextView = v.findViewById(R.id.tvCatName)
        val divider: View = v.findViewById(R.id.catFavDivider)
    }
}

class ChannelAdapter(
    private val isFavorite: (String) -> Boolean,
    private val onChannelClick: (LiveChannel) -> Unit,
    private val onFavoriteToggle: (LiveChannel) -> Unit
) : RecyclerView.Adapter<ChannelAdapter.VH>() {

    private val items = mutableListOf<LiveChannel>()
    private var activeStreamId: String? = null
    private var palette = ThemeManager.DEFAULT

    fun submit(newItems: List<LiveChannel>, currentStreamId: String?, newPalette: ThemePalette) {
        items.clear()
        items.addAll(newItems)
        activeStreamId = currentStreamId
        palette = newPalette
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_channel, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val ch = items[position]
        val isActive = ch.streamId == activeStreamId
        val fav = isFavorite(ch.streamId)

        holder.num.text = (position + 1).toString()
        holder.name.text = Localization.getArabicChannelName(ch.name)
        holder.placeholder.setColorFilter(ThemeManager.alphaAccent1(palette, 166))

        if (!ch.streamIcon.isNullOrBlank()) {
            holder.icon.visibility = View.VISIBLE
            holder.placeholder.visibility = View.GONE
            holder.icon.load(ch.streamIcon) {
                listener(
                    onError = { _, _ ->
                        holder.icon.visibility = View.GONE
                        holder.placeholder.visibility = View.VISIBLE
                    }
                )
            }
        } else {
            holder.icon.visibility = View.GONE
            holder.placeholder.visibility = View.VISIBLE
        }

        holder.favBtn.setImageResource(if (fav) R.drawable.ic_heart_filled else R.drawable.ic_heart_empty)
        holder.favBtn.setColorFilter(if (fav) palette.accent1 else Color.argb(90, 255, 255, 255))

        if (isActive) {
            holder.root.background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(ThemeManager.alphaAccent1(palette, 46), ThemeManager.alphaAccent2(palette, 20))
            )
        } else {
            holder.root.background = null
        }

        holder.root.setOnClickListener { onChannelClick(ch) }
        holder.favBtn.setOnClickListener { onFavoriteToggle(ch) }
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val root: LinearLayout = v.findViewById(R.id.chItemRoot)
        val num: TextView = v.findViewById(R.id.tvChNum)
        val icon: ImageView = v.findViewById(R.id.ivChIcon)
        val placeholder: ImageView = v.findViewById(R.id.ivChPlaceholder)
        val name: TextView = v.findViewById(R.id.tvChName)
        val favBtn: ImageButton = v.findViewById(R.id.btnChFav)
    }
}

class MatchAdapter : RecyclerView.Adapter<MatchAdapter.VH>() {

    private val items = mutableListOf<MatchUiItem>()
    private var lang = "ar"
    private var palette = ThemeManager.DEFAULT

    fun submit(newItems: List<MatchUiItem>, currentLang: String, newPalette: ThemePalette) {
        items.clear()
        items.addAll(newItems)
        lang = currentLang
        palette = newPalette
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_match, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val density = holder.itemView.resources.displayMetrics.density

        val (statusText, bgColor, textColor) = when (item.statusState) {
            "in" -> Triple(Localization.t(lang, "status_in"), ThemeManager.alphaAccent1(palette, 56), palette.accent1)
            "post" -> Triple(Localization.t(lang, "status_post"), Color.argb(38, 160, 160, 160), Color.parseColor("#AAAAAA"))
            else -> Triple(Localization.t(lang, "status_pre"), ThemeManager.alphaAccent2(palette, 41), palette.accent2)
        }

        holder.status.text = statusText
        holder.status.setTextColor(textColor)
        holder.status.background = GradientDrawable().apply {
            setColor(bgColor)
            cornerRadius = 20f * density
        }

        holder.homeName.text = item.homeName
        holder.awayName.text = item.awayName
        holder.homeLogo.load(item.homeLogo) { error(R.drawable.ic_tv_placeholder) }
        holder.awayLogo.load(item.awayLogo) { error(R.drawable.ic_tv_placeholder) }

        if (item.statusState == "pre") {
            holder.scoreContainer.visibility = View.GONE
            holder.scheduledContainer.visibility = View.VISIBLE
            val (timeStr, dateStr) = formatMatchDate(item.dateIso, lang)
            holder.matchTime.text = timeStr
            holder.matchDate.text = dateStr
        } else {
            holder.scoreContainer.visibility = View.VISIBLE
            holder.scheduledContainer.visibility = View.GONE
            holder.homeScore.text = item.homeScore
            holder.awayScore.text = item.awayScore
            holder.homeScore.setTextColor(if (item.homeWinner) palette.accent2 else Color.WHITE)
            holder.awayScore.setTextColor(if (item.awayWinner) palette.accent2 else Color.WHITE)
        }
    }

    private fun formatMatchDate(iso: String, lang: String): Pair<String, String> {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val cleaned = iso.take(16)
            val date = parser.parse(cleaned) ?: return "--:--" to ""
            val locale = if (lang == "ar") Locale("ar", "EG") else Locale.US
            val timeFmt = SimpleDateFormat("hh:mm a", locale)
            val dateFmt = SimpleDateFormat("EEEE dd MMMM", locale)
            timeFmt.format(date) to dateFmt.format(date)
        } catch (_: Exception) {
            "--:--" to ""
        }
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val status: TextView = v.findViewById(R.id.tvMatchStatus)
        val homeLogo: ImageView = v.findViewById(R.id.ivHomeLogo)
        val awayLogo: ImageView = v.findViewById(R.id.ivAwayLogo)
        val homeName: TextView = v.findViewById(R.id.tvHomeName)
        val awayName: TextView = v.findViewById(R.id.tvAwayName)
        val scoreContainer: View = v.findViewById(R.id.scoreContainer)
        val scheduledContainer: View = v.findViewById(R.id.scheduledContainer)
        val homeScore: TextView = v.findViewById(R.id.tvHomeScore)
        val awayScore: TextView = v.findViewById(R.id.tvAwayScore)
        val matchTime: TextView = v.findViewById(R.id.tvMatchTime)
        val matchDate: TextView = v.findViewById(R.id.tvMatchDate)
    }
}

class NewsAdapter : RecyclerView.Adapter<NewsAdapter.VH>() {

    private val items = mutableListOf<NewsUiItem>()
    private var lang = "ar"
    private var palette = ThemeManager.DEFAULT

    fun submit(newItems: List<NewsUiItem>, currentLang: String, newPalette: ThemePalette) {
        items.clear()
        items.addAll(newItems)
        lang = currentLang
        palette = newPalette
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_news, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.itemView.clipToOutline = true
        holder.title.text = item.title
        holder.desc.text = item.description
        holder.desc.visibility = if (item.description.isBlank()) View.GONE else View.VISIBLE
        holder.source.text = Localization.t(lang, "news_source")
        holder.source.setTextColor(palette.accent2)
        holder.date.text = formatDate(item.publishedIso, lang)

        if (item.imageUrl.isNotBlank()) {
            holder.image.visibility = View.VISIBLE
            holder.image.load(item.imageUrl) {
                listener(onError = { _, _ -> holder.image.visibility = View.GONE })
            }
        } else {
            holder.image.visibility = View.GONE
        }
    }

    private fun formatDate(iso: String, lang: String): String {
        if (iso.isBlank()) return ""
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val date = parser.parse(iso.take(16)) ?: return ""
            val locale = if (lang == "ar") Locale("ar", "EG") else Locale.US
            SimpleDateFormat("dd MMM • hh:mm a", locale).format(date)
        } catch (_: Exception) {
            ""
        }
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val image: ImageView = v.findViewById(R.id.ivNewsImage)
        val title: TextView = v.findViewById(R.id.tvNewsTitle)
        val desc: TextView = v.findViewById(R.id.tvNewsDesc)
        val source: TextView = v.findViewById(R.id.tvNewsSource)
        val date: TextView = v.findViewById(R.id.tvNewsDate)
    }
}

class VodAdapter(
    private val onClick: (VodItem) -> Unit
) : RecyclerView.Adapter<VodAdapter.VH>() {

    private val items = mutableListOf<VodItem>()
    private var lang = "ar"
    private var palette = ThemeManager.DEFAULT

    fun submit(newItems: List<VodItem>, currentLang: String, newPalette: ThemePalette) {
        items.clear()
        items.addAll(newItems)
        lang = currentLang
        palette = newPalette
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_vod, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.itemView.clipToOutline = true
        val density = holder.itemView.resources.displayMetrics.density
        val isMovie = item.type == "movie"

        holder.title.text = item.title
        holder.fallback.text = if (isMovie) "🎬" else "📺"
        holder.badge.text = Localization.t(lang, if (isMovie) "movie_badge" else "series_badge")

        val badgeColors = if (isMovie) {
            intArrayOf(ThemeManager.alphaAccent1(palette, 235), Color.argb(235, 180, 25, 25))
        } else {
            intArrayOf(ThemeManager.alphaAccent2(palette, 235), Color.argb(235, 200, 105, 25))
        }
        holder.badge.background = GradientDrawable(GradientDrawable.Orientation.TL_BR, badgeColors).apply {
            cornerRadius = 10f * density
        }

        val ratingVal = item.rating.toFloatOrNull() ?: 0f
        if (ratingVal > 0f) {
            holder.rating.visibility = View.VISIBLE
            holder.rating.text = String.format(Locale.US, "★ %.1f", ratingVal)
        } else {
            holder.rating.visibility = View.GONE
        }

        if (item.poster.isNotBlank()) {
            holder.poster.visibility = View.VISIBLE
            holder.poster.load(item.poster) {
                listener(onError = { _, _ -> holder.poster.visibility = View.GONE })
            }
        } else {
            holder.poster.visibility = View.GONE
        }

        holder.itemView.setOnClickListener { onClick(item) }
    }

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val fallback: TextView = v.findViewById(R.id.tvVodFallback)
        val poster: ImageView = v.findViewById(R.id.ivVodPoster)
        val rating: TextView = v.findViewById(R.id.tvVodRating)
        val badge: TextView = v.findViewById(R.id.tvVodBadge)
        val title: TextView = v.findViewById(R.id.tvVodTitle)
    }
}

sealed class EpisodeRow {
    data class SeasonHeader(val title: String) : EpisodeRow()
    data class Episode(val item: EpisodeItem) : EpisodeRow()
}

class EpisodesAdapter(
    private val onEpisodeClick: (EpisodeItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val rows = mutableListOf<EpisodeRow>()
    private var lang = "ar"
    private var palette = ThemeManager.DEFAULT

    fun submit(newRows: List<EpisodeRow>, currentLang: String, newPalette: ThemePalette) {
        rows.clear()
        rows.addAll(newRows)
        lang = currentLang
        palette = newPalette
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int =
        when (rows[position]) {
            is EpisodeRow.SeasonHeader -> 0
            is EpisodeRow.Episode -> 1
        }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 0) {
            SeasonVH(inflater.inflate(R.layout.item_season_header, parent, false))
        } else {
            EpVH(inflater.inflate(R.layout.item_episode, parent, false))
        }
    }

    override fun getItemCount(): Int = rows.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val density = holder.itemView.resources.displayMetrics.density
        when (val row = rows[position]) {
            is EpisodeRow.SeasonHeader -> {
                val vh = holder as SeasonVH
                vh.title.text = row.title
                vh.underline.background = GradientDrawable(
                    GradientDrawable.Orientation.RIGHT_LEFT,
                    intArrayOf(palette.accent1, Color.TRANSPARENT)
                ).apply { cornerRadius = 3f * density }
            }
            is EpisodeRow.Episode -> {
                val vh = holder as EpVH
                val ep = row.item
                val epNum = ep.episodeNum.orEmpty()
                vh.num.text = epNum
                vh.title.text = ep.title?.ifBlank { "${Localization.t(lang, "episode")} $epNum" }
                    ?: "${Localization.t(lang, "episode")} $epNum"

                vh.root.background = GradientDrawable(
                    GradientDrawable.Orientation.TL_BR,
                    intArrayOf(ThemeManager.alphaAccent1(palette, 26), Color.argb(13, 60, 20, 15))
                ).apply {
                    cornerRadius = 14f * density
                    setStroke((1 * density).toInt(), Color.argb(13, 255, 255, 255))
                }
                vh.num.background = ThemeManager.createPillGradient(palette, 8f, density)
                vh.play.setTextColor(palette.accent2)
                vh.root.setOnClickListener { onEpisodeClick(ep) }
            }
        }
    }

    class SeasonVH(v: View) : RecyclerView.ViewHolder(v) {
        val title: TextView = v.findViewById(R.id.tvSeasonTitle)
        val underline: View = v.findViewById(R.id.seasonUnderline)
    }

    class EpVH(v: View) : RecyclerView.ViewHolder(v) {
        val root: LinearLayout = v.findViewById(R.id.episodeRoot)
        val num: TextView = v.findViewById(R.id.tvEpNum)
        val title: TextView = v.findViewById(R.id.tvEpTitle)
        val play: TextView = v.findViewById(R.id.tvEpPlay)
    }
}
