package id.ac.umy.umyfind.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.PasswordField
import id.ac.umy.umyfind.ui.components.PrimaryButton

/** USR-6: edit name and phone. */
@Composable
fun EditProfileScreen(
    onDone: (message: String) -> Unit,
    onBack: () -> Unit,
    viewModel: EditProfileViewModel = viewModel(factory = EditProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.saved) { if (state.saved) onDone("Profile updated") }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    DetailScaffold(title = "Edit profile", onBack = onBack, snackbarHostState = snackbar) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppTextField(
                value = state.fullName,
                onValueChange = viewModel::onNameChange,
                label = "Full name",
                leadingIcon = Icons.Filled.Person,
                error = state.errors["fullName"],
                enabled = !state.isSaving,
            )
            AppTextField(
                value = state.phone,
                onValueChange = viewModel::onPhoneChange,
                label = "Phone (optional)",
                leadingIcon = Icons.Filled.Phone,
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Done,
                onImeAction = viewModel::save,
                error = state.errors["phone"],
                enabled = !state.isSaving,
            )
            PrimaryButton("Save", onClick = viewModel::save, loading = state.isSaving)
        }
    }
}

/** USR-6: change password with the current one. */
@Composable
fun ChangePasswordScreen(
    onDone: (message: String) -> Unit,
    onBack: () -> Unit,
    viewModel: ChangePasswordViewModel = viewModel(factory = ChangePasswordViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(state.saved) { if (state.saved) onDone("Password changed") }
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    DetailScaffold(title = "Change password", onBack = onBack, snackbarHostState = snackbar) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PasswordField(
                value = state.current,
                onValueChange = viewModel::onCurrentChange,
                label = "Current password",
                error = state.errors["currentPassword"],
                imeAction = ImeAction.Next,
                enabled = !state.isSaving,
            )
            PasswordField(
                value = state.new,
                onValueChange = viewModel::onNewChange,
                label = "New password",
                error = state.errors["newPassword"],
                imeAction = ImeAction.Next,
                enabled = !state.isSaving,
            )
            PasswordField(
                value = state.confirm,
                onValueChange = viewModel::onConfirmChange,
                label = "Confirm new password",
                error = state.errors["confirm"],
                onImeAction = viewModel::save,
                enabled = !state.isSaving,
            )
            PrimaryButton("Change password", onClick = viewModel::save, loading = state.isSaving)
        }
    }
}
