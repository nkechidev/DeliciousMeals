package com.nkechinnaji.deliciousmeals.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nkechinnaji.deliciousmeals.data.model.Meal
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.launch

/** Number of cards visible in the stack (top card + peek of others). */
private const val STACK_SIZE = 5

/** Min horizontal drag (px) to dismiss the top card. */
private const val SWIPE_THRESHOLD_FRACTION = 0.25f

/**
 * Stack of recipe cards using a custom Layout so cards pile on top of each other.
 * Swipe the top card left or right to dismiss it and reveal the next (stack stays in place).
 */
@Composable
fun StackedRecipeCards(
    meals: List<Meal>,
    currentPage: Int,
    onCardClick: (Meal) -> Unit,
    onSwipeToNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (meals.isEmpty()) return
    val stackMeals = meals.drop(currentPage).take(STACK_SIZE)
    if (stackMeals.isEmpty()) return

    CardStack(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds(),
        stackOffsetY = 12.dp,
        stackOffsetX = 8.dp,
        extraPadding = 10.dp,
    ) {
        stackMeals.forEachIndexed { index, meal ->
            val degrees = remember(index, meal.idMeal) {
                Random.nextDouble(-2.0, 2.0).toFloat()
            }
            val isTopCard = index == 0
            val cardModifier = Modifier
                .fillMaxSize()
                .rotate(degrees)

            if (isTopCard) {
                SwipeableTopCard(
                    modifier = cardModifier,
                    onSwipeToNext = onSwipeToNext,
                    onCardClick = { onCardClick(meal) },
                    meal = meal,
                )
            } else {
                RecipeCard(
                    meal = meal,
                    onClick = { onCardClick(meal) },
                    modifier = cardModifier,
                    difficulty = "Medium",
                )
            }
        }
    }
}

@Composable
private fun SwipeableTopCard(
    modifier: Modifier,
    onSwipeToNext: () -> Unit,
    onCardClick: () -> Unit,
    meal: Meal,
) {
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    var containerWidthPx by remember { mutableStateOf<Int>(0) }
    val dismissThreshold = containerWidthPx * SWIPE_THRESHOLD_FRACTION
    val tapThresholdPx = 10

    Box(
        modifier = modifier
            .onSizeChanged { containerWidthPx = it.width }
            .offset { IntOffset(offsetX.value.roundToInt(), 0) },
    ) {
        RecipeCard(
            meal = meal,
            onClick = onCardClick,
            modifier = Modifier.fillMaxSize(),
            difficulty = "Medium",
        )
        // Overlay on top so we receive horizontal drags (RecipeCard.clickable would steal them otherwise)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(meal.idMeal, containerWidthPx) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { _, dragAmount ->
                            scope.launch {
                                val maxDrag = containerWidthPx * 0.6f
                                offsetX.snapTo(
                                    (offsetX.value + dragAmount).coerceIn(-maxDrag, maxDrag)
                                )
                            }
                        },
                        onDragEnd = {
                            if (containerWidthPx == 0) return@detectHorizontalDragGestures
                            scope.launch {
                                val current = offsetX.value
                                if (abs(current) >= dismissThreshold) {
                                    val exitDir = if (current > 0) 1 else -1
                                    offsetX.animateTo(
                                        targetValue = exitDir * (containerWidthPx + 100f),
                                        animationSpec = tween(durationMillis = 200),
                                    )
                                    onSwipeToNext()
                                    offsetX.snapTo(0f)
                                } else {
                                    if (abs(current) < tapThresholdPx) {
                                        onCardClick()
                                    }
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(durationMillis = 200),
                                    )
                                }
                            }
                        },
                    )
                },
        )
    }
}
