package id.ac.umy.umyfind.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.ui.categories.CategoriesViewModel
import id.ac.umy.umyfind.ui.categories.CategoryCard
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.EmptyView
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.TabScaffold

/**
 * Admin Categories tab. Phase 1: list and search (CAT-2, CAT-5).
 * Create, edit and delete with the custom field editor are added in Phase 2.
 */
@Composable
fun AdminCategoriesScreen(viewModel: CategoriesViewModel = viewModel(factory = CategoriesViewModel.Factory)) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    TabScaffold(title = "Categories") { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            AppTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                label = "Search categories",
                leadingIcon = Icons.Filled.Search,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            when {
                state.isLoading && state.categories.isEmpty() -> LoadingView()
                state.errorMessage != null -> ErrorView(state.errorMessage!!, onRetry = viewModel::load)
                state.categories.isEmpty() -> EmptyView("No categories found", "Try a different name.")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            "${state.categories.size} categories",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(state.categories, key = { it.id }) { CategoryCard(it) }
                }
            }
        }
    }
}
