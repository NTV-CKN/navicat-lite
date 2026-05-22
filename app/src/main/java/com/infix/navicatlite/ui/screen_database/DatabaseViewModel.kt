package com.infix.navicatlite.ui.screen_database

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.infix.navicatlite.data.repository.DatabaseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DatabaseViewModel(private val databaseRepository: DatabaseRepository): ViewModel() {
    private val _existingDatabases: MutableLiveData<List<String>> = MutableLiveData()
    val existingDatabases: LiveData<List<String>> = _existingDatabases

    private val _notifyMessage: MutableLiveData<String?> = MutableLiveData()
    val notifyMessage: LiveData<String?> = _notifyMessage

    fun updateExistingDatabases(lst: List<String>) {
        _existingDatabases.value = lst
    }

    fun loadExistingDatabases() {
        viewModelScope.launch(Dispatchers.IO) {
            _existingDatabases.postValue(databaseRepository.getExistingDatabases())
        }
    }

    fun createDatabase(nameDb: String, encoding: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = databaseRepository.createNewDatabase(nameDb, encoding)
            if(res) {
                loadExistingDatabases()
                _notifyMessage.postValue("Tạo database thành công" )
            } else
                _notifyMessage.postValue("Tạo database không thành công" )
        }
    }

    fun deleteDatabase(dbName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if(databaseRepository.deleteDatabases(dbName))
                _notifyMessage.postValue("Xóa thành công database có tên $dbName")
            else
                _notifyMessage.postValue("Khong the xoa database có tên $dbName")
        }
    }

    fun setNotifyMessageState(msg: String?) {
        _notifyMessage.value = msg
    }

    class Factory(private val databaseRepository: DatabaseRepository): ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if(modelClass.isAssignableFrom(DatabaseViewModel::class.java))
                return DatabaseViewModel(databaseRepository) as T

            throw IllegalArgumentException("Model class not suit")
        }
    }
}