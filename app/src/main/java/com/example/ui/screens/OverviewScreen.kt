package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BinaryDayStatus
import com.example.data.model.BinaryFailureLog
import com.example.data.model.HabitItem
import com.example.data.model.HabitSlipLog
import com.example.data.model.HabitType
import com.example.data.model.MonthOverviewRow
import com.example.data.model.OverviewPeriod
import com.example.data.model.SimpleDate
import com.example.data.model.WeekCellStatus
import com.example.data.model.WeekOverviewRow
import com.example.data.model.YearOverviewRow
import com.example.ui.RitmoUiState
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.ExpressiveMorphShape
import com.example.ui.theme.ExpressiveShapeKind
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.RitmoTextStyles
import com.example.ui.theme.RobotoFlexFamily
import com.example.ui.theme.RobotoMonoFamily
import com.example.ui.theme.expressiveShape
import com.example.ui.theme.expressiveShapeKind

@Composable
fun OverviewScreen(
    state: RitmoUiState.Ready,
    onSelectPeriod: (OverviewPeriod) -> Unit,
    onShiftPeriod: (Int) -> Unit,
    onOpenHabitDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 148.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontFamily = RobotoFlexFamily,
                                    fontWeight = FontWeight.W100,
                                    fontSize = 36.sp,
                                    letterSpacing = (-0.5).sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            ) {
                                append("Your ")
                            }
                            withStyle(
                                SpanStyle(
                                    fontFamily = RobotoFlexFamily,
                                    fontWeight = FontWeight.W800,
                                    fontSize = 36.sp,
                                    letterSpacing = (-0.5).sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                append("Overview")
                            }
                        },
                        lineHeight = 40.sp
                    )
                    Text(
                        text = stringResource(R.string.overview_subtitle),
                        style = RitmoTextStyles.EditorialSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Borderless full-pill expressive segmented selector
            item {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("overview_period_selector")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OverviewPeriod.entries.forEach { period ->
                            val selected = state.overviewPeriod == period
                            val pillColor by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "period_pill_${period.name}"
                            )
                            val labelColor = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Surface(
                                onClick = { onSelectPeriod(period) },
                                shape = CircleShape,
                                color = pillColor,
                                contentColor = labelColor,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("overview_tab_${period.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 11.dp)
                                ) {
                                    Text(
                                        text = period.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { onShiftPeriod(-1) },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            ),
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("overview_prev_period")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous period"
                            )
                        }
                        AnimatedContent(
                            targetState = state.overviewPeriodLabel,
                            label = "overview_period_label"
                        ) { periodText ->
                            Text(
                                text = periodText,
                                style = RitmoTextStyles.MonoDate,
                                fontSize = 15.sp
                            )
                        }
                        IconButton(
                            onClick = { onShiftPeriod(+1) },
                            enabled = state.overviewCanGoNext,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                            ),
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("overview_next_period")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next period"
                            )
                        }
                    }
                }
            }

            if (state.activeHabits.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = "No active habits yet. Add habits on the Today tab to see your weekly, monthly, and yearly overview.",
                            style = RitmoTextStyles.EditorialCallout,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                when (state.overviewPeriod) {
                    OverviewPeriod.WEEK -> {
                        item(key = "overview_week") {
                            WeekGridCard(
                                weekDates = state.overviewWeekDates,
                                rows = state.weekOverviewRows,
                                onOpenHabitDetail = onOpenHabitDetail
                            )
                        }
                    }

                    OverviewPeriod.MONTH -> {
                        item(key = "overview_month") {
                            MonthGridCard(
                                today = state.today,
                                monthDates = state.overviewMonthDates,
                                rows = state.monthOverviewRows,
                                onOpenHabitDetail = onOpenHabitDetail
                            )
                        }
                    }

                    OverviewPeriod.YEAR -> {
                        items(state.yearOverviewRows, key = { "year_${it.habit.id}" }) { row ->
                            YearHabitSummaryCard(
                                row = row,
                                onClick = { onOpenHabitDetail(row.habit.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeekGridCard(
    weekDates: List<SimpleDate>,
    rows: List<WeekOverviewRow>,
    onOpenHabitDetail: (Long) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("overview_week_grid"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row: Habit | M T W T F S S | Goal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Habit",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1.9f)
                )
                weekDates.forEach { date ->
                    Text(
                        text = SimpleDate.weekdayLetter(date.dayOfWeekIndex),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(0.55f)
                    )
                }
                Text(
                    text = "Goal",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(0.95f)
                )
            }

            rows.forEach { row ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onOpenHabitDetail(row.habit.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1.9f)
                                .padding(end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(row.habit.category.expressiveShape())
                                    .background(row.habit.accent.color.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = row.habit.icon.icon,
                                    contentDescription = null,
                                    tint = row.habit.accent.color,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = row.habit.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        row.cells.forEach { cell ->
                            Box(
                                modifier = Modifier.weight(0.55f),
                                contentAlignment = Alignment.Center
                            ) {
                                when {
                                    cell.isFuture -> {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f))
                                        )
                                    }
                                    !cell.isScheduled -> {
                                        Text(
                                            text = "·",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                        )
                                    }
                                    row.habit.isAbstinence -> {
                                        when {
                                            !cell.isTracked -> {
                                                Text(
                                                    text = "·",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                                )
                                            }
                                            cell.slipCount == 0 && cell.isDone -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(ExpressiveShapes.Starburst12)
                                                        .background(MaterialTheme.colorScheme.primary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "Clean day",
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            cell.slipCount == 1 -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(AccentAmber),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "1",
                                                        style = RitmoTextStyles.MonoBadge,
                                                        fontSize = 10.sp,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                            else -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(AccentTerracotta),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = cell.slipCount.toString(),
                                                        style = RitmoTextStyles.MonoBadge,
                                                        fontSize = 10.sp,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    row.habit.isBinary -> {
                                        when (cell.binaryStatus) {
                                            BinaryDayStatus.COMPLETED -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(ExpressiveShapes.Starburst12)
                                                        .background(MaterialTheme.colorScheme.primary),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "Completed",
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                            BinaryDayStatus.FAILED -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(22.dp)
                                                        .clip(CircleShape)
                                                        .background(AccentTerracotta),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Failed off-plan",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                            BinaryDayStatus.SKIPPED -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.SkipNext,
                                                        contentDescription = "Skipped",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                            BinaryDayStatus.UNLOGGED -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .clip(CircleShape)
                                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                                )
                                            }
                                        }
                                    }
                                    row.habit.isWeeklyCounter -> {
                                        when {
                                            cell.count > 0 -> {
                                                val badgeColor = if (row.weeklyGoalReached) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.secondaryContainer
                                                }
                                                val textColor = if (row.weeklyGoalReached) {
                                                    MaterialTheme.colorScheme.onPrimary
                                                } else {
                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(23.dp)
                                                        .clip(
                                                            if (row.weeklyGoalReached) ExpressiveShapes.Starburst12 else CircleShape
                                                        )
                                                        .background(badgeColor),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = cell.count.toString(),
                                                        style = RitmoTextStyles.MonoBadge,
                                                        fontSize = 10.sp,
                                                        color = textColor
                                                    )
                                                }
                                            }
                                            row.weeklyGoalReached -> {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(ExpressiveShapes.Starburst12)
                                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Check,
                                                        contentDescription = "Week goal met",
                                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                }
                                            }
                                            else -> {
                                                Text(
                                                    text = "·",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        val badgeColor = when {
                                            cell.isDone -> MaterialTheme.colorScheme.primary
                                            cell.count > 0 -> MaterialTheme.colorScheme.secondaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                        }
                                        val textColor = when {
                                            cell.isDone -> MaterialTheme.colorScheme.onPrimary
                                            cell.count > 0 -> MaterialTheme.colorScheme.onSecondaryContainer
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(23.dp)
                                                .clip(
                                                    if (cell.isDone) ExpressiveShapes.Starburst12 else CircleShape
                                                )
                                                .background(badgeColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (cell.count > 0) cell.count.toString() else "0",
                                                style = RitmoTextStyles.MonoBadge,
                                                fontSize = 10.sp,
                                                color = textColor
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Weekly status pill / big checkmark badge
                        Box(
                            modifier = Modifier.weight(0.95f),
                            contentAlignment = Alignment.Center
                        ) {
                            val statusLabel = when (row.habit.type) {
                                HabitType.WEEKLY_COUNTER -> "${row.weeklySum}/${row.habit.targetCount}"
                                HabitType.BINARY, HabitType.COUNTER, HabitType.ABSTINENCE ->
                                    "${row.scheduledDaysCompleted}/${row.scheduledDaysTotal}"
                            }
                            if (row.weeklyGoalReached) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(ExpressiveShapes.Starburst12)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Weekly goal completed",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = statusLabel,
                                            style = RitmoTextStyles.MonoBadge,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            } else if (row.habit.isWeeklyCounter || (row.habit.isBinary && row.scheduledDaysTotal > 0)) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${row.weeklyProgressPercent}%",
                                            style = RitmoTextStyles.MonoBadge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (row.weeklyProgressPercent > 0) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Text(
                                            text = statusLabel,
                                            style = RitmoTextStyles.MonoBadge,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Text(
                                        text = statusLabel,
                                        style = RitmoTextStyles.MonoBadge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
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

private data class MonthMatrixNoteEntry(
    val habit: HabitItem,
    val date: SimpleDate,
    val badgeLabel: String,
    val noteLines: List<String>,
    val isWarningAmber: Boolean
)

@Composable
private fun MonthGridCard(
    today: SimpleDate,
    monthDates: List<SimpleDate>,
    rows: List<MonthOverviewRow>,
    onOpenHabitDetail: (Long) -> Unit
) {
    val sharedScrollState = rememberScrollState()
    val density = LocalDensity.current
    var timelineViewportWidthPx by remember { mutableIntStateOf(0) }
    var lastAutoScrolledMonthEpoch by remember { mutableStateOf<Long?>(null) }

    var selectedDayKey by remember(monthDates.firstOrNull()?.epochDay) {
        mutableStateOf<Pair<Long, Long>?>(null)
    }
    var showAllMonthNotes by remember(monthDates.firstOrNull()?.epochDay) {
        mutableStateOf(false)
    }

    val dayCellSize = 28.dp
    val dayCellSpacing = 4.dp

    LaunchedEffect(
        monthDates.firstOrNull()?.epochDay,
        timelineViewportWidthPx,
        sharedScrollState.maxValue
    ) {
        val firstEpoch = monthDates.firstOrNull()?.epochDay ?: return@LaunchedEffect
        if (lastAutoScrolledMonthEpoch == firstEpoch) return@LaunchedEffect
        if (timelineViewportWidthPx <= 0) return@LaunchedEffect

        val todayIndex = monthDates.indexOfFirst { it == today }
        if (todayIndex >= 0 && sharedScrollState.maxValue > 0) {
            val stridePx = with(density) { (dayCellSize + dayCellSpacing).toPx() }
            val trailingPadPx = with(density) { 8.dp.toPx() }
            val targetOffset = ((todayIndex + 1) * stridePx - timelineViewportWidthPx + trailingPadPx)
                .toInt()
                .coerceIn(0, sharedScrollState.maxValue)
            sharedScrollState.scrollTo(targetOffset)
            lastAutoScrolledMonthEpoch = firstEpoch
        } else if (todayIndex < 0) {
            sharedScrollState.scrollTo(0)
            lastAutoScrolledMonthEpoch = firstEpoch
        } else if (sharedScrollState.maxValue == 0) {
            lastAutoScrolledMonthEpoch = firstEpoch
        }
    }

    val monthNotes = remember(rows) {
        buildList {
            rows.forEach { row ->
                row.cells.forEach { cell ->
                    when {
                        row.habit.isBinary && cell.binaryStatus == BinaryDayStatus.FAILED -> {
                            add(
                                MonthMatrixNoteEntry(
                                    habit = row.habit,
                                    date = cell.date,
                                    badgeLabel = "OFF-PLAN",
                                    noteLines = listOf(cell.note.ifBlank { "Marked off-plan" }),
                                    isWarningAmber = false
                                )
                            )
                        }
                        row.habit.isAbstinence && cell.slipCount > 0 -> {
                            add(
                                MonthMatrixNoteEntry(
                                    habit = row.habit,
                                    date = cell.date,
                                    badgeLabel = if (cell.slipCount == 1) "1 SLIP" else "${cell.slipCount} SLIPS",
                                    noteLines = cell.slipNotes.ifEmpty { listOf("Slip logged") },
                                    isWarningAmber = cell.slipCount == 1
                                )
                            )
                        }
                    }
                }
            }
        }.sortedByDescending { it.date.epochDay }
    }

    val selectedCellNote = remember(selectedDayKey, monthNotes) {
        val key = selectedDayKey ?: return@remember null
        monthNotes.firstOrNull { it.habit.id == key.first && it.date.epochDay == key.second }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("overview_month_grid"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row: Habit | 01 02 03 ... 30/31 (scrollable) | Goal
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Habit",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.width(104.dp)
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .onSizeChanged { timelineViewportWidthPx = it.width }
                        .horizontalScroll(sharedScrollState)
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(dayCellSpacing),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    monthDates.forEach { date ->
                        val isToday = date == today
                        Box(
                            modifier = Modifier.width(dayCellSize),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = date.dayOfMonth.toString().padStart(2, '0'),
                                style = RitmoTextStyles.MonoBadge,
                                fontSize = 10.sp,
                                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isToday) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }

                Text(
                    text = "Goal",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(58.dp)
                )
            }

            rows.forEach { row ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left pinned column: icon + habit name
                        Row(
                            modifier = Modifier
                                .width(102.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .clickable { onOpenHabitDetail(row.habit.id) }
                                .padding(end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(row.habit.category.expressiveShape())
                                    .background(row.habit.accent.color.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = row.habit.icon.icon,
                                    contentDescription = null,
                                    tint = row.habit.accent.color,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = row.habit.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Center synchronized scrollable month timeline (days 01..28/30/31)
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(sharedScrollState)
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(dayCellSpacing),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row.cells.forEach { cell ->
                                val isInspectableNote = (row.habit.isBinary && cell.binaryStatus == BinaryDayStatus.FAILED) ||
                                    (row.habit.isAbstinence && cell.slipCount > 0)
                                val isSelectedCell = selectedDayKey == (row.habit.id to cell.date.epochDay)

                                MonthMatrixDayCell(
                                    habit = row.habit,
                                    cell = cell,
                                    cellSize = dayCellSize,
                                    isSelected = isSelectedCell,
                                    onClick = if (isInspectableNote) {
                                        {
                                            val key = row.habit.id to cell.date.epochDay
                                            selectedDayKey = if (selectedDayKey == key) null else key
                                            showAllMonthNotes = false
                                        }
                                    } else null
                                )
                            }
                        }

                        // Right pinned column: Goal summary badge
                        Box(
                            modifier = Modifier
                                .width(58.dp)
                                .clickable { onOpenHabitDetail(row.habit.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            val fractionLabel = "${row.completedPeriodsCount}/${row.totalPeriodsCount}"
                            val goalMet = row.completionPercent >= 100 && row.totalPeriodsCount > 0
                            if (goalMet) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(ExpressiveShapes.Starburst12)
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Monthly goal completed",
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = fractionLabel,
                                            style = RitmoTextStyles.MonoBadge,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${row.completionPercent}%",
                                            style = RitmoTextStyles.MonoBadge,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (row.completionPercent > 0) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Text(
                                            text = fractionLabel,
                                            style = RitmoTextStyles.MonoBadge,
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Selected failed/slip day note inspector
            AnimatedVisibility(
                visible = selectedCellNote != null,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(180)),
                exit = shrinkVertically() + fadeOut(tween(140))
            ) {
                selectedCellNote?.let { item ->
                    val badgeColor = if (item.isWarningAmber) AccentAmber else AccentTerracotta
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("month_selected_note_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = badgeColor
                                    ) {
                                        Text(
                                            text = item.badgeLabel,
                                            style = RitmoTextStyles.MonoBadge,
                                            fontSize = 9.5.sp,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = "${item.habit.name} · ${item.date.formatShort()}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { selectedDayKey = null },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss note",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            item.noteLines.forEach { line ->
                                Text(
                                    text = "• $line",
                                    style = RitmoTextStyles.EditorialSubtitle,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Compact notes chip below the matrix when off-plan / slip notes exist
            if (monthNotes.isNotEmpty()) {
                val chevronAngle by animateFloatAsState(
                    targetValue = if (showAllMonthNotes) 180f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "month_notes_chip_chevron"
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                showAllMonthNotes = !showAllMonthNotes
                                if (showAllMonthNotes) selectedDayKey = null
                            }
                            .testTag("month_notes_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notes,
                                contentDescription = null,
                                tint = AccentTerracotta,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Logged notes (${monthNotes.size}) · Tap ✕ days",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (showAllMonthNotes) "Hide notes" else "Show notes",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(17.dp)
                                    .rotate(chevronAngle)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = showAllMonthNotes,
                        enter = expandVertically(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(180)),
                        exit = shrinkVertically() + fadeOut(tween(140))
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            monthNotes.take(12).forEach { entry ->
                                val badgeColor = if (entry.isWarningAmber) AccentAmber else AccentTerracotta
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.habit.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = entry.noteLines.joinToString(" · "),
                                                style = RitmoTextStyles.EditorialSubtitle,
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${entry.date.formatShort()} · ${entry.badgeLabel}",
                                            style = RitmoTextStyles.MonoBadge,
                                            fontSize = 10.sp,
                                            color = badgeColor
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
}

@Composable
private fun MonthMatrixDayCell(
    habit: HabitItem,
    cell: WeekCellStatus,
    cellSize: androidx.compose.ui.unit.Dp,
    isSelected: Boolean,
    onClick: (() -> Unit)?
) {
    Box(
        modifier = Modifier
            .size(cellSize)
            .clip(CircleShape)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = CircleShape
                    )
                } else {
                    Modifier
                }
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        when {
            cell.isFuture || !cell.isScheduled -> {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f))
                )
            }

            habit.isAbstinence -> {
                when {
                    !cell.isTracked -> {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.45f))
                        )
                    }
                    cell.slipCount == 0 && cell.isDone -> {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(ExpressiveShapes.Starburst12)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Clean day",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (cell.slipCount == 1) AccentAmber else AccentTerracotta),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "${cell.slipCount} slip(s)",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            habit.isBinary -> {
                when (cell.binaryStatus) {
                    BinaryDayStatus.COMPLETED -> {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(ExpressiveShapes.Starburst12)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Completed",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    BinaryDayStatus.FAILED -> {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(AccentTerracotta),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Failed off-plan",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    BinaryDayStatus.SKIPPED -> {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Skipped",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                    BinaryDayStatus.UNLOGGED -> {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        )
                    }
                }
            }

            habit.isWeeklyCounter -> {
                when {
                    cell.count > 0 -> {
                        val badgeColor = if (cell.weekGoalMet) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        }
                        val textColor = if (cell.weekGoalMet) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        }
                        Box(
                            modifier = Modifier
                                .size(23.dp)
                                .clip(if (cell.weekGoalMet) ExpressiveShapes.Starburst12 else CircleShape)
                                .background(badgeColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.count.toString(),
                                style = RitmoTextStyles.MonoBadge,
                                fontSize = 10.sp,
                                color = textColor
                            )
                        }
                    }
                    cell.weekGoalMet -> {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(ExpressiveShapes.Starburst12)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Week goal met",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f))
                        )
                    }
                }
            }

            else -> {
                when {
                    cell.isDone -> {
                        Box(
                            modifier = Modifier
                                .size(23.dp)
                                .clip(ExpressiveShapes.Starburst12)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.count.toString(),
                                style = RitmoTextStyles.MonoBadge,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    cell.count > 0 -> {
                        Box(
                            modifier = Modifier
                                .size(23.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cell.count.toString(),
                                style = RitmoTextStyles.MonoBadge,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YearHabitSummaryCard(
    row: YearOverviewRow,
    onClick: () -> Unit
) {
    val accentColor = row.habit.accent.color

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(
                                ExpressiveMorphShape(
                                    from = row.habit.category.expressiveShapeKind(),
                                    to = ExpressiveShapeKind.STARBURST_12,
                                    morphFraction = if (row.consistencyPercent >= 100) 1f else 0f
                                )
                            )
                            .background(accentColor.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = row.habit.icon.icon,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = row.habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = row.habit.targetDescription(),
                            style = RitmoTextStyles.EditorialSubtitle,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (row.habit.isWeeklyCounter && row.consistencyPercent >= 100) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(ExpressiveShapes.Starburst12)
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Weekly goal completed",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontFamily = RobotoMonoFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 22.sp,
                                        fontFeatureSettings = "tnum",
                                        color = accentColor
                                    )
                                ) {
                                    append("${row.consistencyPercent}")
                                }
                                withStyle(
                                    SpanStyle(
                                        fontFamily = RobotoMonoFamily,
                                        fontWeight = FontWeight.Light,
                                        fontSize = 18.sp,
                                        fontFeatureSettings = "tnum",
                                        color = accentColor.copy(alpha = 0.85f)
                                    )
                                ) {
                                    append("%")
                                }
                            },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                YearStatPill(
                    label = when (row.habit.type) {
                        HabitType.WEEKLY_COUNTER -> "Weeks met"
                        HabitType.ABSTINENCE -> "Clean days"
                        HabitType.BINARY -> "On-plan"
                        else -> "Completions"
                    },
                    value = row.totalCompletions.toString().padStart(2, '0'),
                    modifier = Modifier.weight(1f)
                )
                YearStatPill(
                    label = when (row.habit.type) {
                        HabitType.ABSTINENCE -> "Total slips"
                        HabitType.COUNTER, HabitType.WEEKLY_COUNTER -> row.habit.unitLabel.ifBlank { "Units" }
                        HabitType.BINARY -> "Failed"
                    },
                    value = when (row.habit.type) {
                        HabitType.ABSTINENCE -> row.totalSlipsCount.toString().padStart(2, '0')
                        HabitType.BINARY -> row.failedCount.toString().padStart(2, '0')
                        else -> row.totalUnitsLogged.toString().padStart(2, '0')
                    },
                    modifier = Modifier.weight(1f)
                )
                YearStatPill(
                    label = if (row.habit.isAbstinence) "Longest clean" else "Best streak",
                    value = if (row.habit.isWeeklyCounter) "${row.bestStreak.toString().padStart(2, '0')}W" else "${row.bestStreak.toString().padStart(2, '0')}D",
                    showFire = row.bestStreak > 0,
                    modifier = Modifier.weight(1f)
                )
            }
            if (row.habit.isAbstinence) {
                Spacer(modifier = Modifier.height(12.dp))
                ExpandableSlipNotesLog(slips = row.recentSlipLogs)
            } else if (row.habit.isBinary) {
                Spacer(modifier = Modifier.height(12.dp))
                ExpandableBinaryFailureNotesLog(
                    failures = row.recentFailureLogs,
                    failedCount = row.failedCount
                )
            }
        }
    }
}

@Composable
private fun ExpandableSlipNotesLog(slips: List<HabitSlipLog>) {
    var expanded by remember { mutableStateOf(false) }
    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "slip_notes_chevron"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .clickable(enabled = slips.isNotEmpty()) { expanded = !expanded }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (slips.isEmpty()) {
                        "0 slips logged — spotless streak!"
                    } else {
                        "Recent slip notes (${slips.size})"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (slips.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (expanded) "Hide slip notes" else "Show slip notes",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(chevronAngle)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded && slips.isNotEmpty(),
            enter = expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(180)),
            exit = shrinkVertically() + fadeOut(tween(140))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                slips.forEach { slip ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = slip.note.ifBlank { "Slip logged" },
                                style = RitmoTextStyles.EditorialSubtitle,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${slip.date.formatShort()} · ${slip.formattedTime}",
                                style = RitmoTextStyles.MonoBadge,
                                color = AccentTerracotta
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandableBinaryFailureNotesLog(
    failures: List<BinaryFailureLog>,
    failedCount: Int
) {
    var expanded by remember { mutableStateOf(false) }
    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "binary_failure_notes_chevron"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .clickable(enabled = failures.isNotEmpty()) { expanded = !expanded }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when {
                        failures.isNotEmpty() -> "Recent off-plan notes (${failures.size})"
                        failedCount > 0 -> "$failedCount off-plan day${if (failedCount == 1) "" else "s"} (no notes)"
                        else -> "0 off-plan days — on-plan!"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (failures.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = if (expanded) "Hide off-plan notes" else "Show off-plan notes",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(18.dp)
                            .rotate(chevronAngle)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = expanded && failures.isNotEmpty(),
            enter = expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(180)),
            exit = shrinkVertically() + fadeOut(tween(140))
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                failures.forEach { failure ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = failure.note.ifBlank { "Off-plan" },
                                style = RitmoTextStyles.EditorialSubtitle,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = failure.date.formatShort(),
                                style = RitmoTextStyles.MonoBadge,
                                color = AccentTerracotta
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearStatPill(
    label: String,
    value: String,
    showFire: Boolean = false,
    modifier: Modifier = Modifier
) {
    val numericPrefix = value.takeWhile { it.isDigit() }
    val suffix = value.drop(numericPrefix.length)

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showFire) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(ExpressiveShapes.Starburst12)
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = buildAnnotatedString {
                        if (numericPrefix.isNotEmpty() && suffix.isNotEmpty()) {
                            withStyle(
                                SpanStyle(
                                    fontFamily = RobotoMonoFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    fontFeatureSettings = "tnum",
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                append(numericPrefix)
                            }
                            withStyle(
                                SpanStyle(
                                    fontFamily = RobotoMonoFamily,
                                    fontWeight = FontWeight.Light,
                                    fontSize = 18.sp,
                                    fontFeatureSettings = "tnum",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                append(suffix)
                            }
                        } else {
                            withStyle(
                                SpanStyle(
                                    fontFamily = RobotoMonoFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 22.sp,
                                    fontFeatureSettings = "tnum",
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                append(value)
                            }
                        }
                    }
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
