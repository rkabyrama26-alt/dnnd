package com.screenstar.app

import com.screenstar.app.data.AppConfig
import com.screenstar.app.util.Localization
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationUnitTest {

    @Test
    fun channelTranslationAppliesLongestMatchFirst() {
        assertEquals("بي إن سبورت 1 HD", Localization.getArabicChannelName("beIN Sports 1 HD"))
        assertEquals("أبوظبي الرياضية 2", Localization.getArabicChannelName("AD Sports 2"))
        assertEquals("شاشة الرياضية", Localization.getArabicChannelName("Shasha Sports"))
    }

    @Test
    fun teamTranslationMapsKnownClubs() {
        assertEquals("ريال مدريد", Localization.getArabicTeamName("Real Madrid"))
        assertEquals("برشلونة", Localization.getArabicTeamName("Barcelona"))
        assertEquals("الهلال", Localization.getArabicTeamName("Al Hilal"))
    }

    @Test
    fun rtlDetectionWorksForAllSupportedLanguages() {
        assertTrue(Localization.isRtl("ar"))
        assertTrue(Localization.isRtl("fa"))
        assertTrue(Localization.isRtl("ku"))
        assertFalse(Localization.isRtl("en"))
    }

    @Test
    fun xtreamUrlsPreserveServerCredentials() {
        assertEquals(
            "http://305bo.xgek.codes/live/99483920294/9439488449/12345.m3u8",
            AppConfig.liveStreamUrl("12345")
        )
        assertEquals(
            "http://305bo.xgek.codes/movie/99483920294/9439488449/99.mkv",
            AppConfig.movieStreamUrl("99", "mkv")
        )
    }
}
