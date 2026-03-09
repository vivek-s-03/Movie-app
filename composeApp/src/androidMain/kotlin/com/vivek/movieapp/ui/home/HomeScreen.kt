package com.vivek.movieapp.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.vivek.movieapp.R
import com.vivek.movieapp.data.Movie
import com.vivek.movieapp.ui.components.MovieCard
import com.vivek.movieapp.ui.list.ListUiState
import com.vivek.movieapp.ui.list.MovieListViewModel
import com.vivek.movieapp.ui.navigation.MovieDetailRoute
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(navController: NavController) {
    val viewModel: MovieListViewModel = koinViewModel()
    val state by viewModel.state.collectAsState()

    when (val current = state) {
        is ListUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        is ListUiState.Success -> {
            HomeContent(
                movies = current.movies,
                onMovieClick = { movie ->
                    navController.navigate(MovieDetailRoute(movieId = movie.id))
                }
            )
        }
        is ListUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = current.message,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.retry() }) {
                        Text(stringResource(R.string.retry))
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeContent(
    movies: List<Movie>,
    onMovieClick: (Movie) -> Unit
) {
    val featuredMovie = movies.firstOrNull() ?: return
    val trendingMovies = movies.take(10)
    val allMovies = movies.drop(1)

    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(3) }) {
            HeroBanner(
                movie = featuredMovie,
                onClick = { onMovieClick(featuredMovie) }
            )
        }

        item(span = { GridItemSpan(3) }) {
            SectionHeader(
                title = stringResource(R.string.section_trending),
                modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 4.dp)
            )
        }

        item(span = { GridItemSpan(3) }) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(trendingMovies, key = { it.id }) { movie ->
                    MovieCard(
                        movie = movie,
                        onClick = { onMovieClick(movie) }
                    )
                }
            }
        }

        item(span = { GridItemSpan(3) }) {
            SectionHeader(
                title = stringResource(R.string.section_browse_all),
                modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 4.dp)
            )
        }

        items(allMovies, key = { it.id }) { movie ->
            MovieCard(
                movie = movie,
                onClick = { onMovieClick(movie) },
                modifier = Modifier.padding(
                    start = if (allMovies.indexOf(movie) % 3 == 0) 16.dp else 0.dp,
                    end = if (allMovies.indexOf(movie) % 3 == 2) 16.dp else 0.dp
                ),
                width = 120.dp,
                height = 180.dp
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}
