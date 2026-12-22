package com.example.beannbite.model

/** Curated groups shown on Home; "See all" opens the menu filtered to one of these. */
enum class MenuCollection(val title: String, val includes: (Product) -> Boolean) {
    Popular("Popular right now", { it.isPopular }),
    BestSellers("Best sellers", { it.isBestSeller }),
    ChefPicks("Chef's picks", { it.isChefRecommendation }),
    NewArrivals("New on the menu", { it.isNewArrival }),
    Seasonal("Seasonal specials", { it.isSeasonal })
}
