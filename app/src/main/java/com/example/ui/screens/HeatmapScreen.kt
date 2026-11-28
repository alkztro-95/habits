package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DayHabitOutcome
import com.example.data.model.HabitType
import com.example.data.model.HeatmapCell
import com.example.data.model.HeatmapDayHabitEntry
import com.example.data.model.HeatmapLevel
import com.example.data.model.SimpleDate
import com.example.data.model.WeekDaySummary
import com.example.ui.RitmoUiState
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.ExpressiveMorphShape
import com.example.ui.theme.ExpressiveShapeKind
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.HeatmapPopLevel1Mint
import com.example.ui.theme.HeatmapPopLevel2Lime
import com.example.ui.theme.HeatmapPopLevel3Emerald
import com.example.ui.theme.HeatmapPopLevel4Violet
import com.example.ui.theme.HeatmapSlipAmber
import com.example.ui.theme.RitmoTextStyles
import com.example.ui.theme.RobotoFlexFamily
import com.example.ui.theme.RobotoMonoFamily
import com.example.ui.theme.expressiveShape
import com.example.ui.theme.expressiveShapeKind
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun HeatmapScreen(
    state: RitmoUiState.Ready,
    onSelectHabitFilter: (Long?) -> Unit,
    onShiftYear: (Int) -> Unit,
    onOpenHabitDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val stats = state.stats
    var selectedEpochDay by remember { mutableStateOf<Long?>(null) }

    val selectedCell = remember(stats.heatmapCells, selectedEpochDay) {
        selectedEpochDay?.let { epoch ->
            stats.heatmapCells.firstOrNull { it.date.epochDay == epoch && !it.isFuture }
        }
    }

    val selectedHabitName = remember(state.activeHabits, state.selectedHeatmapHabitId) {
        state.selectedHeatmapHabitId?.let { id ->
            state.activeHabits.firstOrNull { it.habit.id == id }?.habit?.name
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 124.dp),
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
                                append("Habit ")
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
                                append("Heatmap")
                            }
                        },
                        lineHeight = 40.sp
                    )
                    Text(
                        text = stringResource(R.string.heatmap_subtitle),
                        style = RitmoTextStyles.EditorialSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Borderless full-pill habit filter row
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("heatmap_habit_filter_row")
                ) {
                    item(key = "filter_all") {
                        val isAllSelected = state.selectedHeatmapHabitId == null
                        FilterChip(
                            selected = isAllSelected,
                            onClick = { onSelectHabitFilter(null) },
                            label = { Text("All Habits Combined") },
                            leadingIcon = if (isAllSelected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            shape = CircleShape,
                            border = null,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("heatmap_filter_all")
                        )
                    }

                    items(state.activeHabits, key = { "filter_${it.habit.id}" }) { status ->
                        val isSelected = state.selectedHeatmapHabitId == status.habit.id
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectHabitFilter(status.habit.id) },
                            label = {
                                Text(
                                    text = status.habit.name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = status.habit.icon.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            shape = CircleShape,
                            border = null,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("heatmap_filter_${status.habit.id}")
                        )
                    }
                }
            }

            // GitHub-inspired contribution heatmap card + expandable day summary card below
            item {
                val isAbstinenceScope = remember(state.activeHabits, state.selectedHeatmapHabitId) {
                    state.selectedHeatmapHabitId?.let { id ->
                        state.activeHabits.firstOrNull { it.habit.id == id }?.habit?.isAbstinence == true
                    } ?: false
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ContributionHeatmapCard(
                        year = stats.heatmapYear,
                        canGoNextYear = stats.heatmapCanGoNextYear,
                        today = state.today,
                        cells = stats.heatmapCells,
                        selectedDate = selectedCell?.date,
                        filterScopeLabel = selectedHabitName ?: "All Habits Combined",
                        isAbstinenceScope = isAbstinenceScope,
                        onShiftYear = { delta ->
                            selectedEpochDay = null
                            onShiftYear(delta)
                        },
                        onSelectCell = { cell ->
                            selectedEpochDay = if (selectedEpochDay == cell.date.epochDay) {
                                null
                            } else {
                                cell.date.epochDay
                            }
                        }
                    )

                    AnimatedVisibility(
                        visible = selectedCell != null,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        selectedCell?.let { cell ->
                            HeatmapDayDetailCard(
                                cell = cell,
                                scopeTitle = selectedHabitName ?: "All Habits Combined",
                                onDismiss = { selectedEpochDay = null },
                                onOpenHabitDetail = onOpenHabitDetail
                            )
                        }
                    }

                    if (selectedCell == null && state.activeHabits.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Tap any day square above to inspect completed, partial, or exceeded habits.",
                                    style = RitmoTextStyles.EditorialSubtitle,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiBentoCard(
                            icon = Icons.Rounded.LocalFireDepartment,
                            iconTint = MaterialTheme.colorScheme.secondary,
                            badgeShape = ExpressiveShapes.Starburst12,
                            value = "${stats.longestStreakOverall.toString().padStart(2, '0')}D",
                            label = "Best streak",
                            modifier = Modifier.weight(1f)
                        )
                        KpiBentoCard(
                            icon = Icons.Rounded.AutoGraph,
                            iconTint = MaterialTheme.colorScheme.primary,
                            badgeShape = ExpressiveShapes.Hexagon,
                            value = "${stats.weeklyCompletionPercent}%",
                            label = "This week",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        KpiBentoCard(
                            icon = Icons.Rounded.CheckCircle,
                            iconTint = MaterialTheme.colorScheme.primary,
                            badgeShape = ExpressiveShapes.Clover4Leaf,
                            value = stats.totalCompletedCheckIns.toString().padStart(2, '0'),
                            label = "Total check-ins",
                            modifier = Modifier.weight(1f)
                        )
                        KpiBentoCard(
                            icon = Icons.Rounded.EmojiEvents,
                            iconTint = MaterialTheme.colorScheme.tertiary,
                            badgeShape = ExpressiveShapes.Pentagon,
                            value = stats.perfectDaysLast30.toString().padStart(2, '0'),
                            label = "Perfect days (30d)",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                WeeklyActivityChartCard(weeklyBars = stats.weeklyBars)
            }

            item {
                Text(
                    text = stringResource(R.string.habits_ranking),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (stats.habitPerformances.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Text(
                            text = "Create habits on the Today tab to build your consistency heatmap.",
                            style = RitmoTextStyles.EditorialCallout,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(22.dp)
                        )
                    }
                }
            } else {
                items(stats.habitPerformances, key = { "heat_${it.habit.id}" }) { item ->
                    val accentColor = item.habit.accent.color
                    val animatedRate by animateFloatAsState(
                        targetValue = (item.completionRate30Days / 100f).coerceIn(0f, 1f),
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "heat_rate_${item.habit.id}"
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .clickable { onOpenHabitDetail(item.habit.id) }
                            .testTag("stat_habit_${item.habit.id}"),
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
                                                    from = item.habit.category.expressiveShapeKind(),
                                                    to = ExpressiveShapeKind.STARBURST_12,
                                                    morphFraction = if (item.completionRate30Days >= 100) 1f else 0f
                                                )
                                            )
                                            .background(accentColor.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = item.habit.icon.icon,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = item.habit.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        val unit = if (item.habit.isWeeklyCounter) "W" else "D"
                                        Text(
                                            text = "STREAK: ${item.currentStreak.toString().padStart(2, '0')}$unit · BEST: ${item.bestStreak.toString().padStart(2, '0')}$unit",
                                            style = RitmoTextStyles.MonoBadge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                                append("${item.completionRate30Days}")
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
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(11.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                            ) {
                                if (animatedRate > 0f) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(animatedRate)
                                            .clip(CircleShape)
                                            .background(accentColor)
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

@Composable
private fun heatmapLevelColor(level: HeatmapLevel, isAbstinenceAmber: Boolean = false): Color {
    if (isAbstinenceAmber) return HeatmapSlipAmber
    return when (level) {
        HeatmapLevel.NONE -> MaterialTheme.colorScheme.surfaceContainerHighest
        HeatmapLevel.LOW -> HeatmapPopLevel1Mint
        HeatmapLevel.MEDIUM -> HeatmapPopLevel2Lime
        HeatmapLevel.COMPLETE -> HeatmapPopLevel3Emerald
        HeatmapLevel.EXCEEDED -> HeatmapPopLevel4Violet
    }
}

@Composable
private fun ContributionHeatmapCard(
    year: Int,
    canGoNextYear: Boolean,
    today: SimpleDate,
    cells: List<HeatmapCell>,
    selectedDate: SimpleDate?,
    filterScopeLabel: String,
    isAbstinenceScope: Boolean = false,
    onShiftYear: (Int) -> Unit,
    onSelectCell: (HeatmapCell) -> Unit
) {
    val weeks = remember(cells) { cells.chunked(7) }

    val monthStartWeeks = remember(weeks, year) {
        val map = mutableMapOf<Int, Int>()
        weeks.forEachIndexed { colIndex, weekCol ->
            val firstInMonth = weekCol.firstOrNull { it.date.year == year && it.date.dayOfMonth == 1 }
            if (firstInMonth != null && !map.containsKey(firstInMonth.date.month)) {
                map[firstInMonth.date.month] = colIndex
            }
        }
        if (!map.containsKey(1) && weeks.isNotEmpty()) {
            map[1] = 0
        }
        map
    }

    val weekMonthHeader = remember(weeks, year) {
        weeks.mapIndexed { colIndex, _ ->
            monthStartWeeks.entries.firstOrNull { it.value == colIndex }?.key?.let { month ->
                SimpleDate.monthShort(month)
            }
        }
    }

    val lazyRowState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(year, weeks.size) {
        if (weeks.isNotEmpty()) {
            val targetIdx = if (year == today.year) {
                val todayCol = weeks.indexOfFirst { col -> col.any { it.date == today } }
                (todayCol - 6).coerceAtLeast(0)
            } else {
                0
            }
            lazyRowState.scrollToItem(targetIdx)
        }
    }

    val activeVisibleMonth by remember(weeks, year) {
        derivedStateOf {
            val firstCol = lazyRowState.firstVisibleItemIndex.coerceIn(0, (weeks.size - 1).coerceAtLeast(0))
            val colCells = weeks.getOrNull(firstCol).orEmpty()
            colCells.firstOrNull { it.date.year == year }?.date?.month ?: 1
        }
    }

    val activeDaysCount = remember(cells, year) {
        cells.count { it.date.year == year && !it.isFuture && it.level != HeatmapLevel.NONE }
    }

    val cellSize = 20.dp
    val cellSpacing = 4.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("heatmap_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.consistency_map),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$filterScopeLabel · $activeDaysCount active days in $year",
                        style = RitmoTextStyles.MonoBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = { onShiftYear(-1) },
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("heatmap_prev_year")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous year",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = year.toString(),
                            style = RitmoTextStyles.MonoDate,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = { onShiftYear(+1) },
                            enabled = canGoNextYear,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("heatmap_next_year")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next year",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick month jump pills
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("heatmap_month_jump_row")
            ) {
                items((1..12).toList(), key = { "jump_$it" }) { month ->
                    val isCurrentVisible = month == activeVisibleMonth
                    val isFutureMonth = year == today.year && month > today.month
                    Surface(
                        shape = CircleShape,
                        color = if (isCurrentVisible) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = !isFutureMonth) {
                                val targetCol = monthStartWeeks[month] ?: 0
                                coroutineScope.launch {
                                    lazyRowState.animateScrollToItem(targetCol)
                                }
                            }
                            .testTag("heatmap_jump_month_$month")
                    ) {
                        Text(
                            text = SimpleDate.monthShort(month),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                isFutureMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                                isCurrentVisible -> MaterialTheme.colorScheme.onPrimary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(cellSpacing),
                    modifier = Modifier.padding(end = 6.dp)
                ) {
                    Box(modifier = Modifier.height(18.dp))
                    (0..6).forEach { dayIdx ->
                        Box(
                            modifier = Modifier.size(width = 16.dp, height = cellSize),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = SimpleDate.weekdayLetter(dayIdx),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                LazyRow(
                    state = lazyRowState,
                    horizontalArrangement = Arrangement.spacedBy(cellSpacing),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("heatmap_grid_scroll")
                ) {
                    items(weeks.size, key = { idx -> "week_$year-$idx" }) { colIdx ->
                        val weekCol = weeks[colIdx]
                        val monthLabel = weekMonthHeader.getOrNull(colIdx)
                        Column(
                            verticalArrangement = Arrangement.spacedBy(cellSpacing),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Box(
                                modifier = Modifier.height(18.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (monthLabel != null) {
                                    Text(
                                        text = monthLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            weekCol.forEach { cell ->
                                val inTargetYear = cell.date.year == year
                                if (!inTargetYear) {
                                    Spacer(modifier = Modifier.size(cellSize))
                                } else {
                                    val isSelected = selectedDate == cell.date
                                    val isToday = cell.date == today
                                    val bgColor = if (cell.isFuture) {
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.32f)
                                    } else {
                                        heatmapLevelColor(cell.level, cell.isAbstinenceAmber)
                                    }
                                    val desc = "${cell.date.formatHeader()}, ${cell.percent}% (${cell.level.label})"

                                    Box(
                                        modifier = Modifier
                                            .size(cellSize)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(bgColor)
                                            .then(
                                                when {
                                                    isSelected -> Modifier.border(
                                                        width = 2.dp,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                                    isToday -> Modifier.border(
                                                        width = 1.5.dp,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        shape = RoundedCornerShape(6.dp)
                                                    )
                                                    else -> Modifier
                                                }
                                            )
                                            .semantics { contentDescription = desc }
                                            .clickable(enabled = !cell.isFuture) {
                                                onSelectCell(cell)
                                            }
                                            .testTag("heatmap_cell_${cell.date.epochDay}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isAbstinenceScope) "2+ slips → 1 slip → Clean" else "0%  →  >100%",
                    style = RitmoTextStyles.MonoBadge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = if (isAbstinenceScope) "2+" else "0%",
                        style = RitmoTextStyles.MonoBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isAbstinenceScope) {
                        listOf(
                            HeatmapLevel.NONE to false,
                            HeatmapLevel.LOW to false,
                            HeatmapLevel.MEDIUM to true,
                            HeatmapLevel.COMPLETE to false
                        ).forEach { (lvl, amber) ->
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(heatmapLevelColor(lvl, amber))
                            )
                        }
                    } else {
                        HeatmapLevel.entries.forEach { level ->
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(heatmapLevelColor(level))
                                    .semantics {
                                        contentDescription = "Level ${level.level}: ${level.rangeText}"
                                    }
                            )
                        }
                    }
                    Text(
                        text = if (isAbstinenceScope) "Clean" else ">100%",
                        style = RitmoTextStyles.MonoBadge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeatmapDayDetailCard(
    cell: HeatmapCell,
    scopeTitle: String,
    onDismiss: () -> Unit,
    onOpenHabitDetail: (Long) -> Unit
) {
    val levelColor = heatmapLevelColor(cell.level, cell.isAbstinenceAmber)
    val exceededCount = cell.entries.count { it.outcome == DayHabitOutcome.EXCEEDED }
    val completedCount = cell.entries.count { it.outcome == DayHabitOutcome.COMPLETED }
    val partialCount = cell.entries.count { it.outcome == DayHabitOutcome.PARTIAL }
    val failedCount = cell.entries.count { it.outcome == DayHabitOutcome.FAILED }
    val skippedCount = cell.entries.count { it.outcome == DayHabitOutcome.SKIPPED }
    val missedCount = cell.entries.count { it.outcome == DayHabitOutcome.MISSED }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("heatmap_day_summary_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(levelColor)
                    )
                    Column {
                        Text(
                            text = "${cell.date.formatHeader()}, ${cell.date.year}",
                            style = RitmoTextStyles.MonoDate,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "$scopeTitle · ${cell.percent}% (${cell.level.label})",
                            style = RitmoTextStyles.MonoBadge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("close_heatmap_day_summary")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close day summary",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (cell.entries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (exceededCount > 0) {
                        SummaryCountBadge(
                            text = "$exceededCount exceeded",
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    if (completedCount > 0) {
                        SummaryCountBadge(
                            text = "$completedCount completed",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    if (partialCount > 0) {
                        SummaryCountBadge(
                            text = "$partialCount partial",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    if (failedCount > 0) {
                        SummaryCountBadge(
                            text = "$failedCount failed",
                            containerColor = AccentTerracotta.copy(alpha = 0.18f),
                            contentColor = AccentTerracotta
                        )
                    }
                    if (skippedCount > 0) {
                        SummaryCountBadge(
                            text = "$skippedCount skipped",
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (missedCount > 0) {
                        SummaryCountBadge(
                            text = "$missedCount missed",
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val sortedEntries = remember(cell.entries) {
                    cell.entries.sortedBy {
                        when (it.outcome) {
                            DayHabitOutcome.EXCEEDED -> 0
                            DayHabitOutcome.COMPLETED -> 1
                            DayHabitOutcome.PARTIAL -> 2
                            DayHabitOutcome.FAILED -> 3
                            DayHabitOutcome.SKIPPED -> 4
                            DayHabitOutcome.MISSED -> 5
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sortedEntries.forEach { entry ->
                        HeatmapDayEntryRow(
                            entry = entry,
                            onClick = { onOpenHabitDetail(entry.habit.id) }
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No habits scheduled or logged on this date.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SummaryCountBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = CircleShape,
        color = containerColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun HeatmapDayEntryRow(
    entry: HeatmapDayHabitEntry,
    onClick: () -> Unit
) {
    val (statusIcon, statusTint, statusText) = when (entry.outcome) {
        DayHabitOutcome.EXCEEDED -> {
            val detail = when (entry.habit.type) {
                HabitType.BINARY -> "Exceeded target"
                HabitType.COUNTER -> {
                    val unit = entry.habit.unitLabel.ifBlank { "units" }
                    "${entry.loggedCount}/${entry.targetCount} $unit · Exceeded"
                }
                HabitType.WEEKLY_COUNTER -> {
                    val unit = entry.habit.unitLabel.ifBlank { "units" }
                    if (entry.dayLoggedCount > 0) {
                        "${entry.loggedCount}/${entry.targetCount} $unit/wk (+${entry.dayLoggedCount} day)"
                    } else {
                        "${entry.loggedCount}/${entry.targetCount} $unit/wk · Exceeded"
                    }
                }
                HabitType.ABSTINENCE -> "Clean day"
            }
            Triple(Icons.Rounded.Bolt, MaterialTheme.colorScheme.primary, detail)
        }
        DayHabitOutcome.COMPLETED -> {
            val detail = when (entry.habit.type) {
                HabitType.BINARY -> "Completed"
                HabitType.COUNTER -> {
                    val unit = entry.habit.unitLabel.ifBlank { "units" }
                    "${entry.loggedCount}/${entry.targetCount} $unit · Done"
                }
                HabitType.WEEKLY_COUNTER -> {
                    val unit = entry.habit.unitLabel.ifBlank { "units" }
                    if (entry.dayLoggedCount > 0) {
                        "${entry.loggedCount}/${entry.targetCount} $unit/wk (+${entry.dayLoggedCount} day)"
                    } else {
                        "${entry.loggedCount}/${entry.targetCount} $unit/wk · Goal met"
                    }
                }
                HabitType.ABSTINENCE -> "0 slips · Clean"
            }
            Triple(Icons.Rounded.CheckCircle, MaterialTheme.colorScheme.primary, detail)
        }
        DayHabitOutcome.PARTIAL -> {
            val unit = entry.habit.unitLabel.ifBlank { "units" }
            when (entry.habit.type) {
                HabitType.WEEKLY_COUNTER -> {
                    val pct = ((entry.loggedCount * 100f) / entry.targetCount.coerceAtLeast(1)).roundToInt()
                    val detail = if (entry.dayLoggedCount > 0) {
                        "${entry.loggedCount}/${entry.targetCount} $unit/wk ($pct% · +${entry.dayLoggedCount} day)"
                    } else {
                        "${entry.loggedCount}/${entry.targetCount} $unit/wk ($pct%)"
                    }
                    Triple(Icons.Rounded.Timelapse, MaterialTheme.colorScheme.secondary, detail)
                }
                HabitType.ABSTINENCE -> {
                    Triple(Icons.Rounded.Timelapse, AccentAmber, "1 slip")
                }
                else -> Triple(Icons.Rounded.Timelapse, MaterialTheme.colorScheme.secondary, "${entry.loggedCount}/${entry.targetCount} $unit · Partial")
            }
        }
        DayHabitOutcome.FAILED -> {
            Triple(Icons.Rounded.Close, AccentTerracotta, "Failed · Off-plan")
        }
        DayHabitOutcome.SKIPPED -> {
            Triple(Icons.Rounded.SkipNext, MaterialTheme.colorScheme.onSurfaceVariant, "Skipped")
        }
        DayHabitOutcome.MISSED -> {
            when (entry.habit.type) {
                HabitType.WEEKLY_COUNTER -> {
                    val unit = entry.habit.unitLabel.ifBlank { "units" }
                    Triple(Icons.Rounded.RadioButtonUnchecked, MaterialTheme.colorScheme.onSurfaceVariant, "0/${entry.targetCount} $unit/wk")
                }
                HabitType.ABSTINENCE -> {
                    Triple(Icons.Rounded.Close, AccentTerracotta, "${entry.slipCount} slips")
                }
                else -> Triple(Icons.Rounded.RadioButtonUnchecked, MaterialTheme.colorScheme.onSurfaceVariant, "Not logged")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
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
                        .size(34.dp)
                        .clip(entry.habit.category.expressiveShape())
                        .background(statusTint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = entry.habit.icon.icon,
                        contentDescription = null,
                        tint = statusTint,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = entry.habit.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = statusText,
                    style = RitmoTextStyles.MonoBadge,
                    color = statusTint
                )
                Icon(
                    imageVector = statusIcon,
                    contentDescription = statusText,
                    tint = statusTint,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (entry.habit.isAbstinence && entry.slipNotes.isNotEmpty()) {
            Column(
                modifier = Modifier.padding(start = 44.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                entry.slipNotes.forEach { slipNote ->
                    Text(
                        text = "• $slipNote",
                        style = RitmoTextStyles.EditorialSubtitle,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (entry.outcome == DayHabitOutcome.FAILED && entry.note.isNotBlank()) {
            Text(
                text = "• ${entry.note}",
                style = RitmoTextStyles.EditorialSubtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 44.dp)
            )
        }
    }
}

@Composable
private fun KpiBentoCard(
    icon: ImageVector,
    iconTint: Color,
    badgeShape: Shape,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val numericPrefix = value.takeWhile { it.isDigit() }
    val suffix = value.drop(numericPrefix.length)

    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(badgeShape)
                    .background(iconTint.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = buildAnnotatedString {
                    if (numericPrefix.isNotEmpty() && suffix.isNotEmpty()) {
                        withStyle(
                            SpanStyle(
                                fontFamily = RobotoMonoFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 30.sp,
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
                                fontSize = 22.sp,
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
                                fontSize = 30.sp,
                                fontFeatureSettings = "tnum",
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            append(value)
                        }
                    }
                },
                lineHeight = 34.sp
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun WeeklyActivityChartCard(weeklyBars: List<WeekDaySummary>) {
    var selectedBarIndex by remember { mutableIntStateOf(SimpleDate.today().dayOfWeekIndex) }
    val selectedSummary = weeklyBars.getOrNull(selectedBarIndex)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.weekly_activity),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (selectedSummary != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape
                    ) {
                        Text(
                            text = "${SimpleDate.weekdayShort(selectedSummary.date.dayOfWeekIndex).uppercase()}: ${selectedSummary.completedCount}/${selectedSummary.scheduledCount}",
                            style = RitmoTextStyles.MonoBadge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                weeklyBars.forEachIndexed { idx, summary ->
                    val isSelected = idx == selectedBarIndex
                    val targetRatio = if (summary.isFuture || summary.scheduledCount == 0) 0f else summary.progress
                    val animatedRatio by animateFloatAsState(
                        targetValue = targetRatio,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "bar_$idx"
                    )
                    val barColor = when {
                        summary.isFuture -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.4f)
                        isSelected -> MaterialTheme.colorScheme.primary
                        summary.progress >= 1f && summary.scheduledCount > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.78f)
                        else -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.72f)
                    }
                    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedBarIndex = idx },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Canvas(
                            modifier = Modifier
                                .width(24.dp)
                                .height(114.dp)
                        ) {
                            val corner = CornerRadius(12.dp.toPx(), 12.dp.toPx())
                            drawRoundRect(
                                color = trackColor,
                                topLeft = Offset.Zero,
                                size = size,
                                cornerRadius = corner
                            )
                            val fillHeight = (size.height * animatedRatio).coerceAtLeast(
                                if (animatedRatio > 0f) 12.dp.toPx() else 0f
                            )
                            if (fillHeight > 0f) {
                                drawRoundRect(
                                    color = barColor,
                                    topLeft = Offset(0f, size.height - fillHeight),
                                    size = Size(size.width, fillHeight),
                                    cornerRadius = corner
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = SimpleDate.weekdayLetter(summary.date.dayOfWeekIndex),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
