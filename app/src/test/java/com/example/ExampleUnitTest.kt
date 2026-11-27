package com.example

import com.example.data.AppLanguage
import com.example.data.AppScreenTheme
import com.example.data.ShakillaData
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun surahList_has25SurahsEndingInAlBalad() {
    assertEquals(25, ShakillaData.surahList.size)
    assertEquals("An-Nas", ShakillaData.surahList.first().name)
    assertEquals("Al-Balad", ShakillaData.surahList.last().name)
    assertEquals(29, ShakillaData.classmates2A.size)
  }

  @Test
  fun themesAndLanguages_includeWallpaperAndNineLanguages() {
    assertEquals(AppScreenTheme.WALLPAPER_25_SURAT, AppScreenTheme.fromStringOrDefault("WALLPAPER_25_SURAT"))
    assertEquals(4, AppScreenTheme.entries.size)
    assertEquals(9, AppLanguage.entries.size)
  }

  @Test
  fun tokoCatalog_containsAllRequestedItemsAndPrices() {
    val byId = ShakillaData.tokoItems.associateBy { it.id }
    assertEquals(8, ShakillaData.tokoItems.size)
    val smartWatch = byId["ketua_smartwatch"]
    assertNotNull(smartWatch)
    assertEquals(12_500_000L, smartWatch?.priceValue)
    assertTrue(smartWatch?.name?.contains("KetuaSmartWatch") == true)
    assertTrue(smartWatch?.colorOptions?.any { it.label == "Pink Coral" } == true)
    assertTrue(smartWatch?.colorOptions?.any { it.label == "Green Smiski" } == true)
    assertEquals(10L, byId["drone_tikar_10"]?.priceValue)
    assertEquals(88_000_000L, byId["makhota_sultan_container"]?.priceValue)
    assertTrue(byId["makhota_sultan_container"]?.name?.contains("Makhota Sultan Container") == true)
    assertEquals(10_000_000L, byId["wadah_mahkota_8th"]?.priceValue)
    assertEquals(50_000_000L, byId["wadah_drone_tikar"]?.priceValue)
    assertEquals(990_000L, byId["poster_profil_shakilla"]?.priceValue)
    assertEquals(79_000_000L, byId["poster_nama_temen"]?.priceValue)
    assertEquals(15_000_000L, byId["hafalan_25_surat_fix"]?.priceValue)
  }

  @Test
  fun localizedAppNames_matchAllNineRequestedLanguages() {
    val expected = mapOf(
      AppLanguage.INDO_ASLI to "Ketua Shakilla",
      AppLanguage.INGGRIS to "Ketua Shakilla",
      AppLanguage.AFRIKAANS to "Voorsitter Shakilla",
      AppLanguage.RUSIA to "Председатель Шакилла",
      AppLanguage.ARAB to "رئيسة مجلس الإدارة شاكيلا",
      AppLanguage.URDU to "چیئرمین شکیلہ",
      AppLanguage.KOREA to "샤킬라 회장",
      AppLanguage.JEPANG to "シャキラ議長",
      AppLanguage.HINDI to "अध्यक्ष शकीला"
    )
    assertEquals(9, expected.size)
    expected.forEach { (language, name) ->
      assertEquals(name, language.appName)
      assertEquals(name, com.example.data.stringsFor(language).appName)
    }
  }

  @Test
  fun keselamatanPribadi_secretAndPrivacyDefaults_areValid() {
    assertEquals("juminocore", ShakillaData.PASSWORD_SECRET)
    val defaultPrivacy = com.example.data.PreferencesRepository.SafetyPrivacyState()
    assertFalse(defaultPrivacy.juminocoreTrickUnlocked)
    assertFalse(defaultPrivacy.droneMaskIdentity)
    assertFalse(defaultPrivacy.droneIncognitoChat)
    assertTrue(defaultPrivacy.droneSafeFormation)
    assertFalse(defaultPrivacy.droneExcludeCloud)
  }

  @Test
  fun namaMobilkuWallpaperVariant_andSultanCars_areComplete() {
    assertEquals(4, com.example.wallpaper.PhoneWallpaperVariant.entries.size)
    assertTrue(
      com.example.wallpaper.PhoneWallpaperVariant.entries.contains(
        com.example.wallpaper.PhoneWallpaperVariant.NAMA_MOBILKU
      )
    )
    val sultan = ShakillaData.sultanCars.filter { !it.isOldCar }
    val old = ShakillaData.sultanCars.filter { it.isOldCar }
    assertEquals(6, sultan.size)
    assertEquals(2, old.size)
  }

  @Test
  fun richWidgets_themesSizesAndProviders_areRegistered() {
    assertEquals(2, com.example.widget.ShakillaWidgetSize.entries.size)
    assertEquals(4, com.example.widget.ShakillaRichWidgetTheme.entries.size)
    val expectedThemes = setOf(
      com.example.widget.ShakillaRichWidgetTheme.DRONE_TIKAR,
      com.example.widget.ShakillaRichWidgetTheme.MAMETCHI,
      com.example.widget.ShakillaRichWidgetTheme.HAFALANKU,
      com.example.widget.ShakillaRichWidgetTheme.FOTO_KUSTOM
    )
    assertEquals(expectedThemes, com.example.widget.ShakillaRichWidgetTheme.entries.toSet())

    val providerClasses = mutableSetOf<String>()
    com.example.widget.ShakillaRichWidgetTheme.entries.forEach { theme ->
      com.example.widget.ShakillaWidgetSize.entries.forEach { size ->
        val className = theme.providerClassName(size)
        assertTrue(providerClasses.add(className))
        val clazz = Class.forName(className)
        assertTrue(android.appwidget.AppWidgetProvider::class.java.isAssignableFrom(clazz))
      }
    }
    assertEquals(8, providerClasses.size)
  }

  @Test
  fun sleepAndViewLimit_schedulesAndCountdown_workCorrectly() {
    val options = com.example.data.ScreenViewLimitOption.entries
    assertEquals(5, options.size)
    assertEquals(listOf(0, 5, 30, 40, 60), options.map { it.minutes })
    assertEquals(
      listOf("Tanpa Waktu", "5 Menit", "30 Menit", "40 Menit", "60 Menit"),
      options.map { it.label }
    )

    assertTrue(com.example.data.isWithinNightSleepWindow(20))
    assertTrue(com.example.data.isWithinNightSleepWindow(23))
    assertTrue(com.example.data.isWithinNightSleepWindow(2))
    assertFalse(com.example.data.isWithinNightSleepWindow(19))
    assertFalse(com.example.data.isWithinNightSleepWindow(12))

    assertTrue(com.example.data.isWithinNoonSleepWindow(12))
    assertTrue(com.example.data.isWithinNoonSleepWindow(13))
    assertFalse(com.example.data.isWithinNoonSleepWindow(11))
    assertFalse(com.example.data.isWithinNoonSleepWindow(14))

    assertNull(
      com.example.data.remainingViewLimitSeconds(
        com.example.data.ScreenViewLimitOption.TANPA_WAKTU,
        startedAtMs = 1_000L,
        nowMs = 999_999L
      )
    )
    assertEquals(
      120L,
      com.example.data.remainingViewLimitSeconds(
        com.example.data.ScreenViewLimitOption.MENIT_5,
        startedAtMs = 1_000L,
        nowMs = 181_000L
      )
    )
    assertEquals(
      0L,
      com.example.data.remainingViewLimitSeconds(
        com.example.data.ScreenViewLimitOption.MENIT_5,
        startedAtMs = 1_000L,
        nowMs = 400_000L
      )
    )

    val expiredSettings = com.example.data.SleepAndLimitSettings(
      viewLimitOption = com.example.data.ScreenViewLimitOption.MENIT_30,
      viewLimitStartedAtMs = 1_000L
    )
    assertEquals(
      com.example.data.SleepTriggerReason.VIEW_LIMIT_EXPIRED,
      com.example.data.evaluateSleepTrigger(expiredSettings, nowMs = 2_000_000L, hour24 = 15)
    )

    val nightSettings = com.example.data.SleepAndLimitSettings(sleepNight20Enabled = true)
    assertEquals(
      com.example.data.SleepTriggerReason.NIGHT_20_00,
      com.example.data.evaluateSleepTrigger(nightSettings, nowMs = 10_000L, hour24 = 20)
    )
    assertNull(
      com.example.data.evaluateSleepTrigger(
        nightSettings.copy(sleepDismissedUntilMs = 20_000L),
        nowMs = 10_000L,
        hour24 = 20
      )
    )

    val noonSettings = com.example.data.SleepAndLimitSettings(sleepNoon12Enabled = true)
    assertEquals(
      com.example.data.SleepTriggerReason.NOON_12_00,
      com.example.data.evaluateSleepTrigger(noonSettings, nowMs = 10_000L, hour24 = 12)
    )
  }

  @Test
  fun musikCatalog_builtInSongsAndPaymentTiers_areValid() {
    val builtIn = com.example.data.ShakillaMusicCatalog.builtInSongs
    assertEquals(5, builtIn.size)
    assertEquals(
      listOf(
        "Casing Semanggi",
        "Gaspol Kelas 2A",
        "Garasi Enam Sultan",
        "Terbang Ke Awan",
        "Aku Sultan Enam Mobil"
      ),
      builtIn.map { it.title }
    )
    builtIn.forEach { song ->
      assertNotNull(song.rawResId)
      assertTrue(song.lyrics.isNotBlank())
      assertTrue(song.agency.isNotBlank())
      assertTrue(song.company.isNotBlank())
      assertTrue(song.durationSeconds > 0)
    }

    assertEquals(0L, com.example.data.MusicPaymentTier.VIP_GRATIS.regularCost)
    assertEquals(900_000L, com.example.data.MusicPaymentTier.BIASA_900K.regularCost)
    assertEquals(900_000L, com.example.data.ShakillaMusicCatalog.CUSTOM_SONG_REGULAR_PRICE)

    assertEquals(185, com.example.data.ShakillaMusicCatalog.parseDurationSeconds("03:05"))
    assertEquals("03:05", com.example.data.ShakillaMusicCatalog.formatDuration(185))
    assertEquals("900.000", com.example.data.ShakillaMusicCatalog.formatKetuapoins(900_000L))

    AppLanguage.entries.forEach { lang ->
      assertTrue(com.example.data.stringsFor(lang).tabMusik.isNotBlank())
    }

    val gaspolLyrics = builtIn.first { it.id == "gaspol_kelas_2a" }.lyrics
    ShakillaData.classmates2A.forEach { mate ->
      assertTrue("Missing classmate ${mate.name} in Gaspol Kelas 2A lyrics", gaspolLyrics.contains(mate.name))
    }

    val garasiLyrics = builtIn.first { it.id == "garasi_enam_sultan" }.lyrics
    assertTrue(garasiLyrics.contains("Brio Satya"))
    assertTrue(garasiLyrics.contains("Alphard"))
    assertTrue(garasiLyrics.contains("NAV1"))
    assertTrue(garasiLyrics.contains("Biante"))
    assertTrue(garasiLyrics.contains("Voxy"))
    assertTrue(garasiLyrics.contains("Pajero"))
  }
}
