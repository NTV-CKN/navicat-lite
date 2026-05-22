package com.infix.navicatlite.data.source.sqlite

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import com.infix.navicatlite.data.model.DynamicFieldModel

class TableManager {

    fun executeCreateTable(context: Context, dbName: String, sql: String): Boolean {
        var db: SQLiteDatabase? = null
        return try {
            db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
            db.execSQL("PRAGMA foreign_keys = ON;")
            db.execSQL(sql)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            db?.close()
        }
    }

    fun insertRow(context: Context, dbName: String, tableName: String, values: ContentValues): Long {
        var db: SQLiteDatabase? = null
        return try {
            db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
            db.insert(tableName, null, values)
        } catch (e: Exception) {
            e.printStackTrace()
            -1L
        } finally {
            db?.close()
        }
    }

    fun updateRow(context: Context, dbName: String, tableName: String, values: ContentValues, columnPk: String, valuePk: String): Int {
        var db: SQLiteDatabase? = null
        return try {
            db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
            db.update(tableName, values, "$columnPk = ?", arrayOf(valuePk))
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        } finally {
            db?.close()
        }
    }

    fun deleteRow(context: Context, dbName: String, tableName: String,  columnPk: String, valuePk: String): Int {
        var db: SQLiteDatabase? = null
        return try {
            db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
            db.delete(tableName,  "$columnPk = ?", arrayOf(valuePk))
        } catch (e: Exception) {
            e.printStackTrace()
            -1
        } finally {
            db?.close()
        }
    }


    //return list per record, in a record has more columns => Arraylist contain Map
    fun getAllDataOfTable(context: Context, dbName: String, tableName: String): ArrayList<Map<String, String>> {
        val resultList = ArrayList<Map<String, String>>()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null

        try {
            val realDbName = if (dbName.endsWith(".db")) dbName else "$dbName.db"

            db = context.openOrCreateDatabase(realDbName, Context.MODE_PRIVATE, null)
            cursor = db.rawQuery("SELECT * FROM `$tableName`", null)

            if (cursor != null && cursor.moveToFirst()) {
                val columnCount = cursor.columnCount
                do {
                    val rowMap = HashMap<String, String>()
                    for (i in 0 until columnCount) {
                        val columnName = cursor.getColumnName(i)
                        val value = cursor.getString(i) ?: ""
                        rowMap[columnName] = value
                    }
                    resultList.add(rowMap)
                } while (cursor.moveToNext())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            cursor?.close()
            db?.close()
        }
        return resultList
    }

    //get structure, fill info per column of table
    fun getTableStructure(context: Context, dbName: String, tableName: String): List<DynamicFieldModel> {
        val fields = ArrayList<DynamicFieldModel>()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
            cursor = db.rawQuery("PRAGMA table_info(`$tableName`)", null)

            if (cursor != null && cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex("name")
                val typeIdx = cursor.getColumnIndex("type")
                val pkIdx = cursor.getColumnIndex("pk")
                val notnullIdx = cursor.getColumnIndex("notnull")
                val dfltIdx = cursor.getColumnIndex("dflt_value")

                do {
                    fields.add(
                        DynamicFieldModel(
                            columnName = cursor.getString(nameIdx),
                            dataType = cursor.getString(typeIdx),
                            isPrimaryKey = cursor.getInt(pkIdx) == 1,
                            isNotNull = cursor.getInt(notnullIdx) == 1,
                            defaultValue = cursor.getString(dfltIdx)
                        )
                    )
                } while (cursor.moveToNext())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            cursor?.close()
            db?.close()
        }
        return fields
    }

    fun getColumnsOfTable(context: Context, dbName: String, tableName: String) : List<String> {
        val columnList = ArrayList<String>()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null
        try {
            db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
            cursor = db.rawQuery("PRAGMA table_info($tableName)", null)

            if (cursor != null && cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex("name")
                if (nameIndex != -1) {
                    do {
                        val columnName = cursor.getString(nameIndex)
                        columnList.add(columnName)
                    } while (cursor.moveToNext())
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            cursor?.close()
            db?.close()
        }
        return columnList
    }

    @SuppressLint("Recycle")
    fun getExistingTablesInDb(context: Context, dbName: String): List<String> {
        val tableList = ArrayList<String>()
        var db: SQLiteDatabase? = null
        var cursor: Cursor? = null

        try {
            db = context.openOrCreateDatabase(dbName, Context.MODE_PRIVATE, null)
            val sqlQuery = """
            SELECT name FROM sqlite_master 
            WHERE type='table' 
              AND name NOT LIKE 'android_%' 
              AND name NOT LIKE 'sqlite_%'
            ORDER BY name ASC
        """.trimIndent()

            cursor = db.rawQuery(sqlQuery, null)
            if (cursor != null && cursor.moveToFirst()) {
                val nameColumnIndex = cursor.getColumnIndex("name")
                if (nameColumnIndex != -1) {
                    do {
                        val tableName = cursor.getString(nameColumnIndex)
                        tableList.add(tableName)
                    } while (cursor.moveToNext())
                }
            }
        } catch (e: Exception) {
            Log.e("TableManager", "Lỗi khi quét danh sách bảng từ DB $dbName: ${e.message}")
        } finally {
            cursor?.close()
            db?.close()
        }
        return tableList
    }

    companion object {
        @Volatile
        private var instance: TableManager? = null

        fun getInstance(): TableManager {
            if (instance == null) {
                synchronized(this) {
                    if (instance == null)
                        instance = TableManager()
                }
            }

            return instance!!
        }
    }
}