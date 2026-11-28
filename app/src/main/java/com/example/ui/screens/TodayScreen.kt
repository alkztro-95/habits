package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BinaryDayStatus
import com.example.data.model.HabitCategory
import com.example.data.model.HabitItem
import com.example.data.model.HabitTemplate
import com.example.data.model.HabitWithDayStatus
import com.example.data.model.SimpleDate
import com.example.ui.RitmoUiState
import com.example.ui.components.EmptyHabitsState
import com.example.ui.components.HabitCard
import com.example.ui.components.WeekStripSelector
import com.example.ui.theme.RitmoTextStyles
import com.example.ui.theme.RobotoFlexFamily
import com.example.ui.theme.expressiveShape

@Composable
fun TodayScreen(
    state: RitmoUiState.Ready,
    onSelectDate: (SimpleDate) -> Unit,
    onShiftWeek: (Int) -> Unit,
    onJumpToday: () -> Unit,
    onSelectCategory: (HabitCategory?) -> Unit,
    onToggleHabit: (HabitItem) -> Unit,
    onAdjustCount: (HabitItem, Int) -> Unit,
    onOpenHabitDetail: (Long) -> Unit,
    onOpenNote: (HabitWithDayStatus) -> Unit,
    onOpenSlipLogger: (HabitWithDayStatus) -> Unit,
    onSetBinaryStatus: (HabitItem, BinaryDayStatus) -> Unit = { _, _ -> },
    onOpenBinaryFailure: (HabitWithDayStatus) -> Unit = {},
    onCreateHabit: () -> Unit,
    onQuickAddTemplate: (HabitTemplate) -> Unit,
    onOpenArchived: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var isWeekStripExpanded by rememberSaveable { mutableStateOf(false) }

    val greeting = when (SimpleDate.currentHour()) {
        in 5..11 -> stringResource(R.string.greeting_morning)
        in 12..17 -> stringResource(R.string.greeting_afternoon)
        else -> stringResource(R.string.greeting_evening)
    }

    val chevronRotation by animateFloatAsState(
        targetValue = if (isWeekStripExpanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "date_chevron_rotation"
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = state.selectedDate,
            transitionSpec = {
                val forward = targetState.epochDay >= initialState.epochDay
                val slideIn = slideInHorizontally(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    initialOffsetX = { fullWidth -> if (forward) fullWidth / 10 else -fullWidth / 10 }
                ) + fadeIn(animationSpec = tween(220))
                val slideOut = slideOutHorizontally(
                    animationSpec = tween(160),
                    targetOffsetX = { fullWidth -> if (forward) -fullWidth / 12 else fullWidth / 12 }
                ) + fadeOut(animationSpec = tween(150))
                slideIn togetherWith slideOut
            },
            label = "today_date_transition",
            modifier = Modifier.fillMaxSize()
        ) { activeDate ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 130.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Greeting + Mixed-Weight Title + Archived Action
                    item(span = { GridItemSpan(2) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = greeting,
                                        style = RitmoTextStyles.EditorialSubtitle,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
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
                                                append("Today's ")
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
                                                append("Habits")
                                            }
                                        },
                                        lineHeight = 40.sp
                                    )
                                }
                                if (state.archivedHabits.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenArchived()
                                        },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                        modifier = Modifier.testTag("open_archived_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Inventory2,
                                            contentDescription = stringResource(R.string.archived_habits),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Interactive Top Date Pill (toggles collapsible 7-day Week Strip)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isWeekStripExpanded) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(CircleShape)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            isWeekStripExpanded = !isWeekStripExpanded
                                        }
                                        .testTag("date_header_toggle_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = "Toggle week calendar",
                                            tint = if (isWeekStripExpanded) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            },
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (activeDate == state.today) {
                                                "Today · ${activeDate.formatShort()}"
                                            } else {
                                                activeDate.formatHeader()
                                            },
                                            style = RitmoTextStyles.MonoDate,
                                            fontSize = 13.sp,
                                            color = if (isWeekStripExpanded) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            }
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = if (isWeekStripExpanded) "Collapse week strip" else "Expand week strip",
                                            tint = if (isWeekStripExpanded) {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier
                                                .size(18.dp)
                                                .rotate(chevronRotation)
                                        )
                                    }
                                }

                                if (activeDate != state.today) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable {
                                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onJumpToday()
                                            }
                                            .testTag("header_jump_today_pill")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.today_chip),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }

                            // Collapsible 7-day Week Strip (hidden by default)
                            AnimatedVisibility(
                                visible = isWeekStripExpanded,
                                enter = expandVertically(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ) + fadeIn(animationSpec = tween(220)),
                                exit = shrinkVertically(
                                    animationSpec = spring(stiffness = Spring.StiffnessMedium)
                                ) + fadeOut(animationSpec = tween(160))
                            ) {
                                WeekStripSelector(
                                    weekDays = state.weekDays,
                                    selectedDate = activeDate,
                                    today = state.today,
                                    onSelectDate = onSelectDate,
                                    onPreviousWeek = { onShiftWeek(-1) },
                                    onNextWeek = { onShiftWeek(+1) },
                                    onJumpToday = onJumpToday
                                )
                            }
                        }
                    }

                    // Category Filter Chips spanning full width
                    if (state.activeHabits.isNotEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val isAll = state.selectedCategory == null
                                FilterChip(
                                    selected = isAll,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSelectCategory(null)
                                    },
                                    label = { Text("All") },
                                    leadingIcon = if (isAll) {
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
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("category_filter_all")
                                )
                                HabitCategory.entries.forEach { category ->
                                    val isSelected = state.selectedCategory == category
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectCategory(if (isSelected) null else category)
                                        },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(category.expressiveShape())
                                                    .background(if (isSelected) Color.White else category.popColor)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = category.label,
                                                style = RitmoTextStyles.EditorialCategory,
                                                fontSize = 13.sp
                                            )
                                        },
                                        shape = CircleShape,
                                        border = null,
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            labelColor = MaterialTheme.colorScheme.onSurface,
                                            selectedContainerColor = category.popColor,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("category_filter_${category.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    // 3. Empty States or 2-Column Square Bento Habit Grid
                    if (state.activeHabits.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            EmptyHabitsState(
                                onCreateHabit = onCreateHabit,
                                onQuickAddTemplate = onQuickAddTemplate
                            )
                        }
                    } else if (state.habitsForSelectedDay.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(28.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(R.string.no_habits_for_filter),
                                        style = RitmoTextStyles.EditorialHeadline,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Try choosing All categories or create a new habit.",
                                        style = RitmoTextStyles.EditorialSubtitle,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        val pending = state.habitsForSelectedDay.filter {
                            !it.isCompletedOnSelectedDay && !(it.habit.isBinary && it.binaryStatus == BinaryDayStatus.SKIPPED)
                        }
                        val completed = state.habitsForSelectedDay.filter { it.isCompletedOnSelectedDay }
                        val skipped = state.habitsForSelectedDay.filter {
                            it.habit.isBinary && it.binaryStatus == BinaryDayStatus.SKIPPED
                        }

                        if (pending.isNotEmpty()) {
                            item(span = { GridItemSpan(2) }) {
                                SectionPillHeader(
                                    title = "In progress",
                                    count = pending.size,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            items(
                                items = pending,
                                key = { "pending_${it.habit.id}" }
                            ) { status ->
                                HabitCard(
                                    status = status,
                                    onToggle = { onToggleHabit(status.habit) },
                                    onIncrement = { onAdjustCount(status.habit, +1) },
                                    onDecrement = { onAdjustCount(status.habit, -1) },
                                    onOpenDetail = { onOpenHabitDetail(status.habit.id) },
                                    onOpenNote = { onOpenNote(status) },
                                    onOpenSlipLogger = { onOpenSlipLogger(status) },
                                    onSetBinaryStatus = { next -> onSetBinaryStatus(status.habit, next) },
                                    onOpenBinaryFailureSheet = { onOpenBinaryFailure(status) },
                                    isSelectedToday = activeDate == state.today,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                )
                            }
                        }

                        if (completed.isNotEmpty()) {
                            item(span = { GridItemSpan(2) }) {
                                SectionPillHeader(
                                    title = "Completed",
                                    count = completed.size,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(
                                items = completed,
                                key = { "done_${it.habit.id}" }
                            ) { status ->
                                HabitCard(
                                    status = status,
                                    onToggle = { onToggleHabit(status.habit) },
                                    onIncrement = { onAdjustCount(status.habit, +1) },
                                    onDecrement = { onAdjustCount(status.habit, -1) },
                                    onOpenDetail = { onOpenHabitDetail(status.habit.id) },
                                    onOpenNote = { onOpenNote(status) },
                                    onOpenSlipLogger = { onOpenSlipLogger(status) },
                                    onSetBinaryStatus = { next -> onSetBinaryStatus(status.habit, next) },
                                    onOpenBinaryFailureSheet = { onOpenBinaryFailure(status) },
                                    isSelectedToday = activeDate == state.today,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                )
                            }
                        }

                        if (skipped.isNotEmpty()) {
                            item(span = { GridItemSpan(2) }) {
                                SectionPillHeader(
                                    title = "Skipped",
                                    count = skipped.size,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(
                                items = skipped,
                                key = { "skipped_${it.habit.id}" }
                            ) { status ->
                                HabitCard(
                                    status = status,
                                    onToggle = { onToggleHabit(status.habit) },
                                    onIncrement = { onAdjustCount(status.habit, +1) },
                                    onDecrement = { onAdjustCount(status.habit, -1) },
                                    onOpenDetail = { onOpenHabitDetail(status.habit.id) },
                                    onOpenNote = { onOpenNote(status) },
                                    onOpenSlipLogger = { onOpenSlipLogger(status) },
                                    onSetBinaryStatus = { next -> onSetBinaryStatus(status.habit, next) },
                                    onOpenBinaryFailureSheet = { onOpenBinaryFailure(status) },
                                    isSelectedToday = activeDate == state.today,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = tween(220),
                                        fadeOutSpec = tween(160),
                                        placementSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionPillHeader(
    title: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Surface(
            shape = CircleShape,
            color = containerColor
        ) {
            Text(
                text = count.toString().padStart(2, '0'),
                style = RitmoTextStyles.MonoBadge,
                color = contentColor,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
            )
        }
    }
}
