package com.mak1m.managermax.presentation.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.mak1m.managermax.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDarkModeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings)) }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
            ) {
                // Appearance
                SettingsSection(title = stringResource(R.string.appearance)) {
                    SettingsItem(
                        icon = Icons.Default.DarkMode,
                        title = stringResource(R.string.dark_mode),
                        subtitle = when (uiState.darkMode) {
                            DarkMode.LIGHT -> stringResource(R.string.theme_light)
                            DarkMode.DARK -> stringResource(R.string.theme_dark)
                            DarkMode.SYSTEM -> stringResource(R.string.theme_system)
                        },
                        onClick = { showDarkModeDialog = true }
                    )
                }

                // Notifications
                SettingsSection(title = stringResource(R.string.notifications)) {
                    SettingsSwitch(
                        icon = Icons.Default.Notifications,
                        title = stringResource(R.string.enable_notifications),
                        subtitle = stringResource(R.string.receive_task_reminders),
                        checked = uiState.notificationsEnabled,
                        onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                    )

                    if (uiState.notificationsEnabled) {
                        SettingsSwitch(
                            icon = Icons.Default.VolumeUp,
                            title = stringResource(R.string.sound),
                            subtitle = stringResource(R.string.play_notification_sounds),
                            checked = uiState.soundEnabled,
                            onCheckedChange = { viewModel.setSoundEnabled(it) }
                        )

                        SettingsSwitch(
                            icon = Icons.Default.Vibration,
                            title = stringResource(R.string.vibration),
                            subtitle = stringResource(R.string.vibrate_on_notifications),
                            checked = uiState.vibrationEnabled,
                            onCheckedChange = { viewModel.setVibrationEnabled(it) }
                        )
                    }
                }

                // Pomodoro Settings
                SettingsSection(title = stringResource(R.string.pomodoro_timer_settings)) {
                    SettingsSlider(
                        icon = Icons.Default.Timer,
                        title = stringResource(R.string.work_duration),
                        value = uiState.defaultPomodoroMinutes,
                        valueRange = 15..60,
                        valueSuffix = " " + stringResource(R.string.minutes),
                        onValueChange = { viewModel.setPomodoroMinutes(it) }
                    )

                    SettingsSlider(
                        icon = Icons.Default.Coffee,
                        title = stringResource(R.string.short_break),
                        value = uiState.defaultShortBreakMinutes,
                        valueRange = 3..15,
                        valueSuffix = " " + stringResource(R.string.minutes),
                        onValueChange = { viewModel.setShortBreakMinutes(it) }
                    )

                    SettingsSlider(
                        icon = Icons.Default.Weekend,
                        title = stringResource(R.string.long_break),
                        value = uiState.defaultLongBreakMinutes,
                        valueRange = 10..30,
                        valueSuffix = " " + stringResource(R.string.minutes),
                        onValueChange = { viewModel.setLongBreakMinutes(it) }
                    )

                    SettingsSlider(
                        icon = Icons.Default.Repeat,
                        title = stringResource(R.string.pomodoros_before_long_break_setting),
                        value = uiState.pomodorosBeforeLongBreak,
                        valueRange = 2..6,
                        valueSuffix = "",
                        onValueChange = { viewModel.setPomodorosBeforeLongBreak(it) }
                    )
                }

                // GTD Settings
                SettingsSection(title = stringResource(R.string.gtd_productivity)) {
                    SettingsSwitch(
                        icon = Icons.Default.Alarm,
                        title = stringResource(R.string.daily_planning_reminder),
                        subtitle = stringResource(R.string.remind_to_review_daily),
                        checked = uiState.dailyReminderEnabled,
                        onCheckedChange = { viewModel.setDailyReminderEnabled(it) }
                    )

                    SettingsSwitch(
                        icon = Icons.Default.EventRepeat,
                        title = stringResource(R.string.weekly_review),
                        subtitle = stringResource(R.string.remind_for_gtd_review),
                        checked = uiState.weeklyReviewEnabled,
                        onCheckedChange = { viewModel.setWeeklyReviewEnabled(it) }
                    )
                }

                // About
                SettingsSection(title = stringResource(R.string.about)) {
                    SettingsItem(
                        icon = Icons.Default.Info,
                        title = stringResource(R.string.version),
                        subtitle = stringResource(R.string.version_number),
                        onClick = { }
                    )

                    SettingsItem(
                        icon = Icons.Default.Code,
                        title = stringResource(R.string.open_source_licenses),
                        subtitle = stringResource(R.string.view_third_party_licenses),
                        onClick = { }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }

    // Dark mode dialog
    if (showDarkModeDialog) {
        AlertDialog(
            onDismissRequest = { showDarkModeDialog = false },
            title = { Text(stringResource(R.string.dark_mode)) },
            text = {
                Column {
                    DarkMode.values().forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.darkMode == mode,
                                onClick = {
                                    viewModel.setDarkMode(mode)
                                    showDarkModeDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (mode) {
                                    DarkMode.LIGHT -> stringResource(R.string.theme_light)
                                    DarkMode.DARK -> stringResource(R.string.theme_dark)
                                    DarkMode.SYSTEM -> stringResource(R.string.theme_system)
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDarkModeDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        content()
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
    }
}

@Composable
private fun SettingsItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsSwitch(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SettingsSlider(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: Int,
    valueRange: IntRange,
    valueSuffix: String,
    onValueChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "$value$valueSuffix",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
            steps = valueRange.last - valueRange.first - 1,
            modifier = Modifier.padding(start = 40.dp)
        )
    }
}
