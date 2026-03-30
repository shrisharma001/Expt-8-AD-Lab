package com.sleeptracker

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var timePicker: TimePicker
    private lateinit var seekBarDuration: SeekBar
    private lateinit var tvDurationLabel: TextView
    private lateinit var tvBedtimeLabel: TextView
    private lateinit var btnSave: Button
    private lateinit var btnClearHistory: Button

    private val KEY_GOAL_HOUR        = "goal_hour"
    private val KEY_GOAL_MINUTE      = "goal_minute"
    private val KEY_TARGET_DURATION  = "target_duration_hours"
    private val KEY_RECORDS          = "sleep_records"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        supportActionBar?.title = "Settings"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prefs          = getSharedPreferences("SleepTrackerPrefs", MODE_PRIVATE)
        timePicker     = findViewById(R.id.timePicker)
        seekBarDuration= findViewById(R.id.seekBarDuration)
        tvDurationLabel= findViewById(R.id.tvDurationLabel)
        tvBedtimeLabel = findViewById(R.id.tvBedtimeLabel)
        btnSave        = findViewById(R.id.btnSaveSettings)
        btnClearHistory= findViewById(R.id.btnClearHistory)

        // Load saved values
        timePicker.setIs24HourView(false)
        timePicker.hour   = prefs.getInt(KEY_GOAL_HOUR,   22)
        timePicker.minute = prefs.getInt(KEY_GOAL_MINUTE,  0)

        val savedDuration = prefs.getFloat(KEY_TARGET_DURATION, 8f)
        // SeekBar: 4..12 hours → progress 0..16 (step 0.5h)
        seekBarDuration.max      = 16
        seekBarDuration.progress = ((savedDuration - 4f) * 2).toInt().coerceIn(0, 16)
        updateDurationLabel(savedDuration)

        seekBarDuration.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                val hours = 4f + progress * 0.5f
                updateDurationLabel(hours)
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        timePicker.setOnTimeChangedListener { _, hour, minute ->
            tvBedtimeLabel.text = "Bedtime: %02d:%02d".format(hour, minute)
        }
        tvBedtimeLabel.text = "Bedtime: %02d:%02d".format(timePicker.hour, timePicker.minute)

        btnSave.setOnClickListener { saveSettings() }
        btnClearHistory.setOnClickListener { clearHistory() }
    }

    private fun updateDurationLabel(hours: Float) {
        val h = hours.toInt()
        val m = ((hours - h) * 60).toInt()
        tvDurationLabel.text = "Sleep Goal: ${h}h ${if (m > 0) "${m}m" else ""}"
    }

    private fun saveSettings() {
        val hour     = timePicker.hour
        val minute   = timePicker.minute
        val duration = 4f + seekBarDuration.progress * 0.5f

        // Validate
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            Toast.makeText(this, "Enter a valid bedtime!", Toast.LENGTH_SHORT).show()
            return
        }
        if (duration < 4f || duration > 12f) {
            Toast.makeText(this, "Sleep goal must be between 4h and 12h.", Toast.LENGTH_SHORT).show()
            return
        }

        prefs.edit()
            .putInt(KEY_GOAL_HOUR, hour)
            .putInt(KEY_GOAL_MINUTE, minute)
            .putFloat(KEY_TARGET_DURATION, duration)
            .apply()

        Toast.makeText(this, "Settings saved ✓", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun clearHistory() {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Clear Sleep History")
            .setMessage("This will permanently delete all sleep records. Are you sure?")
            .setPositiveButton("Clear") { _, _ ->
                prefs.edit().remove(KEY_RECORDS).apply()
                Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
