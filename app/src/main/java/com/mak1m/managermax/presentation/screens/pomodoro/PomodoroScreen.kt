package com.mak1m.managermax.presentation.screens.pomodoro

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mak1m.managermax.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(
    viewModel: PomodoroViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showTaskSelector by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    val phaseColor = when (uiState.currentPhase) {
        PomodoroPhase.WORK -> MaterialTheme.colorScheme.primary
        PomodoroPhase.SHORT_BREAK -> MaterialTheme.colorScheme.tertiary
        PomodoroPhase.LONG_BREAK -> MaterialTheme.colorScheme.secondary
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pomodoro_timer)) },
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Settings, stringResource(R.string.settings))
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Phase indicator
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = phaseColor.copy(alpha = 0.1f)
                )
            ) {
                Text(
                    text = when (uiState.currentPhase) {
                        PomodoroPhase.WORK -> stringResource(R.string.focus_time)
                        PomodoroPhase.SHORT_BREAK -> stringResource(R.string.short_break)
                        PomodoroPhase.LONG_BREAK -> stringResource(R.string.long_break)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    color = phaseColor
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Circular timer
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                val progress = if (uiState.totalTime > 0) {
                    1f - (uiState.timeRemaining.toFloat() / uiState.totalTime.toFloat())
                } else 0f

                CircularProgressIndicator(
                    progress = progress,
                    modifier = Modifier.fillMaxSize(),
                    color = phaseColor,
                    trackColor = phaseColor.copy(alpha = 0.2f),
                    strokeWidth = 12.dp
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatTime(uiState.timeRemaining),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 56.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    if (uiState.selectedTask != null) {
                        Text(
                            text = uiState.selectedTask!!.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Controls
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!uiState.isRunning && !uiState.isPaused) {
                    // Start button
                    FilledTonalButton(
                        onClick = { viewModel.startTimer() },
                        modifier = Modifier.size(80.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = phaseColor.copy(alpha = 0.2f)
                        )
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.start),
                            modifier = Modifier.size(40.dp),
                            tint = phaseColor
                        )
                    }
                } else {
                    // Pause/Resume
                    FilledTonalButton(
                        onClick = {
                            if (uiState.isRunning) {
                                viewModel.pauseTimer()
                            } else {
                                viewModel.startTimer()
                            }
                        },
                        modifier = Modifier.size(80.dp)
                    ) {
                        Icon(
                            if (uiState.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (uiState.isRunning) stringResource(R.string.pause) else stringResource(R.string.resume),
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    // Stop
                    OutlinedButton(
                        onClick = { viewModel.stopTimer() },
                        modifier = Modifier.size(80.dp)
                    ) {
                        Icon(
                            Icons.Default.Stop,
                            contentDescription = stringResource(R.string.stop),
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    // Skip
                    OutlinedButton(
                        onClick = { viewModel.skipPhase() },
                        modifier = Modifier.size(80.dp)
                    ) {
                        Icon(
                            Icons.Default.SkipNext,
                            contentDescription = stringResource(R.string.skip),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Task selector button
            TextButton(onClick = { showTaskSelector = true }) {
                Text(
                    text = uiState.selectedTask?.title ?: stringResource(R.string.select_task),
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    title = stringResource(R.string.session),
                    value = "${uiState.completedPomodoros}",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatCard(
                    title = stringResource(R.string.today_stat),
                    value = "${uiState.todayPomodoros}",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Pomodoro indicators - visual dots showing progress
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                repeat(uiState.settings.pomodorosBeforeLongBreak) { index ->
                    val isCompleted = index < (uiState.completedPomodoros % uiState.settings.pomodorosBeforeLongBreak)
                    val isCurrent = index == (uiState.completedPomodoros % uiState.settings.pomodorosBeforeLongBreak) &&
                            uiState.currentPhase == PomodoroPhase.WORK

                    val color = when {
                        isCompleted -> phaseColor
                        isCurrent -> phaseColor.copy(alpha = 0.5f)
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = if (isCompleted) color else Color.Transparent,
                                shape = CircleShape
                            )
                            .then(
                                if (!isCompleted) {
                                    Modifier.border(2.dp, color, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
            }
        }
    }

    // Task selector dialog
    if (showTaskSelector) {
        AlertDialog(
            onDismissRequest = { showTaskSelector = false },
            title = { Text(stringResource(R.string.select_task)) },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            viewModel.selectTask(null)
                            showTaskSelector = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.no_task_free_focus))
                    }
                    uiState.availableTasks.forEach { task ->
                        TextButton(
                            onClick = {
                                viewModel.selectTask(task)
                                showTaskSelector = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = task.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTaskSelector = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Settings dialog
    if (showSettings) {
        PomodoroSettingsDialog(
            settings = uiState.settings,
            onDismiss = { showSettings = false },
            onSave = { newSettings ->
                viewModel.updateSettings(newSettings)
                showSettings = false
            }
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PomodoroSettingsDialog(
    settings: PomodoroSettings,
    onDismiss: () -> Unit,
    onSave: (PomodoroSettings) -> Unit
) {
    var workMinutes by remember { mutableStateOf((settings.workDuration / 60000).toInt()) }
    var shortBreakMinutes by remember { mutableStateOf((settings.shortBreakDuration / 60000).toInt()) }
    var longBreakMinutes by remember { mutableStateOf((settings.longBreakDuration / 60000).toInt()) }
    var pomodorosBeforeLongBreak by remember { mutableStateOf(settings.pomodorosBeforeLongBreak) }
    var autoStartBreaks by remember { mutableStateOf(settings.autoStartBreaks) }
    var autoStartWork by remember { mutableStateOf(settings.autoStartWork) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pomodoro_settings)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Work duration
                Text(stringResource(R.string.work_duration_min, workMinutes))
                Slider(
                    value = workMinutes.toFloat(),
                    onValueChange = { workMinutes = it.toInt() },
                    valueRange = 15f..60f,
                    steps = 8
                )

                // Short break
                Text(stringResource(R.string.short_break_min, shortBreakMinutes))
                Slider(
                    value = shortBreakMinutes.toFloat(),
                    onValueChange = { shortBreakMinutes = it.toInt() },
                    valueRange = 3f..15f,
                    steps = 11
                )

                // Long break
                Text(stringResource(R.string.long_break_min, longBreakMinutes))
                Slider(
                    value = longBreakMinutes.toFloat(),
                    onValueChange = { longBreakMinutes = it.toInt() },
                    valueRange = 10f..30f,
                    steps = 19
                )

                // Pomodoros before long break
                Text(stringResource(R.string.pomodoros_before_long_break, pomodorosBeforeLongBreak))
                Slider(
                    value = pomodorosBeforeLongBreak.toFloat(),
                    onValueChange = { pomodorosBeforeLongBreak = it.toInt() },
                    valueRange = 2f..6f,
                    steps = 3
                )

                // Auto-start options
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.auto_start_breaks))
                    Switch(checked = autoStartBreaks, onCheckedChange = { autoStartBreaks = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.auto_start_work))
                    Switch(checked = autoStartWork, onCheckedChange = { autoStartWork = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        PomodoroSettings(
                            workDuration = workMinutes * 60000L,
                            shortBreakDuration = shortBreakMinutes * 60000L,
                            longBreakDuration = longBreakMinutes * 60000L,
                            pomodorosBeforeLongBreak = pomodorosBeforeLongBreak,
                            autoStartBreaks = autoStartBreaks,
                            autoStartWork = autoStartWork
                        )
                    )
                }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private fun formatTime(millis: Long): String {
    val minutes = (millis / (1000 * 60)) % 60
    val seconds = (millis / 1000) % 60
    return String.format("%02d:%02d", minutes, seconds)
}
