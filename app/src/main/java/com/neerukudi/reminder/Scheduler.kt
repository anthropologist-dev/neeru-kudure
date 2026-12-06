package com.neerukudi.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/** Works out the next reminder slot and sets a single alarm for it. Each alarm schedules the next one. */
object Scheduler {

    private const val REQUEST_CODE = 100

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(AlarmManager::class.java)
        return am.canScheduleExactAlarms()
    }

    /** Number of reminders in one active day, e.g. 7 AM–9 PM hourly = 15. */
    fun slotsPerDay(p: Prefs): Int {
        if (p.endMin < p.startMin || p.intervalMin <= 0) return 0
        return (p.endMin - p.startMin) / p.intervalMin + 1
    }

    fun nextTriggerMillis(p: Prefs, nowMs: Long): Long? {
        if (!p.enabled || p.days == 0 || p.intervalMin <= 0 || p.endMin < p.startMin) return null
        for (dayOffset in 0..7) {
            val day = Calendar.getInstance().apply {
                timeInMillis = nowMs
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (!p.isDayEnabled(day.get(Calendar.DAY_OF_WEEK))) continue
            var m = p.startMin
            while (m <= p.endMin) {
                val slot = (day.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, m / 60)
                    set(Calendar.MINUTE, m % 60)
                }.timeInMillis
                if (slot > nowMs + 30_000L) return slot
                m += p.intervalMin
            }
        }
        return null
    }

    /** Cancels any pending alarm and sets the next one. Returns its time, or null if nothing is scheduled. */
    fun scheduleNext(context: Context): Long? {
        val ctx = context.applicationContext
        val am = ctx.getSystemService(AlarmManager::class.java)
        val intent = Intent(ctx, ReminderReceiver::class.java).setAction(ReminderReceiver.ACTION_REMIND)
        val pi = PendingIntent.getBroadcast(
            ctx, REQUEST_CODE, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        am.cancel(pi)

        val prefs = Prefs(ctx)
        val next = nextTriggerMillis(prefs, System.currentTimeMillis())
        if (next == null) {
            prefs.nextAt = 0L
            return null
        }
        try {
            if (canScheduleExact(ctx)) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, pi)
        }
        prefs.nextAt = next
        return next
    }
}
