package com.infix.navicatlite.data.source.sqlite

import android.content.Context
import android.util.Log


class DatabaseManager {

    fun getExistingDatabases(context: Context): List<String> {
        return context.databaseList().toList().filter { name ->
            !name.endsWith("-journal")
        }
    }

    fun createOrOpenDatabase(context: Context, dbName: String, encoding: String): Boolean {
        val db = try {
            context.openOrCreateDatabase("${dbName}.db", Context.MODE_PRIVATE, null)
        } catch (ex: Exception) {
            Log.e("DatabaseManager", ex.message ?: "unknown error")
            null
        }

        return db?.let {
            db.execSQL("PRAGMA encoding = '$encoding';");
            db.close()

            true
        } ?: false
    }

    fun deleteDatabase(context: Context, dbName: String): Boolean {
        return try {
            val realDbName = if (dbName.endsWith(".db")) dbName else "$dbName.db"
            context.deleteDatabase(realDbName)
        } catch (ex: Exception) {
            Log.e("DatabaseManager", ex.message ?: "Unknown")
            false
        }
    }

    fun isTableExists(context: Context, dbName: String, tableName: String): Boolean {
        var db: android.database.sqlite.SQLiteDatabase? = null
        var cursor: android.database.Cursor? = null
        var exists = false

        try {
            val realDbName = if (dbName.endsWith(".db")) dbName else "$dbName.db"
            db = openExistingDatabase(context, realDbName)
            if (db == null) return false

            val sql = "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = ?"
            cursor = db.rawQuery(sql, arrayOf(tableName.trim()))

            if (cursor != null && cursor.count > 0) {
                exists = true
            }
        } catch (ex: Exception) {
            Log.e("DatabaseManager", "Lỗi kiểm tra trùng bảng: ${ex.message ?: "unknown error"}")
        } finally {
            cursor?.close()
            db?.close()
        }

        return exists
    }

    private fun openExistingDatabase(
        context: Context,
        dbName: String
    ): android.database.sqlite.SQLiteDatabase? {
        val dbFile = context.getDatabasePath("$dbName")

        if (!dbFile.exists()) {
            Log.e("DatabaseManager", "Lỗi: Database '$dbName' không tồn tại! Không thể mở.")
            return null
        }

        return try {
            context.openOrCreateDatabase("$dbName", Context.MODE_PRIVATE, null)
        } catch (ex: Exception) {
            Log.e("DatabaseManager", "Lỗi mở DB: ${ex.message}")
            null
        }
    }

    companion object {
        @Volatile
        private var instance: DatabaseManager? = null

        fun getInstance(): DatabaseManager {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null)
                        instance = DatabaseManager()
                }
            }

            return instance!!
        }
    }
}