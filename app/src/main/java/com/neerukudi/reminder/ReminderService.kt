package com.neerukudi.reminder

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

/** Short-lived foreground service that keeps the app alive while the reminder is spoken. */
class ReminderService : Service() {

    private var speaker: Speaker? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val text = intent?.getStringExtra(EXTRA_TEXT).orEmpty()
        val notification = Notifs.speakingNotification(this, text)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(Notifs.ID_SPEAKING, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(Notifs.ID_SPEAKING, notification)
        }

        if (text.isBlank()) {
            done()
            return START_NOT_STICKY
        }

        speaker?.finish(notify = false)
        val s = Speaker(this) { done() }
        speaker = s
        s.speak(text, Prefs(this).speechRate)
        return START_NOT_STICKY
    }

    private fun done() {
        speaker = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        speaker?.finish(notify = false)
        speaker = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_TEXT = "text"
    }
}
