package com.vivek.movieapp.di

import com.vivek.movieapp.BuildConfig
import com.vivek.movieapp.data.MovieRepository
import com.vivek.movieapp.data.MoviesApi
import com.vivek.movieapp.ui.detail.MovieDetailViewModel
import com.vivek.movieapp.ui.list.MovieListViewModel
import com.vivek.movieapp.ui.search.SearchViewModel
import kotlinx.serialization.json.Json
import okhttp3.Dns
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.net.InetAddress

private const val BASE_URL = "https://api.themoviedb.org/3/"

// Workaround when system DNS fails to resolve TMDB hosts (e.g. on some emulators).
private val tmdbDns = object : Dns {
    override fun lookup(hostname: String): List<InetAddress> {
        return when (hostname) {
            "api.themoviedb.org" -> listOf(InetAddress.getByName("13.227.173.65"))
            "image.tmdb.org" -> listOf(InetAddress.getByName("185.93.1.251"))
            else -> Dns.SYSTEM.lookup(hostname)
        }
    }
}

private val json = Json { ignoreUnknownKeys = true }

val appModule = module {

    single {
        OkHttpClient.Builder()
            .dns(tmdbDns)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .addInterceptor(Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("accept", "application/json")
                    .addHeader("Authorization", "Bearer ${BuildConfig.TMDB_ACCESS_TOKEN}")
                    .build()
                chain.proceed(request)
            })
            .build()
    }

    single<MoviesApi> {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(get())
            .build()
            .create(MoviesApi::class.java)
    }

    single { MovieRepository(get()) }

    viewModel { MovieListViewModel(get()) }
    viewModel { SearchViewModel(get()) }
    viewModel { (movieId: Int) -> MovieDetailViewModel(movieId, get()) }
}

val imageOkHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
        .dns(tmdbDns)
        .build()
}
