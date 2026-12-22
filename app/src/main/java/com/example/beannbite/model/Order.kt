package com.example.beannbite.model

data class Order(
    val orderId: String,
    val items: List<CartItem>,
    val deliveryFee: Int,
    val totalPrice: Int,
    val customerName: String,
    val phone: String,
    val address: String,
    val orderType: String, // DELIVERY or PICKUP
    val orderNotes: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Order placed"
) {
    companion object {
        const val DELIVERY = "Delivery"
        const val PICKUP = "Pickup"
    }
}
