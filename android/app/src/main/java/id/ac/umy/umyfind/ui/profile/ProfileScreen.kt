package id.ac.umy.umyfind.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.umy.umyfind.data.model.Role
import id.ac.umy.umyfind.ui.components.ConfirmDialog
import id.ac.umy.umyfind.ui.components.DetailScaffold
import id.ac.umy.umyfind.ui.components.TabScaffold

@Composable
fun ProfileScreen(
    onMyReports: (() -> Unit)? = null,
    onMyClaims: (() -> Unit)? = null,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    /** Set when opened as an inner screen (admin), so a back arrow is shown. */
    onBack: (() -> Unit)? = null,
    /** A one-time message, for example "Profile updated" after editing. */
    message: String? = null,
    onMessageShown: () -> Unit = {},
    viewModel: ProfileViewModel = viewModel(factory = ProfileViewModel.Factory),
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            onMessageShown()
        }
    }

    val content: @Composable (PaddingValues) -> Unit = { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val name = user?.fullName.orEmpty()
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    initials(name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Text(name, style = MaterialTheme.typography.titleLarge)
            Text(
                if (user?.role == Role.ADMIN) "Admin" else "Student",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    user?.nim?.let { InfoRow(Icons.Filled.Badge, "NIM", it) }
                    InfoRow(Icons.Filled.Email, "Email", user?.email.orEmpty())
                    InfoRow(Icons.Filled.Phone, "Phone", user?.phone ?: "Not set")
                }
            }
            if (onMyReports != null) {
                Button(onClick = onMyReports, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Inventory2, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("My reports")
                }
            }
            if (onMyClaims != null) {
                OutlinedButton(onClick = onMyClaims, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.TaskAlt, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text("My claims")
                }
            }
            // USR-6
            OutlinedButton(onClick = onEditProfile, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Edit profile")
            }
            OutlinedButton(onClick = onChangePassword, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Key, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Change password")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text("Log out")
            }
        }
    }
    if (onBack != null) {
        DetailScaffold(title = "Profile", onBack = onBack, snackbarHostState = snackbar, content = content)
    } else {
        TabScaffold(title = "Profile", snackbarHostState = snackbar, content = content)
    }

    if (confirmLogout) {
        ConfirmDialog(
            title = "Log out?",
            message = "You will need to log in again to use UMYFind.",
            confirmLabel = "Log out",
            onConfirm = {
                confirmLogout = false
                viewModel.logout()
            },
            onDismiss = { confirmLogout = false },
        )
    }
}

@Composable
private fun InfoRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun initials(name: String): String =
    name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
