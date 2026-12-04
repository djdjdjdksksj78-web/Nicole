package com.example.data.date

import com.example.data.model.AdventEntry
import com.example.data.model.DoorState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max

/**
 * Calculates daily door availability using Android's actual system date and local timezone.
 *
 * Calendar mapping:
 * - Day 1 = December 5, 2026
 * - ...
 * - Day 27 = December 31, 2026
 * - Day 28 = January 1, 2027
 *
 * Note on offline time verification:
 * When offline, Android relies on the device's system clock and local timezone.
 * Changing the device date/time in system settings can bypass local date locks.
 */
object DateVerificationEngine {

    const val TOTAL_DAYS = 28

    /**
     * Returns the calendar start date: Dec 5, 2026 00:00:00 in [timeZone].
     */
    fun calendarStartMillis(timeZone: TimeZone = TimeZone.getDefault()): Long {
        return Calendar.getInstance(timeZone).apply {
            set(2026, Calendar.DECEMBER, 5, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /**
     * Returns the 1-based day index unlocked as of [nowMillis] in [timeZone]:
     * - 0 if before December 5, 2026
     * - 1..28 during December 5, 2026 .. January 1, 2027
     * - 28 on or after January 1, 2027
     */
    fun unlockedDayForTimestamp(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val nowCal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startCal = Calendar.getInstance(timeZone).apply {
            set(2026, Calendar.DECEMBER, 5, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffMillis = nowCal.timeInMillis - startCal.timeInMillis
        if (diffMillis < 0L) return 0

        // Round to nearest whole day to handle DST boundaries cleanly
        val dayMs = 24L * 60L * 60L * 1000L
        val daysSinceStart = ((diffMillis + dayMs / 2L) / dayMs).toInt() + 1
        return daysSinceStart.coerceIn(1, TOTAL_DAYS)
    }

    /**
     * Resolves the current DoorState for [entry].
     * Previously opened compartments remain accessible regardless of date changes.
     */
    fun resolveDoorState(
        entry: AdventEntry,
        openedDays: Set<Int>,
        maxUnlockedDay: Int
    ): DoorState {
        if (entry.dayNumber in openedDays) return DoorState.OPENED
        return if (entry.dayNumber <= maxUnlockedDay) DoorState.AVAILABLE else DoorState.LOCKED
    }

    /**
     * Returns effective unlocked day, respecting debug-only developer preview overrides.
     */
    fun effectiveUnlockedDay(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault(),
        isDebugBuild: Boolean,
        developerPreviewEnabled: Boolean,
        simulatedDay: Int?
    ): Int {
        if (isDebugBuild && developerPreviewEnabled) {
            return (simulatedDay ?: TOTAL_DAYS).coerceIn(0, TOTAL_DAYS)
        }
        return unlockedDayForTimestamp(nowMillis, timeZone)
    }

    /**
     * Computes milliseconds remaining until [targetDay] (1..28) unlocks at 00:00 local time.
     */
    fun millisUntilDayUnlocks(
        targetDay: Int,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val targetCal = Calendar.getInstance(timeZone).apply {
            set(2026, Calendar.DECEMBER, 5, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, targetDay - 1)
        }
        return max(0L, targetCal.timeInMillis - nowMillis)
    }

    fun formatCountdown(millisRemaining: Long): String {
        if (millisRemaining <= 0L) return "Available now"
        val totalSeconds = millisRemaining / 1000L
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        return when {
            days > 0 -> "${days}d ${hours}h ${minutes}m"
            hours > 0 -> "${hours}h ${minutes}m"
            else -> "${max(1L, minutes)}m"
        }
    }

    fun formatCurrentDeviceDate(
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val formatter = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US).apply {
            this.timeZone = timeZone
        }
        return formatter.format(nowMillis)
    }
}
