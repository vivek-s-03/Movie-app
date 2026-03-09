package com.vivek.movieapp.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.movieapp.data.Movie
import com.vivek.movieapp.data.MovieImagesResponse
import com.vivek.movieapp.data.MovieRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieDetailViewModel(
    private val movieId: Int,
    private val repository: MovieRepository
) : ViewModel() {
    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init {
        loadMovieAndImages()
    }

    private fun loadMovieAndImages() {
        viewModelScope.launch {
            try {
                val movieDeferred = async { repository.getMovieById(movieId) }
                val imagesDeferred = async { repository.getMovieImages(movieId) }
                val movie = movieDeferred.await()
                val images = imagesDeferred.await()
                _state.value = if (movie != null) {
                    DetailUiState.Success(movie, images)
                } else {
                    DetailUiState.Error("Movie not found")
                }
            } catch (e: Exception) {
                _state.value = DetailUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class DetailUiState {
    data object Loading : DetailUiState()
    data class Success(val movie: Movie, val images: MovieImagesResponse? = null) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}
