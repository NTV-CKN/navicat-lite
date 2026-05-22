package com.infix.navicatlite.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.infix.navicatlite.data.repository.DatabaseRepository

class HomeViewModel() : ViewModel() {
    private val _navigateScreen: MutableLiveData<ScreenNavigateEnum?> = MutableLiveData()
    val navigateScreen: LiveData<ScreenNavigateEnum?> = _navigateScreen

    fun setNavigateScreenState(navigateEnum: ScreenNavigateEnum?) {
        _navigateScreen.value = navigateEnum
    }

//    class Factory(private val databaseRepository: DatabaseRepository): ViewModelProvider.Factory {
//        override fun <T : ViewModel> create(modelClass: Class<T>): T {
//            if(modelClass.isAssignableFrom(HomeViewModel::class.java))
//                return HomeViewModel(databaseRepository) as T
//
//            throw IllegalArgumentException("Model class not suit")
//        }
//    }
}