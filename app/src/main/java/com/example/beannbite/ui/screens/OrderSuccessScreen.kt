package com.example.beannbite.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.beannbite.model.Order
import com.example.beannbite.ui.components.*

@Composable
fun OrderSuccessScreen(order: Order?, onBackToHome: () -> Unit, onViewOrders: () -> Unit) {
    val pop = remember { Animatable(0.4f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)) }

    Column(Modifier.fillMaxSize().systemBarsPadding().padding(24.dp)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(104.dp).scale(pop.value),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(52.dp))
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                "Order placed",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            if (order != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Thanks, ${order.customerName.substringBefore(" ")}. Your order number is ${order.orderId}.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(28.dp))
                Panel {
                    order.items.forEach { OrderLine(it) }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    PriceRow(order.orderType, order.deliveryFee)
                    PriceRow("Total", order.totalPrice, isTotal = true)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("View my orders", onViewOrders, Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        SecondaryButton("Back to home", onBackToHome, Modifier.fillMaxWidth())
    }
}
