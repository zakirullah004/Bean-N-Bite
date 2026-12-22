package com.example.beannbite.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.beannbite.R
import com.example.beannbite.model.CartItem
import com.example.beannbite.model.asPrice
import com.example.beannbite.ui.components.*
import com.example.beannbite.viewmodel.CafeViewModel
import com.example.beannbite.viewmodel.DELIVERY_FEE

/** "Large, Oat Milk, Vanilla Syrup", or empty when the item has no options. */
fun CartItem.optionsText(): String =
    (listOf(selectedSize).filter { product.availableSizes.size > 1 } + selectedAddOns.map { it.name }).joinToString()

@Composable
fun CartScreen(viewModel: CafeViewModel, onBack: () -> Unit, onCheckout: () -> Unit, onBrowseMenu: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Your cart", onBack = onBack)
        if (viewModel.cartItems.isEmpty()) {
            EmptyState(
                photo = R.drawable.item_espresso,
                title = "Your cart is empty",
                subtitle = "Add a coffee or something to eat and it will show up here.",
                buttonText = "Browse the menu",
                onButtonClick = onBrowseMenu
            )
            return@Column
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, top = 4.dp, bottom = 20.dp)
        ) {
            items(viewModel.cartItems, key = { it.cartItemId }) { item ->
                CartRow(
                    item = item,
                    onQuantityChange = { viewModel.updateQuantity(item.cartItemId, it) },
                    onRemove = { viewModel.removeFromCart(item.cartItemId) },
                    modifier = Modifier.animateItem()
                )
            }
        }
        BottomPanel {
            PriceRow("Subtotal", viewModel.cartSubtotal, isTotal = true)
            Text(
                "Delivery adds ${DELIVERY_FEE.asPrice()}. Pickup is free.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            PrimaryButton("Go to checkout", onCheckout, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun CartRow(
    item: CartItem,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
        Row(Modifier.padding(12.dp)) {
            Photo(
                item.product.image, contentDescription = null,
                modifier = Modifier.size(88.dp).clip(MaterialTheme.shapes.medium)
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row {
                    Column(Modifier.weight(1f).padding(top = 4.dp)) {
                        Text(item.product.name, style = MaterialTheme.typography.titleMedium)
                        val options = item.optionsText()
                        if (options.isNotEmpty()) {
                            Text(
                                options,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onRemove, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Default.Delete, "Remove ${item.product.name}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item.totalPrice.asPrice(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    QuantityStepper(
                        quantity = item.quantity,
                        onIncrement = { onQuantityChange(item.quantity + 1) },
                        onDecrement = { onQuantityChange(item.quantity - 1) }
                    )
                }
            }
        }
    }
}
