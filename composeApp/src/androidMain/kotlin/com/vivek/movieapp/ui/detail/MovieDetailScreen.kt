package com.vivek.movieapp.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.vivek.movieapp.data.ImageUrlHelper
import com.vivek.movieapp.data.Movie
import com.vivek.movieapp.data.MovieImage
import com.vivek.movieapp.data.MovieImagesResponse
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
                    Button(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Back")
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
        Button(
            onClick = onBackClick,
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Back")
        }
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(heroUrl)
                .crossfade(true)
                .build(),
            contentDescription = movie.title?.let { "Backdrop for $it" } ?: "Movie backdrop",
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = movie.title ?: "Unknown",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Release: ${movie.releaseDate ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Rating: ${movie.voteAverage}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Language: ${movie.originalLanguage ?: "N/A"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = movie.overview ?: "",
                style = MaterialTheme.typography.bodyLarge
            )
            if (posterGallery.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Posters",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = posterGallery,
                        key = { it.filePath }
                    ) { img ->
                        PosterThumbnail(image = img)
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterThumbnail(image: MovieImage) {
    Card(
        modifier = Modifier.size(width = 100.dp, height = 150.dp)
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
