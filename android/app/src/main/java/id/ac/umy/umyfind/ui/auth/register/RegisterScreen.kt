package id.ac.umy.umyfind.ui.auth.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.ui.components.AppTextField
import id.ac.umy.umyfind.ui.components.PasswordField
import id.ac.umy.umyfind.ui.components.PrimaryButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = RegisterViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val enabled = !state.isLoading

    LaunchedEffect(state.registered) {
        if (state.registered) onRegistered()
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.errorShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create account") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "Register with your UMY student details.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))

            AppTextField(
                value = state.value(RegisterField.FULL_NAME),
                onValueChange = { viewModel.onChange(RegisterField.FULL_NAME, it) },
                label = "Full name",
                error = state.error(RegisterField.FULL_NAME),
                leadingIcon = Icons.Filled.Person,
                enabled = enabled,
            )
            AppTextField(
                value = state.value(RegisterField.NIM),
                onValueChange = { viewModel.onChange(RegisterField.NIM, it) },
                label = "NIM",
                error = state.error(RegisterField.NIM),
                leadingIcon = Icons.Filled.Badge,
                keyboardType = KeyboardType.Number,
                enabled = enabled,
            )
            AppTextField(
                value = state.value(RegisterField.EMAIL),
                onValueChange = { viewModel.onChange(RegisterField.EMAIL, it) },
                label = "Email",
                error = state.error(RegisterField.EMAIL),
                leadingIcon = Icons.Filled.Email,
                keyboardType = KeyboardType.Email,
                enabled = enabled,
            )
            AppTextField(
                value = state.value(RegisterField.PHONE),
                onValueChange = { viewModel.onChange(RegisterField.PHONE, it) },
                label = "Phone number (optional)",
                error = state.error(RegisterField.PHONE),
                leadingIcon = Icons.Filled.Phone,
                keyboardType = KeyboardType.Phone,
                enabled = enabled,
            )
            PasswordField(
                value = state.value(RegisterField.PASSWORD),
                onValueChange = { viewModel.onChange(RegisterField.PASSWORD, it) },
                label = "Password",
                error = state.error(RegisterField.PASSWORD),
                imeAction = ImeAction.Next,
                enabled = enabled,
            )
            PasswordField(
                value = state.value(RegisterField.CONFIRM_PASSWORD),
                onValueChange = { viewModel.onChange(RegisterField.CONFIRM_PASSWORD, it) },
                label = "Confirm password",
                error = state.error(RegisterField.CONFIRM_PASSWORD),
                imeAction = ImeAction.Done,
                onImeAction = {
                    focusManager.clearFocus()
                    viewModel.register()
                },
                enabled = enabled,
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = "Register",
                onClick = {
                    focusManager.clearFocus()
                    viewModel.register()
                },
                loading = state.isLoading,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
