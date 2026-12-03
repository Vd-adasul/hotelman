package com.example.hostelmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.hostelmanager.data.RoomDao

/**
 * Custom ViewModelProvider.Factory required to construct HostelViewModel
 * with its RoomDao dependency (manual dependency injection without Hilt).
 */
class HostelViewModelFactory(
    private val roomDao: RoomDao
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HostelViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HostelViewModel(roomDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
