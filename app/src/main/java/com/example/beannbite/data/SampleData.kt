package com.example.beannbite.data

import com.example.beannbite.R
import com.example.beannbite.model.AddOn
import com.example.beannbite.model.Product

object SampleData {
    val standardAddOns = listOf(
        AddOn("Extra Espresso Shot", 120),
        AddOn("Oat Milk", 150),
        AddOn("Caramel Drizzle", 90),
        AddOn("Vanilla Syrup", 90),
        AddOn("Whipped Cream", 100)
    )

    val categories = listOf(
        "All", "Coffee", "Hot Drinks", "Iced Drinks", "Tea",
        "Milkshakes", "Smoothies", "Cakes", "Cheesecakes",
        "Cupcakes", "Donuts", "Brownies", "Cookies", "Muffins",
        "Croissants", "Pastries", "Waffles", "Pancakes",
        "Ice Cream", "Sandwiches", "Burgers", "Pizza",
        "Fries", "Wraps", "Savory Snacks"
    )

    val products = listOf(
        // --- Coffee (IDs 1-6) ---
        Product(
            id = "1", name = "Espresso", category = "Coffee",
            image = R.drawable.item_espresso,
            description = "Rich and bold single origin dark roast espresso shot.",
            basePrice = 350, emoji = "☕",
            availableSizes = listOf("Single", "Double"),
            sizePrices = mapOf("Single" to 0, "Double" to 120),
            addOns = standardAddOns, isPopular = true, isBestSeller = true
        ),
        Product(
            id = "2", name = "Cappuccino", category = "Coffee",
            image = R.drawable.item_cappuccino,
            description = "Classic Italian coffee with equal parts espresso, steamed milk, and airy foam.",
            basePrice = 580, emoji = "☕",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 150),
            addOns = standardAddOns, isPopular = true, isRecommended = true, isBestSeller = true
        ),
        Product(
            id = "3", name = "Cafe Latte", category = "Coffee",
            image = R.drawable.item_cafe_latte,
            description = "Smooth espresso balanced with sweet steamed milk and a delicate foam layer.",
            basePrice = 620, emoji = "🥛",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 160),
            addOns = standardAddOns, isPopular = true, isRecommended = true
        ),
        Product(
            id = "4", name = "Spanish Latte", category = "Coffee",
            image = R.drawable.item_spanish_latte,
            description = "Sweetened condensed milk paired with bold espresso and creamy textured milk.",
            basePrice = 720, emoji = "🍯",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 180),
            addOns = standardAddOns, isPopular = true, isRecommended = true, isBestSeller = true, isSeasonal = true
        ),
        Product(
            id = "5", name = "Americano", category = "Coffee",
            image = R.drawable.item_americano,
            description = "Robust espresso shots diluted with hot water for a smooth, clean finish.",
            basePrice = 480, emoji = "☕",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 120),
            addOns = standardAddOns, isPopular = false
        ),
        Product(
            id = "6", name = "Mocha", category = "Coffee",
            image = R.drawable.item_mocha,
            description = "Decadent blend of rich espresso, velvety chocolate syrup, and steamed milk.",
            basePrice = 750, emoji = "🍫",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 180),
            addOns = standardAddOns, isPopular = true, isRecommended = true
        ),

        // --- Hot Drinks (IDs 7-10) ---
        Product(
            id = "7", name = "Hot Chocolate", category = "Hot Drinks",
            image = R.drawable.item_hot_chocolate,
            description = "Luxurious melted Belgian chocolate with steamed milk and mini marshmallows.",
            basePrice = 680, emoji = "🧋",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 160),
            addOns = standardAddOns, isPopular = true, isSeasonal = true
        ),
        Product(
            id = "8", name = "Caramel Macchiato", category = "Hot Drinks",
            image = R.drawable.item_caramel_macchiato,
            description = "Freshly steamed milk with vanilla-flavored syrup, marked with espresso and caramel drizzle.",
            basePrice = 740, emoji = "🍮",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 170),
            addOns = standardAddOns, isBestSeller = true, isRecommended = true
        ),
        Product(
            id = "9", name = "Hazelnut Flat White", category = "Hot Drinks",
            image = R.drawable.item_hazelnut_flat_white,
            description = "Microfoamed milk poured over a double shot of ristretto with hazelnut infusion.",
            basePrice = 700, emoji = "🌰",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 160),
            addOns = standardAddOns, isNewArrival = true
        ),
        Product(
            id = "10", name = "Vanilla Bean Cortado", category = "Hot Drinks",
            image = R.drawable.item_vanilla_bean_cortado,
            description = "Equal parts espresso and warm textured milk infused with natural Madagascar vanilla.",
            basePrice = 640, emoji = "☕",
            availableSizes = listOf("Regular"),
            sizePrices = mapOf("Regular" to 0),
            addOns = standardAddOns, isRecommended = true
        ),

        // --- Iced Drinks (IDs 11-16) ---
        Product(
            id = "11", name = "Iced Latte", category = "Iced Drinks",
            image = R.drawable.item_iced_latte,
            description = "Chilled espresso poured over crystal ice with refreshing cold milk.",
            basePrice = 650, emoji = "🧊",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 150),
            addOns = standardAddOns, isPopular = true, isBestSeller = true
        ),
        Product(
            id = "12", name = "Iced Spanish Latte", category = "Iced Drinks",
            image = R.drawable.item_iced_spanish_latte,
            description = "Sweet condensed milk, iced espresso, and chilled creamy milk over crushed ice.",
            basePrice = 760, emoji = "🧊",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 180),
            addOns = standardAddOns, isPopular = true, isBestSeller = true, isSeasonal = true
        ),
        Product(
            id = "13", name = "Iced Mocha", category = "Iced Drinks",
            image = R.drawable.item_iced_mocha,
            description = "Espresso, cold milk, and chocolate syrup shaken and served over ice.",
            basePrice = 780, emoji = "🥤",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 180),
            addOns = standardAddOns, isRecommended = true
        ),
        Product(
            id = "14", name = "Cold Brew Classic", category = "Iced Drinks",
            image = R.drawable.item_cold_brew_classic,
            description = "Steeped for 24 hours in cold water for an ultra-smooth, low-acidity coffee punch.",
            basePrice = 620, emoji = "🧊",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 150),
            addOns = standardAddOns, isNewArrival = true
        ),
        Product(
            id = "15", name = "Iced Caramel Macchiato", category = "Iced Drinks",
            image = R.drawable.item_iced_caramel_macchiato,
            description = "Vanilla milk over ice, espresso shots, and buttery caramel cross-hatch drizzle.",
            basePrice = 790, emoji = "🍮",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 180),
            addOns = standardAddOns, isPopular = true
        ),
        Product(
            id = "16", name = "Nitro Cold Brew", category = "Iced Drinks",
            image = R.drawable.item_nitro_cold_brew,
            description = "Cold brew infused with nitrogen gas for a velvety, cascading stout-like head.",
            basePrice = 850, emoji = "⚡",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 200),
            addOns = standardAddOns, isRecommended = true, isChefRecommendation = true
        ),

        // --- Tea (IDs 17-21) ---
        Product(
            id = "17", name = "Royal English Breakfast Tea", category = "Tea",
            image = R.drawable.item_royal_english_breakfast_tea,
            description = "Robust and full-bodied black tea blend, perfect with a splash of warm milk.",
            basePrice = 380, emoji = "🍵",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 80),
            addOns = emptyList(), isPopular = true
        ),
        Product(
            id = "18", name = "Jasmine Green Tea", category = "Tea",
            image = R.drawable.item_jasmine_green_tea,
            description = "Delicate green tea leaves scented with fragrant night-blooming jasmine blossoms.",
            basePrice = 400, emoji = "🍃",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 90),
            addOns = emptyList(), isRecommended = true
        ),
        Product(
            id = "19", name = "Moroccan Mint Tea", category = "Tea",
            image = R.drawable.item_moroccan_mint_tea,
            description = "Refreshing gunpowder green tea infused with sweet fresh Moroccan spearmint leaves.",
            basePrice = 420, emoji = "🌿",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 90),
            addOns = emptyList(), isBestSeller = true
        ),
        Product(
            id = "20", name = "Chamomile Honey Herbal Tea", category = "Tea",
            image = R.drawable.item_chamomile_honey_herbal_tea,
            description = "Soothing caffeine-free chamomile flowers paired with golden wild honey.",
            basePrice = 450, emoji = "🌼",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 100),
            addOns = emptyList(), isSeasonal = true
        ),
        Product(
            id = "21", name = "Iced Peach Jasmine Tea", category = "Tea",
            image = R.drawable.item_iced_peach_jasmine_tea,
            description = "Chilled jasmine green tea sweetened with luscious peach purée over ice cubes.",
            basePrice = 520, emoji = "🍑",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 120),
            addOns = emptyList(), isNewArrival = true
        ),

        // --- Milkshakes (IDs 22-26) ---
        Product(
            id = "22", name = "Belgian Chocolate Milkshake", category = "Milkshakes",
            image = R.drawable.item_belgian_chocolate_milkshake,
            description = "Thick, creamy milkshake blended with dark Belgian chocolate and topped with whipped cream.",
            basePrice = 850, emoji = "🥤",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 200),
            addOns = standardAddOns, isPopular = true, isBestSeller = true
        ),
        Product(
            id = "23", name = "Strawberry Oreo Milkshake", category = "Milkshakes",
            image = R.drawable.item_strawberry_oreo_milkshake,
            description = "Fresh strawberries and crushed Oreo cookies blended with vanilla bean ice cream.",
            basePrice = 890, emoji = "🍓",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 200),
            addOns = standardAddOns, isRecommended = true
        ),
        Product(
            id = "24", name = "Salted Caramel Brownie Shake", category = "Milkshakes",
            image = R.drawable.item_salted_caramel_brownie_shake,
            description = "Fudgy brownie chunks blended into rich caramel ice cream with a sea salt rim.",
            basePrice = 920, emoji = "🍮",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 220),
            addOns = standardAddOns, isChefRecommendation = true
        ),
        Product(
            id = "25", name = "Lotus Biscoff Milkshake", category = "Milkshakes",
            image = R.drawable.item_lotus_biscoff_milkshake,
            description = "Spiced Lotus Biscoff spread and crunchy biscuit crumbles in thick artisanal milk.",
            basePrice = 950, emoji = "🍪",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 220),
            addOns = standardAddOns, isPopular = true, isBestSeller = true
        ),
        Product(
            id = "26", name = "Classic Vanilla Bean Shake", category = "Milkshakes",
            image = R.drawable.item_classic_vanilla_bean_shake,
            description = "Pure Madagascar vanilla bean ice cream whipped to frosty perfection.",
            basePrice = 780, emoji = "🍦",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 180),
            addOns = standardAddOns
        ),

        // --- Smoothies (IDs 27-30) ---
        Product(
            id = "27", name = "Tropical Mango Passion Smoothie", category = "Smoothies",
            image = R.drawable.item_tropical_mango_passion_smoothie,
            description = "Vibrant mango chunks and tangy passion fruit blended with Greek yogurt.",
            basePrice = 780, emoji = "🥭",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 180),
            addOns = emptyList(), isRecommended = true, isSeasonal = true
        ),
        Product(
            id = "28", name = "Berry Blast Antioxidant Smoothie", category = "Smoothies",
            image = R.drawable.item_berry_blast_antioxidant_smoothie,
            description = "Strawberries, blueberries, blackberries, and pomegranate juice blended cold.",
            basePrice = 820, emoji = "🫐",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 190),
            addOns = emptyList(), isNewArrival = true
        ),
        Product(
            id = "29", name = "Green Avocado Spinach Smoothie", category = "Smoothies",
            image = R.drawable.item_green_avocado_spinach_smoothie,
            description = "Creamy avocado, baby spinach, banana, and almond milk with a hint of honey.",
            basePrice = 850, emoji = "🥑",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 190),
            addOns = emptyList()
        ),
        Product(
            id = "30", name = "Zesty Banana Peanut Butter Power Shake", category = "Smoothies",
            image = R.drawable.item_zesty_banana_peanut_butter_power_shake,
            description = "Ripe bananas, natural peanut butter, oats, and oat milk for an energy boost.",
            basePrice = 880, emoji = "🍌",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 200),
            addOns = emptyList(), isBestSeller = true
        ),

        // --- Cakes (IDs 31-35) ---
        Product(
            id = "31", name = "Molten Lava Chocolate Cake", category = "Cakes",
            image = R.drawable.item_molten_lava_chocolate_cake,
            description = "Warm chocolate cake with a gooey, flowing molten chocolate center.",
            basePrice = 790, emoji = "🍰",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),
        Product(
            id = "32", name = "Classic Red Velvet Cake", category = "Cakes",
            image = R.drawable.item_classic_red_velvet_cake,
            description = "Moist crimson sponge layered with rich tangy cream cheese frosting.",
            basePrice = 750, emoji = "🎂",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList(), isRecommended = true
        ),
        Product(
            id = "33", name = "Three Milk Tres Leches Cake", category = "Cakes",
            image = R.drawable.item_three_milk_tres_leches_cake,
            description = "Spongy cake soaked in three sweet milks, topped with whipped vanilla cream.",
            basePrice = 820, emoji = "🍰",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList(), isChefRecommendation = true
        ),
        Product(
            id = "34", name = "Lotus Biscoff Layer Cake", category = "Cakes",
            image = R.drawable.item_lotus_biscoff_layer_cake,
            description = "Spongy caramel cake layered with Biscoff buttercream and crushed cookies.",
            basePrice = 880, emoji = "🍰",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList(), isNewArrival = true
        ),
        Product(
            id = "35", name = "Zesty Lemon Drizzle Cake", category = "Cakes",
            image = R.drawable.item_zesty_lemon_drizzle_cake,
            description = "Refreshing buttery sponge infused with fresh lemon juice and sugary glaze crunch.",
            basePrice = 690, emoji = "🍋",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList()
        ),

        // --- Cheesecakes (IDs 36-39) ---
        Product(
            id = "36", name = "New York Baked Cheesecake", category = "Cheesecakes",
            image = R.drawable.item_new_york_baked_cheesecake,
            description = "Ultra creamy New York style cheesecake with a buttery graham cracker crust.",
            basePrice = 790, emoji = "🍰",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),
        Product(
            id = "37", name = "Wild Blueberry Cheesecake", category = "Cheesecakes",
            image = R.drawable.item_wild_blueberry_cheesecake,
            description = "Rich baked cheesecake topped with a generous compote of wild blueberries.",
            basePrice = 850, emoji = "🫐",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList(), isRecommended = true
        ),
        Product(
            id = "38", name = "Nutella Swirl Cheesecake", category = "Cheesecakes",
            image = R.drawable.item_nutella_swirl_cheesecake,
            description = "Creamy cheesecake marbled with luxurious hazelnut Nutella spread.",
            basePrice = 890, emoji = "🍫",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList(), isChefRecommendation = true
        ),
        Product(
            id = "39", name = "Caramel Pecan Cheesecake", category = "Cheesecakes",
            image = R.drawable.item_caramel_pecan_cheesecake,
            description = "Baked cheesecake topped with roasted caramelized pecans and golden syrup.",
            basePrice = 920, emoji = "🍮",
            availableSizes = listOf("Slice"),
            sizePrices = mapOf("Slice" to 0),
            addOns = emptyList(), isSeasonal = true
        ),

        // --- Cupcakes (IDs 40-43) ---
        Product(
            id = "40", name = "Vanilla Dream Cupcake", category = "Cupcakes",
            image = R.drawable.item_vanilla_dream_cupcake,
            description = "Fluffy vanilla sponge crowned with swirling buttercream rosettes.",
            basePrice = 320, emoji = "🧁",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true
        ),
        Product(
            id = "41", name = "Double Chocolate Fudge Cupcake", category = "Cupcakes",
            image = R.drawable.item_double_chocolate_fudge_cupcake,
            description = "Rich chocolate cupcake filled with chocolate ganache and fudge frosting.",
            basePrice = 350, emoji = "🧁",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isBestSeller = true
        ),
        Product(
            id = "42", name = "Red Velvet Cream Cheese Cupcake", category = "Cupcakes",
            image = R.drawable.item_red_velvet_cream_cheese_cupcake,
            description = "Mini red velvet delight topped with sweet cream cheese frosting.",
            basePrice = 360, emoji = "🧁",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList()
        ),
        Product(
            id = "43", name = "Salted Caramel Cupcake", category = "Cupcakes",
            image = R.drawable.item_salted_caramel_cupcake,
            description = "Caramel-infused sponge with salted caramel drizzle and gold flakes.",
            basePrice = 380, emoji = "🧁",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isNewArrival = true
        ),

        // --- Donuts (IDs 44-47) ---
        Product(
            id = "44", name = "Glazed Ring Donut", category = "Donuts",
            image = R.drawable.item_glazed_ring_donut,
            description = "Classic light and airy yeast donut coated in sweet crystal sugar glaze.",
            basePrice = 280, emoji = "🍩",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true
        ),
        Product(
            id = "45", name = "Nutella Filled Donut", category = "Donuts",
            image = R.drawable.item_nutella_filled_donut,
            description = "Soft golden donut injected with creamy Nutella and dusted with sugar.",
            basePrice = 350, emoji = "🍩",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isBestSeller = true
        ),
        Product(
            id = "46", name = "Strawberry Sprinkles Donut", category = "Donuts",
            image = R.drawable.item_strawberry_sprinkles_donut,
            description = "Pink strawberry icing topped with colorful rainbow sugar sprinkles.",
            basePrice = 300, emoji = "🍩",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList()
        ),
        Product(
            id = "47", name = "Boston Cream Donut", category = "Donuts",
            image = R.drawable.item_boston_cream_donut,
            description = "Filled with Bavarian custard and topped with rich dark chocolate icing.",
            basePrice = 370, emoji = "🍩",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true
        ),

        // --- Brownies (IDs 48-50) ---
        Product(
            id = "48", name = "Fudgy Walnut Brownie", category = "Brownies",
            image = R.drawable.item_fudgy_walnut_brownie,
            description = "Fudgy rich chocolate square baked with roasted crunchy walnuts.",
            basePrice = 490, emoji = "🍫",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),
        Product(
            id = "49", name = "Nutella Fudge Brownie", category = "Brownies",
            image = R.drawable.item_nutella_fudge_brownie,
            description = "Decadent dark chocolate brownie swirled generously with Nutella.",
            basePrice = 540, emoji = "🍫",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true
        ),
        Product(
            id = "50", name = "Salted Caramel Blondie Brownie", category = "Brownies",
            image = R.drawable.item_salted_caramel_blondie_brownie,
            description = "Golden butterscotch blonde brownie laced with salted caramel ribbons.",
            basePrice = 520, emoji = "🧈",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isNewArrival = true
        ),

        // --- Cookies (IDs 51-54) ---
        Product(
            id = "51", name = "Chunky Choc-Chip Cookie", category = "Cookies",
            image = R.drawable.item_chunky_choc_chip_cookie,
            description = "Giant bakery cookie loaded with melting semi-sweet chocolate chunks.",
            basePrice = 320, emoji = "🍪",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),
        Product(
            id = "52", name = "Double Choc Red Velvet Cookie", category = "Cookies",
            image = R.drawable.item_double_choc_red_velvet_cookie,
            description = "Red velvet cookie dough studded with white chocolate chips.",
            basePrice = 350, emoji = "🍪",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList()
        ),
        Product(
            id = "53", name = "Lotus Biscoff Stuffed Cookie", category = "Cookies",
            image = R.drawable.item_lotus_biscoff_stuffed_cookie,
            description = "Cookie stuffed with gooey Biscoff spread and topped with biscuit.",
            basePrice = 390, emoji = "🍪",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true
        ),
        Product(
            id = "54", name = "Oatmeal Raisin Cookie", category = "Cookies",
            image = R.drawable.item_oatmeal_raisin_cookie,
            description = "Chewy wholesome oats, plump raisins, and a hint of warm cinnamon.",
            basePrice = 300, emoji = "🍪",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList()
        ),

        // --- Muffins (IDs 55-57) ---
        Product(
            id = "55", name = "Wild Blueberry Muffin", category = "Muffins",
            image = R.drawable.item_wild_blueberry_muffin,
            description = "Soft, moist bakery muffin packed with juicy wild blueberries and streusel top.",
            basePrice = 450, emoji = "🧁",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true
        ),
        Product(
            id = "56", name = "Double Chocolate Chip Muffin", category = "Muffins",
            image = R.drawable.item_double_chocolate_chip_muffin,
            description = "Decadent chocolate muffin loaded with chocolate chips throughout.",
            basePrice = 470, emoji = "🧁",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isBestSeller = true
        ),
        Product(
            id = "57", name = "Banana Walnut Muffin", category = "Muffins",
            image = R.drawable.item_banana_walnut_muffin,
            description = "Sweet mashed banana muffin crowned with toasted walnuts.",
            basePrice = 440, emoji = "🍌",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList()
        ),

        // --- Croissants (IDs 58-60) ---
        Product(
            id = "58", name = "French Butter Croissant", category = "Croissants",
            image = R.drawable.item_french_butter_croissant,
            description = "Freshly baked golden flaky French butter croissant, crispy on the outside.",
            basePrice = 420, emoji = "🥐",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),
        Product(
            id = "59", name = "Almond Cream Croissant", category = "Croissants",
            image = R.drawable.item_almond_cream_croissant,
            description = "Butter croissant filled with rich frangipane almond cream and sliced almonds.",
            basePrice = 550, emoji = "🥐",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true, isChefRecommendation = true
        ),
        Product(
            id = "60", name = "Nutella Stuffed Croissant", category = "Croissants",
            image = R.drawable.item_nutella_stuffed_croissant,
            description = "Flaky croissant generously filled with warm velvety Nutella.",
            basePrice = 580, emoji = "🥐",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true
        ),

        // --- Pastries (IDs 61-63) ---
        Product(
            id = "61", name = "Apple Cinnamon Danish", category = "Pastries",
            image = R.drawable.item_apple_cinnamon_danish,
            description = "Flaky pastry with tender spiced apples and vanilla custard glaze.",
            basePrice = 480, emoji = "🥮",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true
        ),
        Product(
            id = "62", name = "Pain au Chocolat", category = "Pastries",
            image = R.drawable.item_pain_au_chocolat,
            description = "Viennoiserie pastry roll wrapped around two sticks of dark chocolate.",
            basePrice = 490, emoji = "🥐",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isBestSeller = true
        ),
        Product(
            id = "63", name = "Cream Cheese Cinnamon Roll", category = "Pastries",
            image = R.drawable.item_cream_cheese_cinnamon_roll,
            description = "Soft spiral roll loaded with Saigon cinnamon and cream cheese icing.",
            basePrice = 520, emoji = "🌀",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true, isSeasonal = true
        ),

        // --- Waffles (IDs 64-65) ---
        Product(
            id = "64", name = "Belgian Liege Waffle", category = "Waffles",
            image = R.drawable.item_belgian_liege_waffle,
            description = "Crispy pearl sugar waffle served with maple syrup and fresh berries.",
            basePrice = 690, emoji = "🧇",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),
        Product(
            id = "65", name = "Nutella Banana Waffle", category = "Waffles",
            image = R.drawable.item_nutella_banana_waffle,
            description = "Golden crisp waffle smothered in Nutella and sliced fresh bananas.",
            basePrice = 790, emoji = "🧇",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true, isChefRecommendation = true
        ),

        // --- Pancakes (IDs 66-67) ---
        Product(
            id = "66", name = "Fluffy Buttermilk Pancakes", category = "Pancakes",
            image = R.drawable.item_fluffy_buttermilk_pancakes,
            description = "Stack of three golden fluffy pancakes with whipped butter and maple syrup.",
            basePrice = 650, emoji = "🥞",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true
        ),
        Product(
            id = "67", name = "Berry Compote Stack Pancakes", category = "Pancakes",
            image = R.drawable.item_berry_compote_stack_pancakes,
            description = "Pancake stack layered with warm mixed berry compote and powdered sugar.",
            basePrice = 750, emoji = "🥞",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true
        ),

        // --- Ice Cream (IDs 68-69) ---
        Product(
            id = "68", name = "Artisanal Gelato Scoop", category = "Ice Cream",
            image = R.drawable.item_artisanal_gelato_scoop,
            description = "Choice of Belgian chocolate, pistachio, or Madagascar vanilla gelato.",
            basePrice = 450, emoji = "🍨",
            availableSizes = listOf("Single Scoop", "Double Scoop"),
            sizePrices = mapOf("Single Scoop" to 0, "Double Scoop" to 200),
            addOns = emptyList(), isPopular = true
        ),
        Product(
            id = "69", name = "Affogato al Caffè", category = "Ice Cream",
            image = R.drawable.item_affogato_al_caffe,
            description = "A scoop of vanilla gelato drowned in a hot shot of rich espresso.",
            basePrice = 590, emoji = "☕",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true, isChefRecommendation = true
        ),

        // --- Sandwiches (IDs 70-72) ---
        Product(
            id = "70", name = "Classic Club Sandwich", category = "Sandwiches",
            image = R.drawable.item_classic_club_sandwich,
            description = "Triple-decker toasted sandwich with tender chicken, fried egg, cheese, and greens.",
            basePrice = 890, emoji = "🥪",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),
        Product(
            id = "71", name = "Smoked Chicken Panini", category = "Sandwiches",
            image = R.drawable.item_smoked_chicken_panini,
            description = "Pressed sourdough panini with smoked chicken, mozzarella, and sun-dried pesto.",
            basePrice = 850, emoji = "🥪",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true
        ),
        Product(
            id = "72", name = "Avocado Egg Salad Brioche", category = "Sandwiches",
            image = R.drawable.item_avocado_egg_salad_brioche,
            description = "Buttery brioche bun filled with creamy egg salad and fresh sliced avocado.",
            basePrice = 780, emoji = "🥑",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isNewArrival = true
        ),

        // --- Burgers (IDs 73-74) ---
        Product(
            id = "73", name = "Crispy Zinger Burger", category = "Burgers",
            image = R.drawable.item_crispy_zinger_burger,
            description = "Crunchy fried chicken fillet with spicy mayo, lettuce, and cheese in a brioche bun.",
            basePrice = 790, emoji = "🍔",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),
        Product(
            id = "74", name = "Beef Cheese Smash Burger", category = "Burgers",
            image = R.drawable.item_beef_cheese_smash_burger,
            description = "Juicy smashed beef patty with melted cheddar, caramelized onions, and house sauce.",
            basePrice = 890, emoji = "🍔",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true, isChefRecommendation = true
        ),

        // --- Pizza (ID 75) ---
        Product(
            id = "75", name = "Margherita Pizza Slice", category = "Pizza",
            image = R.drawable.item_margherita_pizza_slice,
            description = "Classic hand-tossed crust with San Marzano tomato sauce, mozzarella, and basil.",
            basePrice = 550, emoji = "🍕",
            availableSizes = listOf("Slice", "Whole (12\")"),
            sizePrices = mapOf("Slice" to 0, "Whole (12\")" to 950),
            addOns = emptyList(), isPopular = true
        ),

        // --- Fries (ID 76) ---
        Product(
            id = "76", name = "Loaded Cheese & Jalapeño Fries", category = "Fries",
            image = R.drawable.item_loaded_cheese_jalapeno_fries,
            description = "Crispy golden french fries smothered in melted cheddar cheese sauce and jalapeños.",
            basePrice = 520, emoji = "🍟",
            availableSizes = listOf("Regular", "Large"),
            sizePrices = mapOf("Regular" to 0, "Large" to 150),
            addOns = emptyList(), isPopular = true, isBestSeller = true
        ),

        // --- Wraps (ID 77) ---
        Product(
            id = "77", name = "Grilled Chicken Tortilla Wrap", category = "Wraps",
            image = R.drawable.item_grilled_chicken_tortilla_wrap,
            description = "Tender grilled chicken strips, crunchy lettuce, garlic mayo, and cheese wrapped warm.",
            basePrice = 750, emoji = "🌯",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isPopular = true
        ),

        // --- Savory Snacks (ID 78) ---
        Product(
            id = "78", name = "Jalapeño Cheese Puff Pastry", category = "Savory Snacks",
            image = R.drawable.item_jalapeno_cheese_puff_pastry,
            description = "Flaky puff pastry stuffed with spicy jalapeños and melted creamy cheddar.",
            basePrice = 380, emoji = "🥟",
            availableSizes = listOf("Standard"),
            sizePrices = mapOf("Standard" to 0),
            addOns = emptyList(), isRecommended = true
        )
    )
}
