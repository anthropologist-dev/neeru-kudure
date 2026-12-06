package com.neerukudi.reminder

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.text.format.DateFormat
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import android.widget.ToggleButton
import java.util.Calendar

class MainActivity : Activity() {

    private lateinit var prefs: Prefs

    private lateinit var tvGlasses: TextView
    private lateinit var etName: EditText
    private lateinit var swEnabled: Switch
    private lateinit var btnStart: Button
    private lateinit var btnEnd: Button
    private lateinit var spInterval: Spinner
    private lateinit var spSpeed: Spinner
    private lateinit var swSilent: Switch
    private lateinit var etCustom: EditText
    private lateinit var btnTest: Button
    private lateinit var tvNext: TextView
    private lateinit var tvVoice: TextView
    private lateinit var btnInstallVoice: Button
    private lateinit var btnExact: Button

    private var startMin = 7 * 60
    private var endMin = 21 * 60
    private var testSpeaker: Speaker? = null

    private val intervals = intArrayOf(30, 45, 60, 90, 120)
    private val intervalLabels = listOf("Every 30 minutes", "Every 45 minutes", "Every 1 hour", "Every 1½ hours", "Every 2 hours")
    private val speeds = floatArrayOf(0.8f, 1.0f, 1.2f)
    private val speedLabels = listOf("Slow", "Normal", "Fast")

    private val dayViewIds = intArrayOf(
        R.id.dayMon, R.id.dayTue, R.id.dayWed, R.id.dayThu, R.id.dayFri, R.id.daySat, R.id.daySun
    )
    private val dayCalendar = intArrayOf(
        Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY,
        Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        prefs = Prefs(this)
        Notifs.ensureChannels(this)
        bindViews()
        loadIntoForm()

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        }

