package com.i230786i230504.studybuddy

data class TaskModel(
    val id: Int,
    val title: String,
    val description: String,
    val due_date: String,
    val due_time: String,
    var is_completed: Int   // 0 or 1
)
