package id.ac.umy.umyfind.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import id.ac.umy.umyfind.ui.reports.ReportDetailScreen
import id.ac.umy.umyfind.ui.reports.ReportFormScreen

/** Report detail and edit screens, used inside both the student and the admin graph. */
fun NavGraphBuilder.reportScreens(navController: NavHostController) {
    composable(Routes.REPORT_DETAIL) {
        ReportDetailScreen(
            onBack = { navController.popBackStack() },
            onEdit = { id -> navController.navigate(Routes.reportEdit(id)) },
            onDeleted = { navController.popBackStack() },
        )
    }
    composable(Routes.REPORT_EDIT) {
        ReportFormScreen(
            // Back to the detail screen, which reloads the edited report.
            onSaved = { navController.popBackStack() },
            onLeave = { navController.popBackStack() },
            showBackArrow = true,
        )
    }
}
