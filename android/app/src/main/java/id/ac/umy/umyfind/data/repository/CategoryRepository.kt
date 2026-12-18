package id.ac.umy.umyfind.data.repository

import id.ac.umy.umyfind.data.model.Category
import id.ac.umy.umyfind.data.model.CustomField
import id.ac.umy.umyfind.data.model.toCategory
import id.ac.umy.umyfind.data.remote.ApiService
import id.ac.umy.umyfind.data.remote.apiCall
import id.ac.umy.umyfind.data.remote.dto.CategoryRequest
import id.ac.umy.umyfind.data.remote.dto.CustomFieldRequest

/** Item categories (SRS 3.5). Reading is for everyone, changes are admin only. */
class CategoryRepository(private val api: ApiService) {

    suspend fun getCategories(query: String? = null): Result<List<Category>> =
        apiCall { api.getCategories(query?.takeIf { it.isNotBlank() }) }
            .map { data -> data.categories.map { it.toCategory() } }

    /** CAT-1 */
    suspend fun createCategory(name: String, icon: String, fields: List<CustomField>): Result<Category> =
        apiCall { api.createCategory(request(name, icon, fields)) }.map { it.category.toCategory() }

    /** CAT-3 */
    suspend fun updateCategory(id: Int, name: String, icon: String, fields: List<CustomField>): Result<Category> =
        apiCall { api.updateCategory(id, request(name, icon, fields)) }.map { it.category.toCategory() }

    /** CAT-4: the server refuses (409) when reports still use the category. */
    suspend fun deleteCategory(id: Int): Result<Unit> =
        apiCall { api.deleteCategory(id) }.map { }

    private fun request(name: String, icon: String, fields: List<CustomField>) = CategoryRequest(
        name = name.trim(),
        icon = icon,
        customFields = fields.map {
            CustomFieldRequest(label = it.label.trim(), type = if (it.isNumber) "number" else "text", required = it.required)
        },
    )
}
