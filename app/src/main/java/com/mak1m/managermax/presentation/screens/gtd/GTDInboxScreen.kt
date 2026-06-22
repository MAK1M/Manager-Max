package com.mak1m.managermax.presentation.screens.gtd

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.mak1m.managermax.domain.model.Task

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GTDInboxScreen(
    onNavigateToTaskDetail: (Long) -> Unit,
    viewModel: GTDInboxViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var taskToProcess by remember { mutableStateOf<Task?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.inbox))
                        Text(
                            text = stringResource(R.string.items_to_process, uiState.inboxItems.size),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Quick add
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.quickAddText,
                        onValueChange = { viewModel.updateQuickAddText(it) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(stringResource(R.string.capture_anything)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = { viewModel.quickAddToInbox() },
                        enabled = uiState.quickAddText.isNotBlank()
                    ) {
                        Icon(Icons.Default.Add, stringResource(R.string.add_to_inbox))
                    }
                }
            }

            // Inbox help text
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.inbox_help_text),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Inbox items
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.inboxItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Inbox,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.inbox_zero),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.all_items_processed),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = uiState.inboxItems,
                        key = { it.id }
                    ) { task ->
                        InboxItemCard(
                            task = task,
                            onClick = { onNavigateToTaskDetail(task.id) },
                            onProcess = { taskToProcess = task },
                            onQuickDone = { viewModel.markAsDone(task) },
                            onDelete = { viewModel.deleteItem(task) }
                        )
                    }
                }
            }
        }
    }

    // Process dialog
    taskToProcess?.let { task ->
        ProcessInboxItemDialog(
            task = task,
            onDismiss = { taskToProcess = null },
            onNextActions = {
                viewModel.processToNextActions(task)
                taskToProcess = null
            },
            onSomeday = {
                viewModel.processToSomeday(task)
                taskToProcess = null
            },
            onReference = {
                viewModel.processToReference(task)
                taskToProcess = null
            },
            onDelete = {
                viewModel.deleteItem(task)
                taskToProcess = null
            }
        )
    }
}

@Composable
private fun InboxItemCard(
    task: Task,
    onClick: () -> Unit,
    onProcess: () -> Unit,
    onQuickDone: () -> Unit,
    onDelete: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onQuickDone) {
                Icon(
                    Icons.Default.CheckCircleOutline,
                    contentDescription = stringResource(R.string.mark_done),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                task.description?.let { description ->
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            IconButton(onClick = onProcess) {
                Icon(
                    Icons.Default.MoreVert,
                    contentDescription = stringResource(R.string.process),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ProcessInboxItemDialog(
    task: Task,
    onDismiss: () -> Unit,
    onNextActions: () -> Unit,
    onSomeday: () -> Unit,
    onReference: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.process_title, task.title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.what_to_do_with_item),
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                ProcessOption(
                    icon = Icons.Default.PlayArrow,
                    title = stringResource(R.string.next_actions),
                    description = stringResource(R.string.something_i_need_to_do),
                    onClick = onNextActions
                )

                ProcessOption(
                    icon = Icons.Default.Event,
                    title = stringResource(R.string.someday_maybe),
                    description = stringResource(R.string.for_future_consideration),
                    onClick = onSomeday
                )

                ProcessOption(
                    icon = Icons.Default.Folder,
                    title = stringResource(R.string.reference),
                    description = stringResource(R.string.keep_for_reference),
                    onClick = onReference
                )

                ProcessOption(
                    icon = Icons.Default.Delete,
                    title = stringResource(R.string.delete),
                    description = stringResource(R.string.not_needed),
                    onClick = onDelete,
                    isDestructive = true
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun ProcessOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (isDestructive) {
            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isDestructive) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (isDestructive) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
