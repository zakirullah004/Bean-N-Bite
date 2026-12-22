package com.example.beannbite.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.beannbite.R
import com.example.beannbite.model.Product
import com.example.beannbite.ui.components.CartButton
import com.example.beannbite.ui.components.EmptyState
import com.example.beannbite.ui.components.ScreenHeader
import com.example.beannbite.viewmodel.CafeViewModel

@Composable
fun FavoritesScreen(
    viewModel: CafeViewModel,
    onOpenCart: () -> Unit,
    onBrowseMenu: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onQuickAdd: (Product) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader("Favorites") { CartButton(viewModel.cartItemCount, onOpenCart) }
        if (viewModel.favoriteProducts.isEmpty()) {
            EmptyState(
                photo = R.drawable.item_vanilla_dream_cupcake,
                title = "No favorites yet",
                subtitle = "Tap the heart on anything you like and it will be saved here.",
                buttonText = "Browse the menu",
                onButtonClick = onBrowseMenu
            )
        } else {
            ProductGrid(viewModel.favoriteProducts, viewModel, onOpenProduct, onQuickAdd)
        }
    }
}
