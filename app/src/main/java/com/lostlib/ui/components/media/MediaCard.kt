package com.lostlib.ui.components.media

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*

import androidx.compose.material3.*
import androidx.compose.material.icons.*
import androidx.compose.material.icons.filled.*

import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

import androidx.compose.runtime.*
import coil3.compose.*

import com.lostlib.domain.model.*

private val CardCornerRadius = 12.dp
private val BadgeInset = 4.dp
private val BadgeCornerRadius = CardCornerRadius - BadgeInset

private data class StatusStyle(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val color: Color,
    val label: String
)

private fun MediaStatus.toStyle(): StatusStyle =
    when (this) {
        MediaStatus.PLANNED -> StatusStyle(Icons.Default.Schedule, Color.White, "Planned")
        MediaStatus.IN_PROGRESS -> StatusStyle(Icons.Default.PlayCircle, Color(0xFF2196F3), "In progress")
        MediaStatus.COMPLETED -> StatusStyle(Icons.Default.CheckCircle, Color(0xFF4CAF50), "Completed")
        MediaStatus.DROPPED -> StatusStyle(Icons.Default.Close, Color(0xFFF44336), "Dropped")
    }

@Composable
fun MediaCard(
    media: Media,
    modifier: Modifier = Modifier,
    onLongPress: () -> Unit
) {
    val statusStyle = media.status.toStyle()

    Box(
        modifier = modifier
            .combinedClickable(
                onClick = {},
                onLongClick = onLongPress
            )
            .fillMaxWidth()
            .padding(top = 12.dp)
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(CardCornerRadius))
            .background(Color.DarkGray)
    ) {
        AsyncImage(
            model = media.coverLargeUrl,
            contentDescription = media.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        CardGradient()

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = media.alias ?: media.name,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            media.alias?.let {
                Text(
                    text = media.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge(statusStyle)

                media.rating?.let { RatingBadge(it) }
            }
        }
    }
}

@Composable
private fun RowScope.BadgeContainer(
    modifier: Modifier = Modifier,
    color: Color,
    borderColor: Color,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .height(32.dp)
            .border(
                1.dp,
                borderColor,
                RoundedCornerShape(BadgeCornerRadius)
            ),
        color = color,
        shape = RoundedCornerShape(BadgeCornerRadius)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
private fun BoxScope.CardGradient() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .align(Alignment.BottomCenter)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.95f)
                    )
                )
            )
    )
}

@Composable
private fun RowScope.StatusBadge(style: StatusStyle) {
    BadgeContainer(
        modifier = Modifier.weight(1f),
        color = style.color.copy(alpha = 0.2f),
        borderColor = style.color.copy(alpha = 0.7f)
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.color,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = style.label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
private fun RowScope.RatingBadge(rating: Int) {
    BadgeContainer(
        modifier = Modifier.weight(1f),
        color = Color.Black.copy(alpha = 0.65f),
        borderColor = Color(0xFFFFD54F).copy(alpha = 0.7f)
    ) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < rating) {
                    Icons.Default.Star
                } else {
                    Icons.Default.StarBorder
                },
                contentDescription = null,
                tint = Color(0xFFFFD54F),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
