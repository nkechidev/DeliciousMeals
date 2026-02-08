package com.nkechinnaji.deliciousmeals.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.nkechinnaji.deliciousmeals.data.model.Category
import kotlinx.coroutines.launch

/** Rotation (degrees) for click animation: pasta = twirl (2 full spins), beef = 360°, default = 360°. */
private fun clickRotationDegrees(categoryName: String?): Float {
    val name = categoryName?.lowercase() ?: return 360f
    return when {
        "pasta" in name -> 720f   // twirling pasta plate
        "beef" in name -> 360f    // beef turning 360°
        else -> 360f
    }
}

@Composable
fun CategoryCard(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tagText: String = "Explore",
    compact: Boolean = false,
) {
    val scope = rememberCoroutineScope()
    val rotationDegrees = remember { Animatable(0f) }
    val imageAspectRatio = if (compact) 1.2f else 1.35f
    val cornerRadius = if (compact) 10.dp else 12.dp
    val contentPadding = if (compact) 8.dp else 12.dp
    val tagPadding = if (compact) 6.dp else 8.dp
    val tagInnerPaddingH = if (compact) 8.dp else 10.dp
    val tagInnerPaddingV = if (compact) 3.dp else 4.dp

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                scope.launch {
                    val targetDegrees = clickRotationDegrees(category.strCategory)
                    rotationDegrees.animateTo(
                        targetValue = targetDegrees,
                        animationSpec = tween(durationMillis = 600),
                    )
                    rotationDegrees.snapTo(0f)
                    onClick()
                }
            },
        shape = RoundedCornerShape(cornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspectRatio)
                    .clip(RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            ) {
                category.strCategoryThumb?.let { url ->
                    AsyncImage(
                        model = url,
                        contentDescription = category.strCategory,
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(rotationDegrees.value),
                        contentScale = ContentScale.Crop,
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(tagPadding)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f))
                        .padding(horizontal = tagInnerPaddingH, vertical = tagInnerPaddingV),
                ) {
                    Text(
                        text = tagText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
            ) {
                Text(
                    text = category.strCategory.orEmpty(),
                    style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}