package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.HabitCompletionEntity
import com.example.data.model.BinaryDayStatus
import com.example.data.model.HabitItem
import com.example.data.model.HabitSlipLog
import com.example.data.model.SimpleDate
import com.example.ui.HabitDetailUiState
import com.example.ui.components.AbstinenceSlipSheet
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.RitmoTextStyles
import com.example.ui.theme.RobotoMonoFamily
import com.example.ui.theme.expressiveShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
    detailState: HabitDetailUiState?,
    onBack: () -> Unit,
    onToggleDay: (HabitItem, Long) -> Unit,
    onLogSlip: (HabitItem, Long, String) -> Unit = { _, _, _ -> },
    onDeleteSlip: (Long) -> Unit = {},
    onEditHabit: (HabitItem) -> Unit,
    onArchiveToggle: (Long, Boolean) -> Unit,
    onDeleteHabit: (Long) -> Unit
) {
    BackHandler(onBack = onBack)

    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedSlipDay by remember { mutableStateOf<SimpleDate?>(null) }
    val today = remember { SimpleDate.today() }
    var displayedMonthStart by remember { mutableStateOf(SimpleDate(today.year, today.month, 1)) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(detailState?.habit?.name ?: "Details", maxLines = 1) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    if (detailState != null) {
                        IconButton(
                            onClick = { onEditHabit(detailState.habit) },
                            modifier = Modifier.testTag("detail_edit_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.edit_habit))
                        }
                        IconButton(
                            onClick = { onArchiveToggle(detailState.habit.id, !detailState.habit.isArchived) }
                        ) {
                            Icon(
                                imageVector = if (detailState.habit.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                contentDescription = stringResource(R.string.archive)
                            )
                        }
                        IconButton(
                            onClick = { showDeleteDialog = true },
                            modifier = Modifier.testTag("detail_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.delete),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (detailState == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Habit not found", style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }

        val habit = detailState.habit
        val accent = MaterialTheme.colorScheme.primary
        val unitSuffix = if (habit.isWeeklyCounter) "w" else "d"

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(habit.category.expressiveShape())
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = habit.icon.icon,
                                    contentDescription = habit.name,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                val categoryPrefix = habit.category?.let { "${it.label} · " }.orEmpty()
                                Text(
                                    text = "$categoryPrefix${habit.type.label} · ${habit.targetDescription()}",
                                    style = RitmoTextStyles.EditorialCategory,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${habit.scheduleSummary()} · ${habit.timeOfDay.label}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                if (habit.cue.isNotBlank()) {
                                    Text(
                                        text = habit.cue,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DetailMetricTile(
                            value = "${detailState.currentStreak.toString().padStart(2, '0')}${unitSuffix.uppercase()}",
                            label = "Current streak",
                            highlight = accent,
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricTile(
                            value = "${detailState.bestStreak.toString().padStart(2, '0')}${unitSuffix.uppercase()}",
                            label = "Best streak",
                            highlight = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        DetailMetricTile(
                            value = "${detailState.completionRate30Days}%",
                            label = "Last 30 days",
                            highlight = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    val slipsByDay = remember(detailState.slips) {
                        detailState.slips.groupBy { it.epochDay }
                    }
                    MonthlyCalendarCard(
                        habit = habit,
                        today = today,
                        monthStart = displayedMonthStart,
                        completionsByDay = detailState.completionsByDay.mapValues { it.value.completedCount },
                        binaryStatusByDay = if (habit.isBinary) {
                            detailState.completionsByDay.mapValues {
                                BinaryDayStatus.fromEntity(it.value, habit.targetCount)
                            }
                        } else {
                            emptyMap()
                        },
                        slipsByDay = slipsByDay,
                        onPreviousMonth = { displayedMonthStart = displayedMonthStart.plusMonths(-1) },
                        onNextMonth = {
                            val next = displayedMonthStart.plusMonths(1)
                            if (next.year < today.year || (next.year == today.year && next.month <= today.month)) {
                                displayedMonthStart = next
                            }
                        },
                        onDayClick = { day ->
                            if (habit.isAbstinence) {
                                selectedSlipDay = day
                            } else {
                                onToggleDay(habit, day.epochDay)
                            }
                        }
                    )
                }

                if (habit.isAbstinence) {
                    if (detailState.slips.isNotEmpty()) {
                        item {
                            Text(
                                text = "Slip history (${detailState.slips.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        detailState.slips.take(20).forEach { slip ->
                            item(key = "detail_slip_${slip.id}") {
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${slip.date.formatHeader()} · ${slip.formattedTime}",
                                                style = RitmoTextStyles.MonoLabel,
                                                color = AccentTerracotta
                                            )
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = slip.note.ifBlank { "Slip logged" },
                                                style = RitmoTextStyles.EditorialSubtitle
                                            )
                                        }
                                        IconButton(onClick = { onDeleteSlip(slip.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove slip",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val recentNotes = detailState.completionsByDay.values
                        .filter { it.note.isNotBlank() }
                        .sortedByDescending { it.epochDay }
                        .take(5)

                    if (recentNotes.isNotEmpty()) {
                        item {
                            Text(
                                text = "Recent notes",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        recentNotes.forEach { entry ->
                            item(key = "note_${entry.epochDay}") {
                                val isFailedEntry = habit.isBinary &&
                                    BinaryDayStatus.fromEntity(entry, habit.targetCount) == BinaryDayStatus.FAILED
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = SimpleDate.fromEpochDay(entry.epochDay).formatHeader(),
                                                style = RitmoTextStyles.MonoLabel,
                                                color = if (isFailedEntry) AccentTerracotta else accent
                                            )
                                            if (isFailedEntry) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = AccentTerracotta.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = "OFF-PLAN",
                                                        style = RitmoTextStyles.MonoBadge,
                                                        fontSize = 10.sp,
                                                        color = AccentTerracotta,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = entry.note,
                                            style = RitmoTextStyles.EditorialSubtitle
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val slipDay = selectedSlipDay
    if (slipDay != null && detailState != null && detailState.habit.isAbstinence) {
        val slipsForChosenDay = detailState.slips.filter { it.epochDay == slipDay.epochDay }
        AbstinenceSlipSheet(
            habit = detailState.habit,
            selectedDate = slipDay,
            currentStreak = detailState.currentStreak,
            slipsForDay = slipsForChosenDay,
            suggestedNotes = detailState.suggestedSlipNotes,
            onLogSlip = { note -> onLogSlip(detailState.habit, slipDay.epochDay, note) },
            onDeleteSlip = onDeleteSlip,
            onDismiss = { selectedSlipDay = null }
        )
    }

    if (showDeleteDialog && detailState != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text(stringResource(R.string.delete_habit_title)) },
            text = { Text("\"${detailState.habit.name}\": ${stringResource(R.string.delete_habit_message)}") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteHabit(detailState.habit.id)
                        onBack()
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }, shape = CircleShape) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailMetricTile(
    value: String,
    label: String,
    highlight: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(ExpressiveShapes.Starburst12)
                    .background(highlight.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = highlight,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = RitmoTextStyles.MonoMetric,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MonthlyCalendarCard(
    habit: HabitItem,
    today: SimpleDate,
    monthStart: SimpleDate,
    completionsByDay: Map<Long, Int>,
    binaryStatusByDay: Map<Long, BinaryDayStatus> = emptyMap(),
    slipsByDay: Map<Long, List<HabitSlipLog>> = emptyMap(),
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDayClick: (SimpleDate) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val daysInMonth = SimpleDate.daysInMonth(monthStart.year, monthStart.month)
    val leadingBlanks = monthStart.dayOfWeekIndex
    val isCurrentMonth = monthStart.year == today.year && monthStart.month == today.month

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    text = monthStart.formatMonthYear(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onNextMonth, enabled = !isCurrentMonth) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                (0..6).forEach { idx ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = SimpleDate.weekdayLetter(idx),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val totalCells = leadingBlanks + daysInMonth
            val rows = (totalCells + 6) / 7
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (c in 0..6) {
                            val cellIdx = r * 7 + c
                            val dayNum = cellIdx - leadingBlanks + 1
                            if (dayNum < 1 || dayNum > daysInMonth) {
                                Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                            } else {
                                val dayDate = SimpleDate(monthStart.year, monthStart.month, dayNum)
                                val count = completionsByDay[dayDate.epochDay] ?: 0
                                val binaryStatus = if (habit.isBinary) {
                                    binaryStatusByDay[dayDate.epochDay] ?: BinaryDayStatus.UNLOGGED
                                } else {
                                    BinaryDayStatus.UNLOGGED
                                }
                                val isBinaryFailed = habit.isBinary && binaryStatus == BinaryDayStatus.FAILED
                                val isBinarySkipped = habit.isBinary && binaryStatus == BinaryDayStatus.SKIPPED
                                val daySlipsCount = slipsByDay[dayDate.epochDay]?.size ?: 0
                                val isFuture = dayDate > today
                                val isToday = dayDate == today
                                val isTrackedAbstinence = habit.isAbstinence &&
                                    !isFuture &&
                                    habit.isScheduledOn(dayDate) &&
                                    (dayDate.epochDay >= habit.createdAtEpochDay || daySlipsCount > 0)

                                val weekStart = dayDate.startOfWeek()
                                val weekSum = if (habit.isWeeklyCounter) {
                                    (0..6).sumOf { offset ->
                                        completionsByDay[weekStart.epochDay + offset] ?: 0
                                    }
                                } else {
                                    0
                                }
                                val weekMet = habit.isWeeklyCounter && weekSum >= habit.targetCount
                                val weekPartial = habit.isWeeklyCounter && weekSum > 0 && weekSum < habit.targetCount
                                val isDone = when {
                                    habit.isBinary -> binaryStatus == BinaryDayStatus.COMPLETED
                                    habit.isAbstinence -> isTrackedAbstinence && daySlipsCount == 0
                                    habit.isWeeklyCounter -> weekMet
                                    else -> count >= habit.targetCount
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isBinaryFailed -> AccentTerracotta
                                                isBinarySkipped -> MaterialTheme.colorScheme.surfaceContainerHighest
                                                habit.isAbstinence && daySlipsCount >= 2 -> AccentTerracotta
                                                habit.isAbstinence && daySlipsCount == 1 -> AccentAmber
                                                habit.isAbstinence && isDone -> accent
                                                habit.isWeeklyCounter && weekMet && count > 0 -> accent
                                                habit.isWeeklyCounter && weekMet -> accent.copy(alpha = 0.72f)
                                                habit.isWeeklyCounter && weekPartial && count > 0 -> accent.copy(alpha = 0.36f)
                                                habit.isWeeklyCounter && weekPartial -> accent.copy(alpha = 0.16f)
                                                isDone -> accent
                                                count > 0 -> accent.copy(alpha = 0.28f)
                                                isToday -> MaterialTheme.colorScheme.primaryContainer
                                                else -> MaterialTheme.colorScheme.surfaceContainer
                                            }
                                        )
                                        .clickable(enabled = !isFuture) { onDayClick(dayDate) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum.toString(),
                                        style = RitmoTextStyles.MonoLabel,
                                        fontWeight = if (isDone || isToday || daySlipsCount > 0 || isBinaryFailed) FontWeight.Bold else FontWeight.Medium,
                                        color = when {
                                            isDone || daySlipsCount > 0 || isBinaryFailed -> onAccent
                                            isBinarySkipped -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                            isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                                            isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (habit.isAbstinence) {
                    "Tap Today or any previous day to log or review slips."
                } else {
                    "Tap Today or any previous day to log or toggle."
                },
                style = RitmoTextStyles.EditorialSubtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
