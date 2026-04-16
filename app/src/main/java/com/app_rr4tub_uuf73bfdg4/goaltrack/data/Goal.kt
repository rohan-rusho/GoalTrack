package com.app_rr4tub_uuf73bfdg4.goaltrack.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val progress: Int = 0, // Current progress
    val targetValue: Int = 100, // Target value (e.g., 100%)
    val category: String,
    val priority: String = "Medium", // Low, Medium, High
    val deadline: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false
)
