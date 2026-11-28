package com.example

import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitSlipEntity
import com.example.data.model.BinaryDayStatus
import com.example.data.model.DayHabitOutcome
import com.example.data.model.HabitAccent
import com.example.data.model.HabitCategory
import com.example.data.model.HabitIcon
import com.example.data.model.HabitItem
import com.example.data.model.HabitTimeOfDay
import com.example.data.model.HabitType
import com.example.data.model.HeatmapLevel
import com.example.data.model.SimpleDate
import com.example.data.model.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `streak calculator handles scheduled weekdays and current streak`() {
        val today = SimpleDate(2026, 11, 26)
        val habit = HabitItem(
            id = 1L,
            name = "Workout",
            cue = "",
            type = HabitType.BINARY,
            category = HabitCategory.FITNESS,
            icon = HabitIcon.RUN,
            accent = HabitAccent.EMERALD,
            timeOfDay = HabitTimeOfDay.MORNING,
            targetDaysMask = 0b1111111,
            targetCount = 1,
            unitLabel = "",
            isArchived = false,
            createdAtEpochDay = today.minusDays(10).epochDay
        )
        val completed = setOf(
            today.epochDay,
            today.minusDays(1).epochDay,
            today.minusDays(2).epochDay,
            today.minusDays(4).epochDay
        )

        assertEquals(3, StreakCalculator.calculateCurrentStreak(habit, completed, emptyMap(), today))
        assertEquals(3, StreakCalculator.calculateBestStreak(habit, completed, emptyMap(), today))
    }

    @Test
    fun `counter habit counts day as completed when going past target`() {
        val today = SimpleDate(2026, 11, 26)
        val waterHabit = HabitItem(
            id = 2L,
            name = "Drink water",
            cue = "",
            type = HabitType.COUNTER,
            category = HabitCategory.HEALTH,
            icon = HabitIcon.WATER,
            accent = HabitAccent.TEAL,
            timeOfDay = HabitTimeOfDay.ANYTIME,
            targetDaysMask = 0b1111111,
            targetCount = 2,
            unitLabel = "liters",
            isArchived = false,
            createdAtEpochDay = today.minusDays(5).epochDay
        )
        val completions = listOf(
            HabitCompletionEntity(id = 1L, habitId = 2L, epochDay = today.epochDay, completedCount = 3),
            HabitCompletionEntity(id = 2L, habitId = 2L, epochDay = today.minusDays(1).epochDay, completedCount = 2),
            HabitCompletionEntity(id = 3L, habitId = 2L, epochDay = today.minusDays(2).epochDay, completedCount = 1)
        )
        val completedMap = StreakCalculator.buildCompletedDaysMap(listOf(waterHabit), completions)
        val completedDays = completedMap[2L].orEmpty()

        assertTrue(completedDays.contains(today.epochDay))
        assertTrue(completedDays.contains(today.minusDays(1).epochDay))
        assertFalse(completedDays.contains(today.minusDays(2).epochDay))
        assertEquals(2, StreakCalculator.calculateCurrentStreak(waterHabit, completedDays, emptyMap(), today))
    }

    @Test
    fun `weekly counter accumulates across week and calculates weekly streak`() {
        val thursday = SimpleDate(2026, 11, 26)
        val monday = thursday.startOfWeek()
        val prevMonday = monday.minusDays(7)
        val weeklyHabit = HabitItem(
            id = 3L,
            name = "Cardio",
            cue = "",
            type = HabitType.WEEKLY_COUNTER,
            category = null,
            icon = HabitIcon.TIMER,
            accent = HabitAccent.TERRACOTTA,
            timeOfDay = HabitTimeOfDay.ANYTIME,
            targetDaysMask = 0b1111111,
            targetCount = 5,
            unitLabel = "hours",
            isArchived = false,
            createdAtEpochDay = prevMonday.epochDay
        )
        val completions = listOf(
            HabitCompletionEntity(habitId = 3L, epochDay = monday.epochDay, completedCount = 2),
            HabitCompletionEntity(habitId = 3L, epochDay = thursday.epochDay, completedCount = 3),
            HabitCompletionEntity(habitId = 3L, epochDay = prevMonday.epochDay, completedCount = 6)
        )
        val lookup = completions.associateBy { it.habitId to it.epochDay }
        val thisWeekSum = StreakCalculator.calculateWeeklySum(3L, monday, lookup)
        val prevWeekSum = StreakCalculator.calculateWeeklySum(3L, prevMonday, lookup)

        assertEquals(5, thisWeekSum)
        assertEquals(6, prevWeekSum)
        assertEquals(2, StreakCalculator.calculateCurrentStreak(weeklyHabit, emptySet(), lookup, thursday))
        assertEquals(2, StreakCalculator.calculateBestStreak(weeklyHabit, emptySet(), lookup, thursday))
        assertNull(HabitCategory.fromKeyOrNull("NONE"))
    }

    @Test
    fun `heatmap level classifies all five progressive thresholds`() {
        assertEquals(HeatmapLevel.NONE, HeatmapLevel.fromRatio(0f))
        assertEquals(HeatmapLevel.LOW, HeatmapLevel.fromRatio(0.01f))
        assertEquals(HeatmapLevel.LOW, HeatmapLevel.fromRatio(0.49f))
        assertEquals(HeatmapLevel.MEDIUM, HeatmapLevel.fromRatio(0.50f))
        assertEquals(HeatmapLevel.MEDIUM, HeatmapLevel.fromRatio(0.99f))
        assertEquals(HeatmapLevel.COMPLETE, HeatmapLevel.fromRatio(1.00f))
        assertEquals(HeatmapLevel.EXCEEDED, HeatmapLevel.fromRatio(1.05f))
        assertEquals(HeatmapLevel.EXCEEDED, HeatmapLevel.fromRatio(1.50f))
    }

    @Test
    fun `weekly counter completion rate shows partial progress and full week completion`() {
        val thursday = SimpleDate(2026, 11, 26)
        val monday = thursday.startOfWeek()
        val weeklyHabit = HabitItem(
            id = 4L,
            name = "Gym",
            cue = "",
            type = HabitType.WEEKLY_COUNTER,
            category = HabitCategory.FITNESS,
            icon = HabitIcon.RUN,
            accent = HabitAccent.CORAL,
            timeOfDay = HabitTimeOfDay.ANYTIME,
            targetDaysMask = 0b1111111,
            targetCount = 5,
            unitLabel = "hours",
            isArchived = false,
            createdAtEpochDay = monday.epochDay
        )
        val partialLookup = listOf(
            HabitCompletionEntity(habitId = 4L, epochDay = monday.epochDay, completedCount = 2),
            HabitCompletionEntity(habitId = 4L, epochDay = thursday.epochDay, completedCount = 1)
        ).associateBy { it.habitId to it.epochDay }

        assertEquals(
            60,
            StreakCalculator.calculateCompletionRateLastDays(weeklyHabit, emptySet(), partialLookup, days = 30, today = thursday)
        )

        val completeLookup = listOf(
            HabitCompletionEntity(habitId = 4L, epochDay = monday.epochDay, completedCount = 2),
            HabitCompletionEntity(habitId = 4L, epochDay = thursday.epochDay, completedCount = 4)
        ).associateBy { it.habitId to it.epochDay }

        assertEquals(
            100,
            StreakCalculator.calculateCompletionRateLastDays(weeklyHabit, emptySet(), completeLookup, days = 30, today = thursday)
        )
    }

    @Test
    fun `abstinence habit calculates clean streaks and breaks immediately on today slip`() {
        val today = SimpleDate(2026, 11, 26)
        val sugarFree = HabitItem(
            id = 5L,
            name = "Sugar Free",
            cue = "Avoid added sugar",
            type = HabitType.ABSTINENCE,
            category = HabitCategory.NUTRITION,
            icon = HabitIcon.SHIELD,
            accent = HabitAccent.EMERALD,
            timeOfDay = HabitTimeOfDay.ANYTIME,
            targetDaysMask = 0b1111111,
            targetCount = 1,
            unitLabel = "",
            isArchived = false,
            createdAtEpochDay = today.minusDays(8).epochDay
        )
        val slipsWithPastIncident = listOf(
            HabitSlipEntity(
                id = 1L,
                habitId = 5L,
                epochDay = today.minusDays(3).epochDay,
                timestampMillis = 1000L,
                note = "ice cream"
            )
        )
        val completedMap = StreakCalculator.buildCompletedDaysMap(
            habits = listOf(sugarFree),
            completions = emptyList(),
            slips = slipsWithPastIncident,
            today = today
        )
        val completedDays = completedMap[5L].orEmpty()

        assertFalse(completedDays.contains(today.minusDays(3).epochDay))
        assertFalse(completedDays.contains(today.minusDays(9).epochDay))
        assertTrue(completedDays.contains(today.epochDay))
        assertEquals(3, StreakCalculator.calculateCurrentStreak(sugarFree, completedDays, emptyMap(), today))
        assertEquals(5, StreakCalculator.calculateBestStreak(sugarFree, completedDays, emptyMap(), today))
        assertEquals(89, StreakCalculator.calculateCompletionRateLastDays(sugarFree, completedDays, emptyMap(), days = 30, today = today))

        val slipsWithTodayIncident = slipsWithPastIncident + HabitSlipEntity(
            id = 2L,
            habitId = 5L,
            epochDay = today.epochDay,
            timestampMillis = 2000L,
            note = "pastry"
        )
        val todaySlipCompleted = StreakCalculator.buildCompletedDaysMap(
            habits = listOf(sugarFree),
            completions = emptyList(),
            slips = slipsWithTodayIncident,
            today = today
        )[5L].orEmpty()

        assertFalse(todaySlipCompleted.contains(today.epochDay))
        assertEquals(0, StreakCalculator.calculateCurrentStreak(sugarFree, todaySlipCompleted, emptyMap(), today))
        assertEquals(5, StreakCalculator.calculateBestStreak(sugarFree, todaySlipCompleted, emptyMap(), today))
    }

    @Test
    fun `abstinence day evaluator maps slip counts to expected heatmap levels`() {
        val clean = StreakCalculator.evaluateAbstinenceDay(0)
        assertEquals(1.0f, clean.first)
        assertEquals(DayHabitOutcome.COMPLETED, clean.second)
        assertEquals(HeatmapLevel.COMPLETE, HeatmapLevel.fromRatio(clean.first))

        val oneSlip = StreakCalculator.evaluateAbstinenceDay(1)
        assertEquals(0.55f, oneSlip.first)
        assertEquals(DayHabitOutcome.PARTIAL, oneSlip.second)
        assertEquals(HeatmapLevel.MEDIUM, HeatmapLevel.fromRatio(oneSlip.first))

        val multiSlips = StreakCalculator.evaluateAbstinenceDay(2)
        assertEquals(0.25f, multiSlips.first)
        assertEquals(DayHabitOutcome.MISSED, multiSlips.second)
        assertEquals(HeatmapLevel.LOW, HeatmapLevel.fromRatio(multiSlips.first))
    }

    @Test
    fun `binary 3-state resolves legacy entities and keeps skipped neutral in streaks and rate`() {
        assertEquals(BinaryDayStatus.UNLOGGED, BinaryDayStatus.fromEntity(null))
        assertEquals(
            BinaryDayStatus.COMPLETED,
            BinaryDayStatus.fromEntity(HabitCompletionEntity(habitId = 6L, epochDay = 1L, completedCount = 1, binaryStatus = "NONE"))
        )
        assertEquals(
            BinaryDayStatus.FAILED,
            BinaryDayStatus.fromEntity(HabitCompletionEntity(habitId = 6L, epochDay = 2L, completedCount = 0, binaryStatus = "FAILED", note = "pastry"))
        )
        assertEquals(
            BinaryDayStatus.SKIPPED,
            BinaryDayStatus.fromEntity(HabitCompletionEntity(habitId = 6L, epochDay = 3L, completedCount = 0, binaryStatus = "SKIPPED"))
        )

        val today = SimpleDate(2026, 11, 26)
        val breakfast = HabitItem(
            id = 6L,
            name = "Desayuno",
            cue = "Healthy morning meal",
            type = HabitType.BINARY,
            category = HabitCategory.NUTRITION,
            icon = HabitIcon.FOOD,
            accent = HabitAccent.EMERALD,
            timeOfDay = HabitTimeOfDay.MORNING,
            targetDaysMask = 0b1111111,
            targetCount = 1,
            unitLabel = "",
            isArchived = false,
            createdAtEpochDay = today.minusDays(3).epochDay // 4 days total: d-3, d-2, d-1, today
        )
        val completions = listOf(
            HabitCompletionEntity(habitId = 6L, epochDay = today.minusDays(3).epochDay, completedCount = 1, binaryStatus = "COMPLETED"),
            HabitCompletionEntity(habitId = 6L, epochDay = today.minusDays(2).epochDay, completedCount = 0, binaryStatus = "SKIPPED"),
            HabitCompletionEntity(habitId = 6L, epochDay = today.minusDays(1).epochDay, completedCount = 1, binaryStatus = "COMPLETED"),
            HabitCompletionEntity(habitId = 6L, epochDay = today.epochDay, completedCount = 0, binaryStatus = "SKIPPED")
        )
        val completed = StreakCalculator.buildCompletedDaysMap(listOf(breakfast), completions)[6L].orEmpty()
        val skipped = StreakCalculator.buildSkippedDaysMap(listOf(breakfast), completions)[6L].orEmpty()
        val failed = StreakCalculator.buildFailedDaysMap(listOf(breakfast), completions)[6L].orEmpty()

        // Both skipped days (d-2 and today) are neutral: streak remains 2, rate = 2/2 = 100%
        assertEquals(2, StreakCalculator.calculateCurrentStreak(breakfast, completed, emptyMap(), today, skipped, failed))
        assertEquals(2, StreakCalculator.calculateBestStreak(breakfast, completed, emptyMap(), today, skipped))
        assertEquals(100, StreakCalculator.calculateCompletionRateLastDays(breakfast, completed, emptyMap(), 30, today, skipped))

        // Logging FAILED today immediately breaks current streak to 0 and drops rate to 2/3 = 67%
        val failedTodayCompletions = completions.dropLast(1) + HabitCompletionEntity(
            habitId = 6L,
            epochDay = today.epochDay,
            completedCount = 0,
            binaryStatus = "FAILED",
            note = "croissant"
        )
        val failedSetToday = StreakCalculator.buildFailedDaysMap(listOf(breakfast), failedTodayCompletions)[6L].orEmpty()
        val skippedSetWithoutToday = StreakCalculator.buildSkippedDaysMap(listOf(breakfast), failedTodayCompletions)[6L].orEmpty()
        assertEquals(0, StreakCalculator.calculateCurrentStreak(breakfast, completed, emptyMap(), today, skippedSetWithoutToday, failedSetToday))
        assertEquals(2, StreakCalculator.calculateBestStreak(breakfast, completed, emptyMap(), today, skippedSetWithoutToday))
        assertEquals(67, StreakCalculator.calculateCompletionRateLastDays(breakfast, completed, emptyMap(), 30, today, skippedSetWithoutToday))
    }
}
