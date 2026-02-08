package com.nkechinnaji.deliciousmeals.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom layout that stacks children on top of each other with a small vertical
 * and alternating horizontal offset so each card peeks out below the one on top.
 * Based on: https://eevis.codes/blog/2024-07-11/stacked-cards-layout-with-compose-and-cats/
 */
@Composable
fun CardStack(
    modifier: Modifier = Modifier,
    stackOffsetY: Dp = 8.dp,
    stackOffsetX: Dp = 6.dp,
    extraPadding: Dp = 8.dp,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val offsetYPx = with(density) { stackOffsetY.roundToPx() }
    val offsetXPx = with(density) { stackOffsetX.roundToPx() }
    val extraPaddingPx = with(density) { extraPadding.roundToPx() }

    Layout(
        content = content,
        modifier = modifier,
    ) { measurables, constraints ->
        if (measurables.isEmpty()) {
            layout(0, 0) {}
        } else {
            val placeables = measurables.map { it.measure(constraints) }
            val first = placeables.first()
            val width = first.width
            val height = first.height + extraPaddingPx * placeables.size

            layout(width = width, height = height) {
                // Place back-to-front so index 0 (top card) is drawn last and receives touches
                placeables.indices.reversed().forEach { index ->
                    val placeable = placeables[index]
                    val x = if (index % 2 == 0) 0 else offsetXPx
                    val y = offsetYPx * index
                    placeable.place(x = x, y = y)
                }
            }
        }
    }
}
