package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitSlipEntity
import com.example.data.local.RitmoDatabase
import com.example.data.model.BinaryDayStatus
import com.example.data.model.BinaryFailureLog
import com.example.data.model.DayHabitOutcome
import com.example.data.model.HabitAccent
import com.example.data.model.HabitCategory
import com.example.data.model.HabitIcon
import com.example.data.model.HabitItem
import com.example.data.model.HabitSlipLog
import com.example.data.model.HabitTemplate
import com.example.data.model.HabitTimeOfDay
import com.example.data.model.HabitType
import com.example.data.model.HabitWithDayStatus
import com.example.data.model.HeatmapCell
import com.example.data.model.HeatmapDayHabitEntry
import com.example.data.model.HeatmapLevel
import com.example.data.model.MonthOverviewRow
import com.example.data.model.OverviewPeriod
import com.example.data.model.SimpleDate
import com.example.data.model.StatsSummary
import com.example.data.model.StreakCalculator
import com.example.data.model.WeekCellStatus
import com.example.data.model.WeekDaySummary
import com.example.data.model.WeekOverviewRow
import com.example.data.model.YearOverviewRow
import com.example.data.model.toDomain
import com.example.data.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

sealed interface RitmoUiState {
    data object Loading : RitmoUiState
    data class Ready(
        val today: SimpleDate,
        val selectedDate: SimpleDate,
        val weekDays: List<WeekDaySummary>,
        val selectedCategory: HabitCategory?,
        val habitsForSelectedDay: List<HabitWithDayStatus>,
        val scheduledCountForSelectedDay: Int,
        val completedCountForSelectedDay: Int,
        val activeHabits: List<HabitWithDayStatus>,
        val archivedHabits: List<HabitWithDayStatus>,
        val stats: StatsSummary,
        val selectedHeatmapHabitId: Long?,
        val overviewPeriod: OverviewPeriod,
        val overviewCanGoNext: Boolean,
        val overviewPeriodLabel: String,
        val overviewWeekDates: List<SimpleDate>,
        val overviewMonthDates: List<SimpleDate> = emptyList(),
        val weekOverviewRows: List<WeekOverviewRow>,
        val monthOverviewRows: List<MonthOverviewRow>,
        val yearOverviewRows: List<YearOverviewRow>
    ) : RitmoUiState
}

data class HabitDetailUiState(
    val habit: HabitItem,
    val currentStreak: Int,
    val bestStreak: Int,
    val completionRate30Days: Int,
    val totalCompletions: Int,
    val completionsByDay: Map<Long, HabitCompletionEntity>,
    val slips: List<HabitSlipLog> = emptyList(),
    val suggestedSlipNotes: List<String> = emptyList(),
    val recentFailureLogs: List<BinaryFailureLog> = emptyList(),
    val suggestedFailureNotes: List<String> = emptyList()
)

private data class HabitDataSnapshot(
    val allHabits: List<HabitItem>,
    val allCompletions: List<HabitCompletionEntity>,
    val allSlips: List<HabitSlipEntity>
)

private data class TodayFilterParams(
    val selectedDate: SimpleDate,
    val weekOffset: Int,
    val category: HabitCategory?
)

private data class OverviewParams(
    val period: OverviewPeriod,
    val weekOffset: Int,
    val monthOffset: Int,
    val yearOffset: Int
)

private data class HeatmapParams(
    val habitId: Long?,
    val yearOffset: Int
)

