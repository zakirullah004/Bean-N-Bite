package com.example.beannbite.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.beannbite.R
import com.example.beannbite.model.MenuCollection
import com.example.beannbite.model.Product
import com.example.beannbite.model.asPrice
import com.example.beannbite.ui.components.*
import com.example.beannbite.ui.theme.Espresso
import com.example.beannbite.ui.theme.Milk
import com.example.beannbite.viewmodel.ALL_CATEGORIES
import com.example.beannbite.viewmodel.CafeViewModel
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.absoluteValue

private class Feature(
    @param:DrawableRes val photo: Int, val title: String, val action: String, val category: String
)

private val features = listOf(
    Feature(R.drawable.item_iced_caramel_macchiato, "Iced coffee,\npoured slow", "See iced drinks", "Iced Drinks"),
    Feature(R.drawable.item_beef_cheese_smash_burger, "Hungry?\nGo for a burger", "See burgers", "Burgers"),
    Feature(R.drawable.item_almond_cream_croissant, "Flaky, golden\ncroissants", "See croissants", "Croissants"),
    Feature(R.drawable.item_nutella_swirl_cheesecake, "Always room\nfor cheesecake", "See cheesecakes", "Cheesecakes")
)

private fun greeting(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 5..11 -> "Good morning"
    in 12..16 -> "Good afternoon"
    else -> "Good evening"
}

@Composable
fun HomeScreen(
    viewModel: CafeViewModel,
    onOpenCart: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenCollection: (MenuCollection) -> Unit,
    onOpenProduct: (String) -> Unit,
    onQuickAdd: (Product) -> Unit
) {
    val rows = viewModel.homeRows

    @Composable
    fun PhotoRow(collection: MenuCollection) = LazyRow(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(horizontal = ScreenPadding)
    ) {
        items(rows.getValue(collection), key = { it.id }) { product ->
            ProductCard(
                product = product,
                isFavorite = viewModel.isFavorite(product.id),
                inCart = viewModel.cartCounts[product.id] ?: 0,
                rating = viewModel.ratings[product.id],
                onFavoriteClick = { viewModel.toggleFavorite(product.id) },
                onCardClick = { onOpenProduct(product.id) },
                onAddToCart = { onQuickAdd(product) },
                modifier = Modifier.width(176.dp)
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        item { HomeHeader(viewModel.userProfile.name, viewModel.cartItemCount, onOpenCart, onOpenSearch) }
        item { FeatureCarousel(onOpenCategory) }
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = ScreenPadding),
                modifier = Modifier.padding(top = 22.dp)
            ) {
                items(viewModel.categories.filter { it != ALL_CATEGORIES }) { category ->
                    CategoryTile(category, viewModel.categoryPhoto(category)) { onOpenCategory(category) }
                }
            }
        }

        item { SectionHeader(MenuCollection.Popular, onOpenCollection) }
        item { PhotoRow(MenuCollection.Popular) }

        item { SectionHeader(MenuCollection.BestSellers, onOpenCollection) }
        items(rows.getValue(MenuCollection.BestSellers).take(4), key = { "best-${it.id}" }) { product ->
            ProductRowCard(
                product = product,
                inCart = viewModel.cartCounts[product.id] ?: 0,
                rating = viewModel.ratings[product.id],
                onCardClick = { onOpenProduct(product.id) },
                onAddToCart = { onQuickAdd(product) },
                modifier = Modifier.padding(horizontal = ScreenPadding).padding(bottom = 12.dp)
            )
        }

        item { SectionHeader(MenuCollection.ChefPicks, onOpenCollection) }
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(horizontal = ScreenPadding)
            ) {
                items(rows.getValue(MenuCollection.ChefPicks), key = { it.id }) { product ->
                    PosterCard(product) { onOpenProduct(product.id) }
                }
            }
        }

        item { SectionHeader(MenuCollection.NewArrivals, onOpenCollection) }
        item { PhotoRow(MenuCollection.NewArrivals) }
        item { SectionHeader(MenuCollection.Seasonal, onOpenCollection) }
        item { PhotoRow(MenuCollection.Seasonal) }
    }
}

@Composable
private fun HomeHeader(name: String, cartCount: Int, onOpenCart: () -> Unit, onOpenSearch: () -> Unit) {
    Column(Modifier.padding(horizontal = ScreenPadding)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${greeting()}, ${name.substringBefore(" ")}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    "What are you craving?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.width(12.dp))
            CartButton(cartCount, onOpenCart)
        }
        Surface(
            onClick = onOpenSearch,
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(12.dp))
                Text(
                    "Search the menu",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(collection: MenuCollection, onOpen: (MenuCollection) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = ScreenPadding, end = 8.dp, top = 24.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            collection.title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        TextButton(onClick = { onOpen(collection) }) {
            Text("See all", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun CategoryTile(category: String, @DrawableRes photo: Int, onClick: () -> Unit) {
    Column(
        Modifier.width(88.dp).clip(MaterialTheme.shapes.medium).clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Photo(photo, contentDescription = null, modifier = Modifier.size(88.dp).clip(MaterialTheme.shapes.medium))
        Text(
            category,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

/** Tall photo with the name on top of it. */
@Composable
private fun PosterCard(product: Product, onClick: () -> Unit) {
    Box(
        Modifier.size(width = 232.dp, height = 288.dp).clip(MaterialTheme.shapes.large).clickable(onClick = onClick)
    ) {
        Photo(product.image, contentDescription = null, modifier = Modifier.fillMaxSize())
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(0.4f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.9f))
            )
        )
        Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
            Text(
                product.name, style = MaterialTheme.typography.headlineSmall, color = Color.White,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(product.basePrice.asPrice(), style = MaterialTheme.typography.titleMedium, color = Color(0xFFF3D9BD))
        }
    }
}

@Composable
private fun FeatureCarousel(onOpenCategory: (String) -> Unit) {
    val pager = rememberPagerState { features.size }
    val dragged by pager.interactionSource.collectIsDraggedAsState()
    LaunchedEffect(pager.settledPage, dragged) {
        if (!dragged) {
            delay(5000)
            pager.animateScrollToPage((pager.settledPage + 1) % features.size)
        }
    }
    Column(Modifier.padding(top = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = ScreenPadding),
            pageSpacing = 12.dp
        ) { index ->
            val feature = features[index]
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(248.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable { onOpenCategory(feature.category) }
            ) {
                Photo(
                    feature.photo, contentDescription = null,
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        // The photo eases out slightly as its page slides away
                        val away = (pager.currentPage - index + pager.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
                        scaleX = 1f + away * 0.14f
                        scaleY = scaleX
                    }
                )
                Box(
                    Modifier.fillMaxSize().background(
                        Brush.verticalGradient(0.25f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.88f))
                    )
                )
                Row(
                    Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(20.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        feature.title,
                        style = MaterialTheme.typography.headlineMedium, color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(shape = CircleShape, color = Milk, contentColor = Espresso) {
                        Text(
                            feature.action,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
        PageDots(features.size, pager.currentPage, Modifier.padding(top = 12.dp))
    }
}
