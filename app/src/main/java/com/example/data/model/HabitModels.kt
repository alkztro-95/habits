package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitSlipEntity
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentLime
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.AccentTeal
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Lightweight, API-24-safe local calendar date with exact civil epochDay math.
 */
data class SimpleDate(
    val year: Int,
    val month: Int, // 1..12
    val dayOfMonth: Int // 1..31
) : Comparable<SimpleDate> {
    val epochDay: Long by lazy { daysFromCivil(year, month, dayOfMonth) }

    /** 0 = Monday .. 6 = Sunday */
    val dayOfWeekIndex: Int
        get() = (((epochDay + 3L) % 7L + 7L) % 7L).toInt()

    fun startOfWeek(): SimpleDate = minusDays(dayOfWeekIndex.toLong())

    fun endOfWeek(): SimpleDate = startOfWeek().plusDays(6)

    fun plusDays(days: Long): SimpleDate = fromEpochDay(epochDay + days)

    fun minusDays(days: Long): SimpleDate = fromEpochDay(epochDay - days)

    fun plusMonths(months: Int): SimpleDate {
        val totalMonths = year * 12 + (month - 1) + months
        val newYear = Math.floorDiv(totalMonths, 12)
        val newMonth = Math.floorMod(totalMonths, 12) + 1
        val maxDay = daysInMonth(newYear, newMonth)
        return SimpleDate(newYear, newMonth, dayOfMonth.coerceAtMost(maxDay))
    }

    fun toUtcMillis(): Long = epochDay * 86_400_000L

    override fun compareTo(other: SimpleDate): Int = epochDay.compareTo(other.epochDay)

    fun formatShort(): String = "${monthShort(month)} $dayOfMonth"

    fun formatHeader(): String {
        val dayName = weekdayFull(dayOfWeekIndex)
        return "$dayName, ${monthShort(month)} $dayOfMonth"
    }

    fun formatMonthYear(): String = "${monthFull(month)} $year"

    fun formatWeekRange(): String {
        val start = startOfWeek()
        val end = endOfWeek()
        return if (start.month == end.month) {
            "${monthShort(start.month)} ${start.dayOfMonth} – ${end.dayOfMonth}"
        } else {
            "${start.formatShort()} – ${end.formatShort()}"
        }
    }

    companion object {
        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromUtcMillis(utcMillis: Long): SimpleDate {
            val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            cal.timeInMillis = utcMillis
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun currentHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        fun fromEpochDay(epochDay: Long): SimpleDate {
            val z = epochDay + 719468L
            val era = (if (z >= 0) z else z - 146096L) / 146097L
            val doe = z - era * 146097L
            val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
            val y = yoe + era * 400L
            val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
            val mp = (5L * doy + 2L) / 153L
            val d = doy - (153L * mp + 2L) / 5L + 1L
            val m = mp + (if (mp < 10L) 3L else -9L)
            val year = (y + (if (m <= 2L) 1L else 0L)).toInt()
            return SimpleDate(year, m.toInt(), d.toInt())
        }

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }

        fun isLeapYear(year: Int): Boolean =
            (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

        private fun daysFromCivil(year: Int, month: Int, day: Int): Long {
            val y = year.toLong() - (if (month <= 2) 1L else 0L)
            val era = (if (y >= 0) y else y - 399L) / 400L
            val yoe = y - era * 400L
            val m = month.toLong()
            val doy = (153L * (m + (if (m > 2L) -3L else 9L)) + 2L) / 5L + day.toLong() - 1L
            val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
            return era * 146097L + doe - 719468L
        }

        fun weekdayLetter(index: Int): String = when (index) {
            0 -> "M"
            1 -> "T"
            2 -> "W"
            3 -> "T"
            4 -> "F"
            5 -> "S"
            else -> "S"
        }

        fun weekdayShort(index: Int): String = when (index) {
            0 -> "Mon"
            1 -> "Tue"
            2 -> "Wed"
            3 -> "Thu"
            4 -> "Fri"
            5 -> "Sat"
            else -> "Sun"
        }

        fun weekdayFull(index: Int): String = when (index) {
            0 -> "Monday"
            1 -> "Tuesday"
            2 -> "Wednesday"
            3 -> "Thursday"
            4 -> "Friday"
            5 -> "Saturday"
            else -> "Sunday"
        }

        fun monthShort(month: Int): String = when (month) {
            1 -> "Jan"
            2 -> "Feb"
            3 -> "Mar"
            4 -> "Apr"
            5 -> "May"
            6 -> "Jun"
            7 -> "Jul"
            8 -> "Aug"
            9 -> "Sep"
            10 -> "Oct"
            11 -> "Nov"
            else -> "Dec"
        }

        fun monthFull(month: Int): String = when (month) {
            1 -> "January"
            2 -> "February"
            3 -> "March"
            4 -> "April"
            5 -> "May"
            6 -> "June"
            7 -> "July"
            8 -> "August"
            9 -> "September"
            10 -> "October"
            11 -> "November"
            else -> "December"
        }
    }
}

enum class HabitType(val label: String, val shortLabel: String, val subtitle: String) {
    BINARY("Binary", "Yes/No", "Simple daily check"),
    COUNTER("Daily Counter", "Daily", "Daily target & unit"),
    WEEKLY_COUNTER("Weekly Target", "Weekly", "Cumulative weekly goal"),
    ABSTINENCE("Abstinence", "Clean", "0 slips = clean day");

    val isAnyCounter: Boolean
        get() = this == COUNTER || this == WEEKLY_COUNTER

    companion object {
        fun fromKey(key: String): HabitType =
            entries.firstOrNull { it.name == key } ?: BINARY
    }
}

enum class HabitCategory(val label: String, val popColor: Color) {
    HEALTH("Health", AccentEmerald),
    FITNESS("Fitness", AccentCoral),
    NUTRITION("Nutrition", AccentLime),
    MINDFULNESS("Mindfulness", AccentIndigo),
    FOCUS("Focus", AccentTeal),
    PERSONAL("Personal", AccentAmber);

    companion object {
        fun fromKeyOrNull(key: String?): HabitCategory? {
            if (key.isNullOrBlank() || key == "NONE") return null
            return entries.firstOrNull { it.name == key }
        }
    }
}

enum class HabitIcon(val label: String, val icon: ImageVector) {
    LEAF("Wellness", Icons.Rounded.Eco),
    WATER("Water", Icons.Rounded.WaterDrop),
    MEDITATION("Calm", Icons.Rounded.SelfImprovement),
    BOOK("Reading", Icons.Rounded.AutoStories),
    RUN("Exercise", Icons.Rounded.DirectionsRun),
    FOOD("Nutrition", Icons.Rounded.Restaurant),
    TIMER("Hours", Icons.Rounded.Timer),
    SUN("Morning", Icons.Rounded.WbSunny),
    SLEEP("Sleep", Icons.Rounded.Bedtime),
    HEART("Care", Icons.Rounded.Favorite),
    CODE("Focus", Icons.Rounded.Code),
    SHIELD("Clean", Icons.Rounded.Shield),
    STAR("Goal", Icons.Rounded.Star);

    companion object {
        fun fromKey(key: String): HabitIcon =
            entries.firstOrNull { it.name == key } ?: LEAF
    }
}

enum class HabitAccent(val label: String, val color: Color) {
    EMERALD("Emerald", AccentEmerald),
    TERRACOTTA("Terracotta", AccentTerracotta),
    INDIGO("Indigo", AccentIndigo),
    AMBER("Amber", AccentAmber),
    CORAL("Coral", AccentCoral),
    TEAL("Teal", AccentTeal);

    companion object {
        fun fromKey(key: String): HabitAccent =
            entries.firstOrNull { it.name == key } ?: EMERALD
    }
}

enum class HabitTimeOfDay(val label: String) {
    ANYTIME("Anytime"),
    MORNING("Morning"),
    AFTERNOON("Afternoon"),
    EVENING("Evening");

    companion object {
        fun fromKey(key: String): HabitTimeOfDay =
            entries.firstOrNull { it.name == key } ?: ANYTIME
    }
}

data class HabitTemplate(
    val title: String,
    val cue: String,
    val type: HabitType,
    val category: HabitCategory?,
    val icon: HabitIcon,
    val accent: HabitAccent,
    val timeOfDay: HabitTimeOfDay,
    val targetCount: Int,
    val unitLabel: String
)

val DefaultHabitTemplates = listOf(
    HabitTemplate(
        title = "Drink water",
        cue = "Stay hydrated throughout the day",
        type = HabitType.COUNTER,
        category = HabitCategory.HEALTH,
        icon = HabitIcon.WATER,
        accent = HabitAccent.TEAL,
        timeOfDay = HabitTimeOfDay.ANYTIME,
        targetCount = 2,
        unitLabel = "liters"
    ),
    HabitTemplate(
        title = "Weekly cardio",
        cue = "Log active hours across the week",
        type = HabitType.WEEKLY_COUNTER,
        category = HabitCategory.FITNESS,
        icon = HabitIcon.TIMER,
        accent = HabitAccent.TERRACOTTA,
        timeOfDay = HabitTimeOfDay.ANYTIME,
        targetCount = 5,
        unitLabel = "hours"
    ),
    HabitTemplate(
        title = "Meditate 10 min",
        cue = "Mindful breathing after waking up",
        type = HabitType.BINARY,
        category = HabitCategory.MINDFULNESS,
        icon = HabitIcon.MEDITATION,
        accent = HabitAccent.EMERALD,
        timeOfDay = HabitTimeOfDay.MORNING,
        targetCount = 1,
        unitLabel = ""
    ),
    HabitTemplate(
        title = "Eat 5 servings",
        cue = "Fruits and vegetables with meals",
        type = HabitType.COUNTER,
        category = HabitCategory.NUTRITION,
        icon = HabitIcon.FOOD,
        accent = HabitAccent.AMBER,
        timeOfDay = HabitTimeOfDay.ANYTIME,
        targetCount = 5,
        unitLabel = "servings"
    ),
    HabitTemplate(
        title = "Deep focus",
        cue = "Distraction-free work blocks",
        type = HabitType.WEEKLY_COUNTER,
        category = HabitCategory.FOCUS,
        icon = HabitIcon.CODE,
        accent = HabitAccent.INDIGO,
        timeOfDay = HabitTimeOfDay.MORNING,
        targetCount = 10,
        unitLabel = "hours"
    ),
    HabitTemplate(
        title = "Sugar Free",
        cue = "Avoid added sugar & sweets",
        type = HabitType.ABSTINENCE,
        category = HabitCategory.NUTRITION,
        icon = HabitIcon.SHIELD,
        accent = HabitAccent.EMERALD,
        timeOfDay = HabitTimeOfDay.ANYTIME,
        targetCount = 1,
        unitLabel = ""
    )
)

data class HabitItem(
    val id: Long,
    val name: String,
    val cue: String,
    val type: HabitType,
    val category: HabitCategory?,
    val icon: HabitIcon,
    val accent: HabitAccent,
    val timeOfDay: HabitTimeOfDay,
    val targetDaysMask: Int,
    val targetCount: Int,
    val unitLabel: String,
    val isArchived: Boolean,
    val createdAtEpochDay: Long
) {
    val isBinary: Boolean get() = type == HabitType.BINARY
    val isDailyCounter: Boolean get() = type == HabitType.COUNTER
    val isWeeklyCounter: Boolean get() = type == HabitType.WEEKLY_COUNTER
    val isAbstinence: Boolean get() = type == HabitType.ABSTINENCE
    val isAnyCounter: Boolean get() = type == HabitType.COUNTER || type == HabitType.WEEKLY_COUNTER

    fun isScheduledOn(date: SimpleDate): Boolean {
        if (type == HabitType.WEEKLY_COUNTER) return true // Weekly goals can be logged any day of the week
        val bit = 1 shl date.dayOfWeekIndex
        return (targetDaysMask and bit) != 0
    }

    fun scheduleSummary(): String {
        if (type == HabitType.WEEKLY_COUNTER) return "Weekly goal"
        if (targetDaysMask == 0b1111111) return "Every day"
        if (targetDaysMask == 0b0011111) return "Weekdays"
        if (targetDaysMask == 0b1100000) return "Weekends"
        val days = (0..6).filter { (targetDaysMask and (1 shl it)) != 0 }
            .map { SimpleDate.weekdayShort(it) }
        return if (days.isEmpty()) "No days" else days.joinToString(" · ")
    }

    fun targetDescription(): String {
        return when (type) {
            HabitType.BINARY -> "Yes / No"
            HabitType.COUNTER -> {
                val unit = unitLabel.ifBlank { "times" }
                "Daily: $targetCount $unit"
            }
            HabitType.WEEKLY_COUNTER -> {
                val unit = unitLabel.ifBlank { "units" }
                "Weekly: $targetCount $unit"
            }
            HabitType.ABSTINENCE -> "Clean Streak · 0 slips"
        }
    }
}

fun HabitEntity.toDomain(): HabitItem {
    val resolvedType = HabitType.fromKey(habitType)
    val safeTarget = targetCount.coerceAtLeast(1)
    val isSingleUnit = resolvedType == HabitType.BINARY || resolvedType == HabitType.ABSTINENCE
    return HabitItem(
        id = id,
        name = name,
        cue = cue,
        type = resolvedType,
        category = HabitCategory.fromKeyOrNull(category),
        icon = HabitIcon.fromKey(iconKey),
        accent = HabitAccent.fromKey(colorKey),
        timeOfDay = HabitTimeOfDay.fromKey(timeOfDay),
        targetDaysMask = targetDaysMask.let { if (it == 0) 0b1111111 else it },
        targetCount = if (isSingleUnit) 1 else safeTarget,
        unitLabel = if (isSingleUnit) "" else unitLabel,
        isArchived = isArchived,
        createdAtEpochDay = createdAtEpochDay
    )
}

enum class BinaryDayStatus(val label: String) {
    UNLOGGED("Unlogged"),
    COMPLETED("Completed"),
    FAILED("Failed"),
    SKIPPED("Skipped");

    companion object {
        fun fromEntity(entity: HabitCompletionEntity?, targetCount: Int = 1): BinaryDayStatus {
            if (entity == null) return UNLOGGED
            return when (entity.binaryStatus) {
                "COMPLETED" -> COMPLETED
                "FAILED" -> FAILED
                "SKIPPED" -> SKIPPED
                else -> if (entity.completedCount >= targetCount) COMPLETED else UNLOGGED
            }
        }
    }
}

data class BinaryFailureLog(
    val habitId: Long,
    val epochDay: Long,
    val timestampMillis: Long,
    val note: String
) {
    val date: SimpleDate get() = SimpleDate.fromEpochDay(epochDay)
}

data class HabitSlipLog(
    val id: Long,
    val habitId: Long,
    val epochDay: Long,
    val timestampMillis: Long,
    val note: String
) {
    val date: SimpleDate get() = SimpleDate.fromEpochDay(epochDay)

    val formattedTime: String
        get() {
            val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
            val hour24 = cal.get(Calendar.HOUR_OF_DAY)
            val min = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
            val amPm = if (hour24 < 12) "AM" else "PM"
            val hour12 = (hour24 % 12).let { if (it == 0) 12 else it }
            return "$hour12:$min $amPm"
        }
}

fun HabitSlipEntity.toDomain(): HabitSlipLog = HabitSlipLog(
    id = id,
    habitId = habitId,
    epochDay = epochDay,
    timestampMillis = timestampMillis,
    note = note
)

data class HabitWithDayStatus(
    val habit: HabitItem,
    val dayCount: Int,
    val weeklyCumulativeCount: Int,
    val isCompletedOnSelectedDay: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val noteForDay: String,
    val completionRate30Days: Int,
    val totalCompletions: Int,
    val binaryStatus: BinaryDayStatus = BinaryDayStatus.UNLOGGED,
    val suggestedFailureNotes: List<String> = emptyList(),
    val recentFailureLogs: List<BinaryFailureLog> = emptyList(),
    val slipsForSelectedDay: List<HabitSlipLog> = emptyList(),
    val recentSlipLogs: List<HabitSlipLog> = emptyList(),
    val suggestedSlipNotes: List<String> = emptyList()
)

data class WeekDaySummary(
    val date: SimpleDate,
    val scheduledCount: Int,
    val completedCount: Int,
    val isFuture: Boolean
) {
    val progress: Float
        get() = if (scheduledCount == 0) 0f else (completedCount.toFloat() / scheduledCount).coerceIn(0f, 1f)
}

enum class HeatmapLevel(val level: Int, val label: String, val rangeText: String) {
    NONE(0, "No activity", "0%"),
    LOW(1, "Light progress", "1% – 49%"),
    MEDIUM(2, "Good progress", "50% – 99%"),
    COMPLETE(3, "Target met", "100%"),
    EXCEEDED(4, "Exceeded", ">100%");

    companion object {
        fun fromRatio(ratio: Float): HeatmapLevel {
            return when {
                ratio <= 0f -> NONE
                ratio < 0.5f -> LOW
                ratio < 0.999f -> MEDIUM
                ratio <= 1.001f -> COMPLETE
                else -> EXCEEDED
            }
        }
    }
}

enum class DayHabitOutcome {
    EXCEEDED,
    COMPLETED,
    PARTIAL,
    FAILED,
    SKIPPED,
    MISSED
}

data class HeatmapDayHabitEntry(
    val habit: HabitItem,
    val loggedCount: Int,
    val targetCount: Int,
    val outcome: DayHabitOutcome,
    val dayLoggedCount: Int = loggedCount,
    val note: String = "",
    val slipCount: Int = 0,
    val slipNotes: List<String> = emptyList()
)

data class HeatmapCell(
    val date: SimpleDate,
    val scheduledCount: Int,
    val completedCount: Int,
    val ratio: Float,
    val level: HeatmapLevel,
    val isFuture: Boolean,
    val entries: List<HeatmapDayHabitEntry> = emptyList(),
    val isAbstinenceAmber: Boolean = false
) {
    val percent: Int
        get() = (ratio * 100f).roundToInt().coerceAtLeast(0)
}

data class StatsSummary(
    val longestStreakOverall: Int,
    val weeklyCompletionPercent: Int,
    val totalCompletedCheckIns: Int,
    val perfectDaysLast30: Int,
    val weeklyBars: List<WeekDaySummary>,
    val heatmapYear: Int,
    val heatmapCanGoNextYear: Boolean,
    val heatmapCells: List<HeatmapCell>,
    val habitPerformances: List<HabitWithDayStatus>
)

enum class OverviewPeriod(val label: String) {
    WEEK("Week"),
    MONTH("Month"),
    YEAR("Year")
}

data class WeekCellStatus(
    val date: SimpleDate,
    val count: Int,
    val isDone: Boolean,
    val isScheduled: Boolean,
    val isFuture: Boolean,
    val binaryStatus: BinaryDayStatus = BinaryDayStatus.UNLOGGED,
    val slipCount: Int = 0,
    val isTracked: Boolean = true,
    val note: String = "",
    val slipNotes: List<String> = emptyList(),
    val weekGoalMet: Boolean = false
)

data class WeekOverviewRow(
    val habit: HabitItem,
    val cells: List<WeekCellStatus>,
    val weeklySum: Int,
    val weeklyGoalReached: Boolean,
    val scheduledDaysCompleted: Int,
    val scheduledDaysTotal: Int,
    val weeklyProgressPercent: Int = 0
)

data class MonthOverviewRow(
    val habit: HabitItem,
    val completionPercent: Int,
    val completedPeriodsCount: Int, // days completed (or weeks completed for weekly target)
    val totalPeriodsCount: Int,
    val totalUnitsLogged: Int,
    val cells: List<WeekCellStatus> = emptyList(),
    val failedCount: Int = 0,
    val skippedCount: Int = 0,
    val recentFailureLogs: List<BinaryFailureLog> = emptyList(),
    val longestCleanStreak: Int = 0,
    val totalSlipsCount: Int = 0,
    val recentSlipLogs: List<HabitSlipLog> = emptyList()
)

data class YearOverviewRow(
    val habit: HabitItem,
    val totalCompletions: Int, // completed days or completed weeks
    val totalUnitsLogged: Int,
    val bestStreak: Int, // days for daily, weeks for weekly
    val consistencyPercent: Int,
    val failedCount: Int = 0,
    val skippedCount: Int = 0,
    val recentFailureLogs: List<BinaryFailureLog> = emptyList(),
    val totalSlipsCount: Int = 0,
    val recentSlipLogs: List<HabitSlipLog> = emptyList()
)

object StreakCalculator {

    fun calculateWeeklySum(
        habitId: Long,
        weekStart: SimpleDate,
        completionLookup: Map<Pair<Long, Long>, HabitCompletionEntity>
    ): Int {
        var sum = 0
        for (offset in 0..6) {
            val day = weekStart.plusDays(offset.toLong())
            sum += completionLookup[habitId to day.epochDay]?.completedCount ?: 0
        }
        return sum
    }

    fun calculateCurrentStreak(
        habit: HabitItem,
        completedDays: Set<Long>,
        completionLookup: Map<Pair<Long, Long>, HabitCompletionEntity> = emptyMap(),
        today: SimpleDate = SimpleDate.today(),
        skippedDays: Set<Long> = emptySet(),
        failedDays: Set<Long> = emptySet()
    ): Int {
        if (habit.isWeeklyCounter) {
            var streak = 0
            var weekCursor = today.startOfWeek()
            val thisWeekSum = calculateWeeklySum(habit.id, weekCursor, completionLookup)
            if (thisWeekSum < habit.targetCount) {
                weekCursor = weekCursor.minusDays(7)
            }
            val createdWeek = SimpleDate.fromEpochDay(habit.createdAtEpochDay).startOfWeek()
            var safety = 0
            while (weekCursor >= createdWeek && safety < 104) {
                safety++
                val sum = calculateWeeklySum(habit.id, weekCursor, completionLookup)
                if (sum >= habit.targetCount) {
                    streak++
                    weekCursor = weekCursor.minusDays(7)
                } else {
                    break
                }
            }
            return streak
        }

        var streak = 0
        var cursor = today
        if (habit.isAbstinence) {
            if (habit.isScheduledOn(today) && !completedDays.contains(today.epochDay)) {
                return 0
            }
        } else {
            if (habit.isBinary && failedDays.contains(today.epochDay)) {
                return 0
            }
            if ((habit.isScheduledOn(today) || skippedDays.contains(today.epochDay)) && !completedDays.contains(today.epochDay)) {
                cursor = today.minusDays(1)
            }
        }
        val minDay = if (habit.isAbstinence) {
            habit.createdAtEpochDay
        } else {
            habit.createdAtEpochDay.coerceAtMost(today.epochDay - 365L)
        }
        var safety = 0
        while (cursor.epochDay >= minDay && safety < 730) {
            safety++
            if (habit.isScheduledOn(cursor)) {
                if (skippedDays.contains(cursor.epochDay)) {
                    // Skipped days are neutral: neither break nor increment the streak
                } else if (completedDays.contains(cursor.epochDay)) {
                    streak++
                } else {
                    break
                }
            }
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun calculateBestStreak(
        habit: HabitItem,
        completedDays: Set<Long>,
        completionLookup: Map<Pair<Long, Long>, HabitCompletionEntity> = emptyMap(),
        today: SimpleDate = SimpleDate.today(),
        skippedDays: Set<Long> = emptySet()
    ): Int {
        if (habit.isWeeklyCounter) {
            val createdWeek = SimpleDate.fromEpochDay(habit.createdAtEpochDay).startOfWeek()
            val currentWeek = today.startOfWeek()
            var best = 0
            var running = 0
            var cursor = createdWeek
            while (cursor <= currentWeek) {
                val sum = calculateWeeklySum(habit.id, cursor, completionLookup)
                if (sum >= habit.targetCount) {
                    running++
                    if (running > best) best = running
                } else {
                    running = 0
                }
                cursor = cursor.plusDays(7)
            }
            return best
        }

        if (completedDays.isEmpty()) return 0
        val earliest = if (habit.isAbstinence) {
            habit.createdAtEpochDay
        } else {
            minOf(habit.createdAtEpochDay, completedDays.min())
        }
        var best = 0
        var running = 0
        var day = earliest
        while (day <= today.epochDay) {
            val date = SimpleDate.fromEpochDay(day)
            if (habit.isScheduledOn(date)) {
                if (skippedDays.contains(day)) {
                    // Skipped days are neutral: keep current running streak unchanged
                } else if (completedDays.contains(day)) {
                    running++
                    if (running > best) best = running
                } else {
                    running = 0
                }
            }
            day++
        }
        return best
    }

    fun calculateCompletionRateLastDays(
        habit: HabitItem,
        completedDays: Set<Long>,
        completionLookup: Map<Pair<Long, Long>, HabitCompletionEntity> = emptyMap(),
        days: Int = 30,
        today: SimpleDate = SimpleDate.today(),
        skippedDays: Set<Long> = emptySet()
    ): Int {
        if (habit.isWeeklyCounter) {
            val effectiveStartEpoch = minOf(
                today.epochDay,
                maxOf(habit.createdAtEpochDay, today.epochDay - days + 1L)
            )
            val startWeek = SimpleDate.fromEpochDay(effectiveStartEpoch).startOfWeek()
            val endWeek = today.startOfWeek()
            var totalWeeks = 0
            var ratioSum = 0f
            var cursor = startWeek
            while (cursor <= endWeek) {
                totalWeeks++
                val weekSum = calculateWeeklySum(habit.id, cursor, completionLookup)
                ratioSum += (weekSum.toFloat() / habit.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                cursor = cursor.plusDays(7)
            }
            if (totalWeeks == 0) return 0
            return ((ratioSum * 100f) / totalWeeks).roundToInt().coerceIn(0, 100)
        }

        val startEpoch = maxOf(habit.createdAtEpochDay, today.epochDay - days + 1L)
        var scheduled = 0
        var completed = 0
        var d = startEpoch
        while (d <= today.epochDay) {
            val date = SimpleDate.fromEpochDay(d)
            if (habit.isScheduledOn(date) && !skippedDays.contains(d)) {
                scheduled++
                if (completedDays.contains(d)) completed++
            }
            d++
        }
        if (scheduled == 0) return 0
        return ((completed * 100f) / scheduled).roundToInt().coerceIn(0, 100)
    }

    fun evaluateAbstinenceDay(slipCount: Int): Pair<Float, DayHabitOutcome> {
        return when {
            slipCount <= 0 -> 1.0f to DayHabitOutcome.COMPLETED
            slipCount == 1 -> 0.55f to DayHabitOutcome.PARTIAL
            else -> 0.25f to DayHabitOutcome.MISSED
        }
    }

    fun buildSkippedDaysMap(
        habits: List<HabitItem>,
        completions: List<HabitCompletionEntity>
    ): Map<Long, Set<Long>> {
        val habitsById = habits.associateBy { it.id }
        val result = mutableMapOf<Long, MutableSet<Long>>()
        for (c in completions) {
            val habit = habitsById[c.habitId] ?: continue
            if (habit.isBinary && BinaryDayStatus.fromEntity(c, habit.targetCount) == BinaryDayStatus.SKIPPED) {
                result.getOrPut(c.habitId) { mutableSetOf() }.add(c.epochDay)
            }
        }
        return result
    }

    fun buildFailedDaysMap(
        habits: List<HabitItem>,
        completions: List<HabitCompletionEntity>
    ): Map<Long, Set<Long>> {
        val habitsById = habits.associateBy { it.id }
        val result = mutableMapOf<Long, MutableSet<Long>>()
        for (c in completions) {
            val habit = habitsById[c.habitId] ?: continue
            if (habit.isBinary && BinaryDayStatus.fromEntity(c, habit.targetCount) == BinaryDayStatus.FAILED) {
                result.getOrPut(c.habitId) { mutableSetOf() }.add(c.epochDay)
            }
        }
        return result
    }

    fun buildCompletedDaysMap(
        habits: List<HabitItem>,
        completions: List<HabitCompletionEntity>,
        slips: List<HabitSlipEntity> = emptyList(),
        today: SimpleDate = SimpleDate.today()
    ): Map<Long, Set<Long>> {
        val habitsById = habits.associateBy { it.id }
        val result = mutableMapOf<Long, MutableSet<Long>>()
        for (c in completions) {
            val habit = habitsById[c.habitId] ?: continue
            val isCompletedDay = when (habit.type) {
                HabitType.BINARY -> BinaryDayStatus.fromEntity(c, habit.targetCount) == BinaryDayStatus.COMPLETED
                HabitType.COUNTER -> c.completedCount >= habit.targetCount
                HabitType.WEEKLY_COUNTER -> c.completedCount > 0
                HabitType.ABSTINENCE -> false
            }
            if (isCompletedDay) {
                result.getOrPut(c.habitId) { mutableSetOf() }.add(c.epochDay)
            }
        }
        val slipsByHabit = slips.groupBy { it.habitId }
        for (habit in habits) {
            if (habit.type == HabitType.ABSTINENCE) {
                val slipDays = slipsByHabit[habit.id].orEmpty().map { it.epochDay }.toSet()
                val cleanSet = result.getOrPut(habit.id) { mutableSetOf() }
                var d = habit.createdAtEpochDay
                while (d <= today.epochDay) {
                    val date = SimpleDate.fromEpochDay(d)
                    if (habit.isScheduledOn(date) && !slipDays.contains(d)) {
                        cleanSet.add(d)
                    }
                    d++
                }
            }
        }
        return result
    }
}
