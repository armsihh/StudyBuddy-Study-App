package com.i230786i230504.studybuddy

data class resource(
    val id: Int,
    val subjectId: Int,
    val title: String,
    val dateAdded: Long,
    val images: List<String>
)
