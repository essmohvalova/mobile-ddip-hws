package com.example.smart_planner.domain.models.tasks

import java.util.Date

data class Task(
    val id: Long,
    val title: String,
    val description: String,
    val priority: Priority,
    val dueDate: Date?,
    val hasFlag: Boolean,
    val isCompleted: Boolean,
    val createdAt: Date
)