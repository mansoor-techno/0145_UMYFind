package id.ac.umy.umyfind.data.remote

import id.ac.umy.umyfind.data.remote.dto.ApiResponse
import id.ac.umy.umyfind.data.remote.dto.AuthData
import id.ac.umy.umyfind.data.remote.dto.CategoriesData
import id.ac.umy.umyfind.data.remote.dto.CategoryData
import id.ac.umy.umyfind.data.remote.dto.CategoryRequest
import id.ac.umy.umyfind.data.remote.dto.EmptyResponse
import id.ac.umy.umyfind.data.remote.dto.LoginRequest
import id.ac.umy.umyfind.data.remote.dto.RefreshRequest
import id.ac.umy.umyfind.data.remote.dto.RegisterRequest
import id.ac.umy.umyfind.data.remote.dto.ReportData
import id.ac.umy.umyfind.data.remote.dto.ReportsPageData
import id.ac.umy.umyfind.data.remote.dto.UserData
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
import retrofit2.http.Path
import retrofit2.http.Query

// Retrofit description of the REST endpoints (SRS 4.4).
interface ApiService {

    // ---------- Auth (SRS 3.1) ----------

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserData>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>

    // Blocking call on purpose: it is used inside the OkHttp Authenticator.
    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<ApiResponse<AuthData>>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<EmptyResponse>

    @GET("auth/me")
    suspend fun me(): Response<ApiResponse<UserData>>

    // ---------- Categories (SRS 3.5) ----------

    @GET("categories")
    suspend fun getCategories(@Query("q") query: String? = null): Response<ApiResponse<CategoriesData>>

    @POST("categories")
    suspend fun createCategory(@Body body: CategoryRequest): Response<ApiResponse<CategoryData>>

    @PUT("categories/{id}")
    suspend fun updateCategory(@Path("id") id: Int, @Body body: CategoryRequest): Response<ApiResponse<CategoryData>>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Int): Response<EmptyResponse>

    // ---------- Item reports (SRS 3.3) ----------

    @GET("reports")
    suspend fun getReports(
        @Query("q") query: String?,
        @Query("type") type: String?,
        @Query("categoryId") categoryId: Int?,
        @Query("status") status: String?,
        @Query("from") from: String?,
        @Query("to") to: String?,
        @Query("page") page: Int,
    ): Response<ApiResponse<ReportsPageData>>

    @GET("reports/mine")
    suspend fun getMyReports(
        @Query("q") query: String?,
        @Query("status") status: String?,
        @Query("page") page: Int,
    ): Response<ApiResponse<ReportsPageData>>

    @GET("reports/{id}")
    suspend fun getReport(@Path("id") id: Int): Response<ApiResponse<ReportData>>

    /** Text fields go in [fields]; the photo is optional (null = no photo / keep the old one). */
    @Multipart
    @POST("reports")
    suspend fun createReport(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part?,
    ): Response<ApiResponse<ReportData>>

    @Multipart
    @PUT("reports/{id}")
    suspend fun updateReport(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part?,
    ): Response<ApiResponse<ReportData>>

    @DELETE("reports/{id}")
    suspend fun deleteReport(@Path("id") id: Int): Response<EmptyResponse>
}
