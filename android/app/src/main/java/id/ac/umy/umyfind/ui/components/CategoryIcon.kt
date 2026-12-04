package id.ac.umy.umyfind.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.ui.graphics.vector.ImageVector

/** Maps a category's icon key from the API (CAT-1) to a Material icon. */
fun categoryIcon(key: String): ImageVector = when (key) {
    "electronics" -> Icons.Filled.Devices
    "wallet" -> Icons.Filled.AccountBalanceWallet
    "key" -> Icons.Filled.VpnKey
    "bag" -> Icons.Filled.ShoppingBag
    "book" -> Icons.Filled.Book
    "clothing" -> Icons.Filled.Checkroom
    "document" -> Icons.Filled.Description
    else -> Icons.Filled.Category
}
