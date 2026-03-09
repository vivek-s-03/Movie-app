package com.vivek.movieapp.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.vivek.movieapp.R
import com.vivek.movieapp.data.ImageUrlHelper
import com.vivek.movieapp.data.Movie
import com.vivek.movieapp.data.MovieImage
import com.vivek.movieapp.data.MovieImagesResponse
import com.vivek.movieapp.ui.components.RatingBadge
import com.vivek.movieapp.ui.theme.GradientBlack30
import com.vivek.movieapp.ui.theme.GradientBlack50
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun MovieDetailScreen(
    navController: NavController,
    movieId: Int
) {
    val viewModel: MovieDetailViewModel = koinViewModel { parametersOf(movieId) }
    val state by viewModel.state.collectAsState()

    when (val current = state) {
        is DetailUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is DetailUiState.Success -> {
            MovieDetailContent(
                movie = current.movie,
                images = current.images,
                onBackClick = { navController.popBackStack() }
            )
        }
        is DetailUiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = current.message,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { navController.popBackStack() }) {
                        Text(stringResource(R.string.go_back))
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieDetailContent(
    movie: Movie,
    images: MovieImagesResponse?,
    onBackClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    val heroUrl = images?.backdrops?.firstOrNull()?.filePath?.let { path ->
        ImageUrlHelper.getImageUrl(path, ImageUrlHelper.SIZE_W1280)
    } ?: ImageUrlHelper.getImageUrl(movie.posterPath, ImageUrlHelper.SIZE_W1280)
    val posterGallery = images?.posters.orEmpty().take(12)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        // Hero backdrop with gradient + back button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(heroUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = movie.title?.let {
                    stringResource(R.string.backdrop_for, it)
                } ?: stringResource(R.string.movie_backdrop),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                GradientBlack30,
                                Color.Transparent,
                                MaterialTheme.colorScheme.background
                            ),
                            startY = 0f
                        )
                    )
            )
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(top = 40.dp, start = 12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(GradientBlack50)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = Color.White
                )
            }
        }

        // Movie info
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                text = movie.title ?: stringResource(R.string.unknown),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RatingBadge(rating = movie.voteAverage)
                movie.releaseDate?.let {
                    MetadataChip(text = it)
                }
                movie.originalLanguage?.uppercase()?.let {
                    MetadataChip(text = it)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!movie.overview.isNullOrBlank()) {
                Text(
                    text = stringResource(R.string.overview),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = movie.overview,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                )
            }

            if (posterGallery.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.posters),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        if (posterGallery.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = posterGallery,
                    key = { it.filePath }
                ) { img ->
                    PosterThumbnail(image = img)
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetadataChip(text: String) {
    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PosterThumbnail(image: MovieImage) {
    Card(
        modifier = Modifier.size(width = 110.dp, height = 165.dp),
        shape = RoundedCornerShape(10.dp)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(ImageUrlHelper.getImageUrl(image.filePath, ImageUrlHelper.SIZE_W500))
                .crossfade(true)
                .build(),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}
