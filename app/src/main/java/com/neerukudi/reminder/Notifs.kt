package com.neerukudi.reminder

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build

object Notifs {
    private const val CH_REMIND = "water_reminders"
    private const val CH_SPEAK = "voice_announcement"
    const val ID_REMIND = 1001
    const val ID_SPEAKING = 1002
    private val COLOR = 0xFF1E88E5.toInt()

    fun ensureChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val remind = NotificationChannel(
            CH_REMIND, "Water reminders", NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Hourly reminder to drink a glass of water"
            setSound(null, null) // the Kannada voice is the sound
            enableVibration(true)
        }
        val speak = NotificationChannel(
            CH_SPEAK, "Voice announcement", NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Shown briefly while the reminder is being spoken"
        }
        nm.createNotificationChannels(listOf(remind, speak))
    }

    private fun openAppIntent(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

    fun showReminder(context: Context, text: String) {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= 33 &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val drank = PendingIntent.getBroadcast(
            context, 1,
            Intent(context, DrinkReceiver::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val action = Notification.Action.Builder(
            Icon.createWithResource(context, R.drawable.ic_drop), "ಕುಡಿದೆ ✓  Drank", drank
        ).build()

        val n = Notification.Builder(context, CH_REMIND)
            .setSmallIcon(R.drawable.ic_drop)
            .setColor(COLOR)
            .setContentTitle("💧 ನೀರು ಕುಡಿಯುವ ಸಮಯ!")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setContentIntent(openAppIntent(context))
            .setAutoCancel(true)
            .addAction(action)
            .build()
        context.getSystemService(NotificationManager::class.java).notify(ID_REMIND, n)
    }

    fun speakingNotification(context: Context, text: String): Notification {
        ensureChannels(context)
        return Notification.Builder(context, CH_SPEAK)
            .setSmallIcon(R.drawable.ic_drop)
            .setColor(COLOR)
            .setContentTitle("💧 Speaking reminder…")
            .setContentText(text)
            .setContentIntent(openAppIntent(context))
            .setOngoing(true)
            .build()
    }
}
