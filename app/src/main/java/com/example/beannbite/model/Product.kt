package com.example.beannbite.model

import androidx.annotation.DrawableRes

data class AddOn(
    val name: String,
    val price: Int
)

data class Product(
    val id: String,
    @param:DrawableRes val image: Int,
    val name: String,
    val category: String,
    val description: String,
    val basePrice: Int, // PKR
    val emoji: String,
    val availableSizes: List<String> = listOf("Regular", "Large"),
    val sizePrices: Map<String, Int> = mapOf("Regular" to 0, "Large" to 150),
    val addOns: List<AddOn> = emptyList(),
    val isPopular: Boolean = false,
    val isRecommended: Boolean = false,
    val isBestSeller: Boolean = false,
    val isNewArrival: Boolean = false,
    val isSeasonal: Boolean = false,
    val isCombo: Boolean = false,
    val isChefRecommendation: Boolean = false
) {
    /** One short label for the photo, most interesting first. */
    val tag: String?
        get() = when {
            isNewArrival -> "New"
            isChefRecommendation -> "Chef's pick"
            isBestSeller -> "Best seller"
            isSeasonal -> "Seasonal"
            else -> null
        }
}

