package com.rr4tub_grhfug676_hfbdhfy34.dailycheck.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val time: String,
    val category: String,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val date: String // To group by date for history
)
