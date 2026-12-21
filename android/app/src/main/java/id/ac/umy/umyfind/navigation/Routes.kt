package id.ac.umy.umyfind.navigation

/** All route names used by Navigation Compose (Guideline D.3). */
object Routes {
    const val SPLASH = "splash"

    // Auth graph
    const val AUTH_GRAPH = "auth"
    const val LOGIN = "auth/login"
    const val REGISTER = "auth/register"

    // Role graphs (AUTHZ-2)
    const val STUDENT_GRAPH = "student"
    const val STUDENT_MAIN = "student/main"
    const val ADMIN_GRAPH = "admin"
    const val ADMIN_MAIN = "admin/main"

    /** Bottom tabs inside the student screen. */
    object Student {
        const val HOME = "student/home"
        const val SEARCH = "student/search"
        const val REPORT = "student/report"
        const val SAVED = "student/saved"
        const val PROFILE = "student/profile"
    }

    /** Bottom tabs inside the admin screen. */
    object Admin {
        const val DASHBOARD = "admin/dashboard"
        const val REPORTS = "admin/reports"
        const val CLAIMS = "admin/claims"
        const val CATEGORIES = "admin/categories"
        const val USERS = "admin/users"
    }

    // Inner screens shared by the student and admin graphs (no bottom bar)
    const val REPORT_DETAIL = "report/{id}"
    const val REPORT_EDIT = "report/{id}/edit"
    const val MY_REPORTS = "my-reports"
    const val CATEGORY_FORM = "category/{id}"

    // Claims (SRS 3.4)
    const val CLAIM_NEW = "report/{reportId}/claim"
    const val CLAIM_DETAIL = "claim/{id}"
    const val CLAIM_EDIT = "claim/{id}/edit"
    const val MY_CLAIMS = "my-claims"

    fun reportDetail(id: Int) = "report/$id"
    fun reportEdit(id: Int) = "report/$id/edit"
    fun claimNew(reportId: Int) = "report/$reportId/claim"
    fun claimDetail(id: Int) = "claim/$id"
    fun claimEdit(id: Int) = "claim/$id/edit"

    /** 0 = new category */
    fun categoryForm(id: Int) = "category/$id"

    /** Key used to pass a one-time message back to the Login screen. */
    const val KEY_LOGIN_MESSAGE = "login_message"
}
