package com.i230786i230504.studybuddy

data class subject(
    val id: Int,
    val user_id: Int,
    val title: String,
    val description: String?,
    val cover_type: String,
    val cover_value: String,
    val material_count: Int,
    val date_added: Long
)
