package com.example.hostelmanager.navigation

import kotlinx.serialization.Serializable

/**
 * Requirement c.i: Type-Safe Navigation Compose routes using Kotlinx Serialization.
 * Eliminates fragile string-based routes and ensures compile-time argument type safety.
 */
@Serializable
sealed class NavRoutes {

    // Home destination: displays the summary card and list of all hostel rooms
    @Serializable
    data object Rooms : NavRoutes()

    // Allocation destination: displays the validated form to add a new room/resident
    @Serializable
    data object Allocate : NavRoutes()

    // Detail destination: carries a strongly typed roomId argument to view/edit/delete one room
    @Serializable
    data class RoomDetail(val roomId: Int) : NavRoutes()
}
