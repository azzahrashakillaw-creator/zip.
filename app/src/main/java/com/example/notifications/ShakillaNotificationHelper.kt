package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object ShakillaNotificationHelper {
    const val CHANNEL_ID = "ketua_shakilla_friends_channel"
    const val NOTIF_ID_ZHOU_EGG = 2001
    const val NOTIF_ID_FEED_NADHIRA = 2002
    const val NOTIF_ID_AL_BALAD = 2003
    const val NOTIF_ID_FEED_SHAKILLA = 2004

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Teman & Pengingat Ketua",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifikasi Telur Zhou, Memberi Makan Nadhira & Ketua Shakilla, serta 25 Surat Al-Balad"
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun buildLaunchPendingIntent(context: Context, requestCode: Int, extraAction: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("notif_action", extraAction)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun postNotification(
        context: Context,
        id: Int,
        title: String,
        text: String,
        bigText: String,
        action: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_crown)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(buildLaunchPendingIntent(context, id, action))
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(id, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun showZhouEggNotification(context: Context): Boolean = postNotification(
        context = context,
        id = NOTIF_ID_ZHOU_EGG,
        title = "Ketua Shakilla 🥚✨",
        text = "New Friend? Hatch The Egg Friends Its Zhou!",
        bigText = "New Friend? Hatch The Egg Friends Its Zhou! Tap untuk menetaskan teman baru Zhou! 🐣💚💗",
        action = "hatch_zhou"
    )

    fun showFeedNadhiraNotification(context: Context): Boolean = postNotification(
        context = context,
        id = NOTIF_ID_FEED_NADHIRA,
        title = "Waktunya Makan! 🍓💚",
        text = "Its Feeding to Nadhira!",
        bigText = "Its Feeding to Nadhira! Yuk kasih makan Nadhira biar tetap aman & semangat! 🍣🍵✨",
        action = "feed_nadhira"
    )

    fun showAlBaladNotification(context: Context): Boolean = postNotification(
        context = context,
        id = NOTIF_ID_AL_BALAD,
        title = "Surat Ke-25 Terbuka! ⛰️📖",
        text = "You Unlocked Al Balad!⛰️ 25 Surat Fix",
        bigText = "You Unlocked Al Balad!⛰️ 25 Surat Fix — Selamat Ketua Shakilla sudah hafal 25 surat! 👑✨",
        action = "unlock_al_balad"
    )

    fun showFeedShakillaNotification(context: Context): Boolean = postNotification(
        context = context,
        id = NOTIF_ID_FEED_SHAKILLA,
        title = "Ketua Shakilla Lapar! 🍣🍎👑",
        text = "Ketua Shakilla Lapar! Feed The Sushi Or Apple! 🍣🍎👑!",
        bigText = "Ketua Shakilla Lapar! Feed The Sushi Or Apple! 🍣🍎👑! Yuk kasih Sushi atau Apel buat Ketua!",
        action = "feed_shakilla"
    )

    fun showAllKetuaNotifications(context: Context): Boolean {
        val n1 = showZhouEggNotification(context)
        val n2 = showFeedNadhiraNotification(context)
        val n3 = showAlBaladNotification(context)
        val n4 = showFeedShakillaNotification(context)
        return n1 && n2 && n3 && n4
    }
}
