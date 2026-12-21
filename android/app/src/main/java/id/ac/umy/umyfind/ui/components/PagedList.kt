package id.ac.umy.umyfind.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import id.ac.umy.umyfind.ui.common.PagedState

/** A LazyColumn with loading, error, empty, pull-to-refresh and "Load more" (PERF-4). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> PagedList(
    state: PagedState<T>,
    key: (T) -> Any,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onLoadMore: () -> Unit,
    emptyTitle: String,
    emptyMessage: String,
    modifier: Modifier = Modifier,
    itemContent: @Composable (T) -> Unit,
) {
    when {
        state.isLoading && state.items.isEmpty() -> LoadingView(modifier)
        state.errorMessage != null && state.items.isEmpty() -> ErrorView(state.errorMessage, onRetry, modifier)
        else -> PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.items.isEmpty()) {
                    item { EmptyView(emptyTitle, emptyMessage, Modifier.padding(top = 32.dp)) }
                }
                items(state.items, key = key) { itemContent(it) }
                if (state.hasMore) {
                    item(key = "load-more") {
                        Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                            if (state.isLoadingMore) CircularProgressIndicator()
                            else OutlinedButton(onClick = onLoadMore) { Text("Load more") }
                        }
                    }
                }
            }
        }
    }
}
