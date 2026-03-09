package com.vivek.movieapp.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vivek.movieapp.data.Movie
import com.vivek.movieapp.data.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MovieListViewModel(
    private val repository: MovieRepository
) : ViewModel() {
    private val _state = MutableStateFlow<ListUiState>(ListUiState.Loading)
    val state: StateFlow<ListUiState> = _state.asStateFlow()

    init {
        loadMovies()
    }

    fun retry() {
        _state.value = ListUiState.Loading
        loadMovies()
    }

    private fun loadMovies() {
        viewModelScope.launch {
            try {
                val movies = repository.getPopularMovies(1)
                _state.value = ListUiState.Success(movies)
            } catch (e: Exception) {
                _state.value = ListUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}

sealed class ListUiState {
    data object Loading : ListUiState()
    data class Success(val movies: List<Movie>) : ListUiState()
    data class Error(val message: String) : ListUiState()
}
