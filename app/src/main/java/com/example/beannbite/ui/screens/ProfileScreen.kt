package com.example.beannbite.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.beannbite.model.UserProfile
import com.example.beannbite.model.isValidEmail
import com.example.beannbite.model.isValidPhone
import com.example.beannbite.ui.components.*
import com.example.beannbite.viewmodel.CafeViewModel

@Composable
fun ProfileScreen(viewModel: CafeViewModel, onOpenSettings: () -> Unit) {
    val profile = viewModel.userProfile
    val focus = LocalFocusManager.current

    var name by rememberSaveable { mutableStateOf(profile.name) }
    var email by rememberSaveable { mutableStateOf(profile.email) }
    var phone by rememberSaveable { mutableStateOf(profile.phone) }
    var address by rememberSaveable { mutableStateOf(profile.address) }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    // Checkout can fill in a missing phone or address after this tab was first opened
    LaunchedEffect(profile) {
        if (phone.isBlank()) phone = profile.phone
        if (address.isBlank()) address = profile.address
    }

    val nameError = if (name.isNotBlank()) null else "Enter your name"
    val emailError = if (isValidEmail(email)) null else "Enter an email like name@example.com"
    val phoneError = if (phone.isBlank() || isValidPhone(phone)) null else "Check this phone number"
    val hasChanges = UserProfile(name.trim(), email.trim(), phone.trim(), address.trim()) != profile

    Column(Modifier.fillMaxSize().imePadding()) {
        ScreenHeader("Profile") {
            CircleButton(onOpenSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings") }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    Modifier.size(72.dp), shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(profile.name.take(1).uppercase(), style = MaterialTheme.typography.headlineLarge)
                    }
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        profile.name,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        profile.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
            }
            CafeTextField(
                name, { name = it }, "Full name",
                error = nameError.takeIf { showErrors },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next)
            )
            CafeTextField(
                email, { email = it }, "Email",
                error = emailError.takeIf { showErrors },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
            )
            CafeTextField(
                phone, { phone = it }, "Phone number",
                error = phoneError.takeIf { showErrors },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
            )
            CafeTextField(
                address, { address = it }, "Delivery address",
                singleLine = false,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            Spacer(Modifier.height(4.dp))
            PrimaryButton(
                if (hasChanges) "Save changes" else "Saved",
                onClick = {
                    if (nameError == null && emailError == null && phoneError == null) {
                        viewModel.updateProfile(name, email, phone, address)
                        showErrors = false
                        focus.clearFocus()
                    } else {
                        showErrors = true
                    }
                },
                enabled = hasChanges,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
