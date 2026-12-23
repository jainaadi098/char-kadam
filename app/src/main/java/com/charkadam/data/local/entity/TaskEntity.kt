package com.charkadam.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object TaskStatus {
    const val NOT_STARTED = "NOT_STARTED"
    const val IN_PROGRESS = "IN_PROGRESS"
    const val MASTERED = "MASTERED"
}

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = DomainEntity::class,
            parentColumns = ["id"],
            childColumns = ["domain_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["domain_id"]),
        Index(value = ["completed_at"])
    ]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "domain_id")
    val domainId: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "status", defaultValue = "'NOT_STARTED'")
    val status: String = TaskStatus.NOT_STARTED,

    @ColumnInfo(name = "deadline")
    val deadline: String? = null,

    @ColumnInfo(name = "completed_at")
    val completedAt: String? = null
)
