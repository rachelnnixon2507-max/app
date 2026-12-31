package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ActivityEntry
import com.example.ui.components.ClearAllDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivitySheet
import com.example.ui.components.labelRes
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.WeekScreen
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusLimeTint
import com.example.ui.theme.CampusMutedGreen
import com.example.ui.theme.CampusOutline
import com.example.ui.theme.CampusSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampusFitApp(viewModel: CampusFitViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showLogSheet by rememberSaveable { mutableStateOf(false) }
    var showGoalDialog by rememberSaveable { mutableStateOf(false) }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    // Refresh local calendar date whenever app resumes
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Automatically refresh date at local midnight while app remains open
    LaunchedEffect(viewModel, state.todayDay) {
        while (isActive) {
            val waitMillis = viewModel.millisUntilNextMidnight()
            delay(waitMillis)
            viewModel.refreshDate()
        }
    }

    fun showUndoDeleteSnackbar(deleted: ActivityEntry) {
        val label = context.getString(deleted.type.labelRes())
        val message = context.getString(R.string.snackbar_entry_deleted, label, deleted.minutes)
        val undoLabel = context.getString(R.string.action_undo)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreActivity(deleted)
            }
        }
    }

    Scaffold(
        containerColor = CampusBackground,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CampusBackground,
                    titleContentColor = CampusDeepGreen
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(CampusLime)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = CampusDeepGreen
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("clear_all_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = stringResource(R.string.cd_clear_all),
                            tint = CampusDeepGreen
                        )
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = CampusDeepGreen,
                    contentColor = CampusSurface,
                    actionColor = CampusLime,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = CampusOutline, thickness = 1.dp)
                NavigationBar(
                    containerColor = CampusSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    NavigationBarItem(
                        selected = state.selectedTab == CampusFitTab.TODAY,
                        onClick = { viewModel.selectTab(CampusFitTab.TODAY) },
                        icon = {
                            Icon(
                                imageVector = if (state.selectedTab == CampusFitTab.TODAY) {
                                    Icons.Rounded.Today
                                } else {
                                    Icons.Outlined.Today
                                },
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.tab_today),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CampusDeepGreen,
                            selectedTextColor = CampusDeepGreen,
                            indicatorColor = CampusLimeTint,
                            unselectedIconColor = CampusMutedGreen,
                            unselectedTextColor = CampusMutedGreen
                        ),
                        modifier = Modifier.testTag("nav_today")
                    )
                    NavigationBarItem(
                        selected = state.selectedTab == CampusFitTab.WEEK,
                        onClick = { viewModel.selectTab(CampusFitTab.WEEK) },
                        icon = {
                            Icon(
                                imageVector = if (state.selectedTab == CampusFitTab.WEEK) {
                                    Icons.Rounded.BarChart
                                } else {
                                    Icons.Outlined.BarChart
                                },
                                contentDescription = null
                            )
                        },
                        label = {
                            Text(
                                text = stringResource(R.string.tab_week),
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CampusDeepGreen,
                            selectedTextColor = CampusDeepGreen,
                            indicatorColor = CampusLimeTint,
                            unselectedIconColor = CampusMutedGreen,
                            unselectedTextColor = CampusMutedGreen
                        ),
                        modifier = Modifier.testTag("nav_week")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val contentModifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)

            when (state.selectedTab) {
                CampusFitTab.TODAY -> {
                    TodayScreen(
                        state = state,
                        onOpenLogSheet = { showLogSheet = true },
                        onEditGoal = { showGoalDialog = true },
                        onAddWater = { viewModel.addWater() },
                        onUndoWater = {
                            val removed = viewModel.undoLastWaterToday()
                            if (removed != null) {
                                val message = context.getString(R.string.snackbar_water_undone)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar(
                                        message = message,
                                        duration = SnackbarDuration.Short
                                    )
                                }
                            }
                        },
                        onDeleteActivity = { entry ->
                            val deleted = viewModel.deleteActivity(entry.id)
                            if (deleted != null) showUndoDeleteSnackbar(deleted)
                        },
                        modifier = contentModifier
                    )
                }

                CampusFitTab.WEEK -> {
                    WeekScreen(
                        state = state,
                        onSelectDay = { iso -> viewModel.selectWeekDay(iso) },
                        onDeleteActivity = { entry ->
                            val deleted = viewModel.deleteActivity(entry.id)
                            if (deleted != null) showUndoDeleteSnackbar(deleted)
                        },
                        modifier = contentModifier
                    )
                }
            }
        }
    }

    if (showLogSheet) {
        LogActivitySheet(
            onDismiss = { showLogSheet = false },
            onSave = { type, minutes ->
                viewModel.logActivity(type, minutes)
                showLogSheet = false
            }
        )
    }

    if (showGoalDialog) {
        EditGoalDialog(
            currentGoalMinutes = state.dailyGoalMinutes,
            onDismiss = { showGoalDialog = false },
            onSaveGoal = { newGoal ->
                if (viewModel.updateDailyGoal(newGoal)) {
                    showGoalDialog = false
                    val msg = context.getString(R.string.snackbar_goal_saved, newGoal)
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(
                            message = msg,
                            duration = SnackbarDuration.Short
                        )
                    }
                }
            }
        )
    }

    if (showClearDialog) {
        ClearAllDialog(
            onDismiss = { showClearDialog = false },
            onConfirmClear = {
                viewModel.clearAll()
                showClearDialog = false
                val msg = context.getString(R.string.snackbar_cleared)
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = msg,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        )
    }
}
