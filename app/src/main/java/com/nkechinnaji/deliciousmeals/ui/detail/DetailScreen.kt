package com.nkechinnaji.deliciousmeals.ui.detail

import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.nkechinnaji.deliciousmeals.data.model.Meal
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Extracts YouTube video ID from TheMealDB strYoutube (full watch URL or short URL).
 * API returns e.g. "https://www.youtube.com/watch?v=4aZr5hZXP_s"
 */
private fun youtubeVideoId(url: String?): String? {
    if (url.isNullOrBlank()) return null
    val trimmed = url.trim()
    // https://www.youtube.com/watch?v=VIDEO_ID
    val watchMatch = Regex("""[?&]v=([^&]+)""").find(trimmed)
    if (watchMatch != null) return watchMatch.groupValues[1]
    // https://youtu.be/VIDEO_ID
    val shortMatch = Regex("""youtu\.be/([^?&\s]+)""").find(trimmed)
    return shortMatch?.groupValues?.get(1)
}

/** HTML with responsive iframe for YouTube embed (nocookie domain + referrer policy to reduce error 152). */
private fun youtubeEmbedHtml(videoId: String): String = """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
            * { margin: 0; padding: 0; box-sizing: border-box; }
            html, body { width: 100%; height: 100%; background: #000; }
            .container { position: relative; width: 100%; padding-bottom: 56.25%; height: 0; }
            iframe { position: absolute; top: 0; left: 0; width: 100%; height: 100%; border: 0; }
        </style>
    </head>
    <body>
        <div class="container">
            <iframe
                src="https://www.youtube-nocookie.com/embed/$videoId?playsinline=1"
                referrerpolicy="strict-origin-when-cross-origin"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                allowfullscreen>
            </iframe>
        </div>
    </body>
    </html>
""".trimIndent()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    onBack: (youtubeUrl: String?) -> Unit,
    viewModel: DetailViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = { onBack(uiState.meal?.strYoutube) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.error != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = uiState.error ?: "Something went wrong",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                uiState.meal != null -> {
                    MealDetailContent(meal = uiState.meal!!)
                }
            }
        }
    }
}

@Composable
private fun MealDetailContent(
    meal: Meal,
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val videoId = youtubeVideoId(meal.strYoutube)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            meal.strMealThumb?.let { url ->
                AsyncImage(
                    model = url,
                    contentDescription = meal.strMeal,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = meal.strMeal.orEmpty(),
                style = MaterialTheme.typography.headlineSmall,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (!meal.strCategory.isNullOrBlank()) {
                    Text(
                        text = meal.strCategory!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (!meal.strArea.isNullOrBlank()) {
                    Text(
                        text = meal.strArea!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (videoId != null) {
                Text(
                    text = "Video",
                    style = MaterialTheme.typography.titleMedium,
                )
                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(MaterialTheme.shapes.medium),
                    factory = {
                        WebView(context).apply {
                            webViewClient = WebViewClient()
                            webChromeClient = WebChromeClient()
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                            }
                            loadDataWithBaseURL(
                                "https://www.youtube-nocookie.com",
                                youtubeEmbedHtml(videoId),
                                "text/html",
                                "UTF-8",
                                null,
                            )
                        }
                    },
                )
                meal.strYoutube?.takeIf { it.isNotBlank() }?.let { youtubeUrl ->
                    TextButton(
                        onClick = {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl.trim())),
                            )
                        },
                        modifier = Modifier.widthIn(min = 1.dp),
                    ) {
                        Icon(
                            Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Text("Watch on YouTube", modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }

            Text(
                text = "Instructions",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = meal.strInstructions.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = Int.MAX_VALUE,
                overflow = TextOverflow.Visible,
            )

            Text(
                text = "Ingredients",
                style = MaterialTheme.typography.titleMedium,
            )
            meal.ingredientsWithMeasures().forEach { (ingredient, measure) ->
                Text(
                    text = if (measure.isBlank()) "• $ingredient" else "• $ingredient — $measure",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}
