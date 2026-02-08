package com.nkechinnaji.deliciousmeals.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.repeatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private const val CHEF_SIZE_DP = 56f
private const val DANCE_DURATION_MS = 2200

@Composable
fun ChefDanceOverlay(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val chefSizePx = with(density) { CHEF_SIZE_DP.dp.roundToPx() }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.CenterStart,
    ) {
        val widthPx = with(density) { maxWidth.roundToPx() }
        val startX = -chefSizePx.toFloat()
        val endX = (widthPx + chefSizePx).toFloat()

        val offsetX = remember { Animatable(startX) }
        val rotation = remember { Animatable(0f) }

        LaunchedEffect(Unit) {
            offsetX.animateTo(
                targetValue = endX,
                animationSpec = keyframes {
                    durationMillis = DANCE_DURATION_MS
                    startX at 0
                    endX at DANCE_DURATION_MS
                },
            )
            onComplete()
        }

        LaunchedEffect(Unit) {
            rotation.animateTo(
                targetValue = 0f,
                animationSpec = repeatable(
                    iterations = DANCE_DURATION_MS / 200,
                    animation = keyframes {
                        durationMillis = 200
                        0f at 0
                        12f at 50
                        -12f at 100
                        12f at 150
                        0f at 200
                    },
                    repeatMode = RepeatMode.Restart,
                ),
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .rotate(rotation.value)
                .size(CHEF_SIZE_DP.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "👨‍🍳",
                fontSize = 48.sp,
            )
        }
    }
}
