package com.vivek.movieapp.data

object ImageUrlHelper {
    private const val DEFAULT_IMAGE_URL = "https://via.placeholder.com/150"
    private const val BASE_IMAGE_URL = "https://image.tmdb.org/t/p"

    const val SIZE_W500 = "w500"
    const val SIZE_W1280 = "w1280"
    const val SIZE_ORIGINAL = "original"

    fun getImageUrl(path: String?, size: String = SIZE_W500): String {
        return if (!path.isNullOrBlank()) "$BASE_IMAGE_URL/$size$path" else DEFAULT_IMAGE_URL
    }
}