class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository = HabitRepository(
        RitmoDatabase.getInstance(application).habitDao()
    )

    private val selectedDateFlow = MutableStateFlow(SimpleDate.today())
    private val weekOffsetFlow = MutableStateFlow(0)
    private val selectedCategoryFlow = MutableStateFlow<HabitCategory?>(null)

    private val overviewPeriodFlow = MutableStateFlow(OverviewPeriod.WEEK)
    private val overviewWeekOffsetFlow = MutableStateFlow(0)
    private val overviewMonthOffsetFlow = MutableStateFlow(0)
    private val overviewYearOffsetFlow = MutableStateFlow(0)

    private val heatmapHabitIdFlow = MutableStateFlow<Long?>(null)
    private val heatmapYearOffsetFlow = MutableStateFlow(0)

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val todayFilterFlow = combine(
        selectedDateFlow,
        weekOffsetFlow,
        selectedCategoryFlow
    ) { selectedDate, weekOffset, category ->
        TodayFilterParams(selectedDate, weekOffset, category)
    }

    private val overviewParamsFlow = combine(
        overviewPeriodFlow,
        overviewWeekOffsetFlow,
        overviewMonthOffsetFlow,
        overviewYearOffsetFlow
    ) { period, weekOffset, monthOffset, yearOffset ->
        OverviewParams(period, weekOffset, monthOffset, yearOffset)
    }

    private val heatmapParamsFlow = combine(
        heatmapHabitIdFlow,
        heatmapYearOffsetFlow
    ) { habitId, yearOffset ->
        HeatmapParams(habitId, yearOffset)
    }

    private val dataSnapshotFlow = combine(
        repository.allHabitsFlow,
        repository.allCompletionsFlow,
        repository.allSlipsFlow
    ) { allHabits, allCompletions, allSlips ->
        HabitDataSnapshot(allHabits, allCompletions, allSlips)
    }

    val uiState: StateFlow<RitmoUiState> = combine(
        dataSnapshotFlow,
        todayFilterFlow,
        overviewParamsFlow,
        heatmapParamsFlow
    ) { snapshot, todayParams, overviewParams, heatmapParams ->
        buildReadyState(
            allHabits = snapshot.allHabits,
            allCompletions = snapshot.allCompletions,
            allSlips = snapshot.allSlips,
            todayParams = todayParams,
            overviewParams = overviewParams,
            heatmapParams = heatmapParams
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RitmoUiState.Loading
    )

    fun observeHabitDetail(habitId: Long): Flow<HabitDetailUiState?> {
        return combine(
            repository.observeHabit(habitId),
            repository.observeCompletionsForHabit(habitId),
            repository.observeSlipsForHabit(habitId)
        ) { habit, completions, slips ->
            if (habit == null) return@combine null
            val today = SimpleDate.today()
            val lookup = completions.associateBy { habit.id to it.epochDay }
            val completedDays = StreakCalculator.buildCompletedDaysMap(
                habits = listOf(habit),
                completions = completions,
                slips = slips,
                today = today
            )[habit.id].orEmpty()
            val skippedDays = StreakCalculator.buildSkippedDaysMap(
                habits = listOf(habit),
                completions = completions
            )[habit.id].orEmpty()
            val failedDays = StreakCalculator.buildFailedDaysMap(
                habits = listOf(habit),
                completions = completions
            )[habit.id].orEmpty()
            val domainSlips = slips.map { it.toDomain() }
            val suggestedNotes = buildSuggestedSlipNotes(domainSlips)
            val failureLogs = if (habit.isBinary) {
                completions
                    .filter { BinaryDayStatus.fromEntity(it, habit.targetCount) == BinaryDayStatus.FAILED }
                    .map {
                        BinaryFailureLog(
                            habitId = habit.id,
                            epochDay = it.epochDay,
                            timestampMillis = it.updatedAtMillis,
                            note = it.note
                        )
                    }
                    .sortedByDescending { it.epochDay }
            } else emptyList()
            HabitDetailUiState(
                habit = habit,
                currentStreak = StreakCalculator.calculateCurrentStreak(habit, completedDays, lookup, today, skippedDays, failedDays),
                bestStreak = StreakCalculator.calculateBestStreak(habit, completedDays, lookup, today, skippedDays),
                completionRate30Days = StreakCalculator.calculateCompletionRateLastDays(habit, completedDays, lookup, 30, today, skippedDays),
                totalCompletions = completedDays.size,
                completionsByDay = completions.associateBy { it.epochDay },
                slips = domainSlips,
                suggestedSlipNotes = suggestedNotes,
                recentFailureLogs = failureLogs,
                suggestedFailureNotes = buildSuggestedFailureNotes(failureLogs)
            )
        }
    }

    fun selectDate(date: SimpleDate) {
        val today = SimpleDate.today()
        if (date <= today) {
            selectedDateFlow.value = date
            val mondayOfTodayWeek = today.startOfWeek()
            val mondayOfTargetWeek = date.startOfWeek()
            val diffWeeks = ((mondayOfTargetWeek.epochDay - mondayOfTodayWeek.epochDay) / 7L).toInt()
            weekOffsetFlow.value = diffWeeks.coerceAtMost(0)
        } else {
            _snackbarMessage.value = "You can only log habits up to today"
        }
    }

    fun shiftWeek(deltaWeeks: Int) {
        val nextOffset = (weekOffsetFlow.value + deltaWeeks).coerceAtMost(0)
        weekOffsetFlow.value = nextOffset
        val today = SimpleDate.today()
        val targetMonday = today.startOfWeek().plusDays(nextOffset * 7L)
        selectedDateFlow.value = if (nextOffset == 0) today else targetMonday
    }

    fun jumpToToday() {
        weekOffsetFlow.value = 0
        selectedDateFlow.value = SimpleDate.today()
    }

    fun selectCategoryFilter(category: HabitCategory?) {
        selectedCategoryFlow.value = category
    }

    fun selectHeatmapHabitFilter(habitId: Long?) {
        heatmapHabitIdFlow.value = habitId
    }

    fun shiftHeatmapYear(delta: Int) {
        heatmapYearOffsetFlow.value = (heatmapYearOffsetFlow.value + delta).coerceAtMost(0)
    }

    fun selectOverviewPeriod(period: OverviewPeriod) {
        overviewPeriodFlow.value = period
    }

    fun shiftOverviewPeriod(delta: Int) {
        when (overviewPeriodFlow.value) {
            OverviewPeriod.WEEK -> overviewWeekOffsetFlow.value = (overviewWeekOffsetFlow.value + delta).coerceAtMost(0)
            OverviewPeriod.MONTH -> overviewMonthOffsetFlow.value = (overviewMonthOffsetFlow.value + delta).coerceAtMost(0)
            OverviewPeriod.YEAR -> overviewYearOffsetFlow.value = (overviewYearOffsetFlow.value + delta).coerceAtMost(0)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun toggleHabitOnDay(habit: HabitItem, epochDay: Long) {
        if (epochDay > SimpleDate.today().epochDay) {
            _snackbarMessage.value = "Future days cannot be checked off"
            return
        }
        viewModelScope.launch {
            if (habit.isBinary) {
                repository.toggleBinaryHabit(habit, epochDay)
            } else {
                repository.adjustHabitCount(habit, epochDay, +1)
            }
        }
    }

    fun setBinaryStatus(
        habit: HabitItem,
        epochDay: Long,
        status: BinaryDayStatus,
        noteOverride: String? = null
    ) {
        if (epochDay > SimpleDate.today().epochDay) {
            _snackbarMessage.value = "Future days cannot be logged"
            return
        }
        viewModelScope.launch {
            repository.setBinaryStatus(habit, epochDay, status, noteOverride)
            if (status == BinaryDayStatus.FAILED && noteOverride != null) {
                _snackbarMessage.value = "Off-plan note saved for ${habit.name}"
            }
        }
    }

    fun adjustHabitCount(habit: HabitItem, epochDay: Long, delta: Int) {
        if (epochDay > SimpleDate.today().epochDay) {
            _snackbarMessage.value = "Future days cannot be logged"
            return
        }
        viewModelScope.launch {
            repository.adjustHabitCount(habit, epochDay, delta)
        }
    }

    fun saveDayNote(habit: HabitItem, epochDay: Long, note: String) {
        viewModelScope.launch {
            repository.saveDayNote(habit, epochDay, note)
            _snackbarMessage.value = "Note saved"
        }
    }

    fun logAbstinenceSlip(habit: HabitItem, epochDay: Long, note: String) {
        if (epochDay > SimpleDate.today().epochDay) {
            _snackbarMessage.value = "Future days cannot be logged"
            return
        }
        viewModelScope.launch {
            repository.logAbstinenceSlip(habit.id, epochDay, note)
            _snackbarMessage.value = "Slip logged for ${habit.name}"
        }
    }

    fun deleteAbstinenceSlip(slipId: Long) {
        viewModelScope.launch {
            repository.deleteAbstinenceSlip(slipId)
            _snackbarMessage.value = "Slip removed"
        }
    }

    fun saveHabit(
        id: Long?,
        name: String,
        cue: String,
        type: HabitType,
        category: HabitCategory?,
        icon: HabitIcon,
        accent: HabitAccent,
        timeOfDay: HabitTimeOfDay,
        targetDaysMask: Int,
        targetCount: Int,
        unitLabel: String
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.saveHabit(
                id = id,
                name = name,
                cue = cue,
                type = type,
                category = category,
                icon = icon,
                accent = accent,
                timeOfDay = timeOfDay,
                targetDaysMask = targetDaysMask,
                targetCount = targetCount,
                unitLabel = unitLabel
            )
            _snackbarMessage.value = if (id == null || id == 0L) "Habit created" else "Habit updated"
        }
    }

    fun createFromTemplate(template: HabitTemplate) {
        viewModelScope.launch {
            repository.createFromTemplate(template)
            _snackbarMessage.value = "\"${template.title}\" added"
        }
    }

    fun setArchived(habitId: Long, archived: Boolean) {
        viewModelScope.launch {
            repository.setArchived(habitId, archived)
            _snackbarMessage.value = if (archived) "Habit archived" else "Habit restored"
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            if (heatmapHabitIdFlow.value == habitId) {
                heatmapHabitIdFlow.value = null
            }
            repository.deleteHabit(habitId)
            _snackbarMessage.value = "Habit deleted"
        }
    }

    private fun buildSuggestedSlipNotes(slips: List<HabitSlipLog>): List<String> {
        if (slips.isEmpty()) return emptyList()
        val freq = mutableMapOf<String, Int>()
        val latestTime = mutableMapOf<String, Long>()
        for (slip in slips) {
            val clean = slip.note.trim()
            if (clean.isNotEmpty()) {
                freq[clean] = (freq[clean] ?: 0) + 1
                val prevTime = latestTime[clean] ?: 0L
                if (slip.timestampMillis > prevTime) latestTime[clean] = slip.timestampMillis
            }
        }
        return freq.keys
            .sortedWith(
                compareByDescending<String> { freq[it] ?: 0 }
                    .thenByDescending { latestTime[it] ?: 0L }
            )
            .take(8)
    }

    private fun buildSuggestedFailureNotes(logs: List<BinaryFailureLog>): List<String> {
        if (logs.isEmpty()) return emptyList()
        val freq = mutableMapOf<String, Int>()
        val latestTime = mutableMapOf<String, Long>()
        for (log in logs) {
            val clean = log.note.trim()
            if (clean.isNotEmpty()) {
                freq[clean] = (freq[clean] ?: 0) + 1
                val prevTime = latestTime[clean] ?: 0L
                if (log.timestampMillis > prevTime) latestTime[clean] = log.timestampMillis
            }
        }
        return freq.keys
            .sortedWith(
                compareByDescending<String> { freq[it] ?: 0 }
                    .thenByDescending { latestTime[it] ?: 0L }
            )
            .take(8)
    }

    private fun buildReadyState(
        allHabits: List<HabitItem>,
        allCompletions: List<HabitCompletionEntity>,
        allSlips: List<HabitSlipEntity>,
        todayParams: TodayFilterParams,
        overviewParams: OverviewParams,
        heatmapParams: HeatmapParams
    ): RitmoUiState.Ready {
        val today = SimpleDate.today()
        val selectedDate = todayParams.selectedDate
        val active = allHabits.filter { !it.isArchived }
        val archived = allHabits.filter { it.isArchived }

        val completedDaysMap = StreakCalculator.buildCompletedDaysMap(allHabits, allCompletions, allSlips, today)
        val skippedDaysMap = StreakCalculator.buildSkippedDaysMap(allHabits, allCompletions)
        val failedDaysMap = StreakCalculator.buildFailedDaysMap(allHabits, allCompletions)
        val completionLookup = allCompletions.associateBy { it.habitId to it.epochDay }
        val domainSlips = allSlips.map { it.toDomain() }
        val slipsByHabit = domainSlips.groupBy { it.habitId }
        val slipsByHabitAndDay = domainSlips.groupBy { it.habitId to it.epochDay }
        val habitsById = allHabits.associateBy { it.id }
        val binaryFailuresByHabit = allCompletions
            .mapNotNull { c ->
                val habit = habitsById[c.habitId] ?: return@mapNotNull null
                if (!habit.isBinary) return@mapNotNull null
                if (BinaryDayStatus.fromEntity(c, habit.targetCount) != BinaryDayStatus.FAILED) return@mapNotNull null
                BinaryFailureLog(
                    habitId = habit.id,
                    epochDay = c.epochDay,
                    timestampMillis = c.updatedAtMillis,
                    note = c.note
                )
            }
            .sortedByDescending { it.epochDay }
            .groupBy { it.habitId }
        val selectedWeekStart = selectedDate.startOfWeek()

        fun toStatus(habit: HabitItem, day: SimpleDate, weekStart: SimpleDate): HabitWithDayStatus {
            val completedDays = completedDaysMap[habit.id].orEmpty()
            val skippedDays = skippedDaysMap[habit.id].orEmpty()
            val failedDays = failedDaysMap[habit.id].orEmpty()
            val entry = completionLookup[habit.id to day.epochDay]
            val dayCount = entry?.completedCount ?: 0
            val weeklySum = if (habit.isWeeklyCounter) {
                StreakCalculator.calculateWeeklySum(habit.id, weekStart, completionLookup)
            } else 0
            val binaryStatus = if (habit.isBinary) {
                BinaryDayStatus.fromEntity(entry, habit.targetCount)
            } else {
                BinaryDayStatus.UNLOGGED
            }
            val habitSlips = slipsByHabit[habit.id].orEmpty()
            val daySlips = slipsByHabitAndDay[habit.id to day.epochDay].orEmpty()
            val habitFailures = binaryFailuresByHabit[habit.id].orEmpty()
            val isCompleted = when (habit.type) {
                HabitType.BINARY -> binaryStatus == BinaryDayStatus.COMPLETED
                HabitType.COUNTER -> dayCount >= habit.targetCount
                HabitType.WEEKLY_COUNTER -> weeklySum >= habit.targetCount
                HabitType.ABSTINENCE -> daySlips.isEmpty()
            }
            return HabitWithDayStatus(
                habit = habit,
                dayCount = dayCount,
                weeklyCumulativeCount = weeklySum,
                isCompletedOnSelectedDay = isCompleted,
                currentStreak = StreakCalculator.calculateCurrentStreak(habit, completedDays, completionLookup, today, skippedDays, failedDays),
                bestStreak = StreakCalculator.calculateBestStreak(habit, completedDays, completionLookup, today, skippedDays),
                noteForDay = entry?.note.orEmpty(),
                completionRate30Days = StreakCalculator.calculateCompletionRateLastDays(habit, completedDays, completionLookup, 30, today, skippedDays),
                totalCompletions = completedDays.size,
                binaryStatus = binaryStatus,
                suggestedFailureNotes = buildSuggestedFailureNotes(habitFailures),
                recentFailureLogs = habitFailures.take(10),
                slipsForSelectedDay = daySlips,
                recentSlipLogs = habitSlips.take(10),
                suggestedSlipNotes = buildSuggestedSlipNotes(habitSlips)
            )
        }

        val earliestCompletionByHabit = allCompletions
            .groupBy { it.habitId }
            .mapValues { (_, list) -> list.minOf { it.epochDay } }

        val scheduledOnSelected = active.filter { it.isScheduledOn(selectedDate) }
        val scheduledStatuses = scheduledOnSelected.map { toStatus(it, selectedDate, selectedWeekStart) }

        val dailyStatusesSelected = scheduledStatuses.filter {
            !it.habit.isWeeklyCounter && !(it.habit.isBinary && it.binaryStatus == BinaryDayStatus.SKIPPED)
        }
        val weeklySatisfiedSelected = scheduledStatuses.filter {
            it.habit.isWeeklyCounter && (it.isCompletedOnSelectedDay || it.dayCount > 0)
        }
        val scheduledCountSelected = dailyStatusesSelected.size + weeklySatisfiedSelected.size
        val completedCountSelected = dailyStatusesSelected.count { it.isCompletedOnSelectedDay } + weeklySatisfiedSelected.size

        val filteredForSelectedDay = scheduledStatuses.filter { status ->
            todayParams.category == null || status.habit.category == todayParams.category
        }

        val mondayOfThisWeek = today.startOfWeek()
        val weekStart = mondayOfThisWeek.plusDays(todayParams.weekOffset * 7L)
        val weekDays = (0..6).map { offset ->
            val day = weekStart.plusDays(offset.toLong())
            val dayWeekStart = day.startOfWeek()
            val dailyHabits = active.filter { habit ->
                !habit.isWeeklyCounter &&
                    habit.isScheduledOn(day) &&
                    (!habit.isAbstinence || day.epochDay >= habit.createdAtEpochDay) &&
                    !(habit.isBinary && skippedDaysMap[habit.id]?.contains(day.epochDay) == true)
            }
            val weeklyHabits = active.filter { it.isWeeklyCounter }
            val dailyDone = dailyHabits.count { completedDaysMap[it.id]?.contains(day.epochDay) == true }
            val weeklySatisfiedCount = weeklyHabits.count { habit ->
                val dayCount = completionLookup[habit.id to day.epochDay]?.completedCount ?: 0
                val weekSum = StreakCalculator.calculateWeeklySum(habit.id, dayWeekStart, completionLookup)
                dayCount > 0 || weekSum >= habit.targetCount
            }
            WeekDaySummary(
                date = day,
                scheduledCount = dailyHabits.size + weeklySatisfiedCount,
                completedCount = dailyDone + weeklySatisfiedCount,
                isFuture = day > today
            )
        }

        val thisWeekBars = (0..6).map { offset ->
            val day = mondayOfThisWeek.plusDays(offset.toLong())
            val dailyHabits = active.filter { habit ->
                !habit.isWeeklyCounter &&
                    habit.isScheduledOn(day) &&
                    (!habit.isAbstinence || day.epochDay >= habit.createdAtEpochDay) &&
                    !(habit.isBinary && skippedDaysMap[habit.id]?.contains(day.epochDay) == true)
            }
            val weeklyHabits = active.filter { it.isWeeklyCounter }
            val dailyDone = dailyHabits.count { completedDaysMap[it.id]?.contains(day.epochDay) == true }
            val weeklySatisfiedCount = weeklyHabits.count { habit ->
                val dayCount = completionLookup[habit.id to day.epochDay]?.completedCount ?: 0
                val weekSum = StreakCalculator.calculateWeeklySum(habit.id, mondayOfThisWeek, completionLookup)
                dayCount > 0 || weekSum >= habit.targetCount
            }
            WeekDaySummary(
                date = day,
                scheduledCount = dailyHabits.size + weeklySatisfiedCount,
                completedCount = dailyDone + weeklySatisfiedCount,
                isFuture = day > today
            )
        }

        val dailyWeekSlots = (0..6).sumOf { offset ->
            val day = mondayOfThisWeek.plusDays(offset.toLong())
            if (day > today) 0 else active.count { habit ->
                !habit.isWeeklyCounter &&
                    habit.isScheduledOn(day) &&
                    (!habit.isAbstinence || day.epochDay >= habit.createdAtEpochDay) &&
                    !(habit.isBinary && skippedDaysMap[habit.id]?.contains(day.epochDay) == true)
            }
        }
        val dailyWeekDone = (0..6).sumOf { offset ->
            val day = mondayOfThisWeek.plusDays(offset.toLong())
            if (day > today) 0
            else active.count { habit ->
                !habit.isWeeklyCounter &&
                    habit.isScheduledOn(day) &&
                    (!habit.isAbstinence || day.epochDay >= habit.createdAtEpochDay) &&
                    !(habit.isBinary && skippedDaysMap[habit.id]?.contains(day.epochDay) == true) &&
                    completedDaysMap[habit.id]?.contains(day.epochDay) == true
            }
        }
        val weeklyHabitsActive = active.filter { it.isWeeklyCounter }
        val weeklyHabitRatioSum = weeklyHabitsActive.sumOf { habit ->
            val sum = StreakCalculator.calculateWeeklySum(habit.id, mondayOfThisWeek, completionLookup)
            (sum.toDouble() / habit.targetCount.coerceAtLeast(1)).coerceIn(0.0, 1.0)
        }
        val totalSlotsForWeekPercent = dailyWeekSlots + weeklyHabitsActive.size
        val weeklyPercent = if (totalSlotsForWeekPercent == 0) 0 else {
            (((dailyWeekDone + weeklyHabitRatioSum) * 100.0) / totalSlotsForWeekPercent).roundToInt().coerceIn(0, 100)
        }

        // Full-year GitHub-style Heatmap (aligned Monday..Sunday covering Jan 1 .. Dec 31 of target year)
        val heatmapYear = today.year + heatmapParams.yearOffset
        val heatmapJan1 = SimpleDate(heatmapYear, 1, 1)
        val heatmapDec31 = SimpleDate(heatmapYear, 12, 31)
        val gridStart = heatmapJan1.startOfWeek()
        val gridEnd = heatmapDec31.endOfWeek()
        val selectedFilterHabit = heatmapParams.habitId?.let { id ->
            active.firstOrNull { it.id == id }
        }
        val scopedHabits = if (selectedFilterHabit != null) listOf(selectedFilterHabit) else active

        val heatmapCells = mutableListOf<HeatmapCell>()
        var cursorDay = gridStart
        while (cursorDay <= gridEnd) {
            val isFuture = cursorDay > today
            val cell = buildHeatmapCell(
                date = cursorDay,
                isFuture = isFuture,
                scopedHabits = scopedHabits,
                completionLookup = completionLookup,
                slipsByHabitAndDay = slipsByHabitAndDay
            )
            heatmapCells.add(cell)
            cursorDay = cursorDay.plusDays(1)
        }

        val perfectDaysLast30 = (0 until 30).count { offset ->
            val day = today.minusDays(offset.toLong())
            val scheduled = active.filter { habit ->
                !habit.isWeeklyCounter &&
                    habit.isScheduledOn(day) &&
                    (!habit.isAbstinence || day.epochDay >= habit.createdAtEpochDay) &&
                    !(habit.isBinary && skippedDaysMap[habit.id]?.contains(day.epochDay) == true)
            }
            scheduled.isNotEmpty() && scheduled.all { habit ->
                completedDaysMap[habit.id]?.contains(day.epochDay) == true
            }
        }

        val activeStatuses = active.map { toStatus(it, today, mondayOfThisWeek) }
        val archivedStatuses = archived.map { toStatus(it, today, mondayOfThisWeek) }
        val longestOverall = (activeStatuses + archivedStatuses).maxOfOrNull { it.bestStreak } ?: 0
        val completionCheckIns = allCompletions.count { completion ->
            val habit = allHabits.firstOrNull { it.id == completion.habitId }
            if (habit == null) false
            else if (habit.isWeeklyCounter) completion.completedCount > 0
            else if (habit.isAbstinence) false
            else if (habit.isBinary) BinaryDayStatus.fromEntity(completion, habit.targetCount) == BinaryDayStatus.COMPLETED
            else completion.completedCount >= habit.targetCount
        }
        val abstinenceCleanCheckIns = allHabits
            .filter { it.isAbstinence }
            .sumOf { completedDaysMap[it.id]?.size ?: 0 }
        val totalCheckIns = completionCheckIns + abstinenceCleanCheckIns

        val stats = StatsSummary(
            longestStreakOverall = longestOverall,
            weeklyCompletionPercent = weeklyPercent,
            totalCompletedCheckIns = totalCheckIns,
            perfectDaysLast30 = perfectDaysLast30,
            weeklyBars = thisWeekBars,
            heatmapYear = heatmapYear,
            heatmapCanGoNextYear = heatmapParams.yearOffset < 0,
            heatmapCells = heatmapCells,
            habitPerformances = activeStatuses.sortedByDescending { it.completionRate30Days }
        )

        // Overview calculations
        val overviewWeekStart = mondayOfThisWeek.plusDays(overviewParams.weekOffset * 7L)
        val overviewWeekDates = (0..6).map { overviewWeekStart.plusDays(it.toLong()) }
        val weekOverviewRows = active.map { habit ->
            val cells = overviewWeekDates.map { date ->
                val completion = completionLookup[habit.id to date.epochDay]
                val count = completion?.completedCount ?: 0
                val binaryStatus = if (habit.isBinary) {
                    BinaryDayStatus.fromEntity(completion, habit.targetCount)
                } else {
                    BinaryDayStatus.UNLOGGED
                }
                val slipCount = slipsByHabitAndDay[habit.id to date.epochDay]?.size ?: 0
                val isTracked = !habit.isAbstinence || date.epochDay >= habit.createdAtEpochDay || slipCount > 0
                val isScheduled = habit.isScheduledOn(date)
                val isDone = when (habit.type) {
                    HabitType.BINARY -> binaryStatus == BinaryDayStatus.COMPLETED
                    HabitType.COUNTER -> count >= habit.targetCount
                    HabitType.WEEKLY_COUNTER -> count > 0
                    HabitType.ABSTINENCE -> isTracked && date <= today && slipCount == 0
                }
                WeekCellStatus(
                    date = date,
                    count = count,
                    isDone = isDone,
                    isScheduled = isScheduled,
                    isFuture = date > today,
                    binaryStatus = binaryStatus,
                    slipCount = slipCount,
                    isTracked = isTracked
                )
            }
            val weeklySum = cells.sumOf { it.count }
            val scheduledCells = if (habit.isBinary) {
                cells.filter { !it.isFuture && (it.binaryStatus == BinaryDayStatus.COMPLETED || it.binaryStatus == BinaryDayStatus.FAILED) }
            } else {
                cells.filter { it.isScheduled && !it.isFuture && it.isTracked }
            }
            val scheduledDone = scheduledCells.count { it.isDone }
            val weeklyGoalReached = if (habit.isWeeklyCounter) {
                weeklySum >= habit.targetCount
            } else {
                scheduledCells.isNotEmpty() && scheduledDone == scheduledCells.size
            }
            val weeklyProgressPercent = if (habit.isWeeklyCounter) {
                ((weeklySum * 100f) / habit.targetCount.coerceAtLeast(1)).roundToInt().coerceIn(0, 100)
            } else {
                if (scheduledCells.isEmpty()) 0 else ((scheduledDone * 100f) / scheduledCells.size).roundToInt().coerceIn(0, 100)
            }
            WeekOverviewRow(
                habit = habit,
                cells = cells,
                weeklySum = weeklySum,
                weeklyGoalReached = weeklyGoalReached,
                scheduledDaysCompleted = scheduledDone,
                scheduledDaysTotal = scheduledCells.size,
                weeklyProgressPercent = weeklyProgressPercent
            )
        }

        val targetMonthStart = SimpleDate(today.year, today.month, 1).plusMonths(overviewParams.monthOffset)
        val daysInTargetMonth = SimpleDate.daysInMonth(targetMonthStart.year, targetMonthStart.month)
        val overviewMonthDates = (0 until daysInTargetMonth).map { targetMonthStart.plusDays(it.toLong()) }
        val monthEnd = SimpleDate(targetMonthStart.year, targetMonthStart.month, daysInTargetMonth)
        val effectiveMonthEnd = if (monthEnd > today) today else monthEnd

        val monthOverviewRows = active.map { habit ->
            val weeklyGoalByStartDay = if (habit.isWeeklyCounter) {
                overviewMonthDates
                    .map { it.startOfWeek() }
                    .distinct()
                    .associate { weekStart ->
                        weekStart.epochDay to (StreakCalculator.calculateWeeklySum(habit.id, weekStart, completionLookup) >= habit.targetCount)
                    }
            } else {
                emptyMap()
            }

            val monthCells = overviewMonthDates.map { date ->
                val completion = completionLookup[habit.id to date.epochDay]
                val count = completion?.completedCount ?: 0
                val binaryStatus = if (habit.isBinary) {
                    BinaryDayStatus.fromEntity(completion, habit.targetCount)
                } else {
                    BinaryDayStatus.UNLOGGED
                }
                val daySlips = slipsByHabitAndDay[habit.id to date.epochDay].orEmpty()
                val slipCount = daySlips.size
                val isTracked = !habit.isAbstinence || date.epochDay >= habit.createdAtEpochDay || slipCount > 0
                val isScheduled = habit.isScheduledOn(date)
                val weekGoalMet = if (habit.isWeeklyCounter) {
                    weeklyGoalByStartDay[date.startOfWeek().epochDay] == true
                } else {
                    false
                }
                val isDone = when (habit.type) {
                    HabitType.BINARY -> binaryStatus == BinaryDayStatus.COMPLETED
                    HabitType.COUNTER -> count >= habit.targetCount
                    HabitType.WEEKLY_COUNTER -> weekGoalMet || count > 0
                    HabitType.ABSTINENCE -> isTracked && date <= today && slipCount == 0
                }
                WeekCellStatus(
                    date = date,
                    count = count,
                    isDone = isDone,
                    isScheduled = isScheduled,
                    isFuture = date > today,
                    binaryStatus = binaryStatus,
                    slipCount = slipCount,
                    isTracked = isTracked,
                    note = completion?.note.orEmpty(),
                    slipNotes = daySlips.map { it.note.ifBlank { "Slip logged" } },
                    weekGoalMet = weekGoalMet
                )
            }

            when (habit.type) {
                HabitType.WEEKLY_COUNTER -> {
                    val habitStartDay = minOf(habit.createdAtEpochDay, earliestCompletionByHabit[habit.id] ?: habit.createdAtEpochDay)
                    val habitStartWeek = SimpleDate.fromEpochDay(habitStartDay).startOfWeek()
                    val rawStartWeek = targetMonthStart.startOfWeek()
                    val startWeek = if (habitStartWeek > rawStartWeek) habitStartWeek else rawStartWeek
                    val endWeek = effectiveMonthEnd.startOfWeek()
                    var weeksTotal = 0
                    var weeksCompleted = 0
                    var weekRatioSum = 0f
                    var cursor = startWeek
                    while (cursor <= endWeek) {
                        weeksTotal++
                        val weekSum = StreakCalculator.calculateWeeklySum(habit.id, cursor, completionLookup)
                        if (weekSum >= habit.targetCount) {
                            weeksCompleted++
                        }
                        weekRatioSum += (weekSum.toFloat() / habit.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                        cursor = cursor.plusDays(7)
                    }
                    var unitsSum = 0
                    for (d in targetMonthStart.epochDay..effectiveMonthEnd.epochDay) {
                        unitsSum += completionLookup[habit.id to d]?.completedCount ?: 0
                    }
                    val rate = if (weeksTotal == 0) 0 else ((weekRatioSum * 100f) / weeksTotal).roundToInt().coerceIn(0, 100)
                    MonthOverviewRow(
                        habit = habit,
                        completionPercent = rate,
                        completedPeriodsCount = weeksCompleted,
                        totalPeriodsCount = weeksTotal,
                        totalUnitsLogged = unitsSum,
                        cells = monthCells
                    )
                }

                HabitType.ABSTINENCE -> {
                    var scheduled = 0
                    var cleanDays = 0
                    var slipsTotal = 0
                    var bestMonthClean = 0
                    var runningClean = 0
                    val effectiveStart = maxOf(targetMonthStart.epochDay, habit.createdAtEpochDay)
                    if (effectiveStart <= effectiveMonthEnd.epochDay) {
                        for (d in effectiveStart..effectiveMonthEnd.epochDay) {
                            val date = SimpleDate.fromEpochDay(d)
                            val daySlips = slipsByHabitAndDay[habit.id to d]?.size ?: 0
                            slipsTotal += daySlips
                            if (habit.isScheduledOn(date)) {
                                scheduled++
                                if (daySlips == 0) {
                                    cleanDays++
                                    runningClean++
                                    if (runningClean > bestMonthClean) bestMonthClean = runningClean
                                } else {
                                    runningClean = 0
                                }
                            }
                        }
                    }
                    val monthSlipLogs = slipsByHabit[habit.id].orEmpty()
                        .filter { it.epochDay in targetMonthStart.epochDay..effectiveMonthEnd.epochDay }
                        .take(10)
                    val rate = if (scheduled == 0) 0 else ((cleanDays * 100f) / scheduled).roundToInt().coerceIn(0, 100)
                    MonthOverviewRow(
                        habit = habit,
                        completionPercent = rate,
                        completedPeriodsCount = cleanDays,
                        totalPeriodsCount = scheduled,
                        totalUnitsLogged = slipsTotal,
                        cells = monthCells,
                        longestCleanStreak = bestMonthClean,
                        totalSlipsCount = slipsTotal,
                        recentSlipLogs = monthSlipLogs
                    )
                }

                HabitType.BINARY -> {
                    var completed = 0
                    var failed = 0
                    var skipped = 0
                    for (d in targetMonthStart.epochDay..effectiveMonthEnd.epochDay) {
                        val status = BinaryDayStatus.fromEntity(completionLookup[habit.id to d], habit.targetCount)
                        when (status) {
                            BinaryDayStatus.COMPLETED -> completed++
                            BinaryDayStatus.FAILED -> failed++
                            BinaryDayStatus.SKIPPED -> skipped++
                            BinaryDayStatus.UNLOGGED -> Unit
                        }
                    }
                    val evaluated = completed + failed
                    val onPlanRate = if (evaluated == 0) 0 else ((completed * 100f) / evaluated).roundToInt().coerceIn(0, 100)
                    val monthFailures = binaryFailuresByHabit[habit.id].orEmpty()
                        .filter { it.epochDay in targetMonthStart.epochDay..effectiveMonthEnd.epochDay }
                        .take(10)
                    MonthOverviewRow(
                        habit = habit,
                        completionPercent = onPlanRate,
                        completedPeriodsCount = completed,
                        totalPeriodsCount = evaluated,
                        totalUnitsLogged = completed,
                        cells = monthCells,
                        failedCount = failed,
                        skippedCount = skipped,
                        recentFailureLogs = monthFailures
                    )
                }

                HabitType.COUNTER -> {
                    var scheduled = 0
                    var completed = 0
                    var unitsSum = 0
                    for (d in targetMonthStart.epochDay..effectiveMonthEnd.epochDay) {
                        val date = SimpleDate.fromEpochDay(d)
                        val count = completionLookup[habit.id to d]?.completedCount ?: 0
                        unitsSum += count
                        if (habit.isScheduledOn(date)) {
                            scheduled++
                            if (count >= habit.targetCount) completed++
                        }
                    }
                    val rate = if (scheduled == 0) 0 else ((completed * 100f) / scheduled).roundToInt().coerceIn(0, 100)
                    MonthOverviewRow(
                        habit = habit,
                        completionPercent = rate,
                        completedPeriodsCount = completed,
                        totalPeriodsCount = scheduled,
                        totalUnitsLogged = unitsSum,
                        cells = monthCells
                    )
                }
            }
        }

        val targetYear = today.year + overviewParams.yearOffset
        val yearStart = SimpleDate(targetYear, 1, 1)
        val yearEndRaw = SimpleDate(targetYear, 12, 31)
        val effectiveYearEnd = if (yearEndRaw > today) today else yearEndRaw

        val yearOverviewRows = active.map { habit ->
            when (habit.type) {
                HabitType.WEEKLY_COUNTER -> {
                    val habitStartDay = minOf(habit.createdAtEpochDay, earliestCompletionByHabit[habit.id] ?: habit.createdAtEpochDay)
                    val habitStartWeek = SimpleDate.fromEpochDay(habitStartDay).startOfWeek()
                    val rawStartWeek = yearStart.startOfWeek()
                    val startWeek = if (habitStartWeek > rawStartWeek) habitStartWeek else rawStartWeek
                    val endWeek = effectiveYearEnd.startOfWeek()
                    var weeksTotal = 0
                    var weeksCompleted = 0
                    var weekRatioSum = 0f
                    var bestWeekStreak = 0
                    var runningStreak = 0
                    var cursor = startWeek
                    while (cursor <= endWeek) {
                        weeksTotal++
                        val sum = StreakCalculator.calculateWeeklySum(habit.id, cursor, completionLookup)
                        weekRatioSum += (sum.toFloat() / habit.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                        if (sum >= habit.targetCount) {
                            weeksCompleted++
                            runningStreak++
                            if (runningStreak > bestWeekStreak) bestWeekStreak = runningStreak
                        } else {
                            runningStreak = 0
                        }
                        cursor = cursor.plusDays(7)
                    }
                    var unitsSum = 0
                    for (d in yearStart.epochDay..effectiveYearEnd.epochDay) {
                        unitsSum += completionLookup[habit.id to d]?.completedCount ?: 0
                    }
                    val rate = if (weeksTotal == 0) 0 else ((weekRatioSum * 100f) / weeksTotal).roundToInt().coerceIn(0, 100)
                    YearOverviewRow(
                        habit = habit,
                        totalCompletions = weeksCompleted,
                        totalUnitsLogged = unitsSum,
                        bestStreak = bestWeekStreak,
                        consistencyPercent = rate
                    )
                }

                HabitType.ABSTINENCE -> {
                    var scheduled = 0
                    var cleanDays = 0
                    var slipsTotal = 0
                    var bestStreak = 0
                    var running = 0
                    val effectiveStart = maxOf(yearStart.epochDay, habit.createdAtEpochDay)
                    if (effectiveStart <= effectiveYearEnd.epochDay) {
                        for (d in effectiveStart..effectiveYearEnd.epochDay) {
                            val date = SimpleDate.fromEpochDay(d)
                            val daySlips = slipsByHabitAndDay[habit.id to d]?.size ?: 0
                            slipsTotal += daySlips
                            if (habit.isScheduledOn(date)) {
                                scheduled++
                                if (daySlips == 0) {
                                    cleanDays++
                                    running++
                                    if (running > bestStreak) bestStreak = running
                                } else {
                                    running = 0
                                }
                            }
                        }
                    }
                    val yearSlipLogs = slipsByHabit[habit.id].orEmpty()
                        .filter { it.epochDay in yearStart.epochDay..effectiveYearEnd.epochDay }
                        .take(12)
                    val rate = if (scheduled == 0) 0 else ((cleanDays * 100f) / scheduled).roundToInt().coerceIn(0, 100)
                    YearOverviewRow(
                        habit = habit,
                        totalCompletions = cleanDays,
                        totalUnitsLogged = slipsTotal,
                        bestStreak = bestStreak,
                        consistencyPercent = rate,
                        totalSlipsCount = slipsTotal,
                        recentSlipLogs = yearSlipLogs
                    )
                }

                HabitType.BINARY -> {
                    var completed = 0
                    var failed = 0
                    var skipped = 0
                    var bestStreak = 0
                    var running = 0
                    for (d in yearStart.epochDay..effectiveYearEnd.epochDay) {
                        val date = SimpleDate.fromEpochDay(d)
                        val status = BinaryDayStatus.fromEntity(completionLookup[habit.id to d], habit.targetCount)
                        when (status) {
                            BinaryDayStatus.COMPLETED -> completed++
                            BinaryDayStatus.FAILED -> failed++
                            BinaryDayStatus.SKIPPED -> skipped++
                            BinaryDayStatus.UNLOGGED -> Unit
                        }
                        if (d >= habit.createdAtEpochDay && habit.isScheduledOn(date)) {
                            when (status) {
                                BinaryDayStatus.SKIPPED -> Unit // Neutral
                                BinaryDayStatus.COMPLETED -> {
                                    running++
                                    if (running > bestStreak) bestStreak = running
                                }
                                BinaryDayStatus.FAILED, BinaryDayStatus.UNLOGGED -> running = 0
                            }
                        }
                    }
                    val evaluated = completed + failed
                    val onPlanRate = if (evaluated == 0) 0 else ((completed * 100f) / evaluated).roundToInt().coerceIn(0, 100)
                    val yearFailures = binaryFailuresByHabit[habit.id].orEmpty()
                        .filter { it.epochDay in yearStart.epochDay..effectiveYearEnd.epochDay }
                        .take(12)
                    YearOverviewRow(
                        habit = habit,
                        totalCompletions = completed,
                        totalUnitsLogged = completed,
                        bestStreak = bestStreak,
                        consistencyPercent = onPlanRate,
                        failedCount = failed,
                        skippedCount = skipped,
                        recentFailureLogs = yearFailures
                    )
                }

                HabitType.COUNTER -> {
                    var scheduled = 0
                    var completed = 0
                    var unitsSum = 0
                    var bestStreak = 0
                    var running = 0
                    val effectiveStart = maxOf(yearStart.epochDay, habit.createdAtEpochDay)
                    if (effectiveStart <= effectiveYearEnd.epochDay) {
                        for (d in effectiveStart..effectiveYearEnd.epochDay) {
                            val date = SimpleDate.fromEpochDay(d)
                            val count = completionLookup[habit.id to d]?.completedCount ?: 0
                            unitsSum += count
                            if (habit.isScheduledOn(date)) {
                                scheduled++
                                if (count >= habit.targetCount) {
                                    completed++
                                    running++
                                    if (running > bestStreak) bestStreak = running
                                } else {
                                    running = 0
                                }
                            }
                        }
                    }
                    val rate = if (scheduled == 0) 0 else ((completed * 100f) / scheduled).roundToInt().coerceIn(0, 100)
                    YearOverviewRow(
                        habit = habit,
                        totalCompletions = completed,
                        totalUnitsLogged = unitsSum,
                        bestStreak = bestStreak,
                        consistencyPercent = rate
                    )
                }
            }
        }

        val (overviewLabel, overviewCanNext) = when (overviewParams.period) {
            OverviewPeriod.WEEK -> overviewWeekStart.formatWeekRange() to (overviewParams.weekOffset < 0)
            OverviewPeriod.MONTH -> targetMonthStart.formatMonthYear() to (overviewParams.monthOffset < 0)
            OverviewPeriod.YEAR -> targetYear.toString() to (overviewParams.yearOffset < 0)
        }

        return RitmoUiState.Ready(
            today = today,
            selectedDate = selectedDate,
            weekDays = weekDays,
            selectedCategory = todayParams.category,
            habitsForSelectedDay = filteredForSelectedDay,
            scheduledCountForSelectedDay = scheduledCountSelected,
            completedCountForSelectedDay = completedCountSelected,
            activeHabits = activeStatuses,
            archivedHabits = archivedStatuses,
            stats = stats,
            selectedHeatmapHabitId = selectedFilterHabit?.id,
            overviewPeriod = overviewParams.period,
            overviewCanGoNext = overviewCanNext,
            overviewPeriodLabel = overviewLabel,
            overviewWeekDates = overviewWeekDates,
            overviewMonthDates = overviewMonthDates,
            weekOverviewRows = weekOverviewRows,
            monthOverviewRows = monthOverviewRows,
            yearOverviewRows = yearOverviewRows
        )
    }

    private fun buildHeatmapCell(
        date: SimpleDate,
        isFuture: Boolean,
        scopedHabits: List<HabitItem>,
        completionLookup: Map<Pair<Long, Long>, HabitCompletionEntity>,
        slipsByHabitAndDay: Map<Pair<Long, Long>, List<HabitSlipLog>>
    ): HeatmapCell {
        if (isFuture || scopedHabits.isEmpty()) {
            return HeatmapCell(
                date = date,
                scheduledCount = 0,
                completedCount = 0,
                ratio = 0f,
                level = HeatmapLevel.NONE,
                isFuture = isFuture,
                entries = emptyList()
            )
        }

        val weekStart = date.startOfWeek()
        val entries = mutableListOf<HeatmapDayHabitEntry>()
        var ratioSum = 0f
        var scheduledDailyCount = 0
        var completedDailyCount = 0

        for (habit in scopedHabits) {
            val logged = completionLookup[habit.id to date.epochDay]?.completedCount ?: 0
            when (habit.type) {
                HabitType.BINARY -> {
                    val completion = completionLookup[habit.id to date.epochDay]
                    val binaryStatus = BinaryDayStatus.fromEntity(completion, habit.targetCount)
                    val isScheduled = habit.isScheduledOn(date)
                    when (binaryStatus) {
                        BinaryDayStatus.SKIPPED -> {
                            // Excluded from day denominator (neutral), but surfaced in day breakdown
                            entries.add(
                                HeatmapDayHabitEntry(
                                    habit = habit,
                                    loggedCount = 0,
                                    targetCount = 1,
                                    outcome = DayHabitOutcome.SKIPPED
                                )
                            )
                        }
                        BinaryDayStatus.COMPLETED -> {
                            scheduledDailyCount++
                            ratioSum += 1f
                            completedDailyCount++
                            entries.add(
                                HeatmapDayHabitEntry(
                                    habit = habit,
                                    loggedCount = 1,
                                    targetCount = 1,
                                    outcome = DayHabitOutcome.COMPLETED,
                                    note = completion?.note.orEmpty()
                                )
                            )
                        }
                        BinaryDayStatus.FAILED -> {
                            scheduledDailyCount++
                            entries.add(
                                HeatmapDayHabitEntry(
                                    habit = habit,
                                    loggedCount = 0,
                                    targetCount = 1,
                                    outcome = DayHabitOutcome.FAILED,
                                    note = completion?.note.orEmpty()
                                )
                            )
                        }
                        BinaryDayStatus.UNLOGGED -> {
                            if (isScheduled) {
                                scheduledDailyCount++
                                entries.add(
                                    HeatmapDayHabitEntry(
                                        habit = habit,
                                        loggedCount = 0,
                                        targetCount = 1,
                                        outcome = DayHabitOutcome.MISSED
                                    )
                                )
                            }
                        }
                    }
                }

                HabitType.COUNTER -> {
                    val isScheduled = habit.isScheduledOn(date)
                    val habitRatio = logged.toFloat() / habit.targetCount.coerceAtLeast(1)
                    if (isScheduled) {
                        scheduledDailyCount++
                        ratioSum += habitRatio
                        if (logged >= habit.targetCount) completedDailyCount++
                        val outcome = when {
                            logged > habit.targetCount -> DayHabitOutcome.EXCEEDED
                            logged == habit.targetCount -> DayHabitOutcome.COMPLETED
                            logged > 0 -> DayHabitOutcome.PARTIAL
                            else -> DayHabitOutcome.MISSED
                        }
                        entries.add(
                            HeatmapDayHabitEntry(
                                habit = habit,
                                loggedCount = logged,
                                targetCount = habit.targetCount,
                                outcome = outcome
                            )
                        )
                    } else if (logged > 0) {
                        // Bonus completion on an unscheduled day
                        ratioSum += habitRatio
                        completedDailyCount++
                        entries.add(
                            HeatmapDayHabitEntry(
                                habit = habit,
                                loggedCount = logged,
                                targetCount = habit.targetCount,
                                outcome = if (logged > habit.targetCount) DayHabitOutcome.EXCEEDED else DayHabitOutcome.COMPLETED
                            )
                        )
                    }
                }

                HabitType.WEEKLY_COUNTER -> {
                    val habitCreatedWeek = SimpleDate.fromEpochDay(habit.createdAtEpochDay).startOfWeek()
                    val weeklySum = StreakCalculator.calculateWeeklySum(habit.id, weekStart, completionLookup)
                    val hasWeekStartedForHabit = weekStart >= habitCreatedWeek || weeklySum > 0
                    if (hasWeekStartedForHabit) {
                        val weeklyRatio = weeklySum.toFloat() / habit.targetCount.coerceAtLeast(1)
                        val weekEnd = weekStart.plusDays(6)
                        val isPastCompletedWeek = weekEnd < SimpleDate.today()
                        val includeInCell = weeklySum > 0 || isPastCompletedWeek || scopedHabits.size == 1
                        if (includeInCell) {
                            scheduledDailyCount++
                            ratioSum += weeklyRatio
                            if (weeklySum >= habit.targetCount) {
                                completedDailyCount++
                            }
                            val weeklyOutcome = when {
                                weeklySum > habit.targetCount -> DayHabitOutcome.EXCEEDED
                                weeklySum == habit.targetCount -> DayHabitOutcome.COMPLETED
                                weeklySum > 0 -> DayHabitOutcome.PARTIAL
                                else -> DayHabitOutcome.MISSED
                            }
                            entries.add(
                                HeatmapDayHabitEntry(
                                    habit = habit,
                                    loggedCount = weeklySum,
                                    targetCount = habit.targetCount,
                                    outcome = weeklyOutcome,
                                    dayLoggedCount = logged
                                )
                            )
                        }
                    }
                }

                HabitType.ABSTINENCE -> {
                    val daySlips = slipsByHabitAndDay[habit.id to date.epochDay].orEmpty()
                    val slipCount = daySlips.size
                    val isTracked = date.epochDay >= habit.createdAtEpochDay || slipCount > 0
                    if (isTracked && habit.isScheduledOn(date)) {
                        val (habitRatio, outcome) = StreakCalculator.evaluateAbstinenceDay(slipCount)
                        scheduledDailyCount++
                        ratioSum += habitRatio
                        if (slipCount == 0) completedDailyCount++
                        entries.add(
                            HeatmapDayHabitEntry(
                                habit = habit,
                                loggedCount = slipCount,
                                targetCount = 0,
                                outcome = outcome,
                                slipCount = slipCount,
                                slipNotes = daySlips.map { it.note.ifBlank { "Slip logged (${it.formattedTime})" } }
                            )
                        )
                    }
                }
            }
        }

        val combinedRatio = if (scheduledDailyCount == 0) {
            if (ratioSum > 0f) 1.25f else 0f
        } else {
            ratioSum / scheduledDailyCount.toFloat()
        }

        val hasAbstinenceOneSlip = entries.any { it.habit.isAbstinence && it.slipCount == 1 }
        val isAbstinenceAmber = hasAbstinenceOneSlip && (entries.size == 1 || entries.all { it.habit.isAbstinence })

        return HeatmapCell(
            date = date,
            scheduledCount = scheduledDailyCount,
            completedCount = completedDailyCount,
            ratio = combinedRatio,
            level = HeatmapLevel.fromRatio(combinedRatio),
            isFuture = false,
            entries = entries,
            isAbstinenceAmber = isAbstinenceAmber
        )
    }
}
