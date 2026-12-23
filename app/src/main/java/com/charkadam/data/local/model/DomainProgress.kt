package com.charkadam.data.local.model

import androidx.room.ColumnInfo

data class DomainProgress(
    @ColumnInfo(name = "id")
    val id: Long,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "color_hex")
    val colorHex: String,

    @ColumnInfo(name = "total_tasks")
    val totalTasks: Int,

    @ColumnInfo(name = "completed_tasks")
    val completedTasks: Int
) {
    val progressFraction: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks.toFloat()
}
