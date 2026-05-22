package com.infix.navicatlite.ui.screen_table.table_handler

import android.content.ContentValues
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.android.material.snackbar.Snackbar
import com.infix.navicatlite.data.model.DynamicFieldModel
import com.infix.navicatlite.data.repository.TableRepository
import com.infix.navicatlite.utils.SnackbarUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TableHandlerViewModel(
    private val tableRepository: TableRepository
) : ViewModel() {
    private val _dbNameCur: MutableLiveData<String?> = MutableLiveData()
    val dbNameCur: LiveData<String?> = _dbNameCur

    private val _dynamicFields: MutableLiveData<List<DynamicFieldModel>?> = MutableLiveData()
    val dynamicFields: LiveData<List<DynamicFieldModel>?> = _dynamicFields

    private val _tables: MutableLiveData<List<String>?> = MutableLiveData()
    val tables: LiveData<List<String>?> = _tables

    private val _records: MutableLiveData<List<Map<String, String>>?> = MutableLiveData()
    val records: LiveData<List<Map<String, String>>?> = _records

    private val _notifyMessage: MutableLiveData<String?> = MutableLiveData()
    val notifyMessage: LiveData<String?> = _notifyMessage


    fun loadTablesState(dbName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = tableRepository.getExistingTableInDb(dbName)
            _tables.postValue(res)
        }
    }

    fun setDbNameCur(dbName: String?) {
        _dbNameCur.value = dbName
    }

    fun setMessageState(msg: String?) {
        _notifyMessage.value = msg
    }

    fun loadStructureOfTable(dbName: String, tableName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _dynamicFields.postValue(
                tableRepository.getStructureOfTable(dbName, tableName)
            )
        }
    }

    fun handleDeleteData(dbName: String?, tableName: String?, rowMap: Map<String, String>?) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentDb = dbName ?: return@launch
            val currentTable = tableName ?: return@launch
            val currentRow = rowMap ?: return@launch

            try {
                val structures = tableRepository.getStructureOfTable(currentDb, currentTable)
                var pkColumn: String? = null
                var pkValue: String? = null

                for (field in structures) {
                    if (field.isPrimaryKey) {
                        pkColumn = field.columnName
                        pkValue = currentRow[field.columnName]
                        break
                    }
                }

                if (pkColumn == null || pkValue == null) {
                    _notifyMessage.postValue("Bảng không cấu hình Khóa chính, không thể xác định dòng cần xóa!")
                    return@launch
                }

                val rowsDeleted = tableRepository.deleteData(currentDb, currentTable, pkColumn, pkValue)

                if (rowsDeleted > 0) {
                    _notifyMessage.postValue("Xóa dữ liệu thành công!")
                    loadAllDataOfTable(currentDb, currentTable)
                } else {
                    _notifyMessage.postValue("Xóa thất bại hoặc dòng dữ liệu này đã bị xóa trước đó!")
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _notifyMessage.postValue(e.message ?: "Lỗi hệ thống khi xóa dữ liệu")
            }
        }
    }

    fun handleUpdateData(dbName: String?, tableName: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentDb = dbName ?: return@launch
            val currentTable = tableName ?: return@launch

            try {
                val fieldsList = _dynamicFields.value ?: return@launch

                for (field in fieldsList) {
                    field.validate()
                }

                val contentValues = ContentValues()
                var hasChanges = false

                var pkColumn: String? = null
                var pkValue: String? = null

                for (field in fieldsList) {
                    if (field.isPrimaryKey) {
                        pkColumn = field.columnName
                        pkValue = field.oldValue
                        continue
                    }

                    if (field.isChanged()) {
                        hasChanges = true
                        val textValue = field.currentValue.trim()

                        if (textValue.isNotEmpty()) {
                            contentValues.put(field.columnName, textValue)
                        } else {
                            contentValues.putNull(field.columnName)
                        }
                    }
                }

                if (!hasChanges) {
                    _notifyMessage.postValue("Dữ liệu không có thay đổi nào cần cập nhật!")
                    return@launch
                }

                if (pkColumn == null || pkValue == null) {
                    _notifyMessage.postValue("Bảng này không cấu hình khóa chính, không thể cập nhật dòng cụ thể!")
                    return@launch
                }

                val rowsAffected = tableRepository.updateData(currentDb, currentTable, contentValues, pkColumn, pkValue)

                if (rowsAffected > 0) {
                    _notifyMessage.postValue("Cập nhật dữ liệu thành công!")
                } else {
                    _notifyMessage.postValue("Cập nhật thất bại hoặc dòng dữ liệu đã bị xóa trước đó!")
                }

            } catch (e: Exception) {
                _notifyMessage.postValue(e.message ?: "Lỗi hệ thống không xác định")
            }
        }
    }

    fun handleInsertData(dbName: String?, tableName: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentDb = dbName ?: return@launch
            val currentTable = tableName ?: return@launch

            try {
                val fieldsList = dynamicFields.value ?: return@launch
                for (field in fieldsList) {
                    field.validate()
                }

                val contentValues = ContentValues()

                //by default sqlite will auto increment if datatype integer and is PK
                for (field in fieldsList) {
                    if (field.isPrimaryKey && field.dataType.lowercase() == "integer") {
                        continue
                    }

                    val textValue = field.currentValue.trim()

                    if (textValue.isNotEmpty()) {
                        contentValues.put(field.columnName, textValue)
                    } else {
                        contentValues.putNull(field.columnName)
                    }
                }

                val newRowId = tableRepository.insertData(
                    currentDb,
                    currentTable,
                    contentValues
                )

                if (newRowId != -1L) {
                    _notifyMessage.postValue("Thêm dữ liệu thành công! ID dòng mới: $newRowId")
                } else {
                    _notifyMessage.postValue("Lỗi hệ thống SQLite: Không thể chèn dữ liệu!")
                }


            } catch (e: Exception) {
                _notifyMessage.postValue(e.message ?: "unknown err")
            }
        }
    }

    fun loadAllDataOfTable(dbName: String, tableName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = tableRepository.getAllDataOfTable(dbName, tableName)
            _records.postValue(res)
            Log.d("SVU", res.toArray().toString())
        }
    }

    fun resetStates() {
        _notifyMessage.value = null
        _dynamicFields.value = null
        _records.value = null
    }

    class Factory(private val tableRepository: TableRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(TableHandlerViewModel::class.java))
                return TableHandlerViewModel(tableRepository) as T

            throw IllegalArgumentException("Model class not suit")
        }
    }
}