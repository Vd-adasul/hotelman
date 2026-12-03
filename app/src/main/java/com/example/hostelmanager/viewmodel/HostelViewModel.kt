package com.example.hostelmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hostelmanager.data.HostelRoom
import com.example.hostelmanager.data.RoomDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Requirement b.iv: MVVM ViewModel bridging the Room DAO and Jetpack Compose UI.
 * Survives configuration changes (like screen rotation) and runs DB operations in viewModelScope.
 */
class HostelViewModel(private val roomDao: RoomDao) : ViewModel() {

    /**
     * Cold Room Flow converted into a hot StateFlow using stateIn().
     * WhileSubscribed(5000) keeps the upstream DB flow active for 5 seconds across quick rotations.
     */
    val allRooms: StateFlow<List<HostelRoom>> =
        roomDao.getAllRooms().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Inserts a newly allocated room into Room SQLite asynchronously
    fun addRoom(room: HostelRoom) {
        viewModelScope.launch {
            roomDao.insertRoom(room)
        }
    }

    // Flips the room's occupancy status (Occupied <-> Vacant) and persists the update
    fun toggleOccupancy(room: HostelRoom) {
        viewModelScope.launch {
            roomDao.updateRoom(room.copy(isOccupied = !room.isOccupied))
        }
    }

    // Deletes a room record from Room SQLite asynchronously
    fun deleteRoom(room: HostelRoom) {
        viewModelScope.launch {
            roomDao.deleteRoom(room)
        }
    }
}
