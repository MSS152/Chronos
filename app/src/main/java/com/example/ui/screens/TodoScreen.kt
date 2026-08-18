package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.TaskPriority
import com.example.ui.components.AddTodoDialog
import com.example.ui.components.TodoTaskCard
import com.example.ui.theme.BentoBorder
import com.example.ui.theme.BentoGreen
import com.example.ui.theme.BentoHeroLavender
import com.example.ui.theme.BentoHeroNavy
import com.example.ui.theme.BentoHeroNavyMuted
import com.example.ui.theme.BentoRed
import com.example.ui.theme.BentoRedContainer
import com.example.ui.theme.BentoRedDark
import com.example.ui.theme.BentoSurfaceLight
import com.example.ui.theme.BentoTextPrimary
import com.example.ui.theme.BentoTextSecondary
import com.example.ui.viewmodel.TaskFilter
import com.example.ui.viewmodel.TodoViewModel

@Composable
fun TodoScreen(
    viewModel: TodoViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val allTasks by viewModel.tasksList.collectAsStateWithLifecycle()
    val filteredTasks by viewModel.filteredTasks.collectAsStateWithLifecycle()

    val completedCount = allTasks.count { it.isCompleted }
    val totalCount = allTasks.size
    val pendingCount = totalCount - completedCount
    val completionFraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    val categories = listOf("All", "Work", "Productivity", "Personal", "Health", "Study", "Errands")

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("todo_screen"),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            // Bento Task Hero Tile
            item {
                BentoTaskHeroCard(
                    total = totalCount,
                    completed = completedCount,
                    pending = pendingCount,
                    progress = completionFraction,
                    onClearCompleted = { viewModel.clearCompleted() },
                    onAddNewTask = { viewModel.openAddTaskDialog() }
                )
            }

            // End-of-day Reminder & Vibration Banner Tile
            if (pendingCount > 0) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("end_of_day_alert_banner"),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = BentoRedContainer),
                        border = BorderStroke(1.dp, BentoRed.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Vibration,
                                        contentDescription = null,
                                        tint = BentoRedDark,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "DAILY DISCIPLINE ALERT (9:00 PM)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = BentoRedDark,
                                        letterSpacing = 0.8.sp
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(100.dp),
                                    color = BentoRed
                                ) {
                                    Text(
                                        text = "$pendingCount PENDING",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "\"Shathanand Task are incomplete, dont be complacent and lazy do the tasks on time\"",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = BentoRedDark,
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { viewModel.triggerIncompleteTasksAlert(context) },
                                    colors = ButtonDefaults.buttonColors(containerColor = BentoRedDark),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("trigger_notification_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Test Alert & Vibration Now",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Add Preset Boosters
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = BentoHeroNavyMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "PRODUCTIVITY BOOSTERS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoTextSecondary,
                            letterSpacing = 0.8.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            BentoPresetTaskChip(
                                label = "+ 45m Deep Work Sprint",
                                onClick = {
                                    viewModel.addTask("45-min Deep Focus Sprint", "Work without phone distractions", TaskPriority.URGENT, "Work", 45)
                                }
                            )
                        }
                        item {
                            BentoPresetTaskChip(
                                label = "+ Limit Social Media 30m",
                                onClick = {
                                    viewModel.addTask("Keep Screen Time Under 30m", "Strict adherence to daily app thresholds", TaskPriority.HIGH, "Productivity", 30)
                                }
                            )
                        }
                        item {
                            BentoPresetTaskChip(
                                label = "+ 20m Physical Workout",
                                onClick = {
                                    viewModel.addTask("20-min Physical Wellness Break", "Recharge offline without screens", TaskPriority.MEDIUM, "Health", 20)
                                }
                            )
                        }
                        item {
                            BentoPresetTaskChip(
                                label = "+ Read 15 Book Pages",
                                onClick = {
                                    viewModel.addTask("Read 15 Pages of Book", "Evening mindful reading session", TaskPriority.LOW, "Study", 20)
                                }
                            )
                        }
                    }
                }
            }

            // Bento Filter Tabs (All, Pending, Completed)
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = BentoSurfaceLight,
                    border = BorderStroke(1.dp, BentoBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TaskFilter.entries.forEach { filter ->
                            val isSelected = uiState.filter == filter
                            val label = when (filter) {
                                TaskFilter.ALL -> "All ($totalCount)"
                                TaskFilter.PENDING -> "Pending ($pendingCount)"
                                TaskFilter.COMPLETED -> "Done ($completedCount)"
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .testTag("task_filter_${filter.name}"),
                                color = if (isSelected) BentoHeroLavender else Color.Transparent,
                                onClick = { viewModel.setFilter(filter) }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                    color = if (isSelected) BentoHeroNavy else BentoTextSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Category Chips Row
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = { viewModel.setCategory(cat) },
                            label = {
                                Text(
                                    text = cat.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BentoHeroLavender,
                                selectedLabelColor = BentoHeroNavy,
                                containerColor = BentoSurfaceLight,
                                labelColor = BentoTextSecondary
                            ),
                            border = BorderStroke(1.dp, if (uiState.selectedCategory == cat) BentoHeroNavyMuted else BentoBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("todo_cat_$cat")
                        )
                    }
                }
            }

            // Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TASK QUEUE (${filteredTasks.size})",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = BentoTextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            // Empty State Bento Tile
            if (filteredTasks.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = BentoSurfaceLight,
                        border = BorderStroke(1.dp, BentoBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.TaskAlt,
                                contentDescription = null,
                                tint = BentoHeroNavyMuted,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (uiState.filter == TaskFilter.COMPLETED) "No completed tasks yet"
                                else "No tasks in this list",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BentoTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Create daily focus goals to balance your screen time discipline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = BentoTextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Task Cards List
            items(
                items = filteredTasks,
                key = { it.id }
            ) { task ->
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    TodoTaskCard(
                        task = task,
                        onToggleCompletion = { viewModel.toggleTaskCompletion(it) },
                        onDelete = { viewModel.deleteTask(it) }
                    )
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = { viewModel.openAddTaskDialog() },
            containerColor = BentoHeroNavyMuted,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 80.dp)
                .testTag("add_task_fab")
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add task")
        }
    }

    // Add Task Dialog
    if (uiState.isAddTaskDialogOpen) {
        AddTodoDialog(
            onDismiss = { viewModel.dismissAddTaskDialog() },
            onAddTask = { title, desc, priority, cat, mins ->
                viewModel.addTask(title, desc, priority, cat, mins)
            }
        )
    }
}

@Composable
private fun BentoPresetTaskChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = BentoSurfaceLight,
        border = BorderStroke(1.dp, BentoBorder),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = BentoHeroNavyMuted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun BentoTaskHeroCard(
    total: Int,
    completed: Int,
    pending: Int,
    progress: Float,
    onClearCompleted: () -> Unit,
    onAddNewTask: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("todo_hero_card"),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, BentoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Header Row: Title & Done Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "PRODUCTIVITY TASKS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = BentoTextSecondary,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$completed of $total Done",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = BentoTextPrimary
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = BentoHeroLavender
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}% DONE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BentoHeroNavy,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    if (completed > 0) {
                        IconButton(
                            onClick = onClearCompleted,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("clear_completed_tasks_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear completed",
                                tint = BentoTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Progress Bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = if (progress >= 1f) BentoGreen else BentoHeroNavyMuted,
                trackColor = BentoBorder
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Add Button inside Bento Card
            Button(
                onClick = onAddNewTask,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BentoSurfaceLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bento_add_new_task_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = BentoHeroNavyMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "ADD NEW TASK",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = BentoHeroNavyMuted,
                    fontSize = 11.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}
