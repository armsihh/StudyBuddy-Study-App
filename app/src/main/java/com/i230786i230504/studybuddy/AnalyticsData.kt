package com.i230786i230504.studybuddy

data class AnalyticsData(
    val totalSessions: Int,
    val tasksCompleted: Int,
    val tasksMissed: Int,
    val totalSubjects: Int,
    val totalMaterials: Int,
    val totalFocusTime: Int // now in milliseconds
)