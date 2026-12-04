package id.ac.umy.umyfind.ui.student

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import id.ac.umy.umyfind.ui.components.EmptyView
import id.ac.umy.umyfind.ui.components.ErrorView
import id.ac.umy.umyfind.ui.components.LoadingView
import id.ac.umy.umyfind.ui.components.TabScaffold
import id.ac.umy.umyfind.ui.profile.ProfileViewModel

/**
 * Student Home. Phase 1 shows a greeting and the item categories loaded from the API.
 * The lost and found feed (REP-6) replaces the category list in Phase 2.
 */
@Composable
fun StudentHomeScreen(
    profileViewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
    categoriesViewModel: CategoriesViewModel = viewModel(factory = CategoriesViewModel.Factory),
) {
    val user by profileViewModel.user.collectAsStateWithLifecycle()
    val state by categoriesViewModel.uiState.collectAsStateWithLifecycle()

    TabScaffold(title = "UMYFind") { padding ->
        when {
            state.isLoading && state.categories.isEmpty() -> LoadingView(Modifier.padding(padding))
            state.errorMessage != null && state.categories.isEmpty() ->
                ErrorView(state.errorMessage!!, onRetry = categoriesViewModel::load, modifier = Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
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
                item {
                    Text("Item categories", style = MaterialTheme.typography.titleMedium)
                }
                if (state.categories.isEmpty()) {
                    item { EmptyView("No categories yet", "An admin needs to add categories first.") }
                }
                items(state.categories, key = { it.id }) { category ->
                    CategoryCard(category)
                }
            }
        }
    }
}
