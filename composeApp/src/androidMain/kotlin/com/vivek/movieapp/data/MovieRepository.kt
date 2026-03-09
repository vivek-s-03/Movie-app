package com.vivek.movieapp.data

class MovieRepository(private val api: MoviesApi) {

    suspend fun getPopularMovies(page: Int): List<Movie> {
        return api.getPopularMovies(page).results
    }

    suspend fun getMovieById(movieId: Int): Movie? {
        return api.getMovieById(movieId)
    }

    suspend fun getMovieImages(movieId: Int): MovieImagesResponse? {
        return try {
            api.getMovieImages(movieId)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun searchMovies(query: String): List<Movie> {
        return api.searchMovies(query).results
    }
}
