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
import com.mak1m.managermax.domain.model.TaskStatus
import com.mak1m.managermax.presentation.screens.home.TaskCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GTDNextActionsScreen(
    onNavigateToTaskDetail: (Long) -> Unit,
    viewModel: GTDNextActionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var taskToSetContext by remember { mutableStateOf<Task?>(null) }

    // Common contexts in GTD
    val commonContexts = listOf(
        "@home" to stringResource(R.string.context_at_home),
        "@work" to stringResource(R.string.context_at_work),
        "@computer" to stringResource(R.string.context_computer_label),
        "@phone" to stringResource(R.string.context_phone_calls),
        "@errands" to stringResource(R.string.context_errands_label),
        "@anywhere" to stringResource(R.string.context_anywhere_label),
        "@waiting" to stringResource(R.string.context_waiting_for)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.next_actions)) },
                actions = {
                    IconButton(onClick = { viewModel.toggleGroupByContext() }) {
                        Icon(
                            if (uiState.groupByContext) Icons.Default.ViewList else Icons.Default.Category,
                            contentDescription = stringResource(R.string.toggle_grouping)
                        )
                    }
                }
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
        } else if (uiState.nextActions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.no_next_actions),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.process_items_from_inbox),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else if (uiState.groupByContext) {
            // Grouped by context
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.contexts.forEach { (context, tasks) ->
                    item {
                        ContextHeader(
                            context = context ?: stringResource(R.string.no_context),
                            count = tasks.size
                        )
                    }

                    items(
                        items = tasks,
                        key = { it.id }
                    ) { task ->
                        NextActionCard(
                            task = task,
                            onClick = { onNavigateToTaskDetail(task.id) },
                            onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                            onSetContext = { taskToSetContext = task }
                        )
                    }
                }
            }
        } else {
            // Flat list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = uiState.nextActions,
                    key = { it.id }
                ) { task ->
                    NextActionCard(
                        task = task,
                        onClick = { onNavigateToTaskDetail(task.id) },
                        onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                        onSetContext = { taskToSetContext = task }
                    )
                }
            }
        }
    }

    // Context selector dialog
    taskToSetContext?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToSetContext = null },
            title = { Text(stringResource(R.string.set_context)) },
            text = {
                Column {
                    // No context option
                    TextButton(
                        onClick = {
                            viewModel.updateContext(task, null)
                            taskToSetContext = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.no_context))
                        }
                    }

                    HorizontalDivider()

                    // Common contexts
                    commonContexts.forEach { (contextTag, contextName) ->
                        TextButton(
                            onClick = {
                                viewModel.updateContext(task, contextTag)
                                taskToSetContext = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start
                            ) {
                                Icon(
                                    when (contextTag) {
                                        "@home" -> Icons.Default.Home
                                        "@work" -> Icons.Default.Work
                                        "@computer" -> Icons.Default.Computer
                                        "@phone" -> Icons.Default.Phone
                                        "@errands" -> Icons.Default.ShoppingCart
                                        "@waiting" -> Icons.Default.HourglassEmpty
                                        else -> Icons.Default.Place
                                    },
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(contextName)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { taskToSetContext = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun ContextHeader(
    context: String,
    count: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            when {
                context.startsWith("@home") -> Icons.Default.Home
                context.startsWith("@work") -> Icons.Default.Work
                context.startsWith("@computer") -> Icons.Default.Computer
                context.startsWith("@phone") -> Icons.Default.Phone
                context.startsWith("@errands") -> Icons.Default.ShoppingCart
                context.startsWith("@waiting") -> Icons.Default.HourglassEmpty
                context.startsWith("@anywhere") -> Icons.Default.Place
                else -> Icons.Default.Label
            },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = context,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.weight(1f))
        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Text(
                text = "$count",
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun NextActionCard(
    task: Task,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onSetContext: () -> Unit
) {
    val isCompleted = task.status == TaskStatus.COMPLETED

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        border = BorderStroke(
            1.dp,
            if (isCompleted) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isCompleted,
                onCheckedChange = { onToggleComplete() }
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                task.gtdContext?.let { context ->
                    Text(
                        text = context,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onSetContext) {
                Icon(
                    Icons.Default.Label,
                    contentDescription = stringResource(R.string.set_context),
                    tint = if (task.gtdContext != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}
