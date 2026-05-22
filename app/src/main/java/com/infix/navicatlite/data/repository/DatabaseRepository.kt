package com.infix.navicatlite.data.repository

import android.content.Context
import android.util.Log
import com.infix.navicatlite.data.source.sqlite.DatabaseManager

class DatabaseRepository(private val context: Context, private val dbManager: DatabaseManager) {
    fun createNewDatabase(dbName: String, encoding: String) = dbManager.createOrOpenDatabase(context, dbName, encoding)

    fun getExistingDatabases(): List<String> = dbManager.getExistingDatabases(context)

    fun deleteDatabases(dbName: String) = dbManager.deleteDatabase(context, dbName)

    fun isTableNameNotExistInDb(dbName: String, tableName: String) = !dbManager.isTableExists(context, dbName, tableName)
}