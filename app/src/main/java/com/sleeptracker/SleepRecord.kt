package com.sleeptracker

data class SleepRecord(
    val date: String,
    val durationMinutes: Int,
    val startTimeMillis: Long,
    val endTimeMillis: Long
) {
    fun formattedDuration(): String {
        val h = durationMinutes / 60
        val m = durationMinutes % 60
        return "${h}h ${m}m"
    }

    fun formattedStartTime(): String {
        val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(startTimeMillis))
    }

    fun formattedEndTime(): String {
        val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(endTimeMillis))
    }
}
