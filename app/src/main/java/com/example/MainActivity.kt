package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.BinaryDayStatus
import com.example.data.model.HabitItem
import com.example.data.model.HabitWithDayStatus
import com.example.ui.HabitViewModel
import com.example.ui.RitmoUiState
import com.example.ui.components.AbstinenceSlipSheet
import com.example.ui.components.ArchivedHabitsSheet
import com.example.ui.components.BinaryFailureSheet
import com.example.ui.components.HabitEditorSheet
import com.example.ui.components.QuickNoteDialog
import com.example.ui.screens.HabitDetailScreen
import com.example.ui.screens.HeatmapScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.RitmoTheme

object RitmoRoutes {
    const val TABS = "tabs"
    const val TODAY = "today"
    const val OVERVIEW = "overview"
    const val HEATMAP = "heatmap"
    const val DETAIL = "detail/{habitId}"
    fun detail(habitId: Long): String = "detail/$habitId"
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RitmoTheme(dynamicColor = false) {
                RitmoApp()
            }
        }
    }
}

@Composable
fun RitmoApp(viewModel: HabitViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()

    val haptics = LocalHapticFeedback.current
    var selectedTabRoute by rememberSaveable { mutableStateOf(RitmoRoutes.TODAY) }
    var showEditorSheet by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<HabitItem?>(null) }
    var noteTarget by remember { mutableStateOf<HabitWithDayStatus?>(null) }
    var slipLogHabitId by remember { mutableStateOf<Long?>(null) }
    var binaryFailureHabitId by remember { mutableStateOf<Long?>(null) }
    var showArchivedSheet by remember { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentNavRoute = navBackStackEntry?.destination?.route
    val showBottomChrome = currentNavRoute == null || currentNavRoute == RitmoRoutes.TABS

    val tabs = remember {
        listOf(
            NavTab(RitmoRoutes.TODAY, R.string.nav_today, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
            NavTab(RitmoRoutes.OVERVIEW, R.string.nav_overview, Icons.Rounded.CalendarViewWeek, Icons.Outlined.CalendarViewWeek),
            NavTab(RitmoRoutes.HEATMAP, R.string.nav_heatmap, Icons.Rounded.GridView, Icons.Outlined.GridView)
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = if (showBottomChrome) 94.dp else 12.dp)
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val readyState = uiState) {
                is RitmoUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is RitmoUiState.Ready -> {
                    NavHost(
                        navController = navController,
                        startDestination = RitmoRoutes.TABS,
                        enterTransition = { fadeIn(animationSpec = tween(220)) },
                        exitTransition = { fadeOut(animationSpec = tween(180)) },
                        popEnterTransition = { fadeIn(animationSpec = tween(220)) },
                        popExitTransition = { fadeOut(animationSpec = tween(180)) },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(RitmoRoutes.TABS) {
                            BackHandler(enabled = selectedTabRoute != RitmoRoutes.TODAY) {
                                selectedTabRoute = RitmoRoutes.TODAY
                            }
                            AnimatedContent(
                                targetState = selectedTabRoute,
                                transitionSpec = {
                                    val order = listOf(RitmoRoutes.TODAY, RitmoRoutes.OVERVIEW, RitmoRoutes.HEATMAP)
                                    val fromIndex = order.indexOf(initialState)
                                    val toIndex = order.indexOf(targetState)
                                    val movingForward = toIndex >= fromIndex
                                    val enter = slideInHorizontally(
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioNoBouncy,
                                            stiffness = Spring.StiffnessMediumLow
                                        ),
                                        initialOffsetX = { width -> if (movingForward) width / 8 else -width / 8 }
                                    ) + fadeIn(animationSpec = tween(220))
                                    val exit = slideOutHorizontally(
                                        animationSpec = tween(170),
                                        targetOffsetX = { width -> if (movingForward) -width / 10 else width / 10 }
                                    ) + fadeOut(animationSpec = tween(150))
                                    enter togetherWith exit
                                },
                                label = "main_tab_transition",
                                modifier = Modifier.fillMaxSize()
                            ) { activeTab ->
                                when (activeTab) {
                                    RitmoRoutes.TODAY -> {
                                        TodayScreen(
                                            state = readyState,
                                            onSelectDate = viewModel::selectDate,
                                            onShiftWeek = viewModel::shiftWeek,
                                            onJumpToday = viewModel::jumpToToday,
                                            onSelectCategory = viewModel::selectCategoryFilter,
                                            onToggleHabit = { habit ->
                                                viewModel.toggleHabitOnDay(habit, readyState.selectedDate.epochDay)
                                            },
                                            onAdjustCount = { habit, delta ->
                                                viewModel.adjustHabitCount(habit, readyState.selectedDate.epochDay, delta)
                                            },
                                            onOpenHabitDetail = { habitId ->
                                                navController.navigate(RitmoRoutes.detail(habitId))
                                            },
                                            onOpenNote = { status -> noteTarget = status },
                                            onOpenSlipLogger = { status -> slipLogHabitId = status.habit.id },
                                            onSetBinaryStatus = { habit, binaryStatus ->
                                                viewModel.setBinaryStatus(
                                                    habit = habit,
                                                    epochDay = readyState.selectedDate.epochDay,
                                                    status = binaryStatus
                                                )
                                            },
                                            onOpenBinaryFailure = { status ->
                                                binaryFailureHabitId = status.habit.id
                                            },
                                            onCreateHabit = {
                                                editingHabit = null
                                                showEditorSheet = true
                                            },
                                            onQuickAddTemplate = viewModel::createFromTemplate,
                                            onOpenArchived = { showArchivedSheet = true }
                                        )
                                    }

                                    RitmoRoutes.OVERVIEW -> {
                                        OverviewScreen(
                                            state = readyState,
                                            onSelectPeriod = viewModel::selectOverviewPeriod,
                                            onShiftPeriod = viewModel::shiftOverviewPeriod,
                                            onOpenHabitDetail = { habitId ->
                                                navController.navigate(RitmoRoutes.detail(habitId))
                                            }
                                        )
                                    }

                                    else -> {
                                        HeatmapScreen(
                                            state = readyState,
                                            onSelectHabitFilter = viewModel::selectHeatmapHabitFilter,
                                            onShiftYear = viewModel::shiftHeatmapYear,
                                            onOpenHabitDetail = { habitId ->
                                                navController.navigate(RitmoRoutes.detail(habitId))
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        composable(
                            route = RitmoRoutes.DETAIL,
                            arguments = listOf(navArgument("habitId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val habitId = backStackEntry.arguments?.getLong("habitId") ?: 0L
                            val detailState by viewModel.observeHabitDetail(habitId)
                                .collectAsStateWithLifecycle(initialValue = null)

                            HabitDetailScreen(
                                detailState = detailState,
                                onBack = { navController.popBackStack() },
                                onToggleDay = viewModel::toggleHabitOnDay,
                                onLogSlip = viewModel::logAbstinenceSlip,
                                onDeleteSlip = viewModel::deleteAbstinenceSlip,
                                onEditHabit = { habit ->
                                    editingHabit = habit
                                    showEditorSheet = true
                                },
                                onArchiveToggle = viewModel::setArchived,
                                onDeleteHabit = viewModel::deleteHabit
                            )
                        }
                    }
                }
            }

            if (showBottomChrome) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FloatingPillNavigationBar(
                        tabs = tabs,
                        currentRoute = selectedTabRoute,
                        onSelectTab = { route ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTabRoute = route
                        },
                        modifier = Modifier.weight(1f)
                    )

                    AnimatedVisibility(
                        visible = selectedTabRoute == RitmoRoutes.TODAY || selectedTabRoute == RitmoRoutes.OVERVIEW,
                        enter = fadeIn(tween(180)) + scaleIn(
                            initialScale = 0.82f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        ) + expandHorizontally(
                            expandFrom = Alignment.End,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.82f) + shrinkHorizontally(
                            shrinkTowards = Alignment.End,
                            animationSpec = spring(stiffness = Spring.StiffnessMedium)
                        )
                    ) {
                        FloatingActionButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                editingHabit = null
                                showEditorSheet = true
                            },
                            shape = CircleShape,
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 8.dp,
                                pressedElevation = 10.dp
                            ),
                            modifier = Modifier
                                .size(62.dp)
                                .testTag("fab_new_habit")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.new_habit),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditorSheet) {
        HabitEditorSheet(
            initialHabit = editingHabit,
            onDismiss = {
                showEditorSheet = false
                editingHabit = null
            },
            onSave = { id, name, cue, type, category, icon, accent, timeOfDay, daysMask, targetCount, unit ->
                viewModel.saveHabit(
                    id = id,
                    name = name,
                    cue = cue,
                    type = type,
                    category = category,
                    icon = icon,
                    accent = accent,
                    timeOfDay = timeOfDay,
                    targetDaysMask = daysMask,
                    targetCount = targetCount,
                    unitLabel = unit
                )
                showEditorSheet = false
                editingHabit = null
            }
        )
    }

    val readyState = uiState as? RitmoUiState.Ready
    if (showArchivedSheet && readyState != null) {
        ArchivedHabitsSheet(
            archivedHabits = readyState.archivedHabits,
            onRestore = { id -> viewModel.setArchived(id, false) },
            onOpenDetail = { id -> navController.navigate(RitmoRoutes.detail(id)) },
            onDismiss = { showArchivedSheet = false }
        )
    }

    val currentNoteTarget = noteTarget
    if (currentNoteTarget != null && readyState != null) {
        QuickNoteDialog(
            habitName = currentNoteTarget.habit.name,
            initialNote = currentNoteTarget.noteForDay,
            onDismiss = { noteTarget = null },
            onConfirm = { newNote ->
                viewModel.saveDayNote(
                    habit = currentNoteTarget.habit,
                    epochDay = readyState.selectedDate.epochDay,
                    note = newNote
                )
                noteTarget = null
            }
        )
    }

    val liveSlipTarget = remember(slipLogHabitId, readyState) {
        val id = slipLogHabitId ?: return@remember null
        if (readyState == null) return@remember null
        readyState.habitsForSelectedDay.firstOrNull { it.habit.id == id }
            ?: readyState.activeHabits.firstOrNull { it.habit.id == id }
    }
    if (liveSlipTarget != null && readyState != null) {
        AbstinenceSlipSheet(
            habit = liveSlipTarget.habit,
            selectedDate = readyState.selectedDate,
            currentStreak = liveSlipTarget.currentStreak,
            slipsForDay = liveSlipTarget.slipsForSelectedDay,
            suggestedNotes = liveSlipTarget.suggestedSlipNotes,
            onLogSlip = { note ->
                viewModel.logAbstinenceSlip(
                    habit = liveSlipTarget.habit,
                    epochDay = readyState.selectedDate.epochDay,
                    note = note
                )
            },
            onDeleteSlip = viewModel::deleteAbstinenceSlip,
            onDismiss = { slipLogHabitId = null }
        )
    }

    val liveBinaryFailureTarget = remember(binaryFailureHabitId, readyState) {
        val id = binaryFailureHabitId ?: return@remember null
        if (readyState == null) return@remember null
        readyState.habitsForSelectedDay.firstOrNull { it.habit.id == id }
            ?: readyState.activeHabits.firstOrNull { it.habit.id == id }
    }
    if (liveBinaryFailureTarget != null && readyState != null) {
        BinaryFailureSheet(
            habit = liveBinaryFailureTarget.habit,
            selectedDate = readyState.selectedDate,
            isAlreadyFailed = liveBinaryFailureTarget.binaryStatus == BinaryDayStatus.FAILED,
            initialNote = liveBinaryFailureTarget.noteForDay,
            suggestedNotes = liveBinaryFailureTarget.suggestedFailureNotes,
            onSaveFailed = { note ->
                viewModel.setBinaryStatus(
                    habit = liveBinaryFailureTarget.habit,
                    epochDay = readyState.selectedDate.epochDay,
                    status = BinaryDayStatus.FAILED,
                    noteOverride = note
                )
            },
            onClearFailed = {
                viewModel.setBinaryStatus(
                    habit = liveBinaryFailureTarget.habit,
                    epochDay = readyState.selectedDate.epochDay,
                    status = BinaryDayStatus.UNLOGGED,
                    noteOverride = ""
                )
            },
            onDismiss = { binaryFailureHabitId = null }
        )
    }
}

@Composable
private fun FloatingPillNavigationBar(
    tabs: List<NavTab>,
    currentRoute: String?,
    onSelectTab: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.height(62.dp),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shadowElevation = 10.dp,
        tonalElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 5.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                val pillColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        Color.Transparent
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "floating_nav_pill_${tab.route}"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "floating_nav_content_${tab.route}"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .background(pillColor)
                        .clickable { onSelectTab(tab.route) }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("nav_tab_${tab.route}"),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.layout.Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = contentColor,
                            modifier = Modifier.size(21.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
