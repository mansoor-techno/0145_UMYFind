package id.ac.umy.umyfind.ui.claims

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.umy.umyfind.data.model.Claim
import id.ac.umy.umyfind.data.model.ClaimStatus
import id.ac.umy.umyfind.ui.components.IconText
import id.ac.umy.umyfind.ui.components.Pill
import id.ac.umy.umyfind.ui.components.ReportPhoto
import id.ac.umy.umyfind.ui.theme.StatusClaimed
import id.ac.umy.umyfind.ui.theme.StatusReturned

/** Coloured label for a claim status (SRS 3.9 claim status table). */
@Composable
fun ClaimStatusChip(status: ClaimStatus, modifier: Modifier = Modifier) {
    val color = when (status) {
        ClaimStatus.PENDING -> StatusClaimed
        ClaimStatus.APPROVED -> StatusReturned
        ClaimStatus.REJECTED -> MaterialTheme.colorScheme.error
    }
    Pill(text = status.label, color = color, modifier = modifier)
}

/** CLM-4: one claim in a list with the report title, photo, status chip and date. */
@Composable
fun ClaimCard(claim: Claim, showClaimant: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp)) {
            ReportPhoto(
                photoUrl = claim.reportPhotoUrl,
                categoryIcon = "other",
                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                ClaimStatusChip(claim.status)
                Text(claim.reportTitle, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (showClaimant) {
                    IconText(Icons.Filled.Badge, "${claim.claimantName} · ${claim.claimantNim.orEmpty()}")
                }
                IconText(Icons.Filled.Schedule, "Submitted ${id.ac.umy.umyfind.util.Formatters.date(claim.createdAt)}")
            }
        }
    }
}
