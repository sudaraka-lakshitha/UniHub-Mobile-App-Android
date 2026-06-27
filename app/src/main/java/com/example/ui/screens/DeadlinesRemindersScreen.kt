package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.AcademicReminder
import com.example.viewmodel.AcademicViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun DeadlinesRemindersScreen(
    reminders: List<AcademicReminder>,
    viewModel: AcademicViewModel,
    showBannerNotification: (String, String) -> Unit
) {
    var titleInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    var chosenDate by remember { mutableStateOf("") }
    var chosenTime by remember { mutableStateOf("") }
    var reminderType by remember { mutableStateOf("Exam") }
    var subjectAssociation by remember { mutableStateOf("") }

    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var filterShowCompleted by remember { mutableStateOf(true) }
    var sortByValue by remember { mutableStateOf("Date") }

    val context = LocalContext.current

    val datePickerDialog = remember {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                chosenDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val timePickerDialog = remember {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                chosenTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        )
    }

    val processedReminders = remember(reminders, selectedCategoryFilter, filterShowCompleted, sortByValue) {
        var list = reminders
        
        if (selectedCategoryFilter != "All") {
            list = list.filter { it.type.equals(selectedCategoryFilter, ignoreCase = true) }
        }
        
        if (!filterShowCompleted) {
            list = list.filter { !it.isCompleted }
        }

        list.sortedWith { a, b ->
            val compCompare = a.isCompleted.compareTo(b.isCompleted)
            if (compCompare != 0) {
                compCompare
            } else {
                when (sortByValue) {
                    "Title" -> a.title.compareTo(b.title, ignoreCase = true)
                    "Category" -> a.type.compareTo(b.type, ignoreCase = true)
                    else -> {
                        val dateComp = a.date.compareTo(b.date)
                        if (dateComp != 0) dateComp else a.time.compareTo(b.time)
                    }
                }
            }
        }
    }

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
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                modifier = Modifier.testTag("add_reminder_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Schedule New Academic Reminder",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_title_input"),
                        label = { Text("Title / Event Name") },
                        placeholder = { Text("E.g. Final Exam: Advanced Math") }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("date_picker_container")
                        ) {
                            OutlinedTextField(
                                value = chosenDate,
                                onValueChange = {},
                                placeholder = { Text("Set Date") },
                                readOnly = true,
                                label = { Text("Date") },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { datePickerDialog.show() }
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("time_picker_container")
                        ) {
                            OutlinedTextField(
                                value = chosenTime,
                                onValueChange = {},
                                placeholder = { Text("Set Time") },
                                readOnly = true,
                                label = { Text("Time") },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { timePickerDialog.show() }
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Category Type:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Exam", "Deadline", "Other").forEach { type ->
                                val isSelected = reminderType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable { reminderType = type }
                                        .padding(vertical = 8.dp)
                                        .testTag("type_selector_$type"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = type,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = subjectAssociation,
                        onValueChange = { subjectAssociation = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_subject_input"),
                        label = { Text("Associated Subject (Optional)") },
                        placeholder = { Text("e.g. Maths, Science, Flutter") }
                    )

                    OutlinedTextField(
                        value = descriptionInput,
                        onValueChange = { descriptionInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reminder_desc_input"),
                        label = { Text("Syllabus / Materials checklist") },
                        placeholder = { Text("Revise Chapter 1 to 5. Bring calculators...") }
                    )

                    Button(
                        onClick = {
                            if (titleInput.trim().isNotEmpty() && chosenDate.isNotEmpty()) {
                                viewModel.addReminder(
                                    title = titleInput,
                                    date = chosenDate,
                                    time = if (chosenTime.isEmpty()) "09:00" else chosenTime,
                                    description = descriptionInput,
                                    type = reminderType,
                                    subjectName = if (subjectAssociation.trim().isEmpty()) null else subjectAssociation
                                )
                                showBannerNotification("⏰ Scheduled event for $chosenDate", "success")

                                titleInput = ""
                                descriptionInput = ""
                                chosenDate = ""
                                chosenTime = ""
                                subjectAssociation = ""
                            } else {
                                showBannerNotification("Please specify title and date!", "warning")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("schedule_reminder_button")
                    ) {
                        Text("Schedule Reminder", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Track & Filter Dashboard",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { filterShowCompleted = !filterShowCompleted }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = if (filterShowCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                contentDescription = "Toggle Completed Visibility",
                                modifier = Modifier.size(16.dp),
                                tint = if (filterShowCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Show Completed", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("All", "Exam", "Deadline").forEach { category ->
                            val isSelected = selectedCategoryFilter == category
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                        else Color.Transparent
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedCategoryFilter = category }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (category) {
                                        "Exam" -> "📝 Exams"
                                        "Deadline" -> "📅 Assignments"
                                        else -> "🌍 All"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Sort by:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        
                        listOf(
                            "Date" to "⏰ Due Date",
                            "Title" to "🔤 Title",
                            "Category" to "🏷️ Category"
                        ).forEach { (value, label) ->
                            val isSelected = sortByValue == value
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .clickable { sortByValue = value }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Upcoming Schedule & Actions", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    text = "${processedReminders.size} alerts found",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (processedReminders.isEmpty()) {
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
                        Icon(Icons.Filled.CalendarToday, "No reminders", modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                        Text(
                            text = "No matching scheduled exams or academic deadlines found.",
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        } else {
            items(processedReminders) { reminder ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_item_${reminder.id}"),
                    shape = RoundedCornerShape(16.dp),
                    border = if (reminder.isCompleted) null else BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    colors = CardDefaults.cardColors(
                        containerColor = if (reminder.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = {
                                    viewModel.toggleReminderCompleted(reminder)
                                    val log = if (!reminder.isCompleted) "Completed schedule event!" else "Reopened event!"
                                    showBannerNotification(log, "info")
                                },
                                modifier = Modifier
                                    .size(24.dp)
                                    .testTag("complete_toggle_${reminder.id}")
                            ) {
                                Icon(
                                    imageVector = if (reminder.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                    contentDescription = "Complete task indicator",
                                    tint = if (reminder.isCompleted) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = reminder.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else null,
                                    color = if (reminder.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                                )

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val typeColor = when (reminder.type) {
                                        "Exam" -> Color(0xFFEF4444)
                                        "Deadline" -> Color(0xFFF59E0B)
                                        else -> Color(0xFF3B82F6)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(typeColor.copy(alpha = 0.12f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = reminder.type,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = typeColor
                                        )
                                    }

                                    if (reminder.subjectName != null) {
                                        Text(
                                            text = reminder.subjectName,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Event, "Date", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
                                    Text(text = reminder.date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))

                                    Icon(Icons.Filled.AccessTime, "Time", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.size(12.dp))
                                    Text(text = reminder.time, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }

                                if (reminder.description.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = reminder.description,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                viewModel.deleteReminder(reminder)
                                showBannerNotification("Reminder deleted: ${reminder.title}", "warning")
                            },
                            modifier = Modifier.testTag("delete_reminder_${reminder.id}")
                        ) {
                            Icon(Icons.Filled.Close, "Delete schedule entry", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f))
                        }
                    }
                }
            }
        }
    }
}
