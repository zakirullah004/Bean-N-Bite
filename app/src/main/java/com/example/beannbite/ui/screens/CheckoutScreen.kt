package com.example.beannbite.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.beannbite.R
import com.example.beannbite.model.CartItem
import com.example.beannbite.model.Order
import com.example.beannbite.model.asPrice
import com.example.beannbite.model.isValidPhone
import com.example.beannbite.ui.components.*
import com.example.beannbite.viewmodel.CafeViewModel

@Composable
fun CheckoutScreen(viewModel: CafeViewModel, onBack: () -> Unit, onOrderPlaced: (Order) -> Unit) {
    // Placing the order empties the cart; keep showing what was ordered while this screen fades out
    val items = remember { viewModel.cartItems.toList() }
    val subtotal = items.sumOf { it.totalPrice }

    var orderType by rememberSaveable { mutableStateOf(Order.DELIVERY) }
    var name by rememberSaveable { mutableStateOf(viewModel.userProfile.name) }
    var phone by rememberSaveable { mutableStateOf(viewModel.userProfile.phone) }
    var address by rememberSaveable { mutableStateOf(viewModel.userProfile.address) }
    var notes by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    val isDelivery = orderType == Order.DELIVERY
    val fee = viewModel.deliveryFeeFor(orderType)
    val nameError = if (name.isNotBlank()) null else "Enter your name"
    val phoneError = if (isValidPhone(phone)) null else "Enter a phone number we can reach you on"
    val addressError = if (!isDelivery || address.isNotBlank()) null else "Enter a delivery address"

    val isValid = nameError == null && phoneError == null && addressError == null

    Column(Modifier.fillMaxSize().imePadding()) {
        ScreenHeader("Checkout", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OrderTypeOption(Order.DELIVERY, R.drawable.ic_delivery, orderType, viewModel, Modifier.weight(1f)) { orderType = it }
                OrderTypeOption(Order.PICKUP, R.drawable.ic_bag, orderType, viewModel, Modifier.weight(1f)) { orderType = it }
            }
            Heading("Your details")
            CafeTextField(
                name, { name = it }, "Full name",
                error = nameError.takeIf { showErrors },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )
            CafeTextField(
                phone, { phone = it }, "Phone number",
                error = phoneError.takeIf { showErrors },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
            )
            if (isDelivery) {
                CafeTextField(
                    address, { address = it }, "Delivery address",
                    error = addressError.takeIf { showErrors },
                    singleLine = false,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
            }
            CafeTextField(
                notes, { notes = it }, "Notes (optional)",
                placeholder = if (isDelivery) "Less sugar, ring the doorbell" else "Less sugar",
                singleLine = false,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
            Heading("Order summary")
            Panel {
                items.forEach { OrderLine(it) }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PriceRow("Subtotal", subtotal)
                PriceRow(if (isDelivery) "Delivery" else "Pickup", fee)
            }
        }
        BottomPanel {
            PriceRow("Total", subtotal + fee, isTotal = true)
            if (showErrors && !isValid) {
                Text(
                    "Check the details marked in red above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
            PrimaryButton(
                "Place order",
                onClick = {
                    if (isValid) {
                        viewModel.placeOrder(name, phone, address, orderType, notes)?.let(onOrderPlaced)
                    } else {
                        showErrors = true
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OrderTypeOption(
    type: String,
    icon: Int,
    selectedType: String,
    viewModel: CafeViewModel,
    modifier: Modifier,
    onSelect: (String) -> Unit
) {
    OptionBox(selected = type == selectedType, onClick = { onSelect(type) }, modifier = modifier) {
        Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(8.dp))
        Text(type, style = MaterialTheme.typography.titleMedium)
        val fee = viewModel.deliveryFeeFor(type)
        Text(if (fee == 0) "Free" else fee.asPrice(), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 12.dp)
    )
}

@Composable
fun OrderLine(item: CartItem) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "${item.quantity}×",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.widthIn(min = 24.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(item.product.name, style = MaterialTheme.typography.titleSmall)
            val options = item.optionsText()
            if (options.isNotEmpty()) {
                Text(options, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(item.totalPrice.asPrice(), style = MaterialTheme.typography.bodyMedium)
    }
}
