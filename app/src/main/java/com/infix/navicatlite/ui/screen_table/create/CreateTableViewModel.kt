package com.infix.navicatlite.ui.screen_table.create

import android.R
import android.content.Context
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.infix.navicatlite.data.model.ColumnModel
import com.infix.navicatlite.data.model.TableWithDatabase
import com.infix.navicatlite.data.repository.DatabaseRepository
import com.infix.navicatlite.data.repository.TableRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CreateTableViewModel(
    private val databaseRepository: DatabaseRepository,
    private val tableRepository: TableRepository
) : ViewModel() {
    private val _tableWithDatabase: MutableLiveData<TableWithDatabase?> = MutableLiveData()
    val tableWithDatabase: LiveData<TableWithDatabase?> = _tableWithDatabase

    private val _tablesInDb: MutableLiveData<List<String>?> = MutableLiveData()
    val tablesInDb: LiveData<List<String>?> = _tablesInDb

    private val _columnModels: MutableLiveData<MutableList<ColumnModel>?> = MutableLiveData()
    val columnModels: LiveData<MutableList<ColumnModel>?> = _columnModels

    private val _createTableSuccess: MutableLiveData<Boolean?> = MutableLiveData()
    val createTableSuccess: LiveData<Boolean?> = _createTableSuccess

    fun submitAndCreateTable(currentColumnModel: MutableList<ColumnModel>) {
        val tableWithDb = tableWithDatabase.value ?: return
        val tableName = tableWithDb.tableName
        val dbName = tableWithDb.dbName

        if (tableName.isEmpty()) {
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val sqlBuilder = StringBuilder("CREATE TABLE `$tableName` (\n")
                val foreignKeyStatements = ArrayList<String>()

                for (i in currentColumnModel.indices) {
                    val column = currentColumnModel[i]

                    //start append name column and data type
                    sqlBuilder.append("  `${column.columnName}` ${column.dataType}")
                    if (column.isPrimaryKey) {
                        sqlBuilder.append(" PRIMARY KEY")
                    }

                    if (column.isUnique) {
                        sqlBuilder.append(" UNIQUE")
                    }

                    //group foreign key for below create statement
                    if (column.isForeignKey && !column.referencedTable.isNullOrEmpty() && !column.referencedColumn.isNullOrEmpty()) {
                        val fkStatement =
                            "  FOREIGN KEY (`${column.columnName}`) REFERENCES `${column.referencedTable}` (`${column.referencedColumn}`)"
                        foreignKeyStatements.add(fkStatement)
                    }

                    //append , if still column model below
                    if (i < currentColumnModel.size - 1 || foreignKeyStatements.isNotEmpty()) {
                        sqlBuilder.append(",\n")
                    } else {
                        sqlBuilder.append("\n")
                    }
                }

                //append foreign key statement
                for (j in foreignKeyStatements.indices) {
                    sqlBuilder.append(foreignKeyStatements[j])
                    if (j < foreignKeyStatements.size - 1) {
                        sqlBuilder.append(",\n")
                    } else {
                        sqlBuilder.append("\n")
                    }
                }

                sqlBuilder.append(");")

                val finalSqlScript = sqlBuilder.toString()
                Log.d("SQL_GEN", "CREATE TABLE with SQL:\n$finalSqlScript")
                val isSuccess = tableRepository.executeCreateTable(dbName, finalSqlScript)
               _createTableSuccess.postValue(isSuccess)

            } catch (e: Exception) {
                e.printStackTrace()
                Log.d("SQL_GEN", e.message?:"UNKNOWN")
            }
        }
    }

    fun loadColumnByTable(
        dbName: String,
        tableName: String,
        spinnerColumn: Spinner,
        context: Context
    ) {
        val columnsOfParentTable = tableRepository.getColumnsByTable(
            dbName = dbName,
            tableName = tableName
        )

        val columnSpinnerAdapter = ArrayAdapter(
            context,
            R.layout.simple_spinner_item,
            columnsOfParentTable
        ).apply {
            setDropDownViewResource(R.layout.simple_spinner_dropdown_item)
        }
        spinnerColumn.adapter = columnSpinnerAdapter
    }

    fun loadExistingTableInDb(dbName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val list = tableRepository.getExistingTableInDb(dbName)
            _tablesInDb.postValue(list)
        }
    }

    fun resetStates() {
        _tablesInDb.value = null
        _createTableSuccess.value = null
        _columnModels.value = null
        _tableWithDatabase.value = null
    }

    fun setExistingTableInDb(lst: List<String>?) {
        _tablesInDb.value = lst
    }

    fun setListColumn(amount: Int) {
        if (amount < 1) return

        val lst = mutableListOf<ColumnModel>()
        for (i in 0..<amount)
            lst.add(ColumnModel())

        _columnModels.value = lst
    }

    fun setTableWithDatabase(tableWithDatabase: TableWithDatabase?) {
        _tableWithDatabase.value = tableWithDatabase
    }

    class Factory(
        private val databaseRepository: DatabaseRepository,
        private val tableRepository: TableRepository
    ) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CreateTableViewModel::class.java))
                return CreateTableViewModel(databaseRepository, tableRepository) as T

            throw IllegalArgumentException("Model class not suit")
        }
    }
}