package id.ac.umy.umyfind.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import id.ac.umy.umyfind.ui.profile.ChangePasswordScreen
import id.ac.umy.umyfind.ui.profile.EditProfileScreen

/** Edit profile and change password (USR-6), shared by the student and the admin graph. */
fun NavGraphBuilder.profileEditScreens(navController: NavHostController) {
    composable(Routes.PROFILE_EDIT) {
        EditProfileScreen(onDone = { navController.popWithMessage(it) }, onBack = { navController.popBackStack() })
    }
    composable(Routes.CHANGE_PASSWORD) {
        ChangePasswordScreen(onDone = { navController.popWithMessage(it) }, onBack = { navController.popBackStack() })
    }
}

/** Goes back and leaves a one-time message for the previous screen to show. */
fun NavHostController.popWithMessage(message: String) {
    previousBackStackEntry?.savedStateHandle?.set(Routes.KEY_MESSAGE, message)
    popBackStack()
}

/** The one-time message left by [popWithMessage], or null. */
@Composable
fun NavBackStackEntry.messageState(): State<String?> =
    savedStateHandle.getStateFlow<String?>(Routes.KEY_MESSAGE, null).collectAsStateWithLifecycle()

fun NavBackStackEntry.clearMessage() {
    savedStateHandle[Routes.KEY_MESSAGE] = null
}
