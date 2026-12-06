package com.neerukudi.reminder

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** All user settings, stored in SharedPreferences. */
class Prefs(context: Context) {
    private val sp = context.applicationContext
        .getSharedPreferences("neeru_prefs", Context.MODE_PRIVATE)

    var name: String
        get() = sp.getString("name", "") ?: ""
        set(v) = sp.edit().putString("name", v.trim()).apply()

    var enabled: Boolean
        get() = sp.getBoolean("enabled", true)
        set(v) = sp.edit().putBoolean("enabled", v).apply()

    /** Minutes after midnight. Default 7:00 AM. */
    var startMin: Int
        get() = sp.getInt("start_min", 7 * 60)
        set(v) = sp.edit().putInt("start_min", v).apply()

    /** Minutes after midnight. Default 9:00 PM. */
    var endMin: Int
        get() = sp.getInt("end_min", 21 * 60)
        set(v) = sp.edit().putInt("end_min", v).apply()

    var intervalMin: Int
        get() = sp.getInt("interval_min", 60)
        set(v) = sp.edit().putInt("interval_min", v).apply()

    /** Bit mask; bit n set = java.util.Calendar day n (SUNDAY=1 .. SATURDAY=7) is active. */
    var days: Int
        get() = sp.getInt("days", ALL_DAYS)
        set(v) = sp.edit().putInt("days", v).apply()

    var speechRate: Float
        get() = sp.getFloat("speech_rate", 1.0f)
        set(v) = sp.edit().putFloat("speech_rate", v).apply()

    var speakInSilent: Boolean
        get() = sp.getBoolean("speak_in_silent", false)
        set(v) = sp.edit().putBoolean("speak_in_silent", v).apply()

    /** User's own reminder lines, one per line. */
    var customMessages: String
        get() = sp.getString("custom_messages", "") ?: ""
        set(v) = sp.edit().putString("custom_messages", v).apply()

    var lastMessageIndex: Int
        get() = sp.getInt("last_msg", -1)
        set(v) = sp.edit().putInt("last_msg", v).apply()

    var nextAt: Long
        get() = sp.getLong("next_at", 0L)
        set(v) = sp.edit().putLong("next_at", v).apply()

    /** Set when the phone could not speak Kannada at reminder time. */
    var voiceMissing: Boolean
        get() = sp.getBoolean("voice_missing", false)
        set(v) = sp.edit().putBoolean("voice_missing", v).apply()

    fun isDayEnabled(calendarDay: Int): Boolean = (days and (1 shl calendarDay)) != 0

    fun glassesToday(): Int =
        if (sp.getString("glass_date", "") == today()) sp.getInt("glass_count", 0) else 0

    fun addGlass(delta: Int = 1): Int {
        val n = (glassesToday() + delta).coerceAtLeast(0)
        sp.edit().putString("glass_date", today()).putInt("glass_count", n).apply()
        return n
    }

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    companion object {
        // bits 1..7 set (Sunday..Saturday)
        const val ALL_DAYS = 0b11111110
    }
}
