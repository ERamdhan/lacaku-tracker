package com.lacaku.tracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.lacaku.tracker.data.MediaCategory
import com.lacaku.tracker.data.MediaStatus
import com.lacaku.tracker.ui.theme.StatusCompletedBg
import com.lacaku.tracker.ui.theme.StatusCompletedFg
import com.lacaku.tracker.ui.theme.StatusDroppedBg
import com.lacaku.tracker.ui.theme.StatusDroppedFg
import com.lacaku.tracker.ui.theme.StatusOnHoldBg
import com.lacaku.tracker.ui.theme.StatusOnHoldFg
import com.lacaku.tracker.ui.theme.StatusOngoingBg
import com.lacaku.tracker.ui.theme.StatusOngoingFg
import com.lacaku.tracker.ui.theme.StatusPlannedBg
import com.lacaku.tracker.ui.theme.StatusPlannedFg

fun categoryIcon(category: MediaCategory): ImageVector = when (category) {
    MediaCategory.MOVIE -> Icons.Rounded.Movie
    MediaCategory.SERIES -> Icons.Rounded.LiveTv
    MediaCategory.ANIME -> Icons.Rounded.PlayCircle
    MediaCategory.BOOK -> Icons.Rounded.Book
    MediaCategory.MANGA -> Icons.Rounded.MenuBook
    MediaCategory.MANHWA -> Icons.Rounded.AutoStories
    MediaCategory.MANHUA -> Icons.Rounded.AutoStories
    MediaCategory.COMIC -> Icons.Rounded.MenuBook
    MediaCategory.OTHER -> Icons.Rounded.Category
}

fun statusColors(status: MediaStatus): Pair<Color, Color> = when (status) {
    MediaStatus.ONGOING -> StatusOngoingBg to StatusOngoingFg
    MediaStatus.PLANNED -> StatusPlannedBg to StatusPlannedFg
    MediaStatus.COMPLETED -> StatusCompletedBg to StatusCompletedFg
    MediaStatus.ON_HOLD -> StatusOnHoldBg to StatusOnHoldFg
    MediaStatus.DROPPED -> StatusDroppedBg to StatusDroppedFg
}

@Composable
fun StatusBadge(status: MediaStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = statusColors(status)
    Text(
        text = status.displayName,
        color = fg,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
fun CategoryBadge(category: MediaCategory, modifier: Modifier = Modifier) {
    Text(
        text = category.displayName,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
