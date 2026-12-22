package com.example.beannbite.model

data class Review(
    val productId: String,
    val authorEmail: String,
    val authorName: String,
    val stars: Int, // 1 to 5
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    /** Placeholder shown in debug builds only; always labelled in the UI. */
    val isSample: Boolean = false
)

data class RatingSummary(val count: Int, val average: Float, /** Index 0 is one star. */ val perStar: List<Int>)

fun List<Review>.summary() = RatingSummary(
    count = size,
    average = if (isEmpty()) 0f else sumOf { it.stars } / size.toFloat(),
    perStar = (1..5).map { star -> count { it.stars == star } }
)
