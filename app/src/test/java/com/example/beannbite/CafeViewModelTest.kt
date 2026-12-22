package com.example.beannbite

import com.example.beannbite.data.CafeState
import com.example.beannbite.data.CafeStateJson
import com.example.beannbite.data.CafeStore
import com.example.beannbite.data.ingredients
import com.example.beannbite.model.AppSettings
import com.example.beannbite.model.MenuCollection
import com.example.beannbite.model.Order
import com.example.beannbite.model.PasswordStrength
import com.example.beannbite.model.passwordStrength
import com.example.beannbite.model.asPrice
import com.example.beannbite.model.isValidEmail
import com.example.beannbite.model.isValidPhone
import com.example.beannbite.viewmodel.CafeViewModel
import org.junit.Assert.*
import org.junit.Test

class CafeViewModelTest {
    /** Goes through the real JSON format, so a second view model behaves like an app restart. */
    private class FakeStore : CafeStore {
        private var json: String? = null
        override fun load() = json?.let(CafeStateJson::decode) ?: CafeState()
        override fun save(state: CafeState) { json = CafeStateJson.encode(state) }
    }

    private val store = FakeStore()
    private val vm = CafeViewModel(store)
    private fun product(id: String) = vm.products.first { it.id == id }

    @Test fun priceIncludesSizeAddOnsAndQuantity() {
        val latte = product("4") // 720, Large +180
        vm.addToCart(latte, "Large", latte.addOns.take(2), 2) // +120 +150
        assertEquals((720 + 180 + 120 + 150) * 2, vm.cartSubtotal)
    }

    @Test fun sameExtrasInAnyOrderAreOneCartLine() {
        val p = product("2")
        vm.addToCart(p, "Regular", listOf(p.addOns[0], p.addOns[1]), 1)
        vm.addToCart(p, "Regular", listOf(p.addOns[1], p.addOns[0]), 1)
        vm.addToCart(p, "Large", emptyList(), 1)
        assertEquals(listOf(2, 1), vm.cartItems.map { it.quantity })
    }

    @Test fun quantityZeroRemovesItem() {
        vm.addToCart(product("1"), "Single", emptyList(), 1)
        vm.updateQuantity(vm.cartItems.single().cartItemId, 0)
        assertTrue(vm.cartItems.isEmpty())
    }

    @Test fun onlyDeliveryIsChargedAFee() {
        vm.addToCart(product("1"), "Single", emptyList(), 1)
        assertEquals(500, vm.placeOrder("A", "03001234567", "Street 1", Order.DELIVERY, "")!!.totalPrice)
        vm.addToCart(product("1"), "Single", emptyList(), 1)
        assertEquals(350, vm.placeOrder("A", "03001234567", "Street 1", Order.PICKUP, "")!!.totalPrice)
    }

    @Test fun emptyCartCannotBeOrdered() {
        assertNull(vm.placeOrder("A", "03001234567", "Street 1", Order.DELIVERY, ""))
        assertTrue(vm.orders.isEmpty())
    }

    @Test fun everythingSurvivesRestart() {
        vm.completeOnboarding()
        vm.logIn("sam@example.com", "Sam Lee")
        vm.updateSettings(AppSettings(isDarkTheme = true, notificationsEnabled = true))
        vm.toggleFavorite("70")
        val p = product("3")
        vm.addToCart(p, "Large", p.addOns.take(1), 2)
        vm.placeOrder("Sam", "03001234567", "Street 1", Order.DELIVERY, "Less sugar")
        vm.addToCart(p, "Regular", p.addOns.take(2), 1)

        val restarted = CafeViewModel(store)
        assertTrue(restarted.hasSeenOnboarding && restarted.isLoggedIn)
        assertEquals(vm.userProfile, restarted.userProfile)
        assertEquals(vm.appSettings, restarted.appSettings)
        assertEquals(vm.favorites.toList(), restarted.favorites.toList())
        assertEquals(vm.cartItems.toList(), restarted.cartItems.toList())
        assertEquals(vm.orders.toList(), restarted.orders.toList())
    }

    @Test fun loggingBackInKeepsDataButAnotherAccountStartsClean() {
        vm.logIn("sam@example.com")
        vm.toggleFavorite("1")
        vm.logOut()
        vm.logIn("SAM@example.com")
        assertTrue(vm.isFavorite("1"))
        vm.logIn("kim@example.com")
        assertFalse(vm.isFavorite("1"))
        assertEquals("Kim", vm.userProfile.name)
    }

