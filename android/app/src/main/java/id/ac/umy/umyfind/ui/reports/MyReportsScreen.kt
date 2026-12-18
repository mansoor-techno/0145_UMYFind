package id.ac.umy.umyfind.ui.reports

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportStatus
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.DetailScaffold

/** REP-11: the student's own reports, to track their status and claims. */
@Composable
fun MyReportsScreen(
    onBack: () -> Unit,
    onReportClick: (Report) -> Unit,
    viewModel: MyReportsViewModel = viewModel(factory = MyReportsViewModel.Factory),
) {
    val state by viewModel.list.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    DetailScaffold(title = "My reports", onBack = onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            AppTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                label = "Search my reports",
                leadingIcon = Icons.Filled.Search,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                (listOf<ReportStatus?>(null) + ReportStatus.entries).forEach { option ->
                    FilterChip(
                        selected = status == option,
                        onClick = { viewModel.selectStatus(option) },
                        label = { Text(option?.label ?: "All") },
                    )
                }
            }
            ReportList(
                state = state,
                onReportClick = onReportClick,
                onRetry = viewModel::reload,
                onRefresh = viewModel::refresh,
                onLoadMore = viewModel::loadMore,
                emptyTitle = "No reports here",
                emptyMessage = "Reports you post appear here so you can follow their status.",
                cardFooter = { report ->
                    when (report.claimCount) {
                        0 -> null
                        1 -> "1 ownership claim"
                        else -> "${report.claimCount} ownership claims"
                    }
                },
            )
        }
    }
}
