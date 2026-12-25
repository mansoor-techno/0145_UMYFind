package id.ac.umy.umyfind.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.ui.components.EmptyView
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.ReportCard

/**
 * A list of reports with loading, error, empty and "load more" states
 * (SRS 3: every list has them). Pull down to refresh (SRS 4.1).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportList(
    state: ReportListState,
    onReportClick: (Report) -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    emptyTitle: String,
    emptyMessage: String,
    modifier: Modifier = Modifier,
    cardFooter: (Report) -> String? = { null },
    header: LazyListScope.() -> Unit = {},
) {
    when {
        state.isLoading && state.reports.isEmpty() -> LoadingView(modifier)
        state.errorMessage != null && state.reports.isEmpty() ->
            ErrorView(state.errorMessage, onRetry = onRetry, modifier = modifier)
        else -> PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = modifier.fillMaxSize(),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // Extra space at the bottom so the "Report item" button never covers the last card.
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                header()
                if (state.reports.isEmpty()) {
                    item { EmptyView(emptyTitle, emptyMessage, Modifier.padding(top = 32.dp)) }
                }
                items(state.reports, key = { it.id }) { report ->
                    ReportCard(report = report, onClick = { onReportClick(report) }, footer = cardFooter(report))
                }
                // REP-6: 20 reports per page with a "Load more" button
                if (state.hasMore) {
                    item(key = "load-more") {
                        Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                            if (state.isLoadingMore) {
                                CircularProgressIndicator()
                            } else {
                                OutlinedButton(onClick = onLoadMore) { Text("Load more") }
                            }
                        }
                    }
                }
            }
        }
    }
}
