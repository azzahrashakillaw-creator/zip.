package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Ketua Shakilla", appName)
  }

  @Test
  fun `localized app_name resources match all nine languages`() {
    val baseContext = ApplicationProvider.getApplicationContext<Context>()
    val expectedByTag = mapOf(
      "id" to "Ketua Shakilla",
      "en" to "Ketua Shakilla",
      "af" to "Voorsitter Shakilla",
      "ru" to "Председатель Шакилла",
      "ar" to "رئيسة مجلس الإدارة شاكيلا",
      "ur" to "چیئرمین شکیلہ",
      "ko" to "샤킬라 회장",
      "ja" to "シャキラ議長",
      "hi" to "अध्यक्ष शकीला"
    )
    expectedByTag.forEach { (tag, expectedName) ->
      val config = android.content.res.Configuration(baseContext.resources.configuration)
      config.setLocale(java.util.Locale.forLanguageTag(tag))
      val localizedContext = baseContext.createConfigurationContext(config)
      assertEquals("Locale $tag mismatch", expectedName, localizedContext.getString(R.string.app_name))
    }
  }

  @Test
  fun `generate nama mobilku wallpaper bitmap returns 1080x1920`() = kotlinx.coroutines.runBlocking {
    val bmp = com.example.wallpaper.ShakillaWallpaperHelper.generateWallpaperBitmap(
      profile = com.example.data.UserProfile(),
      variant = com.example.wallpaper.PhoneWallpaperVariant.NAMA_MOBILKU
    )
    assertEquals(1080, bmp.width)
    assertEquals(1920, bmp.height)
    bmp.recycle()
  }
}
