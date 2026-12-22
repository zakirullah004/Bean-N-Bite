package com.example.beannbite.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.beannbite.R
import com.example.beannbite.ui.components.Photo
import com.example.beannbite.ui.components.PrimaryButton
import kotlinx.coroutines.launch

private class OnboardingPage(@DrawableRes val photo: Int, val title: String, val description: String)

private val pages = listOf(
    OnboardingPage(R.drawable.prod_4_spanishlatte, "Coffee made your way", "Pick your size, add an extra shot or switch to oat milk."),
    OnboardingPage(R.drawable.cat_pancake, "Something good to go with it", "Croissants, pancakes, cheesecake, burgers and more from our kitchen."),
    OnboardingPage(R.drawable.cat_waffle, "Delivered or ready to collect", "Have it brought to your door, or pick it up with no delivery fee.")
)

@Composable
fun PageDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(count) { index ->
            val width by animateDpAsState(if (index == current) 24.dp else 8.dp, label = "dot")
            Box(
                Modifier.size(width, 8.dp).clip(CircleShape).background(
                    if (index == current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                )
            )
        }
    }
}

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    val pager = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val isLast = pager.currentPage == pages.lastIndex

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(Modifier.weight(1f)) {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { index ->
                val page = pages[index]
                Column(Modifier.fillMaxSize()) {
                    Photo(
                        page.photo, contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                    )
                    Column(Modifier.padding(start = 28.dp, end = 28.dp, top = 32.dp, bottom = 24.dp)) {
                        Text(
                            page.title,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            minLines = 2
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            page.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            minLines = 2
                        )
                    }
                }
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)))
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .heightIn(min = 48.dp),
                horizontalArrangement = Arrangement.End
            ) {
                if (!isLast) {
                    TextButton(onClick = onFinish) {
                        Text("Skip", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 28.dp, end = 28.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PageDots(pages.size, pager.currentPage)
            PrimaryButton(
                if (isLast) "Get started" else "Next",
                onClick = {
                    if (isLast) onFinish() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                },
                modifier = Modifier.widthIn(min = 140.dp)
            )
        }
    }
}
