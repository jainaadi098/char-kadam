package com.charkadam.data.local.model

import androidx.room.ColumnInfo

data class CalendarDayCount(
    @ColumnInfo(name = "completed_at")
    val completedAt: String,

    @ColumnInfo(name = "task_count")
    val taskCount: Int
)
