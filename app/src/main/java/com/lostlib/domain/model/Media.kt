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
    DROPPED,
    ON_HOLD,
    WAITING
}

data class Media(
    val id: Long? = null,
    val kind: MediaKind,
    val name: String,
    val coverSmallUrl: String? = null,
    val coverLargeUrl: String,
    val status: MediaStatus = MediaStatus.PLANNED,
    val rating: Int? = null,
    val alias: String? = null
) {
    init {
        require(rating == null || rating in 1..5) {
            "Rating must be between 1 and 5."
        }
        require((id != null) xor (coverSmallUrl != null)) {
            "Remote media must have a small cover, and local media must have an ID."
        }
    }
}
