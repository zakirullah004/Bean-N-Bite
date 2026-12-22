package com.example.beannbite.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.beannbite.model.Product
import com.example.beannbite.model.RatingSummary
import com.example.beannbite.model.asPrice

@Composable
fun FavoriteIcon(isFavorite: Boolean, productName: String, modifier: Modifier = Modifier) {
    Icon(
        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
        contentDescription = if (isFavorite) "Remove $productName from favorites" else "Save $productName to favorites",
        tint = if (isFavorite) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

@Composable
private fun Price(product: Product) {
    Text(
        product.basePrice.asPrice(),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.secondary
    )
}

/** Photo-first card for grids and rows. */
@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    inCart: Int,
    rating: RatingSummary?,
    onFavoriteClick: () -> Unit,
    onCardClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onCardClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(Modifier.padding(6.dp)) {
            Box {
                Photo(
                    product.image, contentDescription = null,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1.05f).clip(MaterialTheme.shapes.medium)
                )
                product.tag?.let { PhotoTag(it, Modifier.align(Alignment.BottomStart).padding(8.dp)) }
                CircleButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(40.dp)
                ) { FavoriteIcon(isFavorite, product.name, Modifier.size(20.dp)) }
            }
            Text(
                product.name,
                style = MaterialTheme.typography.titleSmall,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 10.dp)
            )
            Row(
                Modifier.fillMaxWidth().padding(start = 8.dp, end = 6.dp, top = 2.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    RatingLabel(rating)
                    Price(product)
                }
                AddButton(product.name, inCart, onAddToCart)
            }
        }
    }
}

/** Wide card with room for the description. */
@Composable
fun ProductRowCard(
    product: Product,
    inCart: Int,
    rating: RatingSummary?,
    onCardClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onCardClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(Modifier.padding(6.dp).height(IntrinsicSize.Min)) {
            Photo(
                product.image, contentDescription = null,
                modifier = Modifier.width(124.dp).fillMaxHeight().heightIn(min = 124.dp).clip(MaterialTheme.shapes.medium)
            )
            Column(Modifier.weight(1f).padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 6.dp)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.weight(1f))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        RatingLabel(rating)
                        Price(product)
                    }
                    AddButton(product.name, inCart, onAddToCart)
                }
            }
        }
    }
}
