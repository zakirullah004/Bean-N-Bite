package com.example.beannbite.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.beannbite.R
import com.example.beannbite.model.Order
import com.example.beannbite.ui.components.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(orders: List<Order>, onBrowseMenu: () -> Unit) {
    val dateFormat = remember { SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()) }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Orders")
        if (orders.isEmpty()) {
            EmptyState(
                photo = R.drawable.item_chunky_choc_chip_cookie,
                title = "No orders yet",
                subtitle = "Once you place an order you can look back at it here.",
                buttonText = "Browse the menu",
                onButtonClick = onBrowseMenu
            )
            return@Column
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, top = 4.dp, bottom = 24.dp)
        ) {
            items(orders, key = { it.orderId }) { order ->
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(order.orderId, style = MaterialTheme.typography.titleLarge)
                            Text(
                                dateFormat.format(Date(order.timestamp)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Text(
                                order.status,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    order.items.forEach { OrderLine(it) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    PriceRow(order.orderType, order.deliveryFee)
                    PriceRow("Total", order.totalPrice, isTotal = true)
                    if (order.address.isNotEmpty()) Detail("Deliver to ${order.address}")
                    if (order.orderNotes.isNotEmpty()) Detail("Notes: ${order.orderNotes}")
                }
            }
        }
    }
}

@Composable
private fun Detail(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}
