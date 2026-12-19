package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AppTimerState(
    val limitMinutes: Int = 0,
    val usedSecondsToday: Int = 0,
    val dateKey: String = AppTimerStore.defaultTodayKey()
) {
    val isEnabled: Boolean get() = limitMinutes > 0
    val limitSeconds: Int get() = limitMinutes * 60
    val remainingSeconds: Int
        get() = if (limitMinutes <= 0) Int.MAX_VALUE else (limitSeconds - usedSecondsToday).coerceAtLeast(0)
    val isTimeUp: Boolean
        get() = limitMinutes > 0 && usedSecondsToday >= limitSeconds
}

/**
 * Local parent-controlled daily app timer backed by SharedPreferences.
 * Tracks only foreground usage seconds and resets automatically each calendar day.
 */
class AppTimerStore(
    context: Context,
    private val todayKeyProvider: () -> String = { defaultTodayKey() }
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    private var unsavedTicks = 0

    private val _state = MutableStateFlow(readState())
    val state: StateFlow<AppTimerState> = _state.asStateFlow()

    private fun readState(): AppTimerState {
        val today = todayKeyProvider()
        val limit = prefs.getInt(KEY_LIMIT_MINUTES, 0).coerceIn(0, MAX_LIMIT_MINUTES)
        val storedDate = prefs.getString(KEY_DATE, null)
        val used = if (storedDate == today) {
            prefs.getInt(KEY_USED_SECONDS, 0).coerceAtLeast(0)
        } else {
            prefs.edit()
                .putString(KEY_DATE, today)
                .putInt(KEY_USED_SECONDS, 0)
                .apply()
            0
        }
        return AppTimerState(
            limitMinutes = limit,
            usedSecondsToday = used,
            dateKey = today
        )
    }

    fun setLimitMinutes(minutes: Int) {
        val safeMinutes = minutes.coerceIn(0, MAX_LIMIT_MINUTES)
        val today = todayKeyProvider()
        val current = ensureCurrentDay(today)
        val updated = current.copy(limitMinutes = safeMinutes, dateKey = today)
        unsavedTicks = 0
        prefs.edit()
            .putInt(KEY_LIMIT_MINUTES, safeMinutes)
            .putString(KEY_DATE, today)
            .putInt(KEY_USED_SECONDS, updated.usedSecondsToday)
            .apply()
        _state.value = updated
    }

    fun resetToday() {
        val today = todayKeyProvider()
        val updated = _state.value.copy(usedSecondsToday = 0, dateKey = today)
        unsavedTicks = 0
        prefs.edit()
            .putString(KEY_DATE, today)
            .putInt(KEY_USED_SECONDS, 0)
            .apply()
        _state.value = updated
    }

    /**
     * Advances today's foreground usage counter. Returns true if the timer just hit its limit.
     */
    fun tickSeconds(deltaSeconds: Int = 1): Boolean {
        if (deltaSeconds <= 0) return false
        val today = todayKeyProvider()
        val current = ensureCurrentDay(today)
        if (!current.isEnabled || current.isTimeUp) return false

        val newUsed = (current.usedSecondsToday + deltaSeconds).coerceAtMost(current.limitSeconds)
        val updated = current.copy(usedSecondsToday = newUsed, dateKey = today)
        val justReachedLimit = !current.isTimeUp && updated.isTimeUp
        _state.value = updated

        unsavedTicks += deltaSeconds
        if (unsavedTicks >= PERSIST_INTERVAL_SECONDS || justReachedLimit) {
            persistUsage(updated)
        }
        return justReachedLimit
    }

    fun flush() {
        if (unsavedTicks > 0) {
            persistUsage(_state.value)
        }
    }

    private fun ensureCurrentDay(today: String): AppTimerState {
        val current = _state.value
        if (current.dateKey == today) return current
        val rolled = current.copy(usedSecondsToday = 0, dateKey = today)
        unsavedTicks = 0
        prefs.edit()
            .putString(KEY_DATE, today)
            .putInt(KEY_USED_SECONDS, 0)
            .apply()
        _state.value = rolled
        return rolled
    }

    private fun persistUsage(state: AppTimerState) {
        unsavedTicks = 0
        prefs.edit()
            .putString(KEY_DATE, state.dateKey)
            .putInt(KEY_USED_SECONDS, state.usedSecondsToday)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "urdu_qaida_app_timer"
        private const val KEY_LIMIT_MINUTES = "limit_minutes"
        private const val KEY_USED_SECONDS = "used_seconds_today"
        private const val KEY_DATE = "usage_date"
        private const val PERSIST_INTERVAL_SECONDS = 10
        const val MAX_LIMIT_MINUTES = 240
        val PRESET_MINUTES = listOf(0, 15, 30, 45, 60)

        fun defaultTodayKey(): String {
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        }

        fun formatDuration(totalSeconds: Int): String {
            val safe = totalSeconds.coerceAtLeast(0)
            val hours = safe / 3600
            val minutes = (safe % 3600) / 60
            val seconds = safe % 60
            return if (hours > 0) {
                String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format(Locale.US, "%02d:%02d", minutes, seconds)
            }
        }
    }
}
