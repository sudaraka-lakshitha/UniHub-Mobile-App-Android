package com.example.ui.utils

import com.example.data.entity.Subject
import com.example.viewmodel.AcademicViewModel

fun calculateOverallGpa(subjects: List<Subject>, viewModel: AcademicViewModel): Double {
    val gpaEligibleSubjects = subjects.filter { it.isGpa && it.gradePoints >= 0.0 }
    if (gpaEligibleSubjects.isEmpty()) return 0.0
    var totalWeightedPoints = 0.0
    var totalCredits = 0.0
    for (subj in gpaEligibleSubjects) {
        totalWeightedPoints += (subj.credits * subj.gradePoints)
        totalCredits += subj.credits
    }
    return if (totalCredits > 0.0) totalWeightedPoints / totalCredits else 0.0
}
