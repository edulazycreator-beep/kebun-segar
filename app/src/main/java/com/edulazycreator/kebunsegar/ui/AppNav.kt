package com.edulazycreator.kebunsegar.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.edulazycreator.kebunsegar.R

/** Rute sederhana tanpa library navigasi: satu state + tumpukan kembali. */
sealed interface Route {
    data object Home : Route
    data object Schedule : Route
    data class Detail(val id: Long) : Route
    data object Add : Route
    data class Edit(val id: Long) : Route
}

@Composable
fun KebunApp(vm: KebunViewModel = viewModel()) {
    var route by remember { mutableStateOf<Route>(Route.Home) }
    val backStack = remember { mutableListOf<Route>() }

    fun go(next: Route) {
        backStack.add(route)
        route = next
    }

    fun back() {
        route = if (backStack.isNotEmpty()) backStack.removeAt(backStack.lastIndex) else Route.Home
    }

    val showBar = route is Route.Home || route is Route.Schedule

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    NavigationBarItem(
                        selected = route is Route.Home,
                        onClick = {
                            backStack.clear()
                            route = Route.Home
                        },
                        icon = {
                            Icon(painterResource(R.drawable.ic_house), contentDescription = null)
                        },
                        label = { Text("Kebun") },
                        colors = navItemColors(),
                    )
                    NavigationBarItem(
                        selected = route is Route.Schedule,
                        onClick = {
                            backStack.clear()
                            route = Route.Schedule
                        },
                        icon = {
                            Icon(painterResource(R.drawable.ic_calendar_days), contentDescription = null)
                        },
                        label = { Text("Jadwal") },
                        colors = navItemColors(),
                    )
                }
            }
        },
    ) { inner ->
        Box(modifier = Modifier.fillMaxSize().padding(inner)) {
            when (val r = route) {
                is Route.Home -> HomeScreen(
                    vm = vm,
                    onOpenPlant = { go(Route.Detail(it)) },
                    onAdd = { go(Route.Add) },
                )

                is Route.Schedule -> ScheduleScreen(
                    vm = vm,
                    onOpenPlant = { go(Route.Detail(it)) },
                )

                is Route.Detail -> DetailScreen(
                    vm = vm,
                    plantId = r.id,
                    onBack = { back() },
                    onEdit = { go(Route.Edit(it)) },
                )

                is Route.Add -> AddEditScreen(
                    vm = vm,
                    plantId = null,
                    onDone = { back() },
                )

                is Route.Edit -> AddEditScreen(
                    vm = vm,
                    plantId = r.id,
                    onDone = { back() },
                )
            }
        }
    }
}

@Composable
private fun navItemColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primary,
    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
)
