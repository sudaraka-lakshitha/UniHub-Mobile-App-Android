package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.StudyTask
import com.example.viewmodel.AcademicViewModel

@Composable
fun TaskManagerScreen(
    tasks: List<StudyTask>,
    viewModel: AcademicViewModel,
    showBannerNotification: (String, String) -> Unit
) {
    var taskText by remember { mutableStateOf("") }
    var selectedCategoryTab by remember { mutableStateOf("Maths") }
    var showCustomTagDialog by remember { mutableStateOf(false) }
    var customTagValue by remember { mutableStateOf("") }
    var userCustomTagOption by remember { mutableStateOf<String?>(null) }

    var showResetConfirmationState by remember { mutableStateOf(false) }

    val categories = listOf("Maths", "Science", "English", "General") +
            (if (userCustomTagOption != null) listOf(userCustomTagOption!!) else emptyList()) +
            listOf("+ Custom")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Record Study Tasks", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                    OutlinedTextField(
                        value = taskText,
                        onValueChange = { taskText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Task Description") },
                        placeholder = { Text("Finish assignments, prepare presentation...") },
                        singleLine = true
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Task Subject Category:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        ScrollableTabRow(
                            selectedTabIndex = categories.indexOf(selectedCategoryTab).coerceAtLeast(0),
                            edgePadding = 2.dp,
                            indicator = {}
                        ) {
                            categories.forEach { cat ->
                                val isChosen = selectedCategoryTab == cat
                                Box(
                                    modifier = Modifier
                                        .padding(vertical = 4.dp, horizontal = 4.dp)
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(
                                            if (isChosen) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable {
                                            if (cat == "+ Custom") {
                                                showCustomTagDialog = true
                                            } else {
                                                selectedCategoryTab = cat
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (taskText.trim().isNotEmpty()) {
                                viewModel.addTask(
                                    text = taskText,
                                    tag = selectedCategoryTab
                                )
                                showBannerNotification("🎯 Task added: $taskText", "success")
                                taskText = ""
                            } else {
                                showBannerNotification("Please enter some task content!", "warning")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Task", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            val totalCount = tasks.size
            val doneCount = tasks.count { it.isCompleted }
            val progressPercent = if (totalCount > 0) (doneCount.toFloat() / totalCount.toFloat() * 100).toInt() else 0

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Today's Progress Status", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("$doneCount / $totalCount Tasks Completed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    LinearProgressIndicator(
                        progress = if (totalCount > 0) doneCount.toFloat() / totalCount.toFloat() else 0f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    )

                    Text(
                        text = "Progress completion rate at $progressPercent%",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Study Tasks List", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)

                if (tasks.isNotEmpty()) {
                    TextButton(onClick = { showResetConfirmationState = true }) {
                        Icon(Icons.Filled.DeleteSweep, "Reset", tint = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset All Tasks", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (tasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AssignmentTurnedIn, "Idle Tasks", modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                        Text(
                            text = "Relax! No tasks are active right now. Enjoy your break!",
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            items(tasks) { task ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (task.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    viewModel.toggleStudyTaskCompleted(task)
                                    val prompt = if (!task.isCompleted) "Completed Study Task!" else "Reopened Study Task!"
                                    showBannerNotification(prompt, "info")
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = "Task complete action",
                                    tint = if (task.isCompleted) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = task.text,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = task.tag,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        IconButton(onClick = {
                            viewModel.deleteStudyTask(task)
                            showBannerNotification("🗑️ Study effort deleted", "info")
                        }) {
                            Icon(Icons.Filled.Close, "Delete single task tracker", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
    }

    if (showCustomTagDialog) {
        Dialog(onDismissRequest = { showCustomTagDialog = false }) {
            Card(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Define Custom Subject Tag", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    OutlinedTextField(
                        value = customTagValue,
                        onValueChange = { customTagValue = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Tag Name / Subject ID") },
                        placeholder = { Text("e.g. Flutter, EMF, Programming") }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showCustomTagDialog = false }) { Text("Cancel") }
                        Button(onClick = {
                            val trimmed = customTagValue.trim()
                            if (trimmed.isNotEmpty()) {
                                userCustomTagOption = trimmed
                                selectedCategoryTab = trimmed
                                showCustomTagDialog = false
                                customTagValue = ""
                                showBannerNotification("Custom study tag created!", "success")
                            }
                        }) {
                            Text("Create Tag")
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirmationState) {
        Dialog(onDismissRequest = { showResetConfirmationState = false }) {
            Card(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Reset all active tasks?", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.error)
                    Text(
                        "Are you sure you want to permanently delete all active study study tasks? This action is permanent.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showResetConfirmationState = false }) { Text("Keep Tasks") }
                        Button(
                            onClick = {
                                viewModel.clearAllStudyTasks()
                                showBannerNotification("🧹 All task records have been wiped cleanly!", "warning")
                                showResetConfirmationState = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Yes, Delete All", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
