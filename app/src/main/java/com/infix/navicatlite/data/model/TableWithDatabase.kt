package com.infix.navicatlite.data.model

data class TableWithDatabase(
    val dbName: String,
    val tableName: String,
    val timeCurrent: Long = System.currentTimeMillis()
)