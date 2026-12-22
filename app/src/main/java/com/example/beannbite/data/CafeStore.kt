package com.example.beannbite.data

import android.content.Context
import com.example.beannbite.model.AppSettings
import com.example.beannbite.model.CartItem
import com.example.beannbite.model.Order
import com.example.beannbite.model.Review
import com.example.beannbite.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

/** Everything that has to survive the app being closed. */
data class CafeState(
    val hasSeenOnboarding: Boolean = false,
    val isLoggedIn: Boolean = false,
    val profile: UserProfile = UserProfile(),
    val settings: AppSettings = AppSettings(),
    val favorites: List<String> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val orders: List<Order> = emptyList(),
    val reviews: List<Review> = emptyList()
)

interface CafeStore {
    fun load(): CafeState
    fun save(state: CafeState)
}

class PrefsCafeStore(context: Context) : CafeStore {
    private val prefs = context.applicationContext.getSharedPreferences("cafe", Context.MODE_PRIVATE)

    override fun load(): CafeState =
        prefs.getString(KEY, null)
            ?.let { runCatching { CafeStateJson.decode(it) }.getOrNull() }
            ?: CafeState()

    override fun save(state: CafeState) {
        prefs.edit().putString(KEY, CafeStateJson.encode(state)).apply()
    }

    private companion object {
        const val KEY = "state"
    }
}

object CafeStateJson {
    fun encode(state: CafeState): String = JSONObject()
        .put("onboarded", state.hasSeenOnboarding)
        .put("loggedIn", state.isLoggedIn)
        .put(
            "profile", JSONObject()
                .put("name", state.profile.name)
                .put("email", state.profile.email)
                .put("phone", state.profile.phone)
                .put("address", state.profile.address)
        )
        .put("dark", state.settings.isDarkTheme ?: JSONObject.NULL)
        .put("notifications", state.settings.notificationsEnabled)
        .put("favorites", JSONArray(state.favorites))
        .put("cart", encodeItems(state.cart))
        .put("orders", JSONArray(state.orders.map(::encodeOrder)))
        .put("reviews", JSONArray(state.reviews.map(::encodeReview)))
        .toString()

    fun decode(text: String): CafeState {
        val json = JSONObject(text)
        val profile = json.getJSONObject("profile")
        return CafeState(
            hasSeenOnboarding = json.getBoolean("onboarded"),
            isLoggedIn = json.getBoolean("loggedIn"),
            profile = UserProfile(
                name = profile.getString("name"),
                email = profile.getString("email"),
                phone = profile.getString("phone"),
                address = profile.getString("address")
            ),
            settings = AppSettings(
                isDarkTheme = if (json.isNull("dark")) null else json.getBoolean("dark"),
                notificationsEnabled = json.getBoolean("notifications")
            ),
            favorites = json.getJSONArray("favorites").let { a -> List(a.length()) { a.getString(it) } },
            cart = decodeItems(json.getJSONArray("cart")),
            orders = json.getJSONArray("orders").let { a -> List(a.length()) { decodeOrder(a.getJSONObject(it)) } },
            // Missing in data saved before reviews existed
            reviews = json.optJSONArray("reviews")
                ?.let { a -> List(a.length()) { decodeReview(a.getJSONObject(it)) } }.orEmpty()
        )
    }

    private fun encodeItems(items: List<CartItem>) = JSONArray(items.map { item ->
        JSONObject()
            .put("id", item.cartItemId)
            .put("product", item.product.id)
            .put("size", item.selectedSize)
            .put("addOns", JSONArray(item.selectedAddOns.map { it.name }))
            .put("quantity", item.quantity)
    })

    /** Items whose product has since left the menu are dropped. */
    private fun decodeItems(array: JSONArray): List<CartItem> = (0 until array.length()).mapNotNull { i ->
        val json = array.getJSONObject(i)
        val product = SampleData.products.find { it.id == json.getString("product") } ?: return@mapNotNull null
        val names = json.getJSONArray("addOns").let { a -> List(a.length()) { a.getString(it) } }
        CartItem(
            cartItemId = json.getString("id"),
            product = product,
            selectedSize = json.getString("size"),
            selectedAddOns = product.addOns.filter { it.name in names },
            quantity = json.getInt("quantity")
        )
    }

    private fun encodeReview(review: Review) = JSONObject()
        .put("product", review.productId)
        .put("email", review.authorEmail)
        .put("name", review.authorName)
        .put("stars", review.stars)
        .put("text", review.text)
        .put("time", review.timestamp)

    private fun decodeReview(json: JSONObject) = Review(
        productId = json.getString("product"),
        authorEmail = json.getString("email"),
        authorName = json.getString("name"),
        stars = json.getInt("stars"),
        text = json.getString("text"),
        timestamp = json.getLong("time")
    )

    private fun encodeOrder(order: Order) = JSONObject()
        .put("id", order.orderId)
        .put("items", encodeItems(order.items))
        .put("fee", order.deliveryFee)
        .put("total", order.totalPrice)
        .put("name", order.customerName)
        .put("phone", order.phone)
        .put("address", order.address)
        .put("type", order.orderType)
        .put("notes", order.orderNotes)
        .put("time", order.timestamp)
        .put("status", order.status)

    private fun decodeOrder(json: JSONObject) = Order(
        orderId = json.getString("id"),
        items = decodeItems(json.getJSONArray("items")),
        deliveryFee = json.getInt("fee"),
        totalPrice = json.getInt("total"),
        customerName = json.getString("name"),
        phone = json.getString("phone"),
        address = json.getString("address"),
        orderType = json.getString("type"),
        orderNotes = json.getString("notes"),
        timestamp = json.getLong("time"),
        status = json.getString("status")
    )
}
