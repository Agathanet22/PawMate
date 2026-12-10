package com.example.pawmate.report

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

object ReportRoutes {
    const val LIST = "report_list"
    const val FORM = "report_form"
    const val DETAIL = "report_detail/{id}"
    fun detail(id: String) = "report_detail/$id"
}

fun NavGraphBuilder.reportGraph(
    navController: NavController,
    viewModel: ReportViewModel,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    composable(ReportRoutes.LIST) {
        ReportListScreen(
            viewModel = viewModel,
            onAddClick = { navController.navigate(ReportRoutes.FORM) },
            onItemClick = { navController.navigate(ReportRoutes.detail(it)) },
            onHomeClick = onHomeClick,
            onProfileClick = onProfileClick
        )
    }
    composable(ReportRoutes.FORM) {
        ReportFormScreen(
            viewModel = viewModel,
            onBack = { navController.popBackStack() },
            onSuccess = { navController.popBackStack() }
        )
    }
    composable(
        ReportRoutes.DETAIL,
        arguments = listOf(navArgument("id") { type = NavType.StringType })
    ) { entry ->
        val id = entry.arguments?.getString("id") ?: return@composable
        ReportDetailScreen(
            reportId = id,
            viewModel = viewModel,
            onBack = { navController.popBackStack() }
        )
    }
}