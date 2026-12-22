package com.example.beannbite.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.beannbite.R
import com.example.beannbite.model.Product
import com.example.beannbite.ui.components.*
import com.example.beannbite.viewmodel.ALL_CATEGORIES
import com.example.beannbite.viewmodel.CafeViewModel

@Composable
fun MenuScreen(
    viewModel: CafeViewModel,
    onOpenCart: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onQuickAdd: (Product) -> Unit
) {
    val focus = LocalFocusManager.current
    val gridState = rememberLazyGridState()
    val chipState = rememberLazyListState()
    val filter = "${viewModel.selectedCollection}|${viewModel.selectedCategory}|${viewModel.searchQuery}"

    // Start from the top when the filter changes, but keep the position when coming back from a product
    var shownFilter by rememberSaveable { mutableStateOf(filter) }
    LaunchedEffect(filter) {
        if (filter != shownFilter) {
            shownFilter = filter
            gridState.scrollToItem(0)
        }
    }
    LaunchedEffect(viewModel.selectedCategory) {
        chipState.animateScrollToItem(viewModel.categories.indexOf(viewModel.selectedCategory).coerceAtLeast(0))
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        ScreenHeader(viewModel.selectedCollection?.title ?: "Menu") {
            CartButton(viewModel.cartItemCount, onOpenCart)
        }
        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.searchQuery = it },
            placeholder = { Text("Search the menu") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (viewModel.searchQuery.isEmpty()) null else {
                {
                    IconButton(onClick = { viewModel.searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = ScreenPadding),
            shape = MaterialTheme.shapes.medium,
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
            colors = cafeFieldColors()
        )
        LazyRow(
            state = chipState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = ScreenPadding, vertical = 14.dp)
        ) {
            items(viewModel.categories) { category ->
                CategoryChip(
                    text = category,
                    photo = if (category == ALL_CATEGORIES) null else viewModel.categoryPhoto(category),
                    selected = viewModel.selectedCollection == null && viewModel.selectedCategory == category,
                    onClick = {
                        viewModel.selectedCollection = null
                        viewModel.selectedCategory = category
                    }
                )
            }
        }
        val products = viewModel.filteredProducts
        if (products.isEmpty()) {
            EmptyState(
                photo = R.drawable.item_espresso,
                title = "Nothing matches that",
                subtitle = "Try a different word, or look through the whole menu.",
                buttonText = "Show full menu",
                onButtonClick = {
                    focus.clearFocus()
                    viewModel.showInMenu()
                }
            )
        } else {
            // The full menu reads as sections; a filtered one is already a single section
            val showSections = viewModel.selectedCategory == ALL_CATEGORIES &&
                viewModel.selectedCollection == null && viewModel.searchQuery.isBlank()
            ProductGrid(products, viewModel, onOpenProduct, onQuickAdd, gridState, showSections)
        }
    }
}

@Composable
fun ProductGrid(
    products: List<Product>,
    viewModel: CafeViewModel,
    onOpenProduct: (String) -> Unit,
    onQuickAdd: (Product) -> Unit,
    state: LazyGridState = rememberLazyGridState(),
    showSections: Boolean = false
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(150.dp),
        state = state,
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(start = ScreenPadding, end = ScreenPadding, bottom = 24.dp)
    ) {
        val groups = if (showSections) products.groupBy { it.category } else mapOf("" to products)
        groups.forEach { (category, group) ->
            if (showSections) {
                item(key = "title-$category", span = { GridItemSpan(maxLineSpan) }, contentType = "title") {
                    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            category,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            if (group.size == 1) "1 item" else "${group.size} items",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            // An odd one out gets a full-width card, so sections never end with a gap
            val wideFirst = showSections && group.size % 2 == 1
            items(
                group, key = { it.id },
                span = { GridItemSpan(if (wideFirst && it === group.first()) maxLineSpan else 1) },
                contentType = { if (wideFirst && it === group.first()) "wide" else "card" }
            ) { product ->
                val inCart = viewModel.cartCounts[product.id] ?: 0
                if (wideFirst && product === group.first()) {
                    ProductRowCard(product, inCart, viewModel.ratings[product.id], { onOpenProduct(product.id) }, { onQuickAdd(product) })
                } else {
                    ProductCard(
                        product = product,
                        isFavorite = viewModel.isFavorite(product.id),
                        inCart = inCart,
                        rating = viewModel.ratings[product.id],
                        onFavoriteClick = { viewModel.toggleFavorite(product.id) },
                        onCardClick = { onOpenProduct(product.id) },
                        onAddToCart = { onQuickAdd(product) }
                    )
                }
            }
        }
    }
}
