package com.infix.navicatlite.data.model

data class ColumnModel(
    val columnName: String = "",
    val dataType: String = "",
    val isPrimaryKey: Boolean = false,
    val isUnique: Boolean = false,
    val isForeignKey: Boolean = false,
    val referencedTable: String? = null,
    val referencedColumn: String? = null
) {
    fun checkColumnValid(): Boolean {
        return !columnName.isEmpty() && dataType.isNotEmpty()
    }
}