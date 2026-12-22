package com.example.beannbite.model

import java.util.UUID

data class CartItem(
    val cartItemId: String = UUID.randomUUID().toString(),
    val product: Product,
    val selectedSize: String,
    val selectedAddOns: List<AddOn>,
    val quantity: Int
) {
    val unitPrice: Int
        get() {
            val sizeExtra = product.sizePrices[selectedSize] ?: 0
            val addOnsTotal = selectedAddOns.sumOf { it.price }
            return product.basePrice + sizeExtra + addOnsTotal
        }

    val totalPrice: Int
        get() = unitPrice * quantity
}
