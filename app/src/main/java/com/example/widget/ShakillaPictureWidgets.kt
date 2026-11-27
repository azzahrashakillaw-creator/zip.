package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.DrawableRes
import com.example.MainActivity
import com.example.R

enum class ShakillaWidgetStyle(
    val title: String,
    val emoji: String,
    @DrawableRes val artDrawableRes: Int,
    @DrawableRes val bgDrawableRes: Int,
    val providerClassName: String
) {
    SMISKI(
        title = "Smiski",
        emoji = "🧚‍♀️",
        artDrawableRes = R.drawable.widget_art_smiski,
        bgDrawableRes = R.drawable.widget_bg_smiski,
        providerClassName = SmiskiWidgetProvider::class.java.name
    ),
    MAHKOTA(
        title = "Mahkota",
        emoji = "👑",
        artDrawableRes = R.drawable.widget_art_mahkota,
        bgDrawableRes = R.drawable.widget_bg_mahkota,
        providerClassName = MahkotaWidgetProvider::class.java.name
    ),
    GELEMBUNG(
        title = "Gelembung",
        emoji = "🫧",
        artDrawableRes = R.drawable.widget_art_gelembung,
        bgDrawableRes = R.drawable.widget_bg_gelembung,
        providerClassName = GelembungWidgetProvider::class.java.name
    ),
    PELANGI(
        title = "Pelangi",
        emoji = "🌈",
        artDrawableRes = R.drawable.widget_art_pelangi,
        bgDrawableRes = R.drawable.widget_bg_pelangi,
        providerClassName = PelangiWidgetProvider::class.java.name
    );

    fun next(): ShakillaWidgetStyle {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromNameOrDefault(name: String?, fallback: ShakillaWidgetStyle): ShakillaWidgetStyle {
            if (name.isNullOrBlank()) return fallback
            return entries.firstOrNull { it.name == name } ?: fallback
        }
    }
}

private const val WIDGET_PREFS = "ketua_shakilla_widgets"
private const val ACTION_CYCLE_WIDGET_STYLE = "com.example.widget.ACTION_CYCLE_WIDGET_STYLE"
private const val EXTRA_WIDGET_ID = "extra_widget_id"

abstract class BaseShakillaPictureWidgetProvider(
    private val defaultStyle: ShakillaWidgetStyle
) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidgetView(context, appWidgetManager, appWidgetId, defaultStyle)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_CYCLE_WIDGET_STYLE) {
            val appWidgetId = intent.getIntExtra(
                EXTRA_WIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
                val current = ShakillaWidgetStyle.fromNameOrDefault(
                    prefs.getString(prefKey(appWidgetId), null),
                    defaultStyle
                )
                val nextStyle = current.next()
                prefs.edit().putString(prefKey(appWidgetId), nextStyle.name).apply()
                val manager = AppWidgetManager.getInstance(context)
                updateWidgetView(context, manager, appWidgetId, defaultStyle)
            }
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        for (appWidgetId in appWidgetIds) {
            editor.remove(prefKey(appWidgetId))
        }
        editor.apply()
    }

    companion object {
        private fun prefKey(appWidgetId: Int): String = "widget_style_$appWidgetId"

        internal fun updateWidgetView(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            defaultStyle: ShakillaWidgetStyle
        ) {
            val prefs = context.getSharedPreferences(WIDGET_PREFS, Context.MODE_PRIVATE)
            val activeStyle = ShakillaWidgetStyle.fromNameOrDefault(
                prefs.getString(prefKey(appWidgetId), null),
                defaultStyle
            )

            val views = RemoteViews(context.packageName, R.layout.widget_ketua_picture)
            views.setInt(R.id.widget_root_container, "setBackgroundResource", activeStyle.bgDrawableRes)
            views.setImageViewResource(R.id.widget_art_image, activeStyle.artDrawableRes)
            views.setTextViewText(
                R.id.widget_title_text,
                "${activeStyle.emoji} ${activeStyle.title}"
            )

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openAppPendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root_container, openAppPendingIntent)

            val cycleIntent = Intent(context, Class.forName(defaultStyle.providerClassName)).apply {
                action = ACTION_CYCLE_WIDGET_STYLE
                putExtra(EXTRA_WIDGET_ID, appWidgetId)
            }
            val cyclePendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId + 50_000,
                cycleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_cycle_button, cyclePendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class SmiskiWidgetProvider : BaseShakillaPictureWidgetProvider(ShakillaWidgetStyle.SMISKI)

class MahkotaWidgetProvider : BaseShakillaPictureWidgetProvider(ShakillaWidgetStyle.MAHKOTA)

class GelembungWidgetProvider : BaseShakillaPictureWidgetProvider(ShakillaWidgetStyle.GELEMBUNG)

class PelangiWidgetProvider : BaseShakillaPictureWidgetProvider(ShakillaWidgetStyle.PELANGI)

object ShakillaWidgetPinHelper {
    fun requestPinWidget(context: Context, style: ShakillaWidgetStyle): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val appWidgetManager = AppWidgetManager.getInstance(context)
        if (!appWidgetManager.isRequestPinAppWidgetSupported) return false
        val componentName = ComponentName(context, style.providerClassName)
        return appWidgetManager.requestPinAppWidget(componentName, null, null)
    }
}
