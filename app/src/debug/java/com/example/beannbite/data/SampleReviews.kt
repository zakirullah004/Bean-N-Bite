package com.example.beannbite.data

import com.example.beannbite.model.Product
import com.example.beannbite.model.Review

private val names = listOf("Hina", "Bilal", "Sana", "Usman", "Maryam", "Ali", "Zara", "Hamza")
private val comments = listOf(
    5 to "Really good. I would order this again.",
    4 to "Tasty and well made. The portion could be a little bigger.",
    5 to "My favorite thing on the menu.",
    3 to "Nice, but a bit too sweet for me.",
    5 to "Exactly like the photo, and it arrived fresh.",
    4 to "Good value for the price."
)

/** Made-up reviews for previewing the design. This file is not part of release builds. */
fun sampleReviews(products: List<Product>): List<Review> = products.flatMapIndexed { index, product ->
    // Every fifth product has none, so the empty state can be checked too
    if (index % 5 == 4) emptyList() else List(2 + index % 3) { n ->
        val (stars, text) = comments[(index + n * 2 + n) % comments.size]
        Review(
            productId = product.id,
            authorEmail = "sample-$n",
            authorName = names[(index + n * 3) % names.size],
            stars = stars,
            text = text,
            timestamp = 1_796_000_000_000L - (index * 7 + n * 31) * 3_600_000L,
            isSample = true
        )
    }
}
