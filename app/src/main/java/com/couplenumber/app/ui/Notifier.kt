package com.couplenumber.app.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.couplenumber.app.R

/** Shows a notification (with sound/vibration from its channel) when the app is in the background. */
class Notifier(context: Context) {
    private val app = context.applicationContext

    init {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL, "Game alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Your turn, new messages and game events"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 120, 250)
            }
            app.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    fun show(id: Int, title: String, text: String) {
        try {
            val nm = NotificationManagerCompat.from(app)
            if (!nm.areNotificationsEnabled()) return
            val launch = app.packageManager.getLaunchIntentForPackage(app.packageName) ?: return
            val pending = PendingIntent.getActivity(
                app, 0, launch, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val n = NotificationCompat.Builder(app, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat_notify)
                .setColor(0xFFD6336C.toInt())
                .setContentTitle(title)
                .setContentText(text)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setAutoCancel(true)
                .setContentIntent(pending)
                .build()
            nm.notify(id, n)
        } catch (_: SecurityException) {
            // notification permission missing; nothing to do
        } catch (_: Exception) {
        }
    }

    fun cancelAll() {
        runCatching { NotificationManagerCompat.from(app).cancelAll() }
    }

    companion object {
        const val CHANNEL = "game_alerts"
        const val ID_GAME = 1
        const val ID_CHAT = 2
    }
}
