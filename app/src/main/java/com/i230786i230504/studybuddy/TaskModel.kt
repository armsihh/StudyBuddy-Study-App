package com.i230786i230504.studybuddy

data class TaskModel(
    val id: Int,
    val title: String,
    val description: String,
    val due_date: String,
    val due_time: String,
    val is_completed: Int
)


