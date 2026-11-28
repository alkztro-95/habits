package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BinaryDayStatus
import com.example.data.model.DefaultHabitTemplates
import com.example.data.model.HabitAccent
import com.example.data.model.HabitCategory
import com.example.data.model.HabitIcon
import com.example.data.model.HabitItem
import com.example.data.model.HabitSlipLog
import com.example.data.model.HabitTemplate
import com.example.data.model.HabitTimeOfDay
import com.example.data.model.HabitType
import com.example.data.model.HabitWithDayStatus
import com.example.data.model.SimpleDate
import com.example.data.model.WeekDaySummary
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentTerracotta
import com.example.ui.theme.ExpressiveMorphShape
import com.example.ui.theme.ExpressiveShapeKind
import com.example.ui.theme.ExpressiveShapes
import com.example.ui.theme.OnWarmSlipContainerDark
import com.example.ui.theme.OnWarmSlipContainerLight
import com.example.ui.theme.RitmoTextStyles
import com.example.ui.theme.RobotoFlexFamily
import com.example.ui.theme.RobotoMonoFamily
import com.example.ui.theme.RobotoSerifFamily
import com.example.ui.theme.SlantedRoundedParallelogramShape
import com.example.ui.theme.WarmSlipContainerDark
import com.example.ui.theme.WarmSlipContainerLight
import com.example.ui.theme.expressiveShape
import com.example.ui.theme.expressiveShapeKind
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun DailyMomentumHeroCard(
    selectedDate: SimpleDate,
    today: SimpleDate,
    completedCount: Int,
    scheduledCount: Int,
    bestActiveStreak: Int,
    hasActiveHabitsOnDay: Boolean = scheduledCount > 0,
    modifier: Modifier = Modifier
) {
    val progress = if (scheduledCount == 0) 0f else (completedCount.toFloat() / scheduledCount).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "hero_progress"
    )
    val isToday = selectedDate == today
    val statusText = when {
        scheduledCount == 0 && hasActiveHabitsOnDay -> "Weekly goals open — log progress whenever ready"
        scheduledCount == 0 -> "No habits scheduled for this day"
        completedCount == scheduledCount -> "Every habit completed — keep the rhythm!"
        completedCount == 0 -> if (isToday) "Ready when you are — start small" else "Nothing logged on this day"
        else -> "${scheduledCount - completedCount} left to hit 100%"
    }
    val glowPrimary = MaterialTheme.colorScheme.primary
    val glowSecondary = MaterialTheme.colorScheme.secondary
    val glowTertiary = MaterialTheme.colorScheme.tertiary
    val percentInt = (animatedProgress * 100f).roundToInt()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("daily_summary_card"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowPrimary.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.16f),
                            radius = size.maxDimension * 0.65f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowSecondary.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.10f, size.height * 0.92f),
                            radius = size.maxDimension * 0.52f
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                glowTertiary.copy(alpha = 0.10f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.55f, size.height * 0.95f),
                            radius = size.maxDimension * 0.42f
                        )
                    )
                }
                .padding(horizontal = 22.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    shape = CircleShape
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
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
                        Spacer(modifier = Modifier.width(6.dp))
                        val streakLabel = if (bestActiveStreak > 0) {
                            "ACTIVE STREAK · ${bestActiveStreak.toString().padStart(2, '0')}D"
                        } else {
                            "DAILY MOMENTUM"
                        }
                        Text(
                            text = streakLabel,
                            style = RitmoTextStyles.MonoBadge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape
                ) {
                    Text(
                        text = "${completedCount.toString().padStart(2, '0')} / ${scheduledCount.toString().padStart(2, '0')}",
                        style = RitmoTextStyles.MonoBadge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontFamily = RobotoFlexFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 48.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                append("$percentInt%")
                            }
                            withStyle(
                                SpanStyle(
                                    fontFamily = RobotoFlexFamily,
                                    fontWeight = FontWeight.ExtraLight,
                                    fontSize = 48.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f)
                                )
                            ) {
                                append(" done")
                            }
                        },
                        lineHeight = 52.sp,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = statusText,
                        style = RitmoTextStyles.EditorialSubtitle,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier.size(78.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
                    val indicatorColor = MaterialTheme.colorScheme.primary
                    if (percentInt >= 100 && scheduledCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(ExpressiveShapes.Starburst12)
                                .background(indicatorColor.copy(alpha = 0.18f))
                        )
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 10.dp.toPx()
                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        if (animatedProgress > 0f) {
                            drawArc(
                                color = indicatorColor,
                                startAngle = -90f,
                                sweepAngle = (360f * animatedProgress).coerceAtLeast(8f),
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Text(
                        text = "$percentInt%",
                        style = RitmoTextStyles.MonoMetric,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeekStripSelector(
    weekDays: List<WeekDaySummary>,
    selectedDate: SimpleDate,
    today: SimpleDate,
    onSelectDate: (SimpleDate) -> Unit,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
    onJumpToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val isCurrentWeek = weekDays.any { it.date == today }
    var showDatePicker by remember { mutableStateOf(false) }
    val weekStart = weekDays.firstOrNull()?.date
    val weekEnd = weekDays.lastOrNull()?.date
    val weekRangeLabel = when {
        isCurrentWeek && selectedDate == today -> "This week"
        weekStart != null && weekEnd != null -> "${weekStart.formatShort()} – ${weekEnd.formatShort()}"
        else -> selectedDate.formatHeader()
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("date_selector_card"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onPreviousWeek()
                    },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    ),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("prev_week_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous week"
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showDatePicker = true
                        }
                        .padding(vertical = 8.dp, horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "Pick date",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = weekRangeLabel,
                        style = RitmoTextStyles.MonoDate,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!isCurrentWeek || selectedDate != today) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onJumpToday()
                                }
                                .testTag("jump_today_chip"),
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        ) {
                            Text(
                                text = stringResource(R.string.today_chip),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNextWeek()
                    },
                    enabled = !isCurrentWeek,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("next_week_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next week"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                weekDays.forEach { summary ->
                    val isSelected = summary.date == selectedDate
                    val isTodayItem = summary.date == today
                    val containerColor by animateColorAsState(
                        targetValue = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            isTodayItem -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceContainer
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "day_bg"
                    )
                    val contentColor = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        isTodayItem -> MaterialTheme.colorScheme.onPrimaryContainer
                        summary.isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(containerColor)
                            .clickable(enabled = !summary.isFuture) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectDate(summary.date)
                            }
                            .padding(vertical = 10.dp)
                            .testTag("week_day_${summary.date.epochDay}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = SimpleDate.weekdayLetter(summary.date.dayOfWeekIndex),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor.copy(alpha = if (isSelected) 0.88f else 0.72f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = summary.date.dayOfMonth.toString().padStart(2, '0'),
                            style = RitmoTextStyles.MonoDate,
                            fontSize = 14.sp,
                            color = contentColor
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val dotColor = when {
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            summary.progress >= 1f && summary.scheduledCount > 0 -> MaterialTheme.colorScheme.primary
                            summary.completedCount > 0 -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.22f)
                        }
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (summary.scheduledCount == 0 || summary.isFuture) Color.Transparent
                                    else dotColor
                                )
                        )
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val todayUtcMillis = today.toUtcMillis()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.toUtcMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= todayUtcMillis + 86_399_999L
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = SimpleDate.fromUtcMillis(millis)
                            if (picked <= today) {
                                onSelectDate(picked)
                            }
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = "View or edit date",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                showModeToggle = false
            )
        }
    }
}

