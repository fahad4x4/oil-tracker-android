package com.oiltracker.app.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.oiltracker.app.AppContainer
import com.oiltracker.app.ui.AppViewModelFactory
import com.oiltracker.app.ui.components.AppBottomBar
import com.oiltracker.app.ui.components.mainTabs
import com.oiltracker.app.ui.dashboard.DashboardScreen
import com.oiltracker.app.ui.dashboard.DashboardViewModel
import com.oiltracker.app.ui.edit.EditRecordScreen
import com.oiltracker.app.ui.edit.EditRecordViewModel
import com.oiltracker.app.ui.records.RecordsScreen
import com.oiltracker.app.ui.records.RecordsViewModel
import com.oiltracker.app.ui.repair.RepairEditScreen
import com.oiltracker.app.ui.repair.RepairEditViewModel
import com.oiltracker.app.ui.repairs.RepairsScreen
import com.oiltracker.app.ui.repairs.RepairsViewModel
import com.oiltracker.app.ui.settings.SettingsScreen
import com.oiltracker.app.ui.settings.SettingsViewModel
import com.oiltracker.app.ui.stats.StatsScreen
import com.oiltracker.app.ui.stats.StatsViewModel

object Routes {
    const val Dashboard = "dashboard"
    const val Records = "records"
    const val Repairs = "repairs"
    const val Stats = "stats"
    const val Settings = "settings"

    const val RecordIdArg = "recordId"
    const val RepairIdArg = "repairId"
    const val EditNew = "edit/new"
    const val EditExisting = "edit/record/{$RecordIdArg}"
    const val RepairEditNew = "repairEdit/new"
    const val RepairEditExisting = "repairEdit/record/{$RepairIdArg}"

    fun edit(recordId: String? = null): String =
        if (recordId.isNullOrBlank()) EditNew
        else "edit/record/${Uri.encode(recordId)}"

    fun repairEdit(repairId: String? = null): String =
        if (repairId.isNullOrBlank()) RepairEditNew
        else "repairEdit/record/${Uri.encode(repairId)}"
}

@Composable
fun AppNavigation(container: AppContainer) {
    val navController = rememberNavController()
    val factory = remember(container) { AppViewModelFactory(container) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = mainTabs.any { it.route == currentRoute }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navController.navigateMain(route) }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Dashboard,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Dashboard) {
                val viewModel: DashboardViewModel = viewModel(factory = factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                DashboardScreen(
                    state = state,
                    onAdd = { navController.navigate(Routes.edit()) }
                )
            }

            composable(Routes.Records) {
                val viewModel: RecordsViewModel = viewModel(factory = factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                RecordsScreen(
                    state = state,
                    onQueryChange = viewModel::setQuery,
                    onBrandChange = viewModel::setBrand,
                    onRecordClick = { recordId -> navController.navigate(Routes.edit(recordId)) },
                    onDelete = viewModel::delete,
                    onAdd = { navController.navigate(Routes.edit()) }
                )
            }

            composable(Routes.Repairs) {
                val viewModel: RepairsViewModel = viewModel(factory = factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                RepairsScreen(
                    state = state,
                    onQueryChange = viewModel::setQuery,
                    onRepairClick = { repairId -> navController.navigate(Routes.repairEdit(repairId)) },
                    onDelete = viewModel::delete,
                    onAdd = { navController.navigate(Routes.repairEdit()) }
                )
            }

            composable(Routes.Stats) {
                val viewModel: StatsViewModel = viewModel(factory = factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                StatsScreen(state = state)
            }

            composable(Routes.Settings) {
                val viewModel: SettingsViewModel = viewModel(factory = factory)
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                SettingsScreen(state = state, viewModel = viewModel)
            }

            composable(Routes.EditNew) {
                EditDestination(
                    recordId = null,
                    navController = navController,
                    container = container
                )
            }

            composable(
                route = Routes.EditExisting,
                arguments = listOf(
                    navArgument(Routes.RecordIdArg) { type = NavType.StringType }
                )
            ) { entry ->
                val recordId = entry.arguments?.getString(Routes.RecordIdArg)
                EditDestination(
                    recordId = recordId,
                    navController = navController,
                    container = container
                )
            }

            composable(Routes.RepairEditNew) {
                RepairEditDestination(
                    repairId = null,
                    navController = navController,
                    container = container
                )
            }

            composable(
                route = Routes.RepairEditExisting,
                arguments = listOf(
                    navArgument(Routes.RepairIdArg) { type = NavType.StringType }
                )
            ) { entry ->
                val repairId = entry.arguments?.getString(Routes.RepairIdArg)
                RepairEditDestination(
                    repairId = repairId,
                    navController = navController,
                    container = container
                )
            }
        }
    }
}

@Composable
private fun RepairEditDestination(
    repairId: String?,
    navController: NavHostController,
    container: AppContainer
) {
    val viewModel: RepairEditViewModel = viewModel(
        key = "repair-${repairId ?: "new"}",
        factory = RepairEditViewModel.factory(container.repository, repairId)
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    RepairEditScreen(
        state = state,
        onBack = { navController.popBackStack() },
        onDateSelected = viewModel::onDateSelected,
        onRepairTypeChange = viewModel::onRepairTypeChange,
        onPartsCostChange = viewModel::onPartsCostChange,
        onLaborCostChange = viewModel::onLaborCostChange,
        onLocationChange = viewModel::onLocationChange,
        onMileageChange = viewModel::onMileageChange,
        onNotesChange = viewModel::onNotesChange,
        onSave = viewModel::save,
        onErrorDismiss = viewModel::clearError
    )

    LaunchedEffect(state.saved) {
        if (state.saved) navController.popBackStack()
    }
}

@Composable
private fun EditDestination(
    recordId: String?,
    navController: NavHostController,
    container: AppContainer
) {
    val viewModel: EditRecordViewModel = viewModel(
        key = recordId ?: "new",
        factory = EditRecordViewModel.factory(container.repository, recordId)
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    EditRecordScreen(
        state = state,
        onBack = { navController.popBackStack() },
        onDateSelected = viewModel::onDateSelected,
        onMileageChange = viewModel::onMileageChange,
        onOilTypeChange = viewModel::onOilTypeChange,
        onBrandChange = viewModel::onBrandChange,
        onCostChange = viewModel::onCostChange,
        onLocationChange = viewModel::onLocationChange,
        onNotesChange = viewModel::onNotesChange,
        onFilterChanged = viewModel::onFilterChanged,
        onSave = viewModel::save,
        onErrorDismiss = viewModel::clearError
    )

    LaunchedEffect(state.saved) {
        if (state.saved) navController.popBackStack()
    }
}

private fun NavHostController.navigateMain(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
