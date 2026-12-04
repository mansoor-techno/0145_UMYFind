package id.ac.umy.umyfind.data.repository

import id.ac.umy.umyfind.data.model.Category
import id.ac.umy.umyfind.data.model.toCategory
import id.ac.umy.umyfind.data.remote.ApiService
import id.ac.umy.umyfind.data.remote.apiCall

/** Reads item categories from the API (SRS 3.5). Create, edit and delete come in Phase 2. */
class CategoryRepository(private val api: ApiService) {

    suspend fun getCategories(query: String? = null): Result<List<Category>> =
        apiCall { api.getCategories(query?.takeIf { it.isNotBlank() }) }
            .map { data -> data.categories.map { it.toCategory() } }
}
