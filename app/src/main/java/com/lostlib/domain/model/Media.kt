package com.lostlib.domain.model

enum class MediaKind {
    ANIME,
    GAME,
    MANGA
}

enum class MediaStatus {
    PLANNED,
    IN_PROGRESS,
    COMPLETED,
    DROPPED
}

data class Media(
    val kind: MediaKind,
    val name: String,
    val coverUrl: String,
    val status: MediaStatus = MediaStatus.PLANNED,
    val rating: Int? = null,
    val alias: String? = null
) {
    init {
        require(rating == null || rating in 1..5) {
            "Rating must be between 1 and 5."
        }
    }
}
