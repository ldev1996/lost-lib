package com.lostlib.domain.model

data class MediaFilter(
    val query: String = "",
    val kinds: Set<MediaKind> = emptySet(),
    val statuses: Set<MediaStatus> = emptySet(),
    val ratings: Set<Int> = emptySet(),
    val unrated: Boolean = false
) {
    init {
        require(ratings.all { it in 1..5 }) {
            "Ratings must be between 1 and 5."
        }
    }
}
