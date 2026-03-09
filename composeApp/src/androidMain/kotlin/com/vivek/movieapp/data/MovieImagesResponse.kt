package com.vivek.movieapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MovieImage(
    @SerialName("aspect_ratio") val aspectRatio: Double,
    @SerialName("height") val height: Int,
    @SerialName("iso_639_1") val iso6391: String? = null,
    @SerialName("file_path") val filePath: String,
    @SerialName("vote_average") val voteAverage: Double,
    @SerialName("vote_count") val voteCount: Int,
    @SerialName("width") val width: Int,
)

@Serializable
data class MovieImagesResponse(
    @SerialName("backdrops") val backdrops: List<MovieImage>? = null,
    @SerialName("id") val id: Int,
    @SerialName("logos") val logos: List<MovieImage>? = null,
    @SerialName("posters") val posters: List<MovieImage>? = null,
)