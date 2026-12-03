package com.example.hostelmanager.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.hostelmanager.screens.AllocateRoomScreen
import com.example.hostelmanager.screens.RoomDetailScreen
import com.example.hostelmanager.screens.RoomListScreen
import com.example.hostelmanager.viewmodel.HostelViewModel

/**
 * Requirement c.ii: Central NavHost wiring all 3 screens (Rooms, Allocate, RoomDetail)
 * using Type-Safe Navigation Compose routes.
 */
@Composable
fun HostelNavGraph(
    navController: NavHostController,
    viewModel: HostelViewModel
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Rooms
    ) {
        // Screen 1: Room List screen; tapping a room card navigates to RoomDetail(roomId)
        composable<NavRoutes.Rooms> {
            RoomListScreen(viewModel = viewModel) { roomId ->
                navController.navigate(NavRoutes.RoomDetail(roomId)) {
                    // Prevents stacking duplicate detail entries on rapid taps
                    launchSingleTop = true
                }
            }
        }

        // Screen 2: Allocate Room form screen
        composable<NavRoutes.Allocate> {
            AllocateRoomScreen(viewModel = viewModel)
        }

        // Screen 3: Room Detail screen; extracts type-safe roomId via toRoute<NavRoutes.RoomDetail>()
        composable<NavRoutes.RoomDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<NavRoutes.RoomDetail>()
            RoomDetailScreen(
                roomId = route.roomId,
                viewModel = viewModel,
                onBack = {
                    // Returns cleanly to the Rooms list screen
                    navController.popBackStack()
                }
            )
        }
    }
}