        // First launch: start the default 7 AM – 9 PM hourly schedule straight away.
        if (prefs.enabled) Scheduler.scheduleNext(this)
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
        checkVoice()
    }

    override fun onDestroy() {
        testSpeaker?.finish(notify = false)
        testSpeaker = null
        super.onDestroy()
    }

    private fun bindViews() {
        tvGlasses = findViewById(R.id.tvGlasses)
        etName = findViewById(R.id.etName)
        swEnabled = findViewById(R.id.swEnabled)
        btnStart = findViewById(R.id.btnStart)
        btnEnd = findViewById(R.id.btnEnd)
        spInterval = findViewById(R.id.spInterval)
        spSpeed = findViewById(R.id.spSpeed)
        swSilent = findViewById(R.id.swSilent)
        etCustom = findViewById(R.id.etCustom)
        btnTest = findViewById(R.id.btnTest)
        tvNext = findViewById(R.id.tvNext)
        tvVoice = findViewById(R.id.tvVoice)
        btnInstallVoice = findViewById(R.id.btnInstallVoice)
        btnExact = findViewById(R.id.btnExact)

        spInterval.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, intervalLabels).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spSpeed.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, speedLabels).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        btnStart.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                startMin = h * 60 + m
                updateTimeButtons()
            }, startMin / 60, startMin % 60, DateFormat.is24HourFormat(this)).show()
        }
        btnEnd.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                endMin = h * 60 + m
                updateTimeButtons()
            }, endMin / 60, endMin % 60, DateFormat.is24HourFormat(this)).show()
        }

        findViewById<Button>(R.id.btnAddGlass).setOnClickListener {
            prefs.addGlass(1)
            refreshStatus()
        }
        findViewById<Button>(R.id.btnRemoveGlass).setOnClickListener {
            prefs.addGlass(-1)
            refreshStatus()
        }
        findViewById<Button>(R.id.btnSave).setOnClickListener { save() }
        btnTest.setOnClickListener { testVoice() }
        btnInstallVoice.setOnClickListener { openVoiceInstall() }
        btnExact.setOnClickListener {
            if (Build.VERSION.SDK_INT >= 31) {
                tryStart(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:$packageName")))
            }
        }
        findViewById<Button>(R.id.btnBattery).setOnClickListener {
            tryStart(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        }
    }

    private fun loadIntoForm() {
        etName.setText(prefs.name)
        swEnabled.isChecked = prefs.enabled
        startMin = prefs.startMin
        endMin = prefs.endMin
        updateTimeButtons()
        spInterval.setSelection(intervals.indexOf(prefs.intervalMin).let { if (it < 0) 2 else it })
        spSpeed.setSelection(speeds.indexOfFirst { it == prefs.speechRate }.let { if (it < 0) 1 else it })
        swSilent.isChecked = prefs.speakInSilent
        etCustom.setText(prefs.customMessages)
        for (i in dayViewIds.indices) {
            findViewById<ToggleButton>(dayViewIds[i]).isChecked = prefs.isDayEnabled(dayCalendar[i])
        }
    }

    private fun save() {
        if (endMin <= startMin) {
            toast("End time must be after start time")
            return
        }
        var mask = 0
        for (i in dayViewIds.indices) {
            if (findViewById<ToggleButton>(dayViewIds[i]).isChecked) mask = mask or (1 shl dayCalendar[i])
        }
        if (mask == 0) {
            toast("Pick at least one day")
            return
        }
        prefs.name = etName.text.toString()
        prefs.enabled = swEnabled.isChecked
        prefs.startMin = startMin
        prefs.endMin = endMin
        prefs.intervalMin = intervals[spInterval.selectedItemPosition]
        prefs.speechRate = speeds[spSpeed.selectedItemPosition]
        prefs.speakInSilent = swSilent.isChecked
        prefs.customMessages = etCustom.text.toString()
        prefs.days = mask

        val next = Scheduler.scheduleNext(this)
        refreshStatus()
        toast(if (next != null) "Saved! Next reminder at ${fmtTime(next)}" else "Saved. Reminders are off.")
    }

    private fun testVoice() {
        btnTest.isEnabled = false
        val text = Messages.preview(etName.text.toString(), etCustom.text.toString())
        tvVoice.text = "🔊 $text"
        testSpeaker?.finish(notify = false)
        testSpeaker = Speaker(this) {
            testSpeaker = null
            btnTest.isEnabled = true
            if (prefs.voiceMissing) checkVoice()
        }.also { it.speak(text, speeds[spSpeed.selectedItemPosition]) }
    }

    private fun refreshStatus() {
        val goal = Scheduler.slotsPerDay(prefs)
        tvGlasses.text = "ಇವತ್ತು ${prefs.glassesToday()} / $goal ಲೋಟ 💧"

        val next = prefs.nextAt
        tvNext.text = when {
            !prefs.enabled -> "Reminders are OFF"
            next > System.currentTimeMillis() -> "⏰ Next reminder: ${fmtDayTime(next)}"
            else -> "No reminder scheduled — tap Save"
        }
        btnExact.visibility = if (Scheduler.canScheduleExact(this)) View.GONE else View.VISIBLE
    }

    private fun checkVoice() {
        Speaker.checkKannada(this) { ok ->
            if (isFinishing || isDestroyed) return@checkKannada
            if (ok) {
                tvVoice.text = "✅ Kannada voice is ready"
                btnInstallVoice.visibility = View.GONE
            } else {
                tvVoice.text = "⚠️ Kannada voice not found on this phone. Tap below, choose Google Text-to-speech → " +
                    "Install voice data → ಕನ್ನಡ (Kannada) and download it."
                btnInstallVoice.visibility = View.VISIBLE
            }
        }
    }

    private fun openVoiceInstall() {
        val install = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
        Speaker.enginePackage(this)?.let { install.setPackage(it) }
        if (!tryStart(install)) tryStart(Intent("com.android.settings.TTS_SETTINGS"))
    }

    private fun tryStart(intent: Intent): Boolean = try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    } catch (e: SecurityException) {
        false
    }

    private fun updateTimeButtons() {
        btnStart.text = "From  ${fmtMinutes(startMin)}"
        btnEnd.text = "To  ${fmtMinutes(endMin)}"
    }

    private fun fmtMinutes(min: Int): String {
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, min / 60)
            set(Calendar.MINUTE, min % 60)
        }
        return DateFormat.getTimeFormat(this).format(c.time)
    }

    private fun fmtTime(ms: Long): String = DateFormat.getTimeFormat(this).format(java.util.Date(ms))

    private fun fmtDayTime(ms: Long): String {
        val today = Calendar.getInstance()
        val then = Calendar.getInstance().apply { timeInMillis = ms }
        val sameDay = today.get(Calendar.YEAR) == then.get(Calendar.YEAR) &&
            today.get(Calendar.DAY_OF_YEAR) == then.get(Calendar.DAY_OF_YEAR)
        val day = if (sameDay) "Today" else DateFormat.format("EEE", then).toString()
        return "$day ${fmtTime(ms)}"
    }

    private fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
}
