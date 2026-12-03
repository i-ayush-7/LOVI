package com.example.focusbuilder.data

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import java.time.LocalDate

/**
 * Stores the child's real practice stats on the device (nothing leaves the phone).
 *
 * Play time counts only while a game screen is open AND the app is in the foreground.
 * A "finished game" is recorded each time a child reaches the end-of-game screen.
 */
object ProgressStore {
    private const val PREFS = "LoviProgress"
    private const val KEY_TOTAL_MS = "total_play_ms"
    private const val KEY_TODAY_DAY = "today_epoch_day"
    private const val KEY_TODAY_MS = "today_play_ms"
    private const val KEY_FINISHED_TOTAL = "games_finished_total"
    private const val KEY_FINISHED_DAYS = "games_finished_days" // comma-separated epoch days
    private const val KEEP_DAYS = 30L

    private var prefs: SharedPreferences? = null
    private var inGame = false
    private var appInForeground = false
    private var activeSince: Long? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        }
    }

    // --- Play time -----------------------------------------------------------

    fun enterGame() {
        inGame = true
        if (appInForeground) activeSince = SystemClock.elapsedRealtime()
    }

    fun exitGame() {
        flush()
        inGame = false
    }

    fun onAppResumed() {
        appInForeground = true
        if (inGame) activeSince = SystemClock.elapsedRealtime()
    }

    fun onAppPaused() {
        flush()
        appInForeground = false
    }

    private fun flush() {
        val start = activeSince ?: return
        activeSince = null
        val elapsed = SystemClock.elapsedRealtime() - start
        if (elapsed <= 0) return
        val p = prefs ?: return
        val today = LocalDate.now().toEpochDay()
        val todayMs = if (p.getLong(KEY_TODAY_DAY, -1L) == today) p.getLong(KEY_TODAY_MS, 0L) else 0L
        p.edit()
            .putLong(KEY_TOTAL_MS, p.getLong(KEY_TOTAL_MS, 0L) + elapsed)
            .putLong(KEY_TODAY_DAY, today)
            .putLong(KEY_TODAY_MS, todayMs + elapsed)
            .apply()
    }

    // --- Finished games -------------------------------------------------------

    fun recordGameFinished() {
        val p = prefs ?: return
        val today = LocalDate.now().toEpochDay()
        val days = finishedDays(p).filter { it > today - KEEP_DAYS } + today
        p.edit()
            .putInt(KEY_FINISHED_TOTAL, p.getInt(KEY_FINISHED_TOTAL, 0) + 1)
            .putString(KEY_FINISHED_DAYS, days.joinToString(","))
            .apply()
    }

    private fun finishedDays(p: SharedPreferences): List<Long> =
        p.getString(KEY_FINISHED_DAYS, "").orEmpty()
            .split(',')
            .mapNotNull { it.toLongOrNull() }

    // --- Read side for the Parent Dashboard -----------------------------------

    data class Snapshot(
        val totalPlayMs: Long,
        val todayPlayMs: Long,
        val gamesFinishedThisWeek: Int,
        val gamesFinishedTotal: Int
    )

    fun snapshot(): Snapshot {
        val p = prefs ?: return Snapshot(0, 0, 0, 0)
        val today = LocalDate.now().toEpochDay()
        val todayMs = if (p.getLong(KEY_TODAY_DAY, -1L) == today) p.getLong(KEY_TODAY_MS, 0L) else 0L
        return Snapshot(
            totalPlayMs = p.getLong(KEY_TOTAL_MS, 0L),
            todayPlayMs = todayMs,
            gamesFinishedThisWeek = finishedDays(p).count { it > today - 7 },
            gamesFinishedTotal = p.getInt(KEY_FINISHED_TOTAL, 0)
        )
    }
}
