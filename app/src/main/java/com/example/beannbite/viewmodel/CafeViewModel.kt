package com.example.beannbite.viewmodel

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.beannbite.data.CafeState
import com.example.beannbite.data.CafeStore
import com.example.beannbite.data.PrefsCafeStore
import com.example.beannbite.data.SampleData
import com.example.beannbite.data.sampleReviews
import com.example.beannbite.model.AddOn
import com.example.beannbite.model.AppSettings
import com.example.beannbite.model.CartItem
import com.example.beannbite.model.MenuCollection
import com.example.beannbite.model.Order
import com.example.beannbite.model.Product
import com.example.beannbite.model.RatingSummary
import com.example.beannbite.model.Review
import com.example.beannbite.model.summary
import com.example.beannbite.model.UserProfile

const val ALL_CATEGORIES = "All"
const val DELIVERY_FEE = 150

class CafeViewModel(
    private val store: CafeStore,
    private val sampleReviews: List<Review> = emptyList()
) : ViewModel() {
    val products: List<Product> = SampleData.products
    val categories: List<String> = SampleData.categories

    private val saved = store.load()

    var hasSeenOnboarding by mutableStateOf(saved.hasSeenOnboarding)
        private set
    var isLoggedIn by mutableStateOf(saved.isLoggedIn)
        private set
    var userProfile by mutableStateOf(saved.profile)
        private set
    var appSettings by mutableStateOf(saved.settings)
        private set

    val cartItems = mutableStateListOf<CartItem>().apply { addAll(saved.cart) }
    val favorites = mutableStateListOf<String>().apply { addAll(saved.favorites) }
    val orders = mutableStateListOf<Order>().apply { addAll(saved.orders) }
    private val customerReviews = mutableStateListOf<Review>().apply { addAll(saved.reviews) }

    // Menu filters
    var searchQuery by mutableStateOf("")
    var selectedCategory by mutableStateOf(ALL_CATEGORIES)
    var selectedCollection by mutableStateOf<MenuCollection?>(null)

    val filteredProducts by derivedStateOf {
        val query = searchQuery.trim()
        products.filter { product ->
            (selectedCategory == ALL_CATEGORIES || product.category == selectedCategory) &&
                (selectedCollection?.includes?.invoke(product) ?: true) &&
                (query.isEmpty() || product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true) ||
                    product.category.contains(query, ignoreCase = true))
        }
    }

    val favoriteProducts by derivedStateOf { products.filter { it.id in favorites } }
    val cartItemCount by derivedStateOf { cartItems.sumOf { it.quantity } }
    val cartCounts: Map<String, Int> by derivedStateOf {
        cartItems.groupBy { it.product.id }.mapValues { (_, lines) -> lines.sumOf { it.quantity } }
    }
    val cartSubtotal by derivedStateOf { cartItems.sumOf { it.totalPrice } }

    fun showInMenu(category: String = ALL_CATEGORIES, collection: MenuCollection? = null) {
        searchQuery = ""
        selectedCategory = category
        selectedCollection = collection
    }

    /** The photo that stands for a category: its first product. */
    fun categoryPhoto(category: String): Int =
        products.first { it.category == category }.image

    fun productsIn(collection: MenuCollection): List<Product> = products.filter(collection.includes)

    /** Home rows: one product per category, and nothing that an earlier row already shows. */
    val homeRows: Map<MenuCollection, List<Product>> = buildMap {
        val shown = mutableSetOf<String>()
        MenuCollection.entries.forEach { collection ->
            val row = productsIn(collection).filter { it.id !in shown }.distinctBy { it.category }
            shown += row.map { it.id }
            // The menu lists drinks before food, so alternate between the two halves to mix them
            val half = (row.size + 1) / 2
            put(collection, (0 until half).flatMap { listOfNotNull(row[it], row.getOrNull(it + half)) })
        }
    }

    // Cart

    fun addToCart(product: Product, selectedSize: String, selectedAddOns: List<AddOn>, quantity: Int) {
        if (quantity <= 0) return
        // Menu order, so ticking the same extras in a different order is still the same item
        val addOns = product.addOns.filter { it in selectedAddOns }
        val index = cartItems.indexOfFirst {
            it.product.id == product.id && it.selectedSize == selectedSize && it.selectedAddOns == addOns
        }
        if (index >= 0) {
            cartItems[index] = cartItems[index].let { it.copy(quantity = it.quantity + quantity) }
        } else {
            cartItems.add(
                CartItem(product = product, selectedSize = selectedSize, selectedAddOns = addOns, quantity = quantity)
            )
        }
        persist()
    }

    fun removeFromCart(cartItemId: String) {
        cartItems.removeAll { it.cartItemId == cartItemId }
        persist()
    }

    fun updateQuantity(cartItemId: String, newQuantity: Int) {
        val index = cartItems.indexOfFirst { it.cartItemId == cartItemId }
        if (index < 0) return
        if (newQuantity <= 0) cartItems.removeAt(index)
        else cartItems[index] = cartItems[index].copy(quantity = newQuantity)
        persist()
    }

    // Favorites

    fun toggleFavorite(productId: String) {
        if (!favorites.remove(productId)) favorites.add(productId)
        persist()
    }

    fun isFavorite(productId: String): Boolean = productId in favorites

    // Reviews

    private val reviewsByProduct by derivedStateOf {
        (customerReviews + sampleReviews).sortedByDescending { it.timestamp }.groupBy { it.productId }
    }

    val ratings: Map<String, RatingSummary> by derivedStateOf { reviewsByProduct.mapValues { it.value.summary() } }

    fun reviewsFor(productId: String): List<Review> = reviewsByProduct[productId].orEmpty()

    fun isMine(review: Review): Boolean = !review.isSample && review.authorEmail.equals(userProfile.email, ignoreCase = true)

    fun myReview(productId: String): Review? = reviewsFor(productId).find(::isMine)

    /** One review per person and product: posting again replaces the earlier one. */
    fun postReview(productId: String, stars: Int, text: String) {
        customerReviews.removeAll { it.productId == productId && isMine(it) }
        customerReviews.add(
            Review(productId, userProfile.email, userProfile.name, stars.coerceIn(1, 5), text.trim())
        )
        persist()
    }

    fun deleteMyReview(productId: String) {
        customerReviews.removeAll { it.productId == productId && isMine(it) }
        persist()
    }

    /** Others from the same category first, then top sellers from elsewhere. */
    fun relatedTo(product: Product): List<Product> =
        (products.filter { it.category == product.category } + products.filter { it.isBestSeller })
            .distinct().filter { it.id != product.id }.take(8)

    // Orders

    fun deliveryFeeFor(orderType: String): Int = if (orderType == Order.DELIVERY) DELIVERY_FEE else 0

    /** Returns null when there is nothing to order, e.g. a double tap on "Place order". */
    fun placeOrder(
        customerName: String,
        phone: String,
        address: String,
        orderType: String,
        orderNotes: String
    ): Order? {
        if (cartItems.isEmpty()) return null
        val fee = deliveryFeeFor(orderType)
        val order = Order(
            orderId = newOrderId(),
            items = cartItems.toList(),
            deliveryFee = fee,
            totalPrice = cartSubtotal + fee,
            customerName = customerName.trim(),
            phone = phone.trim(),
            address = if (orderType == Order.DELIVERY) address.trim() else "",
            orderType = orderType,
            orderNotes = orderNotes.trim()
        )
        orders.add(0, order)
        cartItems.clear()
        // Remember contact details the first time so the next checkout is filled in
        userProfile = userProfile.copy(
            phone = userProfile.phone.ifBlank { order.phone },
            address = userProfile.address.ifBlank { order.address }
        )
        persist()
        return order
    }

    private fun newOrderId(): String =
        generateSequence { "BB-${(10000..99999).random()}" }.first { id -> orders.none { it.orderId == id } }

    // Account

    fun completeOnboarding() {
        hasSeenOnboarding = true
        persist()
    }

    /** There is no server yet, so this only opens a local session on this phone. */
    fun logIn(email: String, name: String? = null) {
        val cleanEmail = email.trim()
        if (!cleanEmail.equals(userProfile.email, ignoreCase = true)) {
            cartItems.clear()
            favorites.clear()
            orders.clear()
            userProfile = UserProfile(
                name = cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
                email = cleanEmail
            )
        }
        if (name != null) userProfile = userProfile.copy(name = name.trim())
        isLoggedIn = true
        persist()
    }

    fun logOut() {
        isLoggedIn = false
        showInMenu()
        persist()
    }

    fun updateProfile(name: String, email: String, phone: String, address: String) {
        // Reviews belong to an email, so they follow the user when it changes
        customerReviews.indices.filter { isMine(customerReviews[it]) }.forEach {
            customerReviews[it] = customerReviews[it].copy(authorEmail = email.trim(), authorName = name.trim())
        }
        userProfile = UserProfile(name.trim(), email.trim(), phone.trim(), address.trim())
        persist()
    }

    fun updateSettings(settings: AppSettings) {
        appSettings = settings
        persist()
    }

    private fun persist() = store.save(
        CafeState(
            hasSeenOnboarding, isLoggedIn, userProfile, appSettings,
            favorites.toList(), cartItems.toList(), orders.toList(), customerReviews.toList()
        )
    )

    companion object {
        val Factory = viewModelFactory {
            initializer { CafeViewModel(PrefsCafeStore(this[APPLICATION_KEY]!!), sampleReviews(SampleData.products)) }
        }
    }
}
