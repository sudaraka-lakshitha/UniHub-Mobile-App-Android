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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.entity.Semester
import com.example.data.entity.Subject
import com.example.ui.utils.calculateOverallGpa
import com.example.viewmodel.AcademicViewModel
import java.util.Locale

@Composable
fun AcademicGpaScreen(
    semesters: List<Semester>,
    allSubjects: List<Subject>,
    viewModel: AcademicViewModel,
    showBannerNotification: (String, String) -> Unit
) {
    var showAddSemesterDialog by remember { mutableStateOf(false) }
    var semesterNameInput by remember { mutableStateOf("") }

    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var subjectNameInput by remember { mutableStateOf("") }
    var creditsInput by remember { mutableStateOf("3") }
    var selectedGrade by remember { mutableStateOf("A") }
    var isGpaEligible by remember { mutableStateOf(true) }

    var editingSubject by remember { mutableStateOf<Subject?>(null) }
    
    var viewedSubjectName by remember { mutableStateOf<String?>(null) }

    val calculateSemesterGpa = { semId: Long ->
        val matchingSubjects = allSubjects.filter { it.semesterId == semId && it.isGpa && it.gradePoints >= 0.0 }
        if (matchingSubjects.isEmpty()) 0.0
        else {
            var totalWeighted = 0.0
            var sumCredits = 0.0
            for (subj in matchingSubjects) {
                totalWeighted += (subj.credits * subj.gradePoints)
                sumCredits += subj.credits
            }
            if (sumCredits > 0) totalWeighted / sumCredits else 0.0
        }
    }

    var selectedSemesterIndex by remember { mutableStateOf(0) }
    val currentSemester = semesters.getOrNull(selectedSemesterIndex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillParentMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CUMULATIVE GPA",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.65f),
                            letterSpacing = 1.3.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val totalCompletedCredits = allSubjects.sumOf { if (it.grade != "Ongoing") it.credits else 0.0 }
                        Text(
                            text = "Tracks ${allSubjects.size} subjects across ${semesters.size} semesters (${totalCompletedCredits.toInt()} credits)",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val cumulativeScore = calculateOverallGpa(allSubjects, viewModel)
                        Text(
                            text = String.format(Locale.getDefault(), "%.2f", cumulativeScore),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        val nonGpaSubjectsCount = allSubjects.filter { !it.isGpa }.size
                        Text(
                            text = "NON-GPA: $nonGpaSubjectsCount",
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Semesters Profile", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showAddSemesterDialog = true }) {
                        Icon(Icons.Filled.Add, "Add Semester")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Semester", fontWeight = FontWeight.Bold)
                    }
                }

                if (semesters.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No Semesters added yet. Click Add Semester to start calculating!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val chunkedSemesters = semesters.chunked(2)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        chunkedSemesters.forEach { rowSemesters ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowSemesters.forEach { sem ->
                                    val idx = semesters.indexOf(sem)
                                    val isSelectedSem = selectedSemesterIndex == idx
                                    Card(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedSemesterIndex = idx },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isSelectedSem) MaterialTheme.colorScheme.primaryContainer
                                            else MaterialTheme.colorScheme.surface
                                        ),
                                        border = if (isSelectedSem) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = sem.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (isSelectedSem) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "GPA: " + String.format(Locale.getDefault(), "%.2f", calculateSemesterGpa(sem.id)),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                }
                                if (rowSemesters.size < 2) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (currentSemester != null) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${currentSemester.name} Subjects",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        IconButton(onClick = {
                            viewModel.deleteSemester(currentSemester)
                            selectedSemesterIndex = 0
                            showBannerNotification("${currentSemester.name} removed", "warning")
                        }) {
                            Icon(Icons.Filled.Delete, "Remove Semester", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    Button(
                        onClick = { showAddSubjectDialog = true },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.PostAdd, "New Subject")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Subject", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            val matchingSubjects = allSubjects.filter { it.semesterId == currentSemester.id }

            if (matchingSubjects.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No subjects in ${currentSemester.name} yet.\nAdd one above with credits & grades!",
                            textAlign = TextAlign.Center,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                items(matchingSubjects) { subject ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val isLongName = subject.name.length > 15
                                    Text(
                                        text = subject.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        color = if (isLongName) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .weight(1f, fill = false)
                                            .clickable {
                                                viewedSubjectName = subject.name
                                            }
                                    )

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (subject.isGpa) MaterialTheme.colorScheme.primaryContainer
                                                else Color(0xFFEFF6FF)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (subject.isGpa) "GPA" else "NON-GPA",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (subject.isGpa) MaterialTheme.colorScheme.primary else Color(0xFF1E40AF)
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Credits: ${subject.credits.toInt()}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                    if (subject.isGpa) {
                                        Text(
                                            text = "Grade Point: ${subject.gradePoints}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (subject.grade == "Fail (Non-GPA)" || subject.grade == "F") MaterialTheme.colorScheme.errorContainer
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = subject.grade,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (subject.grade == "Fail (Non-GPA)" || subject.grade == "F") MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(onClick = {
                                    editingSubject = subject
                                }) {
                                    Icon(Icons.Filled.Edit, "Edit Subject", tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                                }

                                IconButton(onClick = {
                                    viewModel.deleteSubject(subject)
                                    showBannerNotification("Subject deleted: ${subject.name}", "info")
                                }) {
                                    Icon(Icons.Filled.DeleteOutline, "Delete Subject", tint = MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSemesterDialog) {
        Dialog(onDismissRequest = { showAddSemesterDialog = false }) {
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
                    Text("Add Semester Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    OutlinedTextField(
                        value = semesterNameInput,
                        onValueChange = { semesterNameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Semester Name") },
                        placeholder = { Text("e.g. Semester 04") }
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddSemesterDialog = false }) { Text("Cancel") }
                        Button(onClick = {
                            if (semesterNameInput.trim().isNotEmpty()) {
                                viewModel.addSemester(semesterNameInput)
                                showBannerNotification("Semester profile $semesterNameInput successfully created!", "success")
                                semesterNameInput = ""
                                showAddSemesterDialog = false
                            }
                        }) {
                            Text("Create Semester")
                        }
                    }
                }
            }
        }
    }

    if (showAddSubjectDialog && currentSemester != null) {
        val gradesList = listOf("A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F", "Pass (Non-GPA)", "Fail (Non-GPA)", "Ongoing")

        Dialog(onDismissRequest = { showAddSubjectDialog = false }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Record Subject details", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    OutlinedTextField(
                        value = subjectNameInput,
                        onValueChange = { subjectNameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Subject Name") },
                        placeholder = { Text("e.g. Flutter Application Development") }
                    )

                    OutlinedTextField(
                        value = creditsInput,
                        onValueChange = { creditsInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Credits Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Text("Grade obtained:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    ScrollableTabRow(
                        selectedTabIndex = gradesList.indexOf(selectedGrade).coerceAtLeast(0),
                        edgePadding = 2.dp,
                        indicator = {}
                    ) {
                        gradesList.forEach { grade ->
                            val isChosen = selectedGrade == grade
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isChosen) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable {
                                        selectedGrade = grade
                                        if (grade == "Pass (Non-GPA)" || grade == "Fail (Non-GPA)") {
                                            isGpaEligible = false
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = grade,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isGpaEligible,
                            onCheckedChange = { isGpaEligible = it }
                        )
                        Column {
                            Text("GPA Contributing Subject?", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Uncheck if this is a NON-GPA subject (it will not affect current semester average)",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showAddSubjectDialog = false }) { Text("Cancel") }
                        Button(onClick = {
                            val creds = creditsInput.toDoubleOrNull() ?: 3.0
                            if (subjectNameInput.trim().isNotEmpty()) {
                                viewModel.addSubject(
                                    semesterId = currentSemester.id,
                                    name = subjectNameInput,
                                    credits = creds,
                                    grade = selectedGrade,
                                    isGpa = isGpaEligible
                                )
                                showBannerNotification("Saved subject: $subjectNameInput", "success")
                                subjectNameInput = ""
                                showAddSubjectDialog = false
                            }
                        }) {
                            Text("Save Subject")
                        }
                    }
                }
            }
        }
    }

    if (editingSubject != null) {
        var editSubjectNameInput by remember { mutableStateOf(editingSubject!!.name) }
        var editCreditsInput by remember { mutableStateOf(editingSubject!!.credits.toString()) }
        var editSelectedGrade by remember { mutableStateOf(editingSubject!!.grade) }
        var editIsGpaEligible by remember { mutableStateOf(editingSubject!!.isGpa) }

        val gradesList = listOf("A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F", "Pass (Non-GPA)", "Fail (Non-GPA)", "Ongoing")

        Dialog(onDismissRequest = { editingSubject = null }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Edit Subject Details", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    OutlinedTextField(
                        value = editSubjectNameInput,
                        onValueChange = { editSubjectNameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Subject Name") },
                        placeholder = { Text("e.g. Flutter Application Development") }
                    )

                    OutlinedTextField(
                        value = editCreditsInput,
                        onValueChange = { editCreditsInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Credits Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Text("Grade obtained:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    ScrollableTabRow(
                        selectedTabIndex = gradesList.indexOf(editSelectedGrade).coerceAtLeast(0),
                        edgePadding = 2.dp,
                        indicator = {}
                    ) {
                        gradesList.forEach { grade ->
                            val isChosen = editSelectedGrade == grade
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 4.dp, horizontal = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isChosen) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable {
                                        editSelectedGrade = grade
                                        if (grade == "Pass (Non-GPA)" || grade == "Fail (Non-GPA)") {
                                            editIsGpaEligible = false
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = grade,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = editIsGpaEligible,
                            onCheckedChange = { editIsGpaEligible = it }
                        )
                        Column {
                            Text("GPA Contributing Subject?", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "Uncheck if this is a NON-GPA subject (it will not affect current semester average)",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { editingSubject = null }) { Text("Cancel") }
                        Button(onClick = {
                            val creds = editCreditsInput.toDoubleOrNull() ?: 3.0
                            if (editSubjectNameInput.trim().isNotEmpty()) {
                                viewModel.updateSubject(
                                    id = editingSubject!!.id,
                                    semesterId = editingSubject!!.semesterId,
                                    name = editSubjectNameInput,
                                    credits = creds,
                                    grade = editSelectedGrade,
                                    isGpa = editIsGpaEligible
                                )
                                showBannerNotification("Updated subject: $editSubjectNameInput", "success")
                                editingSubject = null
                            }
                        }) {
                            Text("Save Changes")
                        }
                    }
                }
            }
        }
    }

    if (viewedSubjectName != null) {
        Dialog(onDismissRequest = { viewedSubjectName = null }) {
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "Full Subject Name Info",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )

                    Text(
                        text = "Full Subject Name",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = viewedSubjectName ?: "",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val matchingSubj = allSubjects.find { it.name == viewedSubjectName }
                        if (matchingSubj != null) {
                            Button(
                                onClick = {
                                    editingSubject = matchingSubj
                                    viewedSubjectName = null
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit Subject", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        OutlinedButton(
                            onClick = { viewedSubjectName = null },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Close", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
