package com.example.hostelmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hostelmanager.data.HostelDatabase
import com.example.hostelmanager.navigation.HostelNavGraph
import com.example.hostelmanager.navigation.NavRoutes
import com.example.hostelmanager.ui.theme.HostelManagerTheme
import com.example.hostelmanager.viewmodel.HostelViewModel
import com.example.hostelmanager.viewmodel.HostelViewModelFactory

/**
 * Entry-point Activity for HostelManager (Requirements a.i, c.ii, c.iii).
 * Initializes the Room Singleton database + ViewModel, and hosts the Material 3 Scaffold
 * with a Bottom NavigationBar that hides cleanly on the RoomDetail screen.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Obtain the thread-safe Singleton Room database and create the ViewModel factory
        val database = HostelDatabase.getDatabase(applicationContext)
        val factory = HostelViewModelFactory(database.roomDao())

        setContent {
            HostelManagerTheme {
                val navController = rememberNavController()
                val hostelViewModel: HostelViewModel = viewModel(factory = factory)

                // Observe current navigation back stack entry to highlight active tab & detect Detail screen
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination
                val onDetailScreen =
                    currentDestination?.hasRoute<NavRoutes.RoomDetail>() == true

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Requirement c.iii: Show Material 3 NavigationBar on Rooms & Allocate; hide on RoomDetail
                        if (!onDetailScreen) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentDestination
                                        ?.hasRoute<NavRoutes.Rooms>() == true,
                                    onClick = {
                                        // Requirement c.ii: Use popUpTo + launchSingleTop to avoid duplicate stack entries
                                        navController.navigate(NavRoutes.Rooms) {
                                            popUpTo<NavRoutes.Rooms> { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {},
                                    label = { Text("Rooms") }
                                )

                                NavigationBarItem(
                                    selected = currentDestination
                                        ?.hasRoute<NavRoutes.Allocate>() == true,
                                    onClick = {
                                        // Requirement c.ii: Use popUpTo + launchSingleTop for clean tab switching
                                        navController.navigate(NavRoutes.Allocate) {
                                            popUpTo<NavRoutes.Rooms> { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {},
                                    label = { Text("Allocate") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    // Host the central NavGraph inside Scaffold's content padding
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        HostelNavGraph(
                            navController = navController,
                            viewModel = hostelViewModel
                        )
                    }
                }
            }
        }
    }
}
