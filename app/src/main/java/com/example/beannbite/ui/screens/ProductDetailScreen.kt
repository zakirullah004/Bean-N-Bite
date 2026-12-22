package com.example.beannbite.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.beannbite.data.ingredients
import com.example.beannbite.data.servedAs
import com.example.beannbite.model.AddOn
import com.example.beannbite.model.CartItem
import com.example.beannbite.model.Product
import com.example.beannbite.model.asPrice
import com.example.beannbite.ui.components.*
import com.example.beannbite.viewmodel.CafeViewModel
import com.example.beannbite.viewmodel.DELIVERY_FEE
import kotlinx.coroutines.launch

private const val REVIEWS_SHOWN = 3

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    viewModel: CafeViewModel,
    onOpenProduct: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit,
    onAddToCart: (size: String, addOns: List<AddOn>, quantity: Int) -> Unit
) {
    var size by rememberSaveable { mutableStateOf(product.availableSizes.first()) }
    var addOnNames by rememberSaveable { mutableStateOf(listOf<String>()) }
    var quantity by rememberSaveable { mutableIntStateOf(1) }

    var showAllReviews by rememberSaveable { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var reviewsTop by remember { mutableIntStateOf(0) }
    val reviews = viewModel.reviewsFor(product.id)
    val rating = viewModel.ratings[product.id]
    val related = remember(product) { viewModel.relatedTo(product) }

    val addOns = product.addOns.filter { it.name in addOnNames }
    val total = CartItem(product = product, selectedSize = size, selectedAddOns = addOns, quantity = quantity).totalPrice

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                Photo(product.image, contentDescription = product.name, modifier = Modifier.fillMaxWidth().height(340.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .overlapAbove()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 8.dp)
                ) {
                    Text(
                        product.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        product.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable(onClickLabel = "Go to reviews") { scope.launch { scroll.animateScrollTo(reviewsTop) } }
                            .heightIn(min = 44.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Stars(rating?.average ?: 0f, 18.dp)
                        Text(
                            if (rating == null) "  No ratings yet"
                            else "  ${rating.average.asRating()} · ${rating.count} ${if (rating.count == 1) "review" else "reviews"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (product.availableSizes.size > 1) {
                        SectionTitle("Size")
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            product.availableSizes.forEach { option ->
                                OptionBox(selected = size == option, onClick = { size = option }, modifier = Modifier.weight(1f)) {
                                    Text(option, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        (product.basePrice + (product.sizePrices[option] ?: 0)).asPrice(),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    if (product.addOns.isNotEmpty()) {
                        SectionTitle("Extras")
                        product.addOns.forEach { addOn ->
                            val checked = addOn.name in addOnNames
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .toggleable(value = checked, role = Role.Checkbox) {
                                        addOnNames = if (it) addOnNames + addOn.name else addOnNames - addOn.name
                                    }
                                    .heightIn(min = 52.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = null)
                                Text(
                                    addOn.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f).padding(start = 14.dp)
                                )
                                Text(
                                    "+${addOn.price.asPrice()}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    SectionTitle("What's in it")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        product.ingredients().forEach { ingredient ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ) {
                                Text(
                                    ingredient,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                )
                            }
                        }
                    }
                    Text(
                        "These are the main ingredients. If you have an allergy, check with the café before you order.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp)
                    )

                    SectionTitle("Details")
                    Panel {
                        InfoRow("Category", product.category)
                        product.servedAs()?.let { InfoRow("Served", it) }
                        InfoRow("Sizes", if (product.availableSizes.size > 1) product.availableSizes.joinToString() else "One size")
                        if (product.addOns.isNotEmpty()) InfoRow("Extras", "${product.addOns.size} to choose from")
                        InfoRow("Delivery", DELIVERY_FEE.asPrice())
                        InfoRow("Pickup", "Free")
                    }

                    Box(Modifier.onGloballyPositioned { reviewsTop = (it.positionInRoot().y + scroll.value).toInt() - 200 }) {
                        SectionTitle("Ratings and reviews")
                    }
                    if (rating != null) {
                        RatingOverview(rating)
                        Spacer(Modifier.height(12.dp))
                    }
                    ReviewForm(
                        existing = viewModel.myReview(product.id),
                        onSubmit = { stars, text -> viewModel.postReview(product.id, stars, text) },
                        onDelete = { viewModel.deleteMyReview(product.id) }
                    )
                    val visible = if (showAllReviews) reviews else reviews.take(REVIEWS_SHOWN)
                    visible.forEachIndexed { index, review ->
                        if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ReviewItem(review, viewModel.isMine(review))
                    }
                    if (reviews.size > visible.size) {
                        SecondaryButton("Show all ${reviews.size} reviews", { showAllReviews = true }, Modifier.fillMaxWidth())
                    }

                    SectionTitle("You might also like")
                }
                LazyRow(
                    modifier = Modifier.overlapAbove(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp)
                ) {
                    items(related, key = { it.id }) { other ->
                        ProductCard(
                            product = other,
                            isFavorite = viewModel.isFavorite(other.id),
                            inCart = viewModel.cartCounts[other.id] ?: 0,
                            rating = viewModel.ratings[other.id],
                            onFavoriteClick = { viewModel.toggleFavorite(other.id) },
                            onCardClick = { onOpenProduct(other.id) },
                            onAddToCart = { viewModel.addToCart(other, other.availableSizes.first(), emptyList(), 1) },
                            modifier = Modifier.width(168.dp)
                        )
                    }
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent)))
                    .statusBarsPadding()
                    .padding(horizontal = ScreenPadding, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BackButton(onBack)
                CircleButton(onToggleFavorite) { FavoriteIcon(viewModel.isFavorite(product.id), product.name) }
            }
        }
        // Make room for writing a review
        if (!WindowInsets.isImeVisible) BottomPanel {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                QuantityStepper(
                    quantity = quantity,
                    onIncrement = { quantity++ },
                    onDecrement = { quantity-- },
                    canDecrement = quantity > 1
                )
                PrimaryButton(
                    "Add · ${total.asPrice()}",
                    onClick = { onAddToCart(size, addOns, quantity) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 26.dp, bottom = 12.dp)
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(84.dp)
        )
        Text(value, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
    }
}

/** Slides the sheet up over the bottom edge of the photo. */
private fun Modifier.overlapAbove() = offset(y = (-28).dp)
