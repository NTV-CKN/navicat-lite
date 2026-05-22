package com.infix.navicatlite.data.model

import java.io.Serializable

data class DynamicFieldModel(
    val columnName: String,
    val dataType: String,
    val isPrimaryKey: Boolean,
    val isNotNull: Boolean,
    val defaultValue: String?,

    var currentValue: String = "",
    var oldValue: String = ""
) : Serializable {

    @Throws(Exception::class)
    fun validate(): Boolean {
        val trimmedValue = currentValue.trim()

        val isRequired = isNotNull || (isPrimaryKey && dataType.lowercase() != "integer" && dataType.lowercase() != "int")

        if (isRequired && trimmedValue.isEmpty()) {
            if (defaultValue == null) {
                throw Exception("Trường '$columnName' không được để trống!")
            }
        }

        if (trimmedValue.isEmpty()) return true

        when (dataType.lowercase()) {
            "integer", "int" -> {
                if (trimmedValue.toLongOrNull() == null) {
                    throw Exception("Trường '$columnName' phải là số nguyên (Integer)!")
                }
            }
            "double", "real", "float" -> {
                if (trimmedValue.toDoubleOrNull() == null) {
                    throw Exception("Trường '$columnName' phải là số thập phân!")
                }
            }
        }

        return true
    }

    fun isChanged(): Boolean = currentValue.trim() != oldValue.trim()
}