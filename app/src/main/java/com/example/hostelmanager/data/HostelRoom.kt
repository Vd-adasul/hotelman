package com.example.hostelmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Requirement b.i: Room @Entity representing a single hostel room allocation record.
 * Stored in the SQLite table named "hostel_room_table".
 */
@Entity(tableName = "hostel_room_table")
data class HostelRoom(
    // Auto-generated primary key (defaults to 0 so Room generates the ID on insert)
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Room identifier (e.g., "101", "A-12")
    val roomNumber: String,

    // Full name of the resident allocated to this room
    val residentName: String,

    // Monthly rent amount in currency units
    val monthlyRent: Double,

    // Room category: "Single", "Double", or "Dorm"
    val roomType: String,

    // Occupancy status flag (true = Occupied, false = Vacant; defaults to true on allocation)
    val isOccupied: Boolean = true
)
