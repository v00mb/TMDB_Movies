package com.example.myapplication.data


import android.content.Context
import com.example.myapplication.BuildConfig
import com.example.myapplication.data.favorites.FavoritesStore
import com.example.myapplication.data.remote.TmdbApi
import com.example.myapplication.data.remote.TmdbAuthInterceptor
import com.example.myapplication.data.repository.MovieRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object AppGraph {

    @Volatile private var repo: MovieRepository? = null
    @Volatile private var favorites: FavoritesStore? = null
    @Volatile private var api: TmdbApi? = null

    fun provideRepository(): MovieRepository {
        return repo ?: synchronized(this) {
            repo ?: MovieRepository(provideApi()).also { repo = it }
        }
    }

    fun provideFavorites(context: Context): FavoritesStore {
        val appCtx = context.applicationContext
        return favorites ?: synchronized(this) {
            favorites ?: FavoritesStore(appCtx).also { favorites = it }
        }
    }

    private fun provideApi(): TmdbApi {
        return api ?: synchronized(this) {
            api ?: createApi().also { api = it }
        }
    }

    private fun createApi(): TmdbApi {
        val logging = HttpLoggingInterceptor().apply {
            // Якщо хочеш бачити більше деталей: BODY
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(TmdbAuthInterceptor { BuildConfig.TMDB_TOKEN })
            .addInterceptor(logging)
            .build()

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(BuildConfig.TMDB_BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        return retrofit.create(TmdbApi::class.java)
    }
}