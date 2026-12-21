package id.ac.umy.umyfind.ui.student

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.composable
import id.ac.umy.umyfind.navigation.Routes
import id.ac.umy.umyfind.navigation.claimScreens
import id.ac.umy.umyfind.navigation.clearMessage
import id.ac.umy.umyfind.navigation.messageState
import id.ac.umy.umyfind.navigation.profileEditScreens
import id.ac.umy.umyfind.navigation.reportScreens
import id.ac.umy.umyfind.ui.components.BottomTab
import id.ac.umy.umyfind.ui.components.MainScaffold
import id.ac.umy.umyfind.ui.components.navigateToTab
import id.ac.umy.umyfind.ui.claims.MyClaimsScreen
import id.ac.umy.umyfind.ui.profile.ProfileScreen
import id.ac.umy.umyfind.ui.reports.HomeFeedScreen
import id.ac.umy.umyfind.ui.reports.MyReportsScreen
import id.ac.umy.umyfind.ui.reports.ReportFormScreen
import id.ac.umy.umyfind.ui.reports.SearchScreen
import id.ac.umy.umyfind.ui.saved.SavedItemsScreen

private val studentTabs = listOf(
    BottomTab(Routes.Student.HOME, "Home", Icons.Filled.Home),
    BottomTab(Routes.Student.SEARCH, "Search", Icons.Filled.Search),
    BottomTab(Routes.Student.REPORT, "Report", Icons.Filled.AddCircle),
    BottomTab(Routes.Student.SAVED, "Saved", Icons.Filled.Bookmark),
    BottomTab(Routes.Student.PROFILE, "Profile", Icons.Filled.Person),
)

/** Student navigation graph (AUTHZ-2): Home, Search, Report, Saved, Profile plus inner screens. */
@Composable
fun StudentMainScreen() {
    MainScaffold(tabs = studentTabs, startRoute = Routes.Student.HOME) { nav ->
        composable(Routes.Student.HOME) {
            HomeFeedScreen(
                onReportClick = { nav.navigate(Routes.reportDetail(it.id)) },
                onNewReport = { nav.navigateToTab(Routes.Student.REPORT) },
            )
        }
        composable(Routes.Student.SEARCH) {
            SearchScreen(title = "Search", onReportClick = { nav.navigate(Routes.reportDetail(it.id)) })
        }
        composable(Routes.Student.REPORT) {
            ReportFormScreen(
                // Open the new report; Back from there returns to Home.
                onSaved = { id -> nav.navigate(Routes.reportDetail(id)) { popUpTo(Routes.Student.HOME) } },
                onLeave = { nav.navigateToTab(Routes.Student.HOME) },
                showBackArrow = false,
            )
        }
        composable(Routes.Student.SAVED) {
            SavedItemsScreen(onItemClick = { id -> nav.navigate(Routes.reportDetail(id)) })
        }
        composable(Routes.Student.PROFILE) { entry ->
            val message by entry.messageState()
            ProfileScreen(
                onMyReports = { nav.navigate(Routes.MY_REPORTS) },
                onMyClaims = { nav.navigate(Routes.MY_CLAIMS) },
                onEditProfile = { nav.navigate(Routes.PROFILE_EDIT) },
                onChangePassword = { nav.navigate(Routes.CHANGE_PASSWORD) },
                message = message,
                onMessageShown = { entry.clearMessage() },
            )
        }
        composable(Routes.MY_REPORTS) {
            MyReportsScreen(
                onBack = { nav.popBackStack() },
                onReportClick = { nav.navigate(Routes.reportDetail(it.id)) },
            )
        }
        composable(Routes.MY_CLAIMS) {
            MyClaimsScreen(onBack = { nav.popBackStack() }, onClaimClick = { id -> nav.navigate(Routes.claimDetail(id)) })
        }
        reportScreens(nav)
        claimScreens(nav)
        profileEditScreens(nav)
    }
}
