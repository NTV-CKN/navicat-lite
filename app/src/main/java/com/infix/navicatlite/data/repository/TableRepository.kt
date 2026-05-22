package com.infix.navicatlite.data.repository

import android.content.ContentValues
import android.content.Context
import com.infix.navicatlite.data.source.sqlite.TableManager

class TableRepository(private val context: Context, private val tableManager: TableManager) {
    fun getExistingTableInDb(dbName: String) = tableManager.getExistingTablesInDb(context, dbName)

    fun getColumnsByTable(dbName: String, tableName: String) = tableManager.getColumnsOfTable(context, dbName, tableName)

    fun executeCreateTable(dbName: String, sql: String): Boolean = tableManager.executeCreateTable(context, dbName, sql)

    fun getStructureOfTable(dbName: String, tableName: String)= tableManager.getTableStructure(context, dbName, tableName)

    fun insertData(dbName: String, tableName: String, values: ContentValues) = tableManager.insertRow(context, dbName, tableName, values)

    fun updateData(dbName: String, tableName: String, values: ContentValues, columnPk: String, valuePk: String) =
        tableManager.updateRow(context, dbName, tableName, values, columnPk, valuePk)

    fun deleteData(dbName: String, tableName: String, pkColumn: String, pkValue: String) = tableManager.deleteRow(context, dbName, tableName, pkColumn, pkValue)

    fun getAllDataOfTable(dbName: String, tableName: String) = tableManager.getAllDataOfTable(context, dbName, tableName)
}