package com.example.beannbite.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.beannbite.model.RatingSummary
import com.example.beannbite.model.Review
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val StarGold = Color(0xFFE39A2D)
private val starWords = listOf("Not for me", "Could be better", "It's okay", "Really good", "Loved it")
const val MAX_REVIEW_LENGTH = 300

fun Float.asRating(): String = String.format(Locale.US, "%.1f", this)
private fun ratingsCount(count: Int) = if (count == 1) "1 rating" else "$count ratings"

/** Five stars filled to [value], including part of a star. */
@Composable
fun Stars(value: Float, size: Dp, modifier: Modifier = Modifier) {
    val empty = MaterialTheme.colorScheme.outlineVariant
    Row(modifier.clearAndSetSemantics { contentDescription = "${value.asRating()} out of 5 stars" }) {
        repeat(5) { index ->
            val filled = (value - index).coerceIn(0f, 1f)
            Box {
                Icon(Icons.Default.Star, null, Modifier.size(size), tint = empty)
                Icon(
                    Icons.Default.Star, null, tint = StarGold,
                    modifier = Modifier.size(size).drawWithContent {
                        clipRect(right = this.size.width * filled) { this@drawWithContent.drawContent() }
                    }
                )
            }
        }
    }
}

/** Compact "★ 4.5 (3)"; draws nothing until there is a rating. */
@Composable
fun RatingLabel(rating: RatingSummary?, modifier: Modifier = Modifier) {
    if (rating == null || rating.count == 0) return
    Row(
        modifier.clearAndSetSemantics {
            contentDescription = "${rating.average.asRating()} out of 5 stars, ${ratingsCount(rating.count)}"
        },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Star, null, Modifier.size(16.dp), tint = StarGold)
        Text(
            " ${rating.average.asRating()} (${rating.count})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun RatingOverview(rating: RatingSummary) {
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(rating.average.asRating(), style = MaterialTheme.typography.displaySmall)
                Stars(rating.average, 18.dp)
                Spacer(Modifier.height(4.dp))
                Text(
                    ratingsCount(rating.count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(24.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (star in 5 downTo 1) RatingBar(star, rating.perStar[star - 1], rating.count)
            }
        }
    }
}

@Composable
private fun RatingBar(star: Int, count: Int, total: Int) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { shown = true }
    val fraction by animateFloatAsState(if (shown) count / total.toFloat() else 0f, tween(600), label = "bar")
    Row(
        Modifier.clearAndSetSemantics { contentDescription = "$star stars: ${ratingsCount(count)}" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(star.toString(), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(16.dp))
        Box(
            Modifier.weight(1f).height(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(fraction).clip(CircleShape).background(StarGold))
        }
        Text(
            count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 10.dp).widthIn(min = 14.dp)
        )
    }
}

/** Star picker that opens into a short review form. Posting again replaces the earlier review. */
@Composable
fun ReviewForm(existing: Review?, onSubmit: (stars: Int, text: String) -> Unit, onDelete: () -> Unit) {
    val focus = LocalFocusManager.current
    // Starts over from the saved review whenever that changes
    var stars by rememberSaveable(existing) { mutableIntStateOf(existing?.stars ?: 0) }
    var text by rememberSaveable(existing) { mutableStateOf(existing?.text.orEmpty()) }
    val changed = stars != (existing?.stars ?: 0) || text.trim() != existing?.text.orEmpty()

    Panel {
        Text(
            if (existing == null) "Tried it? Tap to rate" else "Your review",
            style = MaterialTheme.typography.titleMedium
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            for (star in 1..5) {
                val pop by animateFloatAsState(
                    if (star <= stars) 1.12f else 1f,
                    spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "star"
                )
                Box(
                    Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .selectable(selected = star == stars, role = Role.RadioButton) { stars = star },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = if (star == 1) "1 star" else "$star stars",
                        tint = if (star <= stars) StarGold else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(36.dp).scale(pop)
                    )
                }
            }
        }
        AnimatedVisibility(stars > 0) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    starWords[(stars - 1).coerceAtLeast(0)],
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
                CafeTextField(
                    text, { text = it.take(MAX_REVIEW_LENGTH) }, "Your review (optional)",
                    singleLine = false,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    PrimaryButton(
                        when {
                            existing == null -> "Post review"
                            changed -> "Update review"
                            else -> "Posted"
                        },
                        onClick = { focus.clearFocus(); onSubmit(stars, text.trim()) },
                        enabled = changed,
                        modifier = Modifier.weight(1f)
                    )
                    if (existing != null) {
                        TextButton(onClick = { focus.clearFocus(); onDelete() }) {
                            Text("Delete", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewItem(review: Review, isMine: Boolean) {
    val date = remember(review.timestamp) {
        SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(review.timestamp))
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                Modifier.size(42.dp), shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(review.authorName.take(1).uppercase(), style = MaterialTheme.typography.titleMedium)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (isMine) "${review.authorName} (you)" else review.authorName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Stars(review.stars.toFloat(), 15.dp)
                    Text(
                        "  $date",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (review.isSample) PhotoTag("Sample")
        }
        if (review.text.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(
                review.text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
