package com.example.schedulemanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.schedulemanager.ui.screens.AddEventScreen
import com.example.schedulemanager.ui.screens.CalendarScreen
import com.example.schedulemanager.ui.screens.SearchScreen
import com.example.schedulemanager.ui.viewmodel.ScheduleViewModel

sealed class Screen(val route: String) {
    object Calendar : Screen("calendar")
    object AddEvent : Screen("add_event/{eventId}") {
        fun createRoute(eventId: Long = -1L) = "add_event/$eventId"
    }
    object Search : Screen("search")
}

@Composable
fun ScheduleNavHost(
    navController: NavHostController,
    viewModel: ScheduleViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Calendar.route,
        modifier = modifier
    ) {
        composable(route = Screen.Calendar.route) {
            CalendarScreen(
                viewModel = viewModel,
                onAddEvent = { navController.navigate(Screen.AddEvent.createRoute(-1L)) },
                onEditEvent = { eventId -> navController.navigate(Screen.AddEvent.createRoute(eventId)) },
                onSearch = { navController.navigate(Screen.Search.route) }
            )
        }
        
        composable(route = Screen.AddEvent.route) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId")?.toLong() ?: -1L
            AddEventScreen(
                viewModel = viewModel,
                eventId = eventId,
                onBack = { navController.popBackStack() }
            )
        }
        
        composable(route = Screen.Search.route) {
            SearchScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEditEvent = { eventId -> navController.navigate(Screen.AddEvent.createRoute(eventId)) }
            )
        }
    }
}
