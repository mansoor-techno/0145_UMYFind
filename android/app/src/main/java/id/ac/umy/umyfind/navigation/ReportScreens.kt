package id.ac.umy.umyfind.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import id.ac.umy.umyfind.ui.claims.ClaimDetailScreen
import id.ac.umy.umyfind.ui.claims.ClaimFormScreen
import id.ac.umy.umyfind.ui.reports.ReportDetailScreen
import id.ac.umy.umyfind.ui.reports.ReportFormScreen

/** Report detail and edit screens, used inside both the student and the admin graph. */
fun NavGraphBuilder.reportScreens(navController: NavHostController) {
    composable(Routes.REPORT_DETAIL) {
        ReportDetailScreen(
            onBack = { navController.popBackStack() },
            onEdit = { id -> navController.navigate(Routes.reportEdit(id)) },
            onDeleted = { navController.popBackStack() },
            onClaim = { id -> navController.navigate(Routes.claimNew(id)) },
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

/** Claim form and detail (SRS 3.4), shared by the student and the admin graph. */
fun NavGraphBuilder.claimScreens(navController: NavHostController) {
    composable(Routes.CLAIM_NEW) {
        ClaimFormScreen(
            // Show the new claim; Back from there returns to the report.
            onSaved = { id ->
                navController.navigate(Routes.claimDetail(id)) { popUpTo(Routes.CLAIM_NEW) { inclusive = true } }
            },
            onLeave = { navController.popBackStack() },
        )
    }
    composable(Routes.CLAIM_EDIT) {
        ClaimFormScreen(onSaved = { navController.popBackStack() }, onLeave = { navController.popBackStack() })
    }
    composable(Routes.CLAIM_DETAIL) {
        ClaimDetailScreen(
            onBack = { navController.popBackStack() },
            onEdit = { id -> navController.navigate(Routes.claimEdit(id)) },
            onOpenReport = { id -> navController.navigate(Routes.reportDetail(id)) },
            onCancelled = { navController.popBackStack() },
        )
    }
}
