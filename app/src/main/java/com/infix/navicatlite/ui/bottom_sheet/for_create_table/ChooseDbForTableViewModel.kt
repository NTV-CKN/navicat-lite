package com.infix.navicatlite.ui.bottom_sheet.for_create_table

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.infix.navicatlite.data.repository.DatabaseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ChooseDbForTableViewModel(private val databaseRepository: DatabaseRepository): ViewModel() {
    private val _dataReady: MutableLiveData<Boolean?> = MutableLiveData()
    val dataReady: LiveData<Boolean?> = _dataReady

    private val _notifyMessage: MutableLiveData<String?> = MutableLiveData()
    val notifyMessage: LiveData<String?> = _notifyMessage

    private var dbName: String? = null

    fun getDbName() = dbName

    fun setDataReadyState(isReady: Boolean) {
        _dataReady.value = isReady
    }

    fun setDbName(dbName: String?) {
        this.dbName = dbName
    }

    fun setNotifyMessage(msg: String?) {
        _notifyMessage.value = msg
    }

    fun isTableNameNotExistInDb(dbName: String, tableName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if(databaseRepository.isTableNameNotExistInDb(dbName, tableName))
                _dataReady.postValue(true)
            else
                _notifyMessage.postValue("Có thể bảng này đã tồn tại trong database $dbName")
        }
    }

    class Factory(private val databaseRepository: DatabaseRepository): ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if(modelClass.isAssignableFrom(ChooseDbForTableViewModel::class.java))
                return ChooseDbForTableViewModel(databaseRepository) as T

            throw IllegalArgumentException("Model class not suit")
        }
    }
}