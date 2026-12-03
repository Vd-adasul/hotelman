package com.example.hostelmanager.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hostelmanager.data.HostelRoom
import com.example.hostelmanager.viewmodel.HostelViewModel

/**
 * Requirement d.i: RoomListScreen.
 * Displays a Summary Card (Total Rooms & Occupied Count) above a LazyColumn of room cards.
 * Collects reactive Room data from ViewModel using collectAsState().
 */
@Composable
fun RoomListScreen(
    viewModel: HostelViewModel,
    onRoomClick: (Int) -> Unit
) {
    // Observe the StateFlow<List<HostelRoom>> so UI automatically recomposes on any DB change
    val rooms by viewModel.allRooms.collectAsState()
    val occupiedCount = rooms.count { it.isOccupied }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Hostel Rooms", style = MaterialTheme.typography.headlineSmall)

        // Summary Card displaying Total Rooms and Occupied Count
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Rooms: ${rooms.size}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Occupied: $occupiedCount",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        // Empty state fallback vs. scrollable LazyColumn of allocated room cards
        if (rooms.isEmpty()) {
            Text("No rooms added yet. Use Allocate to add one.")
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(rooms, key = { it.id }) { room ->
                    // Tapping a card opens RoomDetail(room.id)
                    RoomCard(room = room, onClick = { onRoomClick(room.id) })
                }
            }
        }
    }
}

/**
 * Individual Room Card showing Room No., Resident Name, Room Type, Monthly Rent,
 * and Occupancy status (Occupied / Vacant).
 */
@Composable
private fun RoomCard(room: HostelRoom, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Room ${room.roomNumber}", style = MaterialTheme.typography.titleMedium)
            Text("Resident: ${room.residentName}")
            Text("Type: ${room.roomType}  |  Rent: ₹${room.monthlyRent}")
            Text("Status: ${if (room.isOccupied) "Occupied" else "Vacant"}")
        }
    }
}
