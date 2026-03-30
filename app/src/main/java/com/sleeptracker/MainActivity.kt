package com.sleeptracker

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Menu
import android.view.MenuItem
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    // UI Components
    private lateinit var chronometer: Chronometer
    private lateinit var tvSleepStage: TextView
    private lateinit var tvSleepStatus: TextView
    private lateinit var tvGoalStatus: TextView
    private lateinit var tvDate: TextView
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var btnReset: Button
    private lateinit var btnHistory: Button
    private lateinit var btnSettings: Button
    private lateinit var progressSleep: ProgressBar
    private lateinit var tvProgressLabel: TextView

    // State
    private var isTracking = false
    private var startTimeMillis = 0L
    private var elapsedMillis = 0L
    private var currentStage = "Awake"

    // SharedPreferences
    private lateinit var prefs: SharedPreferences
    private val PREFS_NAME = "SleepTrackerPrefs"
    private val KEY_RECORDS = "sleep_records"
    private val KEY_GOAL_HOUR = "goal_hour"
    private val KEY_GOAL_MINUTE = "goal_minute"
    private val KEY_TARGET_DURATION = "target_duration_hours"

    // Handler for stage updates
    private val handler = Handler(Looper.getMainLooper())
    private val stageUpdateRunnable = object : Runnable {
        override fun run() {
            if (isTracking) {
                updateSleepStage()
                updateProgress()
                handler.postDelayed(this, 60_000) // update every minute
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportActionBar?.title = "Sleep Tracker"   // ← remove setSupportActionBar line
        prefs = getSharedPreferences("SleepTrackerPrefs", MODE_PRIVATE)
        bindViews()
        setupButtons()
        updateDateLabel()
        updateGoalStatus()
    }

    private fun bindViews() {
        chronometer     = findViewById(R.id.chronometer)
        tvSleepStage    = findViewById(R.id.tvSleepStage)
        tvSleepStatus   = findViewById(R.id.tvSleepStatus)
        tvGoalStatus    = findViewById(R.id.tvGoalStatus)
        tvDate          = findViewById(R.id.tvDate)
        btnStart        = findViewById(R.id.btnStart)
        btnStop         = findViewById(R.id.btnStop)
        btnReset        = findViewById(R.id.btnReset)
        btnHistory      = findViewById(R.id.btnHistory)
        btnSettings     = findViewById(R.id.btnSettings)
        progressSleep   = findViewById(R.id.progressSleep)
        tvProgressLabel = findViewById(R.id.tvProgressLabel)

        btnStop.isEnabled = false
        setStageUI("Awake")
    }

    private fun setupButtons() {
        btnStart.setOnClickListener { startTracking() }
        btnStop.setOnClickListener  { stopTracking() }
        btnReset.setOnClickListener { confirmReset() }
        btnHistory.setOnClickListener {
            startActivity(Intent(this, SleepHistoryActivity::class.java))
        }
        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun startTracking() {
        if (isTracking) return
        isTracking      = true
        startTimeMillis = System.currentTimeMillis() - elapsedMillis

        chronometer.base = SystemClock.elapsedRealtime() - elapsedMillis
        chronometer.start()

        btnStart.isEnabled = false
        btnStop.isEnabled  = true

        tvSleepStatus.text = "😴  Tracking..."
        setStageUI("Falling Asleep")
        handler.postDelayed(stageUpdateRunnable, 60_000)
    }

    private fun stopTracking() {
        if (!isTracking) {
            Toast.makeText(this, "Tracking hasn't started yet!", Toast.LENGTH_SHORT).show()
            return
        }
        isTracking   = false
        elapsedMillis = System.currentTimeMillis() - startTimeMillis
        chronometer.stop()
        handler.removeCallbacks(stageUpdateRunnable)

        btnStart.isEnabled = true
        btnStop.isEnabled  = false

        val durationMinutes = (elapsedMillis / 60_000).toInt()
        saveSleepRecord(durationMinutes)
        showSleepSummary(durationMinutes)
        tvSleepStatus.text = "✅  Session Saved"
        setStageUI("Awake")
    }

    private fun confirmReset() {
        AlertDialog.Builder(this)
            .setTitle("Reset Session")
            .setMessage("Clear current session data and reset the timer?")
            .setPositiveButton("Reset") { _, _ -> resetTracking() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetTracking() {
        isTracking    = false
        startTimeMillis = 0L
        elapsedMillis = 0L

        chronometer.stop()
        chronometer.base = SystemClock.elapsedRealtime()
        handler.removeCallbacks(stageUpdateRunnable)

        btnStart.isEnabled = true
        btnStop.isEnabled  = false

        tvSleepStatus.text   = "⏸  Ready to track"
        tvProgressLabel.text = "0%"
        progressSleep.progress = 0
        setStageUI("Awake")
        Toast.makeText(this, "Session reset", Toast.LENGTH_SHORT).show()
    }

    // ── Sleep Stages ──────────────────────────────────────────────────────────

    private fun updateSleepStage() {
        val minutesElapsed = ((System.currentTimeMillis() - startTimeMillis) / 60_000).toInt()
        val stage = when {
            minutesElapsed < 15  -> "Falling Asleep"
            minutesElapsed < 30  -> "Light Sleep 💤"
            minutesElapsed < 90  -> "Deep Sleep 🌙"
            minutesElapsed < 120 -> "REM Sleep 🌀"
            minutesElapsed < 180 -> "Deep Sleep 🌙"
            else                 -> "Light Sleep 💤"
        }
        if (stage != currentStage) {
            currentStage = stage
            setStageUI(stage)
        }
    }

    private fun setStageUI(stage: String) {
        currentStage     = stage
        tvSleepStage.text = stage

        val (bgColor, textColor) = when {
            stage.contains("Deep")    -> Pair(R.color.deep_sleep_bg,    R.color.deep_sleep_text)
            stage.contains("REM")     -> Pair(R.color.rem_sleep_bg,     R.color.rem_sleep_text)
            stage.contains("Light")   -> Pair(R.color.light_sleep_bg,   R.color.light_sleep_text)
            stage.contains("Falling") -> Pair(R.color.falling_sleep_bg, R.color.falling_sleep_text)
            else                      -> Pair(R.color.awake_bg,          R.color.awake_text)
        }
        tvSleepStage.setBackgroundColor(ContextCompat.getColor(this, bgColor))
        tvSleepStage.setTextColor(ContextCompat.getColor(this, textColor))
    }

    // ── Progress Bar ─────────────────────────────────────────────────────────

    private fun updateProgress() {
        val targetHours = prefs.getFloat(KEY_TARGET_DURATION, 8f)
        val targetMillis = (targetHours * 3_600_000).toLong()
        val elapsed = System.currentTimeMillis() - startTimeMillis
        val pct = ((elapsed.toFloat() / targetMillis) * 100).coerceIn(0f, 100f).toInt()
        progressSleep.progress = pct
        tvProgressLabel.text   = "$pct% of goal"
    }

    // ── Data Persistence ─────────────────────────────────────────────────────

    private fun saveSleepRecord(durationMinutes: Int) {
        val records = getSleepRecords().toMutableList()
        val record  = SleepRecord(
            date              = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()),
            durationMinutes   = durationMinutes,
            startTimeMillis   = startTimeMillis,
            endTimeMillis     = System.currentTimeMillis()
        )
        records.add(record)
        // Keep only last 30 days
        val trimmed = if (records.size > 30) records.takeLast(30) else records
        prefs.edit().putString(KEY_RECORDS, Gson().toJson(trimmed)).apply()
    }

    fun getSleepRecords(): List<SleepRecord> {
        val json = prefs.getString(KEY_RECORDS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<SleepRecord>>() {}.type
            Gson().fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ── Goal & Summary ────────────────────────────────────────────────────────

    private fun showSleepSummary(durationMinutes: Int) {
        val h = durationMinutes / 60
        val m = durationMinutes % 60
        val targetHours = prefs.getFloat(KEY_TARGET_DURATION, 8f)
        val targetMinutes = (targetHours * 60).toInt()
        val diff = durationMinutes - targetMinutes
        val diffText = when {
            diff >= 0  -> "You slept ${diff / 60}h ${diff % 60}m more than your goal! 🎉"
            else       -> "You slept ${abs(diff) / 60}h ${abs(diff) % 60}m less than your goal."
        }

        AlertDialog.Builder(this)
            .setTitle("Sleep Session Complete")
            .setMessage("Duration: ${h}h ${m}m\n\n$diffText")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun updateGoalStatus() {
        val goalHour   = prefs.getInt(KEY_GOAL_HOUR,   22)
        val goalMinute = prefs.getInt(KEY_GOAL_MINUTE,  0)
        val targetH    = prefs.getFloat(KEY_TARGET_DURATION, 8f)
        tvGoalStatus.text = "Bedtime: %02d:%02d  |  Goal: %.1fh".format(goalHour, goalMinute, targetH)
    }

    private fun updateDateLabel() {
        tvDate.text = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault()).format(Date())
    }

    override fun onResume() {
        super.onResume()
        updateGoalStatus()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(stageUpdateRunnable)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_history  -> { startActivity(Intent(this, SleepHistoryActivity::class.java)); true }
            R.id.action_settings -> { startActivity(Intent(this, SettingsActivity::class.java)); true }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
