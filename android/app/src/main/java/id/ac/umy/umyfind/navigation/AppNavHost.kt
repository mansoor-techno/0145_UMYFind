package id.ac.umy.umyfind.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import id.ac.umy.umyfind.data.local.SessionStore
import id.ac.umy.umyfind.data.model.Role
import id.ac.umy.umyfind.ui.admin.AdminMainScreen
import id.ac.umy.umyfind.ui.auth.login.LoginScreen
import id.ac.umy.umyfind.ui.auth.register.RegisterScreen
import id.ac.umy.umyfind.ui.splash.SplashDestination
import id.ac.umy.umyfind.ui.splash.SplashScreen
import id.ac.umy.umyfind.ui.student.StudentMainScreen

/**
 * The app's navigation map (Guideline D.3):
 *
 *   splash -> auth graph (login, register)
 *          -> student graph (bottom tabs)   for role STUDENT
 *          -> admin graph (bottom tabs)     for role ADMIN
 */
@Composable
fun AppNavHost(sessionStore: SessionStore, navController: NavHostController = rememberNavController()) {

    // When the session disappears (logout, or the refresh token expired - AUTH-7),
    // leave the student/admin screens and go back to Login.
    // Only values read from storage count: after a theme change the screen is rebuilt,
    // and "not loaded yet" must not look like a logout.
    LaunchedEffect(navController) {
        sessionStore.session.collect { session ->
            val graph = navController.currentBackStackEntry?.destination?.parent?.route
            if (session == null && (graph == Routes.STUDENT_GRAPH || graph == Routes.ADMIN_GRAPH)) {
                navController.goToLogin()
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(onNavigate = { destination ->
                val route = when (destination) {
                    SplashDestination.STUDENT_HOME -> Routes.STUDENT_GRAPH
                    SplashDestination.ADMIN_HOME -> Routes.ADMIN_GRAPH
                    else -> Routes.AUTH_GRAPH
                }
                navController.navigate(route) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }

        navigation(startDestination = Routes.LOGIN, route = Routes.AUTH_GRAPH) {
            composable(Routes.LOGIN) { entry ->
                val message by entry.savedStateHandle
                    .getStateFlow<String?>(Routes.KEY_LOGIN_MESSAGE, null)
                    .collectAsStateWithLifecycle()
                LoginScreen(
                    onLoggedIn = { role ->
                        val graph = if (role == Role.ADMIN) Routes.ADMIN_GRAPH else Routes.STUDENT_GRAPH
                        navController.navigate(graph) { popUpTo(Routes.AUTH_GRAPH) { inclusive = true } }
                    },
                    onRegisterClick = { navController.navigate(Routes.REGISTER) },
                    infoMessage = message,
                    onInfoMessageShown = { entry.savedStateHandle[Routes.KEY_LOGIN_MESSAGE] = null },
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    onBack = { navController.popBackStack() },
                    onRegistered = {
                        navController.previousBackStackEntry?.savedStateHandle
                            ?.set(Routes.KEY_LOGIN_MESSAGE, "Registration successful. Please log in.")
                        navController.popBackStack()
                    },
                )
            }
        }

        navigation(startDestination = Routes.STUDENT_MAIN, route = Routes.STUDENT_GRAPH) {
            composable(Routes.STUDENT_MAIN) { StudentMainScreen() }
        }

        navigation(startDestination = Routes.ADMIN_MAIN, route = Routes.ADMIN_GRAPH) {
            composable(Routes.ADMIN_MAIN) { AdminMainScreen() }
        }
    }
}

private fun NavHostController.goToLogin() {
    navigate(Routes.AUTH_GRAPH) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
