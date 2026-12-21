package id.ac.umy.umyfind.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.data.model.DashboardStats
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.ReportCard
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.ui.profile.ProfileViewModel
import id.ac.umy.umyfind.ui.theme.StatusClaimed
import id.ac.umy.umyfind.ui.theme.StatusOpen
import id.ac.umy.umyfind.ui.theme.StatusReturned

/** DSH-1, DSH-2: the admin's first screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onPendingClaims: () -> Unit,
    onReportClick: (Report) -> Unit,
    onProfile: () -> Unit,
    viewModel: AdminDashboardViewModel = viewModel(factory = AdminDashboardViewModel.Factory),
    profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val user by profileViewModel.user.collectAsStateWithLifecycle()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }

    TabScaffold(
        title = "Dashboard",
        actions = {
            IconButton(onClick = onProfile) { Icon(Icons.Filled.AccountCircle, contentDescription = "Profile") }
            IconButton(onClick = { confirmLogout = true }) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Log out")
            }
        },
    ) { padding ->
        val stats = state.stats
        when {
            state.isLoading && stats == null -> LoadingView(Modifier.padding(padding))
            stats == null -> ErrorView(state.errorMessage ?: "Could not load the dashboard", viewModel::load, Modifier.padding(padding))
            else -> PullToRefreshBox(
                isRefreshing = state.isLoading,
                onRefresh = viewModel::load,
                modifier = Modifier.fillMaxSize().padding(padding),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            Column(Modifier.padding(20.dp)) {
                                Text(
                                    "Welcome, ${user?.fullName.orEmpty()}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Text(
                                    "Here is what is happening on UMYFind.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                    item { StatsGrid(stats) }
                    item {
                        Button(onClick = onPendingClaims, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.TaskAlt, contentDescription = null)
                            Spacer(Modifier.size(8.dp))
                            Text("Review pending claims (${stats.pendingClaims})")
                        }
                    }
                    item { Text("Newest reports", style = MaterialTheme.typography.titleMedium) }
                    if (stats.newestReports.isEmpty()) {
                        item { Text("No reports yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                    items(stats.newestReports, key = { it.id }) { report ->
                        ReportCard(report = report, onClick = { onReportClick(report) })
                    }
                }
            }
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = "Log out?",
            message = "You will need to log in again to manage UMYFind.",
            confirmLabel = "Log out",
            onConfirm = {
                confirmLogout = false
                profileViewModel.logout()
            },
            onDismiss = { confirmLogout = false },
        )
    }
}

/** DSH-1: the six counters, two per row. */
@Composable
private fun StatsGrid(stats: DashboardStats) {
    val tiles = listOf(
        Triple("Total reports", stats.totalReports, MaterialTheme.colorScheme.primary),
        Triple("Open lost", stats.openLost, MaterialTheme.colorScheme.error),
        Triple("Open found", stats.openFound, StatusOpen),
        Triple("Pending claims", stats.pendingClaims, StatusClaimed),
        Triple("Returned this month", stats.returnedThisMonth, StatusReturned),
        Triple("Students", stats.totalStudents, MaterialTheme.colorScheme.secondary),
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tiles.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (label, value, color) -> StatTile(label, value, color, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: Int, color: Color, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium, color = color)
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