    @Test fun reviewsAreOnePerPersonAndSurviveRestart() {
        vm.logIn("sam@example.com", "Sam")
        vm.postReview("4", 2, "Too sweet")
        vm.postReview("4", 4, " Better this time ")
        assertEquals(1, vm.reviewsFor("4").size)
        assertEquals("Better this time", vm.myReview("4")!!.text)

        vm.logIn("kim@example.com")
        assertNull(vm.myReview("4"))
        vm.postReview("4", 5, "")
        assertEquals(4.5f, vm.ratings.getValue("4").average, 0.001f)
        assertEquals(listOf(0, 0, 0, 1, 1), vm.ratings.getValue("4").perStar)
        assertEquals(vm.reviewsFor("4"), CafeViewModel(store).reviewsFor("4"))

        vm.updateProfile("Kim", "kim2@example.com", "", "")
        assertEquals(5, vm.myReview("4")!!.stars)
        vm.deleteMyReview("4")
        assertEquals(listOf("sam@example.com"), vm.reviewsFor("4").map { it.authorEmail })
    }

    @Test fun dataSavedBeforeReviewsExistedStillLoads() {
        val old = org.json.JSONObject(CafeStateJson.encode(CafeState(isLoggedIn = true))).apply { remove("reviews") }
        assertTrue(CafeStateJson.decode(old.toString()).isLoggedIn)
    }

    @Test fun everyProductHasFullDetails() {
        vm.products.forEach { p ->
            assertTrue(p.name, p.ingredients().isNotEmpty())
            assertTrue(p.name, vm.relatedTo(p).isNotEmpty() && p !in vm.relatedTo(p))
        }
    }

    @Test fun menuFilters() {
        vm.showInMenu(category = "Burgers")
        assertTrue(vm.filteredProducts.isNotEmpty() && vm.filteredProducts.all { it.category == "Burgers" })
        vm.showInMenu(collection = MenuCollection.ChefPicks)
        assertTrue(vm.filteredProducts.all { it.isChefRecommendation })
        vm.showInMenu()
        vm.searchQuery = " croissant "
        assertTrue(vm.filteredProducts.any { it.name == "French Butter Croissant" })
        vm.searchQuery = "zzzz"
        assertTrue(vm.filteredProducts.isEmpty())
    }

    @Test fun catalogIsConsistent() {
        assertEquals(vm.products.size, vm.products.map { it.id }.toSet().size)
        vm.products.forEach { p ->
            assertTrue(p.name, p.category in vm.categories)
            assertTrue(p.name, p.availableSizes.isNotEmpty() && p.availableSizes.all { it in p.sizePrices })
        }
        vm.categories.drop(1).forEach { c -> assertTrue(c, vm.products.any { it.category == c }) }
        MenuCollection.entries.forEach { assertTrue(it.title, vm.productsIn(it).isNotEmpty()) }
    }

    @Test fun homeRowsAreFilledAndNeverRepeatAProduct() {
        val ids = vm.homeRows.values.flatten().map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        vm.homeRows.forEach { (collection, row) -> assertTrue(collection.title, row.size >= 3) }
    }

    @Test fun photosMatchProducts() {
        assertEquals(R.drawable.item_crispy_zinger_burger, product("73").image)
        assertEquals("every product has its own photo", vm.products.size, vm.products.map { it.image }.toSet().size)
    }

    @Test fun passwordStrengthLevels() {
        assertEquals(PasswordStrength.TooShort, passwordStrength("aB3!"))
        assertEquals(PasswordStrength.Weak, passwordStrength("abcdefgh"))
        assertEquals(PasswordStrength.Good, passwordStrength("secret1"))
        assertEquals(PasswordStrength.Strong, passwordStrength("Secret-latte1"))
    }

    @Test fun formattingAndValidation() {
        assertEquals("Rs. 1,250", 1250.asPrice())
        assertTrue(isValidEmail("a@b.co")); assertFalse(isValidEmail("a@b"))
        assertTrue(isValidPhone("+92 300 1234567")); assertFalse(isValidPhone("12")); assertFalse(isValidPhone("call me 1234567"))
    }
}
