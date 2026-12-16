package com.screenstar.app.player

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import com.screenstar.app.data.AppConfig

object ExternalPlayerHelper {

    fun decodeStreamUrl(rawUrl: String): String {
        if (rawUrl.isBlank()) return ""
        var finalUrl = rawUrl
        val idx = rawUrl.indexOf("id=")
        if (idx != -1) {
            try {
                val encodedPart = rawUrl.substring(idx + 3)
                val firstPass = String(Base64.decode(encodedPart, Base64.DEFAULT), Charsets.UTF_8)
                finalUrl = String(Base64.decode(firstPass, Base64.DEFAULT), Charsets.UTF_8)
            } catch (_: Exception) {
                finalUrl = rawUrl
            }
        }
        return finalUrl.trim()
    }

    fun openExternalPlayer(context: Context, rawUrl: String, title: String = "نجم الشاشات") {
        val finalUrl = decodeStreamUrl(rawUrl)
        if (finalUrl.isBlank()) return

        val uri = Uri.parse(finalUrl)
        val targetedIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "video/*")
            setPackage(AppConfig.EXTERNAL_PLAYER_PACKAGE)
            putExtra("title", title)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        try {
            context.startActivity(targetedIntent)
        } catch (_: ActivityNotFoundException) {
            val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "video/*")
                putExtra("title", title)
            }
            val chooser = Intent.createChooser(fallbackIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(chooser) }
        }
    }
}
