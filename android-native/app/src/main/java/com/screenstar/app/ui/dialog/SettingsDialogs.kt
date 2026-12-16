package com.screenstar.app.ui.dialog

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.LinearLayout
import com.screenstar.app.data.AppConfig
import com.screenstar.app.databinding.DialogLanguageBinding
import com.screenstar.app.databinding.DialogPlayerModeBinding
import com.screenstar.app.databinding.DialogSupportBinding
import com.screenstar.app.databinding.DialogThemeBinding
import com.screenstar.app.util.Localization
import com.screenstar.app.util.ThemeManager
import com.screenstar.app.util.ThemePalette

object SettingsDialogs {

    private fun createBaseDialog(context: Context, contentView: View): Dialog {
        return Dialog(context).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(contentView)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window?.setDimAmount(0.65f)
            val widthPx = (context.resources.displayMetrics.widthPixels * 0.90f)
                .toInt()
                .coerceAtMost((380f * context.resources.displayMetrics.density).toInt())
            window?.setLayout(widthPx, android.view.ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    private fun styleOptionRow(
        row: LinearLayout,
        check: ImageView?,
        active: Boolean,
        palette: ThemePalette
    ) {
        val density = row.resources.displayMetrics.density
        row.background = GradientDrawable().apply {
            cornerRadius = 16f * density
            if (active) {
                setColor(ThemeManager.alphaAccent1(palette, 46))
                setStroke((1 * density).toInt(), ThemeManager.alphaAccent1(palette, 128))
            } else {
                setColor(Color.argb(13, 255, 255, 255))
                setStroke((1 * density).toInt(), Color.argb(13, 255, 255, 255))
            }
        }
        check?.visibility = if (active) View.VISIBLE else View.INVISIBLE
        check?.setColorFilter(palette.accent2)
    }

    fun showThemeDialog(
        context: Context,
        currentTheme: String,
        lang: String,
        palette: ThemePalette,
        onSelected: (String) -> Unit
    ) {
        val b = DialogThemeBinding.inflate(LayoutInflater.from(context))
        val dialog = createBaseDialog(context, b.root)
        val density = context.resources.displayMetrics.density

        b.ivModalTheme.setColorFilter(palette.accent2)
        b.tvModalThemeTitle.text = Localization.t(lang, "theme")
        b.tvThemeDefaultName.text = Localization.t(lang, "theme_default")
        b.tvThemeGreenName.text = Localization.t(lang, "theme_green")
        b.tvThemeGoldName.text = Localization.t(lang, "theme_gold")

        b.circleThemeDefault.configure("#FF3B3B", "#FF9A3D", currentTheme == "default")
        b.circleThemeGreen.configure("#00C853", "#69F0AE", currentTheme == "green")
        b.circleThemeGold.configure("#FFD700", "#FFB300", currentTheme == "gold")

        fun styleThemeTile(container: LinearLayout, active: Boolean) {
            container.background = GradientDrawable().apply {
                cornerRadius = 18f * density
                if (active) {
                    setColor(ThemeManager.alphaAccent1(palette, 26))
                    setStroke((2 * density).toInt(), palette.accent1)
                } else {
                    setColor(Color.argb(10, 255, 255, 255))
                    setStroke((2 * density).toInt(), Color.argb(20, 255, 255, 255))
                }
            }
        }

        styleThemeTile(b.optThemeDefault, currentTheme == "default")
        styleThemeTile(b.optThemeGreen, currentTheme == "green")
        styleThemeTile(b.optThemeGold, currentTheme == "gold")

        b.btnCloseThemeModal.setOnClickListener { dialog.dismiss() }
        b.optThemeDefault.setOnClickListener { onSelected("default"); dialog.dismiss() }
        b.optThemeGreen.setOnClickListener { onSelected("green"); dialog.dismiss() }
        b.optThemeGold.setOnClickListener { onSelected("gold"); dialog.dismiss() }

        dialog.show()
    }

    fun showPlayerModeDialog(
        context: Context,
        currentMode: String,
        lang: String,
        palette: ThemePalette,
        onSelected: (String) -> Unit
    ) {
        val b = DialogPlayerModeBinding.inflate(LayoutInflater.from(context))
        val dialog = createBaseDialog(context, b.root)

        b.ivModalPlayer.setColorFilter(palette.accent2)
        b.tvModalPlayerTitle.text = Localization.t(lang, "player")
        b.tvPlayerInternal.text = Localization.t(lang, "player_internal")
        b.tvPlayerExternal.text = Localization.t(lang, "player_external")

        styleOptionRow(b.optPlayerInternal, b.checkPlayerInternal, currentMode == "internal", palette)
        styleOptionRow(b.optPlayerExternal, b.checkPlayerExternal, currentMode == "external", palette)

        b.btnClosePlayerModal.setOnClickListener { dialog.dismiss() }
        b.optPlayerInternal.setOnClickListener { onSelected("internal"); dialog.dismiss() }
        b.optPlayerExternal.setOnClickListener { onSelected("external"); dialog.dismiss() }

        dialog.show()
    }

    fun showLanguageDialog(
        context: Context,
        userLangSetting: String,
        resolvedLang: String,
        palette: ThemePalette,
        onSelected: (String) -> Unit
    ) {
        val b = DialogLanguageBinding.inflate(LayoutInflater.from(context))
        val dialog = createBaseDialog(context, b.root)

        b.ivModalLang.setColorFilter(palette.accent2)
        b.tvModalLangTitle.text = Localization.t(resolvedLang, "language")
        b.tvLangAuto.text = Localization.t(resolvedLang, "auto_lang")

        styleOptionRow(b.optLangAuto, b.checkLangAuto, userLangSetting == "auto", palette)
        styleOptionRow(b.optLangAr, b.checkLangAr, userLangSetting == "ar", palette)
        styleOptionRow(b.optLangEn, b.checkLangEn, userLangSetting == "en", palette)
        styleOptionRow(b.optLangFa, b.checkLangFa, userLangSetting == "fa", palette)
        styleOptionRow(b.optLangKu, b.checkLangKu, userLangSetting == "ku", palette)

        b.btnCloseLangModal.setOnClickListener { dialog.dismiss() }
        b.optLangAuto.setOnClickListener { onSelected("auto"); dialog.dismiss() }
        b.optLangAr.setOnClickListener { onSelected("ar"); dialog.dismiss() }
        b.optLangEn.setOnClickListener { onSelected("en"); dialog.dismiss() }
        b.optLangFa.setOnClickListener { onSelected("fa"); dialog.dismiss() }
        b.optLangKu.setOnClickListener { onSelected("ku"); dialog.dismiss() }

        dialog.show()
    }

    fun showSupportDialog(
        context: Context,
        lang: String,
        palette: ThemePalette
    ) {
        val b = DialogSupportBinding.inflate(LayoutInflater.from(context))
        val dialog = createBaseDialog(context, b.root)
        val density = context.resources.displayMetrics.density

        b.ivModalSupport.setColorFilter(palette.accent2)
        b.tvModalSupportTitle.text = Localization.t(lang, "technical_support")
        b.tvSupportTelegram.text = Localization.t(lang, "telegram")
        b.tvSupportYoutube.text = Localization.t(lang, "youtube")
        b.tvSupportEmail.text = Localization.t(lang, "email")

        b.iconBgTelegram.background = GradientDrawable().apply {
            setColor(Color.argb(38, 41, 161, 217))
            cornerRadius = 12f * density
        }
        b.iconBgYoutube.background = GradientDrawable().apply {
            setColor(Color.argb(38, 255, 0, 0))
            cornerRadius = 12f * density
        }
        b.iconBgEmail.background = GradientDrawable().apply {
            setColor(Color.argb(38, 234, 67, 53))
            cornerRadius = 12f * density
        }

        b.btnCloseSupportModal.setOnClickListener { dialog.dismiss() }
        b.btnSupportTelegram.setOnClickListener {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.TELEGRAM_URL))) }
        }
        b.btnSupportYoutube.setOnClickListener {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppConfig.YOUTUBE_URL))) }
        }
        b.btnSupportEmail.setOnClickListener {
            runCatching { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse(AppConfig.SUPPORT_EMAIL))) }
        }

        dialog.show()
    }
}
