package id.ac.umy.umyfind.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import id.ac.umy.umyfind.data.model.Report
import id.ac.umy.umyfind.data.model.ReportStatus
import id.ac.umy.umyfind.data.model.ReportType
import id.ac.umy.umyfind.ui.theme.StatusClaimed
import id.ac.umy.umyfind.ui.theme.StatusClosed
import id.ac.umy.umyfind.ui.theme.StatusOpen
import id.ac.umy.umyfind.ui.theme.StatusReturned
import id.ac.umy.umyfind.util.Formatters

/** Coloured label for a report status (SRS 3.9 status table). */
@Composable
fun StatusChip(status: ReportStatus, modifier: Modifier = Modifier) {
    val color = when (status) {
        ReportStatus.OPEN -> StatusOpen
        ReportStatus.CLAIMED -> StatusClaimed
        ReportStatus.RETURNED -> StatusReturned
        ReportStatus.CLOSED -> StatusClosed
    }
    Pill(text = status.label, color = color, modifier = modifier)
}

/** "Lost" in red-ish, "Found" in green. */
@Composable
fun TypeBadge(type: ReportType, modifier: Modifier = Modifier) {
    val color = if (type == ReportType.LOST) MaterialTheme.colorScheme.error else StatusReturned
    Pill(text = type.label, color = color, modifier = modifier)
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    )
}

/** Report photo from the server, or the category icon when there is no photo. */
@Composable
fun ReportPhoto(
    photoUrl: String?,
    categoryIcon: String,
    modifier: Modifier = Modifier,
    iconSize: Dp = 32.dp,
) {
    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            categoryIcon(categoryIcon),
            contentDescription = null,
            modifier = Modifier.size(iconSize),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val url = Formatters.imageUrl(photoUrl)
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = "Photo of the item",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/** One report in a list (REP-6): photo, title, category, location, date and status. */
@Composable
fun ReportCard(
    report: Report,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    footer: String? = null,
) {
    Card(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(12.dp)) {
            ReportPhoto(
                photoUrl = report.photoUrl,
                categoryIcon = report.category.icon,
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(12.dp)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TypeBadge(report.type)
                    StatusChip(report.status)
                }
                Text(
                    report.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    report.category.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                IconText(Icons.Filled.Place, report.location)
                IconText(Icons.Filled.CalendarMonth, Formatters.date(report.eventDate))
                if (footer != null) {
                    Text(footer, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun IconText(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(4.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