@Composable
private fun StarburstCompletedBadge(
    scale: Float = 1f,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .scale(scale)
            .clip(ExpressiveShapes.Starburst12)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = "Completed",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun HabitCard(
    status: HabitWithDayStatus,
    onToggle: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onOpenDetail: () -> Unit,
    onOpenNote: () -> Unit,
    onOpenSlipLogger: () -> Unit = {},
    onSetBinaryStatus: (BinaryDayStatus) -> Unit = {},
    onOpenBinaryFailureSheet: () -> Unit = {},
    isSelectedToday: Boolean = true,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val habit = status.habit
    val isDone = status.isCompletedOnSelectedDay

    val binaryStatus = if (habit.isBinary) status.binaryStatus else BinaryDayStatus.UNLOGGED
    val isBinaryCompleted = habit.isBinary && binaryStatus == BinaryDayStatus.COMPLETED
    val isBinaryFailed = habit.isBinary && binaryStatus == BinaryDayStatus.FAILED
    val isBinarySkipped = habit.isBinary && binaryStatus == BinaryDayStatus.SKIPPED

    val slipsToday = status.slipsForSelectedDay
    val slipCountToday = slipsToday.size
    val hasSlipsToday = habit.isAbstinence && slipCountToday > 0
    val isWarmFailureState = hasSlipsToday || isBinaryFailed

    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val warmSlipContainer = if (isDarkSurface) WarmSlipContainerDark else WarmSlipContainerLight
    val onWarmSlipContainer = if (isDarkSurface) OnWarmSlipContainerDark else OnWarmSlipContainerLight

    val displayedCount = if (habit.isWeeklyCounter) status.weeklyCumulativeCount else status.dayCount
    val isOverTarget = habit.isAnyCounter && displayedCount > habit.targetCount

    val cardColor by animateColorAsState(
        targetValue = when {
            isWarmFailureState -> warmSlipContainer
            isBinarySkipped -> MaterialTheme.colorScheme.surfaceContainerLowest
            isDone -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "habit_card_bg_${habit.id}"
    )
    val titleColor = when {
        isWarmFailureState -> onWarmSlipContainer
        isBinarySkipped -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
        isDone -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subtitleColor = when {
        isWarmFailureState -> onWarmSlipContainer.copy(alpha = 0.78f)
        isBinarySkipped -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f)
        isDone -> MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.78f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val pillContainerColor = when {
        isWarmFailureState -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
        isBinarySkipped -> MaterialTheme.colorScheme.surfaceContainerLow
        isDone -> MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }

    val checkScale by animateFloatAsState(
        targetValue = if (isDone) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "check_scale_${habit.id}"
    )
    val badgeMorph by animateFloatAsState(
        targetValue = if (isDone) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "badge_morph_${habit.id}"
    )
    val badgeBounce = remember { Animatable(1f) }
    var hasMounted by remember { mutableStateOf(false) }
    LaunchedEffect(isDone, displayedCount, slipCountToday, binaryStatus) {
        if (!hasMounted) {
            hasMounted = true
        } else {
            badgeBounce.animateTo(
                targetValue = 1.18f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessHigh
                )
            )
            badgeBounce.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (displayedCount.toFloat() / habit.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "counter_progress_${habit.id}"
    )

    val leadingBadgeShape = remember(habit.category, badgeMorph) {
        ExpressiveMorphShape(
            from = habit.category.expressiveShapeKind(),
            to = ExpressiveShapeKind.STARBURST_12,
            morphFraction = badgeMorph
        )
    }

    val cardSlantMorph by animateFloatAsState(
        targetValue = if (isDone) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "card_slant_morph_${habit.id}"
    )

    val bentoShape = remember(cardSlantMorph) {
        SlantedRoundedParallelogramShape(
            cornerRadius = 28.dp,
            slantDegrees = 7f,
            morphFraction = cardSlantMorph
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(bentoShape)
            .clickable {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenDetail()
            }
            .testTag("habit_card_${habit.id}"),
        shape = bentoShape,
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        val innerHorizontalPadding = 13.dp + (6.dp * cardSlantMorph)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = innerHorizontalPadding,
                    vertical = 13.dp
                ),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Expressive geometric shape icon badge + status pill / starburst badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .scale(badgeBounce.value)
                        .clip(leadingBadgeShape)
                        .background(
                            when {
                                isWarmFailureState -> AccentTerracotta
                                isBinarySkipped -> MaterialTheme.colorScheme.surfaceContainerHigh
                                isDone -> habit.accent.color
                                else -> habit.accent.color.copy(alpha = 0.22f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = habit.icon.icon,
                        contentDescription = habit.name,
                        tint = when {
                            isDone || isWarmFailureState -> Color.White
                            isBinarySkipped -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            else -> habit.accent.color
                        },
                        modifier = Modifier.size(19.dp)
                    )
                }

                AnimatedContent(
                    targetState = when {
                        habit.isBinary -> "binary_${binaryStatus.name}"
                        habit.isAbstinence -> if (hasSlipsToday) "abst_slip_$slipCountToday" else "done"
                        habit.isWeeklyCounter -> if (isDone) "done" else "weekly_$displayedCount"
                        else -> if (isDone) "done" else "pending"
                    },
                    transitionSpec = {
                        (fadeIn(tween(180)) + scaleIn(
                            initialScale = 0.78f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        )) togetherWith (fadeOut(tween(120)) + scaleOut(targetScale = 0.8f))
                    },
                    label = "top_right_corner_badge_${habit.id}"
                ) { badgeKey ->
                    when {
                        badgeKey == "done" || badgeKey == "binary_${BinaryDayStatus.COMPLETED.name}" -> {
                            StarburstCompletedBadge(
                                scale = checkScale,
                                modifier = Modifier.testTag(
                                    if (habit.isBinary) "binary_completed_badge_${habit.id}"
                                    else "habit_completed_badge_${habit.id}"
                                )
                            )
                        }

                        habit.isBinary && binaryStatus == BinaryDayStatus.FAILED -> {
                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenBinaryFailureSheet()
                                },
                                color = AccentTerracotta,
                                shape = CircleShape,
                                modifier = Modifier.testTag("binary_failed_badge_${habit.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Off-plan",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "OFF-PLAN",
                                        style = RitmoTextStyles.MonoBadge,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        habit.isBinary && binaryStatus == BinaryDayStatus.SKIPPED -> {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = CircleShape,
                                modifier = Modifier.testTag("binary_skipped_badge_${habit.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = "Skipped",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "SKIPPED",
                                        fontFamily = RobotoSerifFamily,
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 0.4.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        habit.isBinary && binaryStatus == BinaryDayStatus.UNLOGGED -> {
                            if (status.currentStreak > 0) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = CircleShape
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = "Current streak",
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "${status.currentStreak.toString().padStart(2, '0')}D",
                                            style = RitmoTextStyles.MonoBadge,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            } else {
                                val cat = habit.category
                                if (cat != null) {
                                    Surface(
                                        color = cat.popColor.copy(alpha = 0.14f),
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = cat.label,
                                            style = RitmoTextStyles.EditorialCategory,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(1.dp))
                                }
                            }
                        }

                        habit.isAbstinence && hasSlipsToday -> {
                            Surface(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onOpenSlipLogger()
                                },
                                color = AccentTerracotta,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("abstinence_slip_badge_${habit.id}")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Slip logged today",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        habit.isWeeklyCounter -> {
                            Surface(
                                color = pillContainerColor,
                                shape = CircleShape,
                                modifier = Modifier.testTag("weekly_fraction_chip_${habit.id}")
                            ) {
                                Text(
                                    text = "${displayedCount.toString().padStart(2, '0')}/${habit.targetCount.toString().padStart(2, '0')}",
                                    style = RitmoTextStyles.MonoBadge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (displayedCount > 0) habit.accent.color else subtitleColor,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }

                        else -> {
                            Spacer(modifier = Modifier.size(1.dp))
                        }
                    }
                }
            }

            // Middle: Oversized Bold Condensed Italic habit title (24.sp, W800, width 75, italic)
            var titleLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
            val strikeFraction by animateFloatAsState(
                targetValue = if (isBinaryCompleted) 1f else 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "title_strike_${habit.id}"
            )
            val previewNote = when {
                hasSlipsToday -> slipsToday.firstOrNull { it.note.isNotBlank() }?.note
                isBinaryFailed -> status.noteForDay.takeIf { it.isNotBlank() }
                else -> null
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = habit.name,
                        style = RitmoTextStyles.BentoHabitTitle,
                        color = titleColor.copy(alpha = if (isBinaryCompleted) 0.80f else 1f),
                        maxLines = if (previewNote != null) 1 else 2,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { titleLayout = it },
                        modifier = Modifier.drawWithContent {
                            drawContent()
                            if (strikeFraction > 0.01f) {
                                titleLayout?.let { layout ->
                                    val strokePx = 2.dp.toPx()
                                    val strikeColor = titleColor.copy(alpha = 0.88f)
                                    for (line in 0 until layout.lineCount) {
                                        val left = layout.getLineLeft(line)
                                        val right = layout.getLineRight(line)
                                        val y = (layout.getLineTop(line) + layout.getLineBottom(line)) * 0.54f
                                        val endX = left + (right - left) * strikeFraction.coerceIn(0f, 1f)
                                        if (endX > left) {
                                            drawLine(
                                                color = strikeColor,
                                                start = Offset(left, y),
                                                end = Offset(endX, y),
                                                strokeWidth = strokePx,
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    )
                    if (previewNote != null) {
                        Text(
                            text = "\"$previewNote\"",
                            style = RitmoTextStyles.EditorialSubtitle,
                            fontSize = 11.5.sp,
                            lineHeight = 14.sp,
                            color = subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Bottom: Binary / Abstinence / Counter controls
            if (habit.isAbstinence) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isCompactWidth = maxWidth < 145.dp
                    val bigMetricSize = if (isCompactWidth) 20.sp else 24.sp
                    val unitSize = if (isCompactWidth) 10.sp else 11.sp

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnimatedContent(
                            targetState = Pair(hasSlipsToday, if (hasSlipsToday) slipCountToday else status.currentStreak),
                            transitionSpec = {
                                (fadeIn() + scaleIn(
                                    initialScale = 0.88f,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                )) togetherWith (fadeOut() + scaleOut(targetScale = 0.9f))
                            },
                            label = "abstinence_metric_${habit.id}",
                            modifier = Modifier.weight(1f)
                        ) { (slipped, metricVal) ->
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(
                                        SpanStyle(
                                            fontFamily = RobotoMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontStyle = FontStyle.Normal,
                                            fontSize = bigMetricSize,
                                            letterSpacing = (-0.6).sp,
                                            fontFeatureSettings = "tnum",
                                            color = if (slipped) AccentTerracotta else MaterialTheme.colorScheme.primary
                                        )
                                    ) {
                                        append(metricVal.toString().padStart(2, '0'))
                                    }
                                    withStyle(
                                        SpanStyle(
                                            fontFamily = RobotoMonoFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontStyle = FontStyle.Normal,
                                            fontSize = unitSize,
                                            letterSpacing = 0.2.sp,
                                            fontFeatureSettings = "tnum",
                                            color = subtitleColor
                                        )
                                    ) {
                                        val suffix = if (slipped) {
                                            if (metricVal == 1) " SLIP" else " SLIPS"
                                        } else {
                                            if (metricVal == 1) " DAY" else " DAYS"
                                        }
                                        append(suffix)
                                    }
                                },
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenSlipLogger()
                            },
                            shape = CircleShape,
                            color = if (hasSlipsToday) AccentTerracotta else pillContainerColor,
                            contentColor = if (hasSlipsToday) Color.White else titleColor,
                            modifier = Modifier
                                .height(34.dp)
                                .testTag("log_slip_${habit.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Log slip for ${habit.name}",
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Log",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            } else if (habit.isBinary) {
                val completeBg by animateColorAsState(
                    targetValue = if (isBinaryCompleted) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "seg_complete_bg_${habit.id}"
                )
                val failBg by animateColorAsState(
                    targetValue = if (isBinaryFailed) AccentTerracotta else Color.Transparent,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "seg_fail_bg_${habit.id}"
                )
                val skipBg by animateColorAsState(
                    targetValue = if (isBinarySkipped) MaterialTheme.colorScheme.surfaceContainerHighest else Color.Transparent,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "seg_skip_bg_${habit.id}"
                )

                Surface(
                    shape = CircleShape,
                    color = pillContainerColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("binary_segmented_${habit.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Check -> Completed
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(completeBg)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val next = if (isBinaryCompleted) {
                                        BinaryDayStatus.UNLOGGED
                                    } else {
                                        BinaryDayStatus.COMPLETED
                                    }
                                    onSetBinaryStatus(next)
                                }
                                .testTag("binary_complete_${habit.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = if (isBinaryCompleted) "Completed (tap to undo)" else "Mark completed",
                                tint = if (isBinaryCompleted) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    subtitleColor
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // 2. Cross -> Failed / Off-Plan (opens quick note sheet)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(failBg)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onOpenBinaryFailureSheet()
                                }
                                .testTag("binary_fail_${habit.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = if (isBinaryFailed) "Edit off-plan note" else "Mark failed or off-plan",
                                tint = if (isBinaryFailed) {
                                    Color.White
                                } else {
                                    subtitleColor
                                },
                                modifier = Modifier.size(17.dp)
                            )
                        }

                        // 3. Skip / Forward -> Skipped
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(skipBg)
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val next = if (isBinarySkipped) {
                                        BinaryDayStatus.UNLOGGED
                                    } else {
                                        BinaryDayStatus.SKIPPED
                                    }
                                    onSetBinaryStatus(next)
                                }
                                .testTag("binary_skip_${habit.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = if (isBinarySkipped) "Skipped (tap to undo)" else "Skip for today",
                                tint = if (isBinarySkipped) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    subtitleColor
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                val fullUnitText = formatFullCounterUnit(habit.unitLabel)
                val primaryDisplayCount = if (habit.isWeeklyCounter) status.dayCount else displayedCount
                val trackColor = if (isDone) {
                    MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                }
                val barColor = if (isOverTarget) MaterialTheme.colorScheme.secondary else habit.accent.color
                val clampedProgress = animatedProgress.coerceIn(0f, 1f)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (habit.isWeeklyCounter) {
                        SegmentedWeeklyProgressBar(
                            completedCount = displayedCount,
                            targetCount = habit.targetCount,
                            fillColor = barColor,
                            trackColor = trackColor
                        )
                    } else {
                        ExpressiveWavyProgressBar(
                            progress = clampedProgress,
                            waveColor = barColor,
                            trackColor = trackColor
                        )
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val isCompactWidth = maxWidth < 145.dp
                        val monoNumberSize = if (isCompactWidth) 21.sp else 26.sp
                        val monoUnitSize = if (isCompactWidth) 11.sp else 13.sp
                        val buttonSize = if (isCompactWidth) 31.dp else 34.dp

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AnimatedContent(
                                targetState = primaryDisplayCount,
                                transitionSpec = {
                                    (fadeIn() + scaleIn(
                                        initialScale = 0.85f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                    )) togetherWith (fadeOut() + scaleOut(targetScale = 0.88f))
                                },
                                label = "counter_value_${habit.id}",
                                modifier = Modifier.weight(1f)
                            ) { countValue ->
                                Text(
                                    text = buildAnnotatedString {
                                        if (habit.isWeeklyCounter) {
                                            withStyle(
                                                SpanStyle(
                                                    fontFamily = RobotoMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontStyle = FontStyle.Normal,
                                                    fontSize = if (isCompactWidth) 20.sp else 24.sp,
                                                    letterSpacing = (-0.5).sp,
                                                    fontFeatureSettings = "tnum",
                                                    color = if (isDone) MaterialTheme.colorScheme.primary else titleColor
                                                )
                                            ) {
                                                append(countValue.toString().padStart(2, '0'))
                                            }
                                            withStyle(
                                                SpanStyle(
                                                    fontFamily = RobotoMonoFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontStyle = FontStyle.Normal,
                                                    fontSize = monoUnitSize,
                                                    letterSpacing = (-0.2).sp,
                                                    fontFeatureSettings = "tnum",
                                                    color = subtitleColor
                                                )
                                            ) {
                                                append(" $fullUnitText")
                                            }
                                        } else {
                                            withStyle(
                                                SpanStyle(
                                                    fontFamily = RobotoMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontStyle = FontStyle.Normal,
                                                    fontSize = monoNumberSize,
                                                    letterSpacing = (-0.9).sp,
                                                    fontFeatureSettings = "tnum",
                                                    color = if (isDone) MaterialTheme.colorScheme.primary else titleColor
                                                )
                                            ) {
                                                append(countValue.toString().padStart(2, '0'))
                                                append("/${habit.targetCount.toString().padStart(2, '0')}")
                                            }
                                        }
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDecrement()
                                    },
                                    enabled = status.dayCount > 0,
                                    shape = CircleShape,
                                    color = if (status.dayCount > 0) {
                                        pillContainerColor
                                    } else {
                                        pillContainerColor.copy(alpha = 0.45f)
                                    },
                                    contentColor = titleColor,
                                    modifier = Modifier
                                        .size(buttonSize)
                                        .testTag("dec_habit_${habit.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Decrease ${habit.name}",
                                            tint = if (status.dayCount > 0) titleColor else subtitleColor.copy(alpha = 0.4f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onIncrement()
                                    },
                                    shape = CircleShape,
                                    color = if (isDone) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    contentColor = if (isDone) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    },
                                    modifier = Modifier
                                        .size(buttonSize)
                                        .testTag("inc_habit_${habit.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Increase ${habit.name}",
                                            modifier = Modifier.size(16.dp)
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

private fun formatFullCounterUnit(unitLabel: String): String {
    val trimmed = unitLabel.trim()
    return when {
        trimmed.isBlank() -> "units"
        trimmed.equals("hours", ignoreCase = true) || trimmed.equals("hour", ignoreCase = true) -> "hrs"
        else -> trimmed.lowercase()
    }
}

@Composable
private fun ExpressiveWavyProgressBar(
    progress: Float,
    waveColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val infiniteTransition = rememberInfiniteTransition(label = "wavy_progress_transition")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavy_phase"
    )
    val animatedAmplitudeFactor by animateFloatAsState(
        targetValue = if (clampedProgress > 0.01f) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "wavy_amplitude"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
    ) {
        val strokePx = 6.dp.toPx()
        val pad = strokePx / 2f
        val usableWidth = (size.width - pad * 2f).coerceAtLeast(1f)
        val centerY = size.height / 2f
        val activeEndX = pad + usableWidth * clampedProgress
        val gapPx = 5.dp.toPx()

        // Straight inactive track
        val trackStartX = if (clampedProgress > 0.01f) {
            (activeEndX + gapPx).coerceAtMost(size.width - pad)
        } else {
            pad
        }
        if (clampedProgress < 0.995f && trackStartX <= size.width - pad) {
            drawLine(
                color = trackColor,
                start = Offset(trackStartX, centerY),
                end = Offset(size.width - pad, centerY),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }

        // Expressive animated sine wave for active progress
        if (clampedProgress > 0.01f && activeEndX > pad) {
            val amplitude = 4.dp.toPx() * animatedAmplitudeFactor
            val wavelength = 20.dp.toPx()
            val span = (activeEndX - pad).coerceAtLeast(1f)
            val taperDist = 6.dp.toPx().coerceAtMost(span / 2f)
            val path = Path()
            val stepPx = 2f
            var x = pad
            var first = true

            while (x <= activeEndX) {
                val distFromStart = x - pad
                val distFromEnd = activeEndX - x
                val edgeEnvelope = minOf(
                    (distFromStart / taperDist).coerceIn(0f, 1f),
                    (distFromEnd / taperDist).coerceIn(0f, 1f)
                )
                val angle = ((x - pad) / wavelength) * (2f * PI.toFloat()) - wavePhase
                val y = centerY + sin(angle) * amplitude * edgeEnvelope
                if (first) {
                    path.moveTo(x, y)
                    first = false
                } else {
                    path.lineTo(x, y)
                }
                if (x == activeEndX) break
                x = (x + stepPx).coerceAtMost(activeEndX)
            }

            drawPath(
                path = path,
                color = waveColor,
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
private fun SegmentedWeeklyProgressBar(
    completedCount: Int,
    targetCount: Int,
    fillColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val safeTarget = targetCount.coerceAtLeast(1)
    val segmentCount = safeTarget.coerceIn(1, 12)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until segmentCount) {
            val isFilled = if (safeTarget <= 12) {
                index < completedCount
            } else {
                ((index + 1).toFloat() / segmentCount) <= (completedCount.toFloat() / safeTarget)
            }
            val segmentColor by animateColorAsState(
                targetValue = if (isFilled) fillColor else trackColor,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "weekly_seg_$index"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(segmentColor)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EmptyHabitsState(
    onCreateHabit: () -> Unit,
    onQuickAddTemplate: (HabitTemplate) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_habits),
                contentDescription = "Habit tracking illustration",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.empty_habits_title),
                style = RitmoTextStyles.EditorialHeadline,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.empty_habits_subtitle),
                style = RitmoTextStyles.EditorialSubtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onCreateHabit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("empty_create_habit_button"),
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.create_first_habit),
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.quick_templates_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                DefaultHabitTemplates.forEach { template ->
                    FilterChip(
                        selected = false,
                        onClick = { onQuickAddTemplate(template) },
                        shape = CircleShape,
                        border = null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ),
                        leadingIcon = {
                            Icon(
                                imageVector = template.icon.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            val labelText = when (template.type) {
                                HabitType.BINARY -> template.title
                                HabitType.COUNTER -> "${template.title} (${template.targetCount} ${template.unitLabel}/day)"
                                HabitType.WEEKLY_COUNTER -> "${template.title} (${template.targetCount} ${template.unitLabel}/wk)"
                                HabitType.ABSTINENCE -> "${template.title} (Clean)"
                            }
                            Text(labelText)
                        },
                        modifier = Modifier.testTag("template_chip_${template.title}")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HabitEditorSheet(
    initialHabit: HabitItem? = null,
    onDismiss: () -> Unit,
    onSave: (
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
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(initialHabit) { mutableStateOf(initialHabit?.name.orEmpty()) }
    var cue by remember(initialHabit) { mutableStateOf(initialHabit?.cue.orEmpty()) }
    var habitType by remember(initialHabit) { mutableStateOf(initialHabit?.type ?: HabitType.BINARY) }
    var category by remember(initialHabit) { mutableStateOf(initialHabit?.category) }
    var icon by remember(initialHabit) { mutableStateOf(initialHabit?.icon ?: HabitIcon.LEAF) }
    var accent by remember(initialHabit) { mutableStateOf(initialHabit?.accent ?: HabitAccent.EMERALD) }
    var timeOfDay by remember(initialHabit) { mutableStateOf(initialHabit?.timeOfDay ?: HabitTimeOfDay.ANYTIME) }
    var daysMask by remember(initialHabit) { mutableIntStateOf(initialHabit?.targetDaysMask ?: 0b1111111) }
    var targetText by remember(initialHabit) {
        mutableStateOf(
            when (initialHabit?.type) {
                HabitType.WEEKLY_COUNTER -> initialHabit.targetCount.toString()
                HabitType.COUNTER -> initialHabit.targetCount.toString()
                else -> "2"
            }
        )
    }
    var unitLabel by remember(initialHabit) { mutableStateOf(initialHabit?.unitLabel.orEmpty()) }
    var showNameError by remember { mutableStateOf(false) }

    val quickUnits = remember(habitType) {
        if (habitType == HabitType.WEEKLY_COUNTER) {
            listOf("hours", "sessions", "km", "pages", "workouts")
        } else {
            listOf("liters", "glasses", "min", "pages", "servings", "km")
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = Color.Transparent
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = if (initialHabit == null) stringResource(R.string.new_habit) else stringResource(R.string.edit_habit),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (initialHabit == null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Quick suggestions",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DefaultHabitTemplates.forEach { tpl ->
                        FilterChip(
                            selected = name == tpl.title,
                            onClick = {
                                name = tpl.title
                                cue = tpl.cue
                                habitType = tpl.type
                                category = tpl.category
                                icon = tpl.icon
                                accent = tpl.accent
                                timeOfDay = tpl.timeOfDay
                                targetText = tpl.targetCount.toString()
                                unitLabel = tpl.unitLabel
                                showNameError = false
                            },
                            shape = CircleShape,
                            border = null,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = tpl.icon.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(tpl.title) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Habit goal type",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HabitType.entries.forEach { option ->
                        val selected = habitType == option
                        Surface(
                            onClick = {
                                habitType = option
                                if (option == HabitType.COUNTER && unitLabel.isBlank()) {
                                    unitLabel = "glasses"
                                    if ((targetText.toIntOrNull() ?: 0) < 1) targetText = "2"
                                } else if (option == HabitType.WEEKLY_COUNTER && unitLabel.isBlank()) {
                                    unitLabel = "hours"
                                    targetText = "5"
                                }
                            },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("type_option_${option.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 2.dp)
                            ) {
                                Text(
                                    text = option.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = habitType.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isNotBlank()) showNameError = false
                },
                label = { Text("Habit name") },
                placeholder = {
                    Text(
                        when (habitType) {
                            HabitType.BINARY -> "e.g. Meditate 10 minutes"
                            HabitType.COUNTER -> "e.g. Drink water"
                            HabitType.WEEKLY_COUNTER -> "e.g. Deep work or Cardio"
                            HabitType.ABSTINENCE -> "e.g. Sugar Free or No Caffeine"
                        }
                    )
                },
                isError = showNameError,
                supportingText = if (showNameError) {
                    { Text("Please enter a habit name") }
                } else null,
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_name_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = cue,
                onValueChange = { cue = it },
                label = { Text("Cue or note (optional)") },
                placeholder = { Text("e.g. Right after morning coffee") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_cue_input")
            )

            AnimatedVisibility(visible = habitType.isAnyCounter) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (habitType == HabitType.WEEKLY_COUNTER) {
                                "Weekly target & unit"
                            } else {
                                "Daily target & unit"
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val currentTarget = targetText.toIntOrNull() ?: 1
                            Surface(
                                onClick = {
                                    if (currentTarget > 1) targetText = (currentTarget - 1).toString()
                                },
                                enabled = currentTarget > 1,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.size(width = 54.dp, height = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease target")
                                }
                            }

                            OutlinedTextField(
                                value = targetText,
                                onValueChange = { input ->
                                    targetText = input.filter { it.isDigit() }.take(3)
                                },
                                label = {
                                    Text(
                                        if (habitType == HabitType.WEEKLY_COUNTER) "Weekly target"
                                        else "Daily target"
                                    )
                                },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                colors = fieldColors,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("habit_target_input")
                            )

                            Surface(
                                onClick = {
                                    targetText = (currentTarget + 1).coerceAtMost(999).toString()
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(width = 54.dp, height = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Increase target",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = unitLabel,
                            onValueChange = { unitLabel = it },
                            label = { Text("Unit (e.g. hours, liters, glasses)") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("habit_unit_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickUnits.forEach { preset ->
                                FilterChip(
                                    selected = unitLabel.equals(preset, ignoreCase = true),
                                    onClick = { unitLabel = preset },
                                    shape = CircleShape,
                                    border = null,
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    label = { Text(preset) }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Category (optional)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = category == null,
                    onClick = { category = null },
                    shape = CircleShape,
                    border = null,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    label = { Text("None") },
                    modifier = Modifier.testTag("cat_option_none")
                )
                HabitCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        shape = CircleShape,
                        border = null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        label = { Text(cat.label) },
                        modifier = Modifier.testTag("cat_option_${cat.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Icon & accent",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HabitIcon.entries.forEach { item ->
                    val selected = icon == item
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            .clickable { icon = item },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HabitAccent.entries.forEach { item ->
                    val selected = accent == item
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(item.color)
                            .clickable { accent = item },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = item.label,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = habitType != HabitType.WEEKLY_COUNTER) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Weekly schedule",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TextButton(
                                onClick = { daysMask = 0b1111111 },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) { Text("Daily") }
                            TextButton(
                                onClick = { daysMask = 0b0011111 },
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) { Text("Mon–Fri") }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        (0..6).forEach { dayIndex ->
                            val bit = 1 shl dayIndex
                            val selected = (daysMask and bit) != 0
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                    .clickable {
                                        val next = daysMask xor bit
                                        if (next != 0) daysMask = next
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = SimpleDate.weekdayLetter(dayIndex),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HabitTimeOfDay.entries.forEach { tod ->
                    FilterChip(
                        selected = timeOfDay == tod,
                        onClick = { timeOfDay = tod },
                        shape = CircleShape,
                        border = null,
                        label = { Text(tod.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    if (name.isBlank()) {
                        showNameError = true
                    } else {
                        val isSingleUnit = habitType == HabitType.BINARY || habitType == HabitType.ABSTINENCE
                        val goal = if (isSingleUnit) {
                            1
                        } else {
                            (targetText.toIntOrNull() ?: 1).coerceIn(1, 999)
                        }
                        onSave(
                            initialHabit?.id,
                            name,
                            cue,
                            habitType,
                            category,
                            icon,
                            accent,
                            timeOfDay,
                            if (habitType == HabitType.WEEKLY_COUNTER) 0b1111111 else daysMask,
                            goal,
                            if (isSingleUnit) "" else unitLabel
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_habit_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (initialHabit == null) "Create habit" else "Save changes",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchivedHabitsSheet(
    archivedHabits: List<HabitWithDayStatus>,
    onRestore: (Long) -> Unit,
    onOpenDetail: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.archived_habits),
                style = MaterialTheme.typography.headlineSmall
            )
            if (archivedHabits.isEmpty()) {
                Text(
                    text = "No archived habits right now.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                archivedHabits.forEach { status ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .clickable {
                                onDismiss()
                                onOpenDetail(status.habit.id)
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = status.habit.icon.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(status.habit.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    status.habit.targetDescription(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onRestore(status.habit.id) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Unarchive,
                                    contentDescription = stringResource(R.string.restore)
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
fun QuickNoteDialog(
    habitName: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var note by remember(initialNote) { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text(text = "Note for $habitName", style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("How did it go?") },
                placeholder = { Text("Write a quick reflection...") },
                minLines = 2,
                maxLines = 4,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(note) },
                shape = CircleShape
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shape = CircleShape
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AbstinenceSlipSheet(
    habit: HabitItem,
    selectedDate: SimpleDate,
    currentStreak: Int,
    slipsForDay: List<HabitSlipLog>,
    suggestedNotes: List<String>,
    onLogSlip: (note: String) -> Unit,
    onDeleteSlip: (slipId: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    var note by remember(habit.id, selectedDate.epochDay) { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                            .size(44.dp)
                            .clip(
                                if (slipsForDay.isEmpty()) ExpressiveShapes.Starburst12
                                else habit.category.expressiveShape()
                            )
                            .background(
                                if (slipsForDay.isEmpty()) habit.accent.color.copy(alpha = 0.18f)
                                else AccentTerracotta.copy(alpha = 0.18f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = habit.icon.icon,
                            contentDescription = null,
                            tint = if (slipsForDay.isEmpty()) habit.accent.color else AccentTerracotta,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.headlineSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedDate.formatHeader(),
                            style = RitmoTextStyles.MonoDate,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (slipsForDay.isEmpty()) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        AccentTerracotta.copy(alpha = 0.16f)
                    }
                ) {
                    Text(
                        text = if (slipsForDay.isEmpty()) {
                            "${currentStreak.toString().padStart(2, '0')}D CLEAN"
                        } else {
                            "${slipsForDay.size} ${if (slipsForDay.size == 1) "SLIP" else "SLIPS"}"
                        },
                        style = RitmoTextStyles.MonoBadge,
                        color = if (slipsForDay.isEmpty()) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            AccentTerracotta
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Add a short note (optional)") },
                placeholder = { Text("e.g. ice cream, pastry, soda") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = AccentTerracotta,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("slip_note_input")
            )

            if (suggestedNotes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick 1-tap from past notes",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestedNotes.forEach { previousNote ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onLogSlip(previousNote)
                                    onDismiss()
                                },
                                shape = CircleShape,
                                border = null,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = AccentTerracotta,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(previousNote) },
                                modifier = Modifier.testTag("slip_quick_chip_${previousNote}")
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLogSlip(note)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_log_slip_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentTerracotta,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (note.isBlank()) "Log slip without note" else "Log slip: \"${note.trim()}\"",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (slipsForDay.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Logged on ${selectedDate.formatShort()}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    slipsForDay.forEach { slip ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = slip.note.ifBlank { "Slip logged" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = slip.formattedTime,
                                        style = RitmoTextStyles.MonoBadge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDeleteSlip(slip.id)
                                    },
                                    modifier = Modifier.testTag("delete_slip_${slip.id}")
                                ) {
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BinaryFailureSheet(
    habit: HabitItem,
    selectedDate: SimpleDate,
    isAlreadyFailed: Boolean,
    initialNote: String,
    suggestedNotes: List<String>,
    onSaveFailed: (note: String) -> Unit,
    onClearFailed: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    var note by remember(habit.id, selectedDate.epochDay, initialNote) {
        mutableStateOf(if (isAlreadyFailed) initialNote else "")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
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
                            .size(44.dp)
                            .clip(habit.category.expressiveShape())
                            .background(AccentTerracotta.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = habit.icon.icon,
                            contentDescription = null,
                            tint = AccentTerracotta,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.headlineSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = selectedDate.formatHeader(),
                            style = RitmoTextStyles.MonoDate,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = AccentTerracotta.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "OFF-PLAN",
                        style = RitmoTextStyles.MonoBadge,
                        color = AccentTerracotta,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("What happened? (optional)") },
                placeholder = { Text("e.g. Pastry at work, late takeout, busy morning") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = AccentTerracotta,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("binary_failure_note_input")
            )

            if (suggestedNotes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick 1-tap from recent notes",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        suggestedNotes.forEach { previousNote ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSaveFailed(previousNote)
                                    onDismiss()
                                },
                                shape = CircleShape,
                                border = null,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = MaterialTheme.colorScheme.onSurface
                                ),
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = null,
                                        tint = AccentTerracotta,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(previousNote) },
                                modifier = Modifier.testTag("binary_failure_quick_chip_$previousNote")
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSaveFailed(note)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_binary_failure_button"),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentTerracotta,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = when {
                        isAlreadyFailed && note.isBlank() -> "Save without note"
                        isAlreadyFailed -> "Update note: \"${note.trim()}\""
                        note.isBlank() -> "Mark off-plan without note"
                        else -> "Mark off-plan: \"${note.trim()}\""
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (isAlreadyFailed) {
                TextButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClearFailed()
                        onDismiss()
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("clear_binary_failure_button")
                ) {
                    Text(
                        text = "Clear off-plan status",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
