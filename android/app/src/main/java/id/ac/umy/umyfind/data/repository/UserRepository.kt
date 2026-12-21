package id.ac.umy.umyfind.data.repository

import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.model.Page
import id.ac.umy.umyfind.data.model.Student
import id.ac.umy.umyfind.data.model.User
import id.ac.umy.umyfind.data.model.toStudent
import id.ac.umy.umyfind.data.model.toUser
import id.ac.umy.umyfind.data.remote.ApiService
import id.ac.umy.umyfind.data.remote.apiCall
import id.ac.umy.umyfind.data.remote.dto.PasswordRequest
import id.ac.umy.umyfind.data.remote.dto.ProfileRequest
import id.ac.umy.umyfind.data.remote.dto.StudentRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Student accounts for the admin and the user's own profile (SRS 3.6). */
class UserRepository(
    private val api: ApiService,
    private val sessionStore: SessionStore,
) {
    private val _changes = MutableStateFlow(0)
    val changes: StateFlow<Int> = _changes.asStateFlow()

    private fun <T> Result<T>.notifyChange(): Result<T> = onSuccess { _changes.value += 1 }

    /** USR-1, USR-5. [active] null = all. */
    suspend fun getStudents(query: String, active: Boolean?, page: Int): Result<Page<Student>> =
        apiCall { api.getStudents(query.trim().ifBlank { null }, active, page) }
            .map { data -> Page(data.users.map { it.toStudent() }, data.page, data.hasMore) }

    suspend fun getStudent(id: Int): Result<Student> = apiCall { api.getStudent(id) }.map { it.user.toStudent() }

    /** USR-2 */
    suspend fun createStudent(fullName: String, nim: String, email: String, phone: String, password: String): Result<Student> =
        apiCall {
            api.createStudent(StudentRequest(fullName.trim(), nim.trim(), email.trim(), phone.trim().ifBlank { null }, password))
        }.map { it.user.toStudent() }.notifyChange()

    /** USR-3 */
    suspend fun updateStudent(id: Int, fullName: String, nim: String, email: String, phone: String, isActive: Boolean): Result<Student> =
        apiCall {
            api.updateStudent(
                id,
                StudentRequest(fullName.trim(), nim.trim(), email.trim(), phone.trim().ifBlank { null }, isActive = isActive),
            )
        }.map { it.user.toStudent() }.notifyChange()

    /** USR-4 */
    suspend fun deleteStudent(id: Int): Result<Unit> = apiCall { api.deleteStudent(id) }.map { }.notifyChange()

    /** USR-6: saves the new name and phone in the stored session too, so every screen shows them. */
    suspend fun updateProfile(fullName: String, phone: String): Result<User> =
        apiCall { api.updateProfile(ProfileRequest(fullName.trim(), phone.trim().ifBlank { null })) }.map { data ->
            val user = data.user.toUser()
            sessionStore.current()?.let { sessionStore.save(it.accessToken, it.refreshToken, user) }
            user
        }

    /** USR-6 */
    suspend fun changePassword(current: String, new: String): Result<Unit> =
        apiCall { api.changePassword(PasswordRequest(current, new)) }.map { }
}
