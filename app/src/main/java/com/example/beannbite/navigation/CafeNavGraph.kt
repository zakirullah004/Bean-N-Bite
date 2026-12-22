package com.example.beannbite.navigation

import android.app.Activity
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.beannbite.data.OrderNotifier
import com.example.beannbite.model.Product
import com.example.beannbite.ui.components.BottomNavBar
import com.example.beannbite.ui.screens.*
import com.example.beannbite.viewmodel.CafeViewModel
import kotlinx.coroutines.launch

private val tabRoutes = listOf(
    Screen.Home.route, Screen.Menu.route, Screen.Favorites.route, Screen.Orders.route, Screen.Profile.route
)

/** Screens with a dark photo or colour behind the status bar, which need light icons in both themes. */
private val darkHeaderRoutes = setOf(
    Screen.Splash.route, Screen.Onboarding.route, Screen.Login.route, Screen.ProductDetail.route
)

@Composable
fun CafeNavGraph(viewModel: CafeViewModel, darkTheme: Boolean) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    val view = LocalView.current
    val darkStatusIcons = !darkTheme && currentRoute !in darkHeaderRoutes
    SideEffect {
        (view.context as? Activity)?.window?.let { window ->
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = darkStatusIcons
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    // Switching between tabs keeps each tab's scroll position
    fun openTab(route: String) = navController.navigate(route) {
        popUpTo(Screen.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    // From a screen above the tabs: drop those screens instead of saving them with the tab
    fun leaveToTab(route: String) = navController.navigate(route) {
        popUpTo(Screen.Home.route)
        launchSingleTop = true
    }

    fun replaceAll(route: String) = navController.navigate(route) {
        popUpTo(navController.graph.id) { inclusive = true }
        launchSingleTop = true
    }

    fun openProduct(id: String) = navController.navigate(Screen.ProductDetail.createRoute(id)) { launchSingleTop = true }
    fun openCart() = navController.navigate(Screen.Cart.route) { launchSingleTop = true }

    fun confirmAdded(name: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar("$name added", actionLabel = "View cart", duration = SnackbarDuration.Short)
            if (result == SnackbarResult.ActionPerformed) openCart()
        }
    }

    fun quickAdd(product: Product) {
        viewModel.addToCart(product, product.availableSizes.first(), emptyList(), 1)
        confirmAdded(product.name)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { if (currentRoute in tabRoutes) BottomNavBar(currentRoute, ::openTab) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
            enterTransition = { fadeIn(tween(220)) },
            exitTransition = { fadeOut(tween(160)) }
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onFinished = {
                        replaceAll(
                            when {
                                viewModel.isLoggedIn -> Screen.Home.route
                                viewModel.hasSeenOnboarding -> Screen.Login.route
                                else -> Screen.Onboarding.route
                            }
                        )
                    }
                )
            }
            composable(Screen.Onboarding.route) {
                OnboardingScreen(
                    onFinish = {
                        viewModel.completeOnboarding()
                        replaceAll(Screen.Login.route)
                    }
                )
            }
            composable(Screen.Login.route) {
                AuthScreen(
                    savedEmail = viewModel.userProfile.email,
                    onLogin = { email ->
                        viewModel.logIn(email)
                        replaceAll(Screen.Home.route)
                    },
                    onSignup = { name, email ->
                        viewModel.logIn(email, name)
                        replaceAll(Screen.Home.route)
                    }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenCart = ::openCart,
                    onOpenSearch = {
                        viewModel.showInMenu()
                        openTab(Screen.Menu.route)
                    },
                    onOpenCategory = {
                        viewModel.showInMenu(category = it)
                        openTab(Screen.Menu.route)
                    },
                    onOpenCollection = {
                        viewModel.showInMenu(collection = it)
                        openTab(Screen.Menu.route)
                    },
                    onOpenProduct = ::openProduct,
                    onQuickAdd = ::quickAdd
                )
            }
            composable(Screen.Menu.route) {
                MenuScreen(viewModel, onOpenCart = ::openCart, onOpenProduct = ::openProduct, onQuickAdd = ::quickAdd)
            }
            composable(Screen.ProductDetail.route) { entry ->
                val product = viewModel.products.find { it.id == entry.arguments?.getString("productId") }
                if (product == null) {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                } else {
                    ProductDetailScreen(
                        product = product,
                        viewModel = viewModel,
                        // Not single-top: each product needs its own size, extras and scroll position
                        onOpenProduct = { navController.navigate(Screen.ProductDetail.createRoute(it)) },
                        onToggleFavorite = { viewModel.toggleFavorite(product.id) },
                        onBack = { navController.popBackStack(Screen.ProductDetail.route, inclusive = true) },
                        onAddToCart = { size, addOns, quantity ->
                            viewModel.addToCart(product, size, addOns, quantity)
                            navController.popBackStack(Screen.ProductDetail.route, inclusive = true)
                            confirmAdded(product.name)
                        }
                    )
                }
            }
            composable(Screen.Cart.route) {
                CartScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack(Screen.Cart.route, inclusive = true) },
                    onCheckout = { navController.navigate(Screen.Checkout.route) { launchSingleTop = true } },
                    onBrowseMenu = {
                        viewModel.showInMenu()
                        leaveToTab(Screen.Menu.route)
                    }
                )
            }
            composable(Screen.Checkout.route) {
                CheckoutScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack(Screen.Checkout.route, inclusive = true) },
                    onOrderPlaced = { order ->
                        if (viewModel.appSettings.notificationsEnabled) OrderNotifier.orderPlaced(context, order)
                        navController.navigate(Screen.OrderSuccess.createRoute(order.orderId)) {
                            popUpTo(Screen.Home.route)
                        }
                    }
                )
            }
            composable(Screen.OrderSuccess.route) { entry ->
                OrderSuccessScreen(
                    order = viewModel.orders.find { it.orderId == entry.arguments?.getString("orderId") },
                    onBackToHome = { navController.popBackStack(Screen.Home.route, inclusive = false) },
                    onViewOrders = { leaveToTab(Screen.Orders.route) }
                )
            }
            composable(Screen.Orders.route) {
                OrdersScreen(
                    orders = viewModel.orders,
                    onBrowseMenu = {
                        viewModel.showInMenu()
                        openTab(Screen.Menu.route)
                    }
                )
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    viewModel = viewModel,
                    onOpenCart = ::openCart,
                    onBrowseMenu = {
                        viewModel.showInMenu()
                        openTab(Screen.Menu.route)
                    },
                    onOpenProduct = ::openProduct,
                    onQuickAdd = ::quickAdd
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    onOpenSettings = { navController.navigate(Screen.Settings.route) { launchSingleTop = true } }
                )
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    settings = viewModel.appSettings,
                    darkTheme = darkTheme,
                    onSettingsChange = viewModel::updateSettings,
                    onBack = { navController.popBackStack(Screen.Settings.route, inclusive = true) },
                    onLogout = {
                        viewModel.logOut()
                        replaceAll(Screen.Login.route)
                        // Forget per-tab state so the next person starts fresh
                        tabRoutes.forEach { navController.clearBackStack(it) }
                    }
                )
            }
        }
    }
}
