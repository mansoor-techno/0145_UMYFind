package id.ac.umy.umyfind.ui.reports

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.data.model.Category
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportFilters
import id.ac.umy.umyfind.data.model.ReportStatus
import id.ac.umy.umyfind.data.model.ReportType
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.DateField
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.ui.components.categoryIcon

/**
 * Search and filter reports (REP-10). Used by students (Search tab) and by
 * admins (Reports tab, DSH-3), with a different title. Only admins can filter CLOSED
 * reports ([showClosed]) and get a button to add a report ([onNewReport]).
 */
@Composable
fun SearchScreen(
    title: String,
    onReportClick: (Report) -> Unit,
    showClosed: Boolean = false,
    onNewReport: (() -> Unit)? = null,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory),
) {
    val state by viewModel.list.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var showFilters by rememberSaveable { mutableStateOf(false) }

    TabScaffold(
        title = title,
        actions = {
            IconButton(onClick = { showFilters = true }) {
                BadgedBox(badge = {
                    if (filters.activeCount > 0) Badge { Text(filters.activeCount.toString()) }
                }) {
                    Icon(Icons.Filled.FilterList, contentDescription = "Filters")
                }
            }
        },
        floatingActionButton = {
            if (onNewReport != null) {
                ExtendedFloatingActionButton(
                    onClick = onNewReport,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Report item") },
                )
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            AppTextField(
                value = filters.query,
                onValueChange = viewModel::onQueryChange,
                label = "Search title, description or location",
                leadingIcon = Icons.Filled.Search,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            ReportList(
                state = state,
                onReportClick = onReportClick,
                onRetry = viewModel::reload,
                onRefresh = viewModel::refresh,
                onLoadMore = viewModel::loadMore,
                emptyTitle = "No matching reports",
                emptyMessage = "Try other words or clear the filters.",
            )
        }
    }

    if (showFilters) {
        FilterSheet(
            current = filters,
            categories = categories,
            statuses = ReportStatus.entries.filter { showClosed || it != ReportStatus.CLOSED },
            onApply = {
                viewModel.applyFilters(it)
                showFilters = false
            },
            onClear = {
                viewModel.clearFilters()
                showFilters = false
            },
            onDismiss = { showFilters = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterSheet(
    current: ReportFilters,
    categories: List<Category>,
    statuses: List<ReportStatus>,
    onApply: (ReportFilters) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember { mutableStateOf(current) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Filters", style = MaterialTheme.typography.titleLarge)

            Text("Type", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf<ReportType?>(null, ReportType.LOST, ReportType.FOUND).forEach { type ->
                    FilterChip(
                        selected = draft.type == type,
                        onClick = { draft = draft.copy(type = type) },
                        label = { Text(type?.label ?: "Any") },
                    )
                }
            }

            Text("Status", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf<ReportStatus?>(null) + statuses).forEach { status ->
                    FilterChip(
                        selected = draft.status == status,
                        onClick = { draft = draft.copy(status = status) },
                        label = { Text(status?.label ?: "Any") },
                    )
                }
            }

            // SRS 3.5.2: students see the categories as filter chips
            Text("Category", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = draft.categoryId == null,
                    onClick = { draft = draft.copy(categoryId = null) },
                    label = { Text("Any") },
                )
                categories.forEach { category ->
                    FilterChip(
                        selected = draft.categoryId == category.id,
                        onClick = { draft = draft.copy(categoryId = category.id) },
                        label = { Text(category.name) },
                        leadingIcon = { Icon(categoryIcon(category.icon), contentDescription = null) },
                    )
                }
            }

            Text("Date lost or found", style = MaterialTheme.typography.labelLarge)
            DateField(
                isoDate = draft.fromDate.orEmpty(),
                onDateChange = { draft = draft.copy(fromDate = it) },
                label = "From",
            )
            DateField(
                isoDate = draft.toDate.orEmpty(),
                onDateChange = { draft = draft.copy(toDate = it) },
                label = "To",
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f)) { Text("Clear all") }
                Button(onClick = { onApply(draft) }, modifier = Modifier.weight(1f)) { Text("Apply") }
            }
        }
    }
}
