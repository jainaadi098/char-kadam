package com.charkadam.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "domains")
data class DomainEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "color_hex", defaultValue = "'#3B82F6'")
    val colorHex: String = DEFAULT_COLOR_HEX,

    @ColumnInfo(name = "created_at")
    val createdAt: String
) {
    companion object {
        const val DEFAULT_COLOR_HEX = "#3B82F6"
    }
}
