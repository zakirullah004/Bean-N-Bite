package com.example.beannbite.model

import java.util.Locale

fun Int.asPrice(): String = "Rs. " + String.format(Locale.US, "%,d", this)

private val emailPattern = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

fun isValidEmail(value: String): Boolean = emailPattern.matches(value.trim())

fun isValidPhone(value: String): Boolean =
    value.all { it.isDigit() || it in "+-() " } && value.count { it.isDigit() } in 7..15

enum class PasswordStrength(val label: String) { TooShort("Too short"), Weak("Weak"), Good("Good"), Strong("Strong") }

fun passwordStrength(password: String): PasswordStrength {
    if (password.length < 6) return PasswordStrength.TooShort
    val variety = listOf(
        password.any { it.isLowerCase() },
        password.any { it.isUpperCase() },
        password.any { it.isDigit() },
        password.any { !it.isLetterOrDigit() }
    ).count { it }
    return when {
        password.length >= 10 && variety >= 3 -> PasswordStrength.Strong
        variety >= 2 -> PasswordStrength.Good
        else -> PasswordStrength.Weak
    }
}
