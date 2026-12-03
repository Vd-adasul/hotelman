package com.example.hostelmanager.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Requirement b.ii: Data Access Object (DAO) for performing CRUD operations
 * on "hostel_room_table". Write operations are suspend functions so they run off the main thread.
 */
@Dao
interface RoomDao {

    // Inserts a new HostelRoom record into SQLite
    @Insert
    suspend fun insertRoom(room: HostelRoom)

    // Updates an existing HostelRoom record (e.g., toggling isOccupied status)
    @Update
    suspend fun updateRoom(room: HostelRoom)

    // Deletes the given HostelRoom record from SQLite
    @Delete
    suspend fun deleteRoom(room: HostelRoom)

    // Observes all rooms reactively as a Flow, ordered newest-first (id DESC)
    @Query("SELECT * FROM hostel_room_table ORDER BY id DESC")
    fun getAllRooms(): Flow<List<HostelRoom>>
}
