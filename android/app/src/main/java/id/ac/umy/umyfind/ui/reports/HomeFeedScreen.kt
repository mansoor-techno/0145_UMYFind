package id.ac.umy.umyfind.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportType
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.ui.profile.ProfileViewModel

/** Student Home (REP-6): All / Lost / Found tabs and a "+" button to report (SRS 3.3.2 step 1). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    onReportClick: (Report) -> Unit,
    onNewReport: () -> Unit,
    viewModel: HomeFeedViewModel = viewModel(factory = HomeFeedViewModel.Factory),
    profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val state by viewModel.list.collectAsStateWithLifecycle()
    val type by viewModel.type.collectAsStateWithLifecycle()
    val user by profileViewModel.user.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val tabs = listOf<ReportType?>(null, ReportType.LOST, ReportType.FOUND)

    // An error on an empty list shows the full error view; otherwise a snackbar.
    LaunchedEffect(state.errorMessage) {
        val message = state.errorMessage
        if (message != null && state.reports.isNotEmpty()) {
            snackbar.showSnackbar(message)
            viewModel.errorShown()
        }
    }

    TabScaffold(
        title = "UMYFind",
        snackbarHostState = snackbar,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewReport,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Report item") },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            PrimaryTabRow(selectedTabIndex = tabs.indexOf(type)) {
                tabs.forEach { tab ->
                    Tab(
                        selected = tab == type,
                        onClick = { viewModel.selectType(tab) },
                        text = { Text(tab?.label ?: "All") },
                    )
                }
            }
            ReportList(
                state = state,
                onReportClick = onReportClick,
                onRetry = viewModel::reload,
                onRefresh = viewModel::refresh,
                onLoadMore = viewModel::loadMore,
                emptyTitle = "No reports yet",
                emptyMessage = "Lost or found something? Tap \"Report item\" to post it.",
                header = {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "Hi, ${user?.fullName?.substringBefore(" ").orEmpty()}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Text(
                                    "Lost something on campus, or found something that isn't yours? UMYFind helps it get home.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                },
            )
        }
    }
}
