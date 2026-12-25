package id.ac.umy.umyfind.ui.admin

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.composable
import id.ac.umy.umyfind.navigation.Routes
import id.ac.umy.umyfind.navigation.claimScreens
import id.ac.umy.umyfind.navigation.clearMessage
import id.ac.umy.umyfind.navigation.messageState
import id.ac.umy.umyfind.navigation.popWithMessage
import id.ac.umy.umyfind.navigation.profileEditScreens
import id.ac.umy.umyfind.navigation.reportScreens
import id.ac.umy.umyfind.ui.claims.AdminClaimsScreen
import id.ac.umy.umyfind.ui.components.BottomTab
import id.ac.umy.umyfind.ui.components.MainScaffold
import id.ac.umy.umyfind.ui.components.navigateToTab
import id.ac.umy.umyfind.ui.profile.ProfileScreen
import id.ac.umy.umyfind.ui.reports.ReportFormScreen
import id.ac.umy.umyfind.ui.reports.SearchScreen
import id.ac.umy.umyfind.ui.users.AdminUsersScreen
import id.ac.umy.umyfind.ui.users.StudentFormScreen

private val adminTabs = listOf(
    BottomTab(Routes.Admin.DASHBOARD, "Dashboard", Icons.Filled.Dashboard),
    BottomTab(Routes.Admin.REPORTS, "Reports", Icons.Filled.Inventory2),
    BottomTab(Routes.Admin.CLAIMS, "Claims", Icons.Filled.TaskAlt),
    BottomTab(Routes.Admin.CATEGORIES, "Categories", Icons.Filled.Category),
    BottomTab(Routes.Admin.USERS, "Users", Icons.Filled.Group),
)

/** Admin navigation graph (AUTHZ-2, AUTHZ-3): students never see these screens. */
@Composable
fun AdminMainScreen() {
    MainScaffold(tabs = adminTabs, startRoute = Routes.Admin.DASHBOARD) { nav ->
        // DSH-1, DSH-2
        composable(Routes.Admin.DASHBOARD) {
            AdminDashboardScreen(
                onPendingClaims = { nav.navigateToTab(Routes.Admin.CLAIMS) },
                onReportClick = { nav.navigate(Routes.reportDetail(it.id)) },
                onProfile = { nav.navigate(Routes.ADMIN_PROFILE) },
            )
        }
        // DSH-3: search, filter, edit and delete any report (CLOSED ones included)
        composable(Routes.Admin.REPORTS) {
            SearchScreen(
                title = "Manage reports",
                onReportClick = { nav.navigate(Routes.reportDetail(it.id)) },
                showClosed = true,
                onNewReport = { nav.navigate(Routes.REPORT_NEW) },
            )
        }
        // REP-1: staff can also register an item that was handed in at the office
        composable(Routes.REPORT_NEW) {
            ReportFormScreen(
                onSaved = { id ->
                    nav.navigate(Routes.reportDetail(id)) { popUpTo(Routes.REPORT_NEW) { inclusive = true } }
                },
                onLeave = { nav.popBackStack() },
                showBackArrow = true,
            )
        }
        // CLM-7, CLM-8
        composable(Routes.Admin.CLAIMS) {
            AdminClaimsScreen(onClaimClick = { id -> nav.navigate(Routes.claimDetail(id)) })
        }
        composable(Routes.Admin.CATEGORIES) {
            AdminCategoriesScreen(
                onAdd = { nav.navigate(Routes.categoryForm(0)) },
                onEdit = { id -> nav.navigate(Routes.categoryForm(id)) },
            )
        }
        // USR-1 to USR-5
        composable(Routes.Admin.USERS) { entry ->
            val message by entry.messageState()
            AdminUsersScreen(
                onAdd = { nav.navigate(Routes.studentForm(0)) },
                onEdit = { id -> nav.navigate(Routes.studentForm(id)) },
                message = message,
                onMessageShown = { entry.clearMessage() },
            )
        }
        composable(Routes.STUDENT_FORM) {
            StudentFormScreen(onDone = { nav.popWithMessage(it) }, onBack = { nav.popBackStack() })
        }
        // USR-6: the admin's own profile
        composable(Routes.ADMIN_PROFILE) { entry ->
            val message by entry.messageState()
            ProfileScreen(
                onEditProfile = { nav.navigate(Routes.PROFILE_EDIT) },
                onChangePassword = { nav.navigate(Routes.CHANGE_PASSWORD) },
                onBack = { nav.popBackStack() },
                message = message,
                onMessageShown = { entry.clearMessage() },
            )
        }
        composable(Routes.CATEGORY_FORM) { CategoryFormScreen(onDone = { nav.popBackStack() }) }
        reportScreens(nav)
        claimScreens(nav)
        profileEditScreens(nav)
    }
}
