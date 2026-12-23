package com.charkadam.data.local.model

import androidx.room.ColumnInfo

data class CompletedTaskItem(
    @ColumnInfo(name = "id")
    val id: Long,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "domain_name")
    val domainName: String,

    @ColumnInfo(name = "color_hex")
    val colorHex: String
)
