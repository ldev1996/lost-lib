package com.lostlib.ui.extensions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.lostlib.domain.model.MediaStatus

val MediaStatus.displayName: String
    get() = when (this) {
        MediaStatus.PLANNED -> "Planned"
        MediaStatus.IN_PROGRESS -> "In progress"
        MediaStatus.COMPLETED -> "Completed"
        MediaStatus.DROPPED -> "Dropped"
        MediaStatus.ON_HOLD -> "On Hold"
        MediaStatus.WAITING -> "Waiting"
    }

val MediaStatus.displayColor: Color
    get() = when (this) {
        MediaStatus.PLANNED -> Color.White
        MediaStatus.IN_PROGRESS -> Color(0xFF2196F3)
        MediaStatus.COMPLETED -> Color(0xFF4CAF50)
        MediaStatus.DROPPED -> Color(0xFFF44336)
        MediaStatus.ON_HOLD -> Color(0xFF9C27B0)
        MediaStatus.WAITING -> Color(0xFFFFC107)
    }

val MediaStatus.displayIcon: ImageVector
    get() = when (this) {
        MediaStatus.PLANNED -> Icons.Default.Schedule
        MediaStatus.IN_PROGRESS -> Icons.Default.PlayCircle
        MediaStatus.COMPLETED -> Icons.Default.CheckCircle
        MediaStatus.DROPPED -> Icons.Default.Close
        MediaStatus.ON_HOLD -> Icons.Default.Pause
        MediaStatus.WAITING -> Icons.Default.HourglassEmpty
    }
