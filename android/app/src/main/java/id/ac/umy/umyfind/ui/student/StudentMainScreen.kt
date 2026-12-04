package id.ac.umy.umyfind.ui.student

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.composable
import id.ac.umy.umyfind.navigation.Routes
import id.ac.umy.umyfind.ui.components.BottomTab
import id.ac.umy.umyfind.ui.components.ComingSoonView
import id.ac.umy.umyfind.ui.components.MainScaffold
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.ui.profile.ProfileScreen

private val studentTabs = listOf(
    BottomTab(Routes.Student.HOME, "Home", Icons.Filled.Home),
    BottomTab(Routes.Student.SEARCH, "Search", Icons.Filled.Search),
    BottomTab(Routes.Student.REPORT, "Report", Icons.Filled.AddCircle),
    BottomTab(Routes.Student.SAVED, "Saved", Icons.Filled.Bookmark),
    BottomTab(Routes.Student.PROFILE, "Profile", Icons.Filled.Person),
)

/** Student navigation graph (AUTHZ-2): Home, Search, Report, Saved, Profile. */
@Composable
fun StudentMainScreen() {
    MainScaffold(tabs = studentTabs, startRoute = Routes.Student.HOME) {
        composable(Routes.Student.HOME) { StudentHomeScreen() }
        composable(Routes.Student.SEARCH) {
            TabScaffold("Search") { ComingSoonView("Search and filter reports", phase = 2, modifier = Modifier.padding(it)) }
        }
        composable(Routes.Student.REPORT) {
            TabScaffold("Report an item") { ComingSoonView("Report a lost or found item", phase = 2, modifier = Modifier.padding(it)) }
        }
        composable(Routes.Student.SAVED) {
            TabScaffold("Saved items") { ComingSoonView("Saved items", phase = 2, modifier = Modifier.padding(it)) }
        }
        composable(Routes.Student.PROFILE) { ProfileScreen() }
    }
}
