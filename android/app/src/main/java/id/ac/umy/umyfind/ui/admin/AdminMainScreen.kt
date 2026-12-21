package id.ac.umy.umyfind.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.composable
import id.ac.umy.umyfind.navigation.Routes
import id.ac.umy.umyfind.navigation.claimScreens
import id.ac.umy.umyfind.navigation.reportScreens
import id.ac.umy.umyfind.ui.claims.AdminClaimsScreen
import id.ac.umy.umyfind.ui.components.BottomTab
import id.ac.umy.umyfind.ui.components.ComingSoonView
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.MainScaffold
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.ui.profile.ProfileViewModel
import id.ac.umy.umyfind.ui.reports.SearchScreen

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
        composable(Routes.Admin.DASHBOARD) { AdminDashboardScreen() }
        // DSH-3: search, filter, edit and delete any report (CLOSED ones included)
        composable(Routes.Admin.REPORTS) {
            SearchScreen(title = "Manage reports", onReportClick = { nav.navigate(Routes.reportDetail(it.id)) })
        }
        composable(Routes.Admin.CLAIMS) {
            AdminClaimsScreen(onClaimClick = { id -> nav.navigate(Routes.claimDetail(id)) })
        }
        composable(Routes.Admin.CATEGORIES) {
            AdminCategoriesScreen(
                onAdd = { nav.navigate(Routes.categoryForm(0)) },
                onEdit = { id -> nav.navigate(Routes.categoryForm(id)) },
            )
        }
        composable(Routes.Admin.USERS) {
            TabScaffold("Manage users") {
                ComingSoonView("Manage students", phase = 3, modifier = Modifier.padding(it))
            }
        }
        composable(Routes.CATEGORY_FORM) { CategoryFormScreen(onDone = { nav.popBackStack() }) }
        reportScreens(nav)
        claimScreens(nav)
    }
}

@Composable
private fun AdminDashboardScreen(viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory)) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }

    TabScaffold(
        title = "Dashboard",
        actions = {
            IconButton(onClick = { confirmLogout = true }) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Log out")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Welcome, ${user?.fullName.orEmpty()}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        "You are logged in as Admin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    )
                }
            }
            ComingSoonView("Statistics (DSH-1, DSH-2)", phase = 3)
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = "Log out?",
            message = "You will need to log in again to manage UMYFind.",
            confirmLabel = "Log out",
            onConfirm = {
                confirmLogout = false
                viewModel.logout()
            },
            onDismiss = { confirmLogout = false },
        )
    }
}
