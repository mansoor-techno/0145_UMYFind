package id.ac.umy.umyfind.ui.claims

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
import id.ac.umy.umyfind.data.model.ClaimStatus
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.PagedList
import id.ac.umy.umyfind.ui.components.TabScaffold

/** CLM-4, CLM-7: the student's own claims, opened from Profile. */
@Composable
fun MyClaimsScreen(
    onBack: () -> Unit,
    onClaimClick: (Int) -> Unit,
    viewModel: ClaimListViewModel = viewModel(factory = ClaimListViewModel.StudentFactory),
) {
    DetailScaffold(title = "My claims", onBack = onBack) { padding ->
        ClaimListContent(
            viewModel = viewModel,
            searchLabel = "Search by report title",
            showClaimant = false,
            emptyMessage = "When you claim a found item with \"This is mine\", it appears here.",
            onClaimClick = onClaimClick,
            modifier = Modifier.padding(padding),
        )
    }
}

/** CLM-7, CLM-8: admin Claims tab, PENDING first. */
@Composable
fun AdminClaimsScreen(
    onClaimClick: (Int) -> Unit,
    viewModel: ClaimListViewModel = viewModel(factory = ClaimListViewModel.AdminFactory),
) {
    TabScaffold(title = "Review claims") { padding ->
        ClaimListContent(
            viewModel = viewModel,
            searchLabel = "Student name, NIM or report title",
            showClaimant = true,
            emptyMessage = "No claims match this filter.",
            onClaimClick = onClaimClick,
            modifier = Modifier.padding(padding),
        )
    }
}

@Composable
private fun ClaimListContent(
    viewModel: ClaimListViewModel,
    searchLabel: String,
    showClaimant: Boolean,
    emptyMessage: String,
    onClaimClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.list.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val status by viewModel.status.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize()) {
        AppTextField(
            value = query,
            onValueChange = viewModel::onQueryChange,
            label = searchLabel,
            leadingIcon = Icons.Filled.Search,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            (listOf<ClaimStatus?>(null) + ClaimStatus.entries).forEach { option ->
                FilterChip(
                    selected = status == option,
                    onClick = { viewModel.selectStatus(option) },
                    label = { Text(option?.label ?: "All") },
                )
            }
        }
        PagedList(
            state = state,
            key = { it.id },
            onRetry = viewModel::reload,
            onRefresh = viewModel::refresh,
            onLoadMore = viewModel::loadMore,
            emptyTitle = "No claims here",
            emptyMessage = emptyMessage,
        ) { claim ->
            ClaimCard(claim = claim, showClaimant = showClaimant, onClick = { onClaimClick(claim.id) })
        }
    }
}
