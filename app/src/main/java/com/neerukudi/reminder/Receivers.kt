package com.neerukudi.reminder

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.widget.Toast
import java.util.Calendar

/** Fired by the alarm at each reminder slot. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val p = Prefs(context)
        Scheduler.scheduleNext(context) // line up the following reminder first
        if (!p.enabled) return

        // Skip if the alarm arrived very late (e.g. phone was in deep sleep) and we're outside the window.
        val now = Calendar.getInstance()
        val minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        if (!p.isDayEnabled(now.get(Calendar.DAY_OF_WEEK))) return
        if (minute < p.startMin - 10 || minute > p.endMin + 20) return

        val text = Messages.build(p, Messages.slotFor(p, minute))
        Notifs.showReminder(context, text)

        val audio = context.getSystemService(AudioManager::class.java)
        val canSpeak = audio.ringerMode == AudioManager.RINGER_MODE_NORMAL || p.speakInSilent
        if (!canSpeak) return

        try {
            context.startForegroundService(
                Intent(context, ReminderService::class.java).putExtra(ReminderService.EXTRA_TEXT, text)
            )
        } catch (e: Exception) {
            // Some phones block starting a service here; speak directly from the receiver instead.
            val pending = goAsync()
            Speaker(context, 25_000L) { pending.finish() }.speak(text, p.speechRate)
        }
    }

    companion object {
        const val ACTION_REMIND = "com.neerukudi.reminder.REMIND"
    }
}

/** "Drank" button on the notification. */
class DrinkReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val n = Prefs(context).addGlass(1)
        context.getSystemService(NotificationManager::class.java).cancel(Notifs.ID_REMIND)
        Toast.makeText(context, "ಸೂಪರ್! ಇವತ್ತು $n ಲೋಟ 💧", Toast.LENGTH_SHORT).show()
    }
}

/** Re-creates the alarm after reboot, app update, or clock/timezone change. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Scheduler.scheduleNext(context)
    }
}
