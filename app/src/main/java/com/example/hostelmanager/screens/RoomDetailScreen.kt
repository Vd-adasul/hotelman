package com.example.hostelmanager.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hostelmanager.viewmodel.HostelViewModel

/**
 * Requirement d.iii: RoomDetailScreen.
 * Displays complete details for the selected roomId, with buttons to:
 * 1) Toggle Occupied / Vacant (updates Room in SQLite)
 * 2) Delete Room (deletes from SQLite and navigates back)
 */
@Composable
fun RoomDetailScreen(
    roomId: Int,
    viewModel: HostelViewModel,
    onBack: () -> Unit
) {
    // Look up the matching room reactively from the ViewModel's StateFlow
    val rooms by viewModel.allRooms.collectAsState()
    val room = rooms.firstOrNull { it.id == roomId }

    // Graceful fallback if the room is not found or has just been deleted
    if (room == null) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Room not found", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onBack) { Text("Back") }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Room Details", style = MaterialTheme.typography.headlineSmall)

        // Card presenting all fields of the selected HostelRoom
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Room Number: ${room.roomNumber}", style = MaterialTheme.typography.titleMedium)
                Text("Resident Name: ${room.residentName}")
                Text("Room Type: ${room.roomType}")
                Text("Monthly Rent: ₹${room.monthlyRent}")
                Text("Status: ${if (room.isOccupied) "Occupied" else "Vacant"}")
            }
        }

        // Toggle occupancy (Occupied <-> Vacant) and persist via Room @Update
        Button(
            onClick = { viewModel.toggleOccupancy(room) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (room.isOccupied) "Mark Vacant" else "Mark Occupied")
        }

        // Delete Room from SQLite via Room @Delete and navigate back to Rooms list
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    viewModel.deleteRoom(room)
                    onBack()
                }
            ) {
                Text("Delete Room")
            }

            OutlinedButton(onClick = onBack) {
                Text("Back")
            }
        }
    }
}
