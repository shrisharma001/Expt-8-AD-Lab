package com.sleeptracker

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SleepHistoryActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var tvAvgSleep: TextView
    private lateinit var tvTotalSessions: TextView
    private lateinit var tvBestSleep: TextView
    private lateinit var tvNoData: TextView
    private lateinit var recyclerView: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sleep_history)

        supportActionBar?.title = "Sleep History"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prefs        = getSharedPreferences("SleepTrackerPrefs", MODE_PRIVATE)
        tvAvgSleep   = findViewById(R.id.tvAvgSleep)
        tvTotalSessions = findViewById(R.id.tvTotalSessions)
        tvBestSleep  = findViewById(R.id.tvBestSleep)
        tvNoData     = findViewById(R.id.tvNoData)
        recyclerView = findViewById(R.id.recyclerHistory)

        recyclerView.layoutManager = LinearLayoutManager(this)
        loadData()
    }

    private fun loadData() {
        val mainActivity = MainActivity()
        // Re-use the same helper through SharedPreferences directly
        val records = getRecordsFromPrefs()

        if (records.isEmpty()) {
            tvNoData.visibility     = View.VISIBLE
            recyclerView.visibility = View.GONE
            tvAvgSleep.text   = "Avg Sleep: --"
            tvTotalSessions.text = "Sessions: 0"
            tvBestSleep.text  = "Best Night: --"
            return
        }

        tvNoData.visibility     = View.GONE
        recyclerView.visibility = View.VISIBLE

        // Analytics
        val avg  = records.map { it.durationMinutes }.average()
        val best = records.maxByOrNull { it.durationMinutes }
        val avgH = avg.toInt() / 60
        val avgM = avg.toInt() % 60

        tvAvgSleep.text      = "Avg Sleep: ${avgH}h ${avgM}m"
        tvTotalSessions.text = "Sessions: ${records.size}"
        tvBestSleep.text     = "Best Night: ${best?.formattedDuration() ?: "--"} on ${best?.date ?: ""}"

        recyclerView.adapter = SleepHistoryAdapter(records.reversed())
    }

    private fun getRecordsFromPrefs(): List<SleepRecord> {
        val json = prefs.getString("sleep_records", null) ?: return emptyList()
        return try {
            val type = object : com.google.gson.reflect.TypeToken<List<SleepRecord>>() {}.type
            com.google.gson.Gson().fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    // ── RecyclerView Adapter ──────────────────────────────────────────────────

    inner class SleepHistoryAdapter(private val records: List<SleepRecord>) :
        RecyclerView.Adapter<SleepHistoryAdapter.ViewHolder>() {

        inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDate:     TextView = view.findViewById(R.id.tvRecordDate)
            val tvDuration: TextView = view.findViewById(R.id.tvRecordDuration)
            val tvTime:     TextView = view.findViewById(R.id.tvRecordTime)
            val tvQuality:  TextView = view.findViewById(R.id.tvRecordQuality)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_sleep_record, parent, false)
            return ViewHolder(v)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val r = records[position]
            holder.tvDate.text     = r.date
            holder.tvDuration.text = r.formattedDuration()
            holder.tvTime.text     = "${r.formattedStartTime()} → ${r.formattedEndTime()}"
            holder.tvQuality.text  = qualityLabel(r.durationMinutes)
        }

        override fun getItemCount() = records.size

        private fun qualityLabel(minutes: Int): String = when {
            minutes >= 480 -> "😴 Excellent"
            minutes >= 360 -> "😊 Good"
            minutes >= 240 -> "😐 Fair"
            else           -> "😔 Poor"
        }
    }
}
