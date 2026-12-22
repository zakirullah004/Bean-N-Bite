package com.example.beannbite

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Walks through the app the way a new customer would, on a real device or emulator. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class OrderFlowTest {
    @get:Rule val compose = createEmptyComposeRule()

    @Before fun clearSavedState() {
        InstrumentationRegistry.getInstrumentation().targetContext
            .getSharedPreferences("cafe", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text), 8_000)
    private fun tap(text: String) { waitFor(text); compose.onAllNodesWithText(text).onFirst().performClick() }
    private fun tapIcon(description: String) = compose.onAllNodesWithContentDescription(description).onFirst().performClick()
    private fun type(label: String, value: String) =
        compose.onNode(hasSetTextAction() and hasText(label)).performScrollTo().performTextReplacement(value)

    @Test fun newCustomerCanOrderAndComeBack() {
        val app = ActivityScenario.launch(MainActivity::class.java)

        // Onboarding and sign up, including rejected input
        tap("Skip")
        tap("Log in") // switch modes and back
        waitFor("Welcome back")
        tap("Sign up")
        waitFor("Create your account")
        compose.onNodeWithText("Create account").performScrollTo().performClick()
        waitFor("Enter your name")
        type("Full name", "Sam Lee")
        type("Email", "sam@example.com")
        type("Password", "secret1")
        type("Confirm password", "secret1")
        compose.onNodeWithText("Create account").performScrollTo().performClick()
        waitFor("Search the menu")
        compose.onNodeWithText(", Sam", substring = true).assertExists()

        // Find and customise a product
        tap("Menu")
        compose.waitUntilAtLeastOneExists(hasSetTextAction(), 5_000)
        compose.onNode(hasSetTextAction()).performTextInput("Iced Spanish")
        tapIcon("Save Iced Spanish Latte to favorites")
        tap("Iced Spanish Latte")
        waitFor("Size")
        compose.onNodeWithContentDescription("4 stars").performScrollTo().performClick()
        waitFor("Post review")
        type("Your review (optional)", "Lovely")
        compose.onNodeWithText("Post review").performScrollTo().performClick()
        waitFor("Sam Lee (you)")
        compose.onNodeWithText("Large").performScrollTo().performClick()
        compose.onNodeWithText("Oat Milk").performScrollTo().performClick()
        tapIcon("Increase quantity")
        tap("Add · Rs. 2,180") // (760 + 180 + 150) * 2

        // Cart and checkout
        tap("View cart")
        waitFor("Your cart")
        compose.onNodeWithText("Large, Oat Milk").assertExists()
        tap("Go to checkout")
        tap("Place order")
        waitFor("Enter a delivery address")
        type("Phone number", "0300 1234567")
        type("Delivery address", "12 Canal Road")
        compose.onNodeWithText("Rs. 2,330").assertExists()
        compose.onNodeWithText("Pickup").performScrollTo().performClick()
        compose.waitUntilAtLeastOneExists(hasText("Free"), 3_000)
        tap("Place order")
        waitFor("Order placed")
        tap("View my orders")
        waitFor("Orders")
        compose.onNodeWithText("Rs. 2,330").assertDoesNotExist()

        // Every tab and settings
        tap("Favorites")
        compose.waitUntilAtLeastOneExists(hasText("Iced Spanish Latte"), 5_000)
        tap("Profile")
        waitFor("sam@example.com")
        tapIcon("Settings")
        tap("Dark theme")
        app.close()

        // Restart: still logged in, data still there
        ActivityScenario.launch(MainActivity::class.java)
        waitFor("Search the menu")
        tap("Orders")
        waitFor("Pickup")

        // Log out
        tap("Profile")
        tapIcon("Settings")
        tap("Log out")
        waitFor("Log out?")
        compose.onAllNodesWithText("Log out").onLast().performClick()
        waitFor("Welcome back")
    }
}
