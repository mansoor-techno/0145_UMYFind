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

    /** Key used to pass a one-time message back to the Login screen. */
    const val KEY_LOGIN_MESSAGE = "login_message"
}
