package com.carrie.carriejourneyfirstlevel.viewmodel

import android.app.Activity
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carrie.carriejourneyfirstlevel.Apartment
import com.carrie.carriejourneyfirstlevel.Task8.FakeApartmentRepository
import kotlinx.coroutines.launch

class ApartmentViewModel(private val repo: FakeApartmentRepository) : ViewModel() {
    private val _list: MutableLiveData<List<Apartment>> = MutableLiveData<List<Apartment>>()
    val list: LiveData<List<Apartment>> = _list
    private val TAG_TEST = "LIFECYCLE_TEST"
    var leakedActivity: Activity? = null

    init {
        Log.d(TAG_TEST, "ViewModel被创建： ${System.identityHashCode(this)}")
        getAll()
    }


    private fun getAll() {
        viewModelScope.launch {
            _list.value = repo.getAll()
        }

    }

    override fun onCleared() {
        super.onCleared()
        Log.d(TAG_TEST, "ViewModel死亡： ${System.identityHashCode(this)}")
    }
}