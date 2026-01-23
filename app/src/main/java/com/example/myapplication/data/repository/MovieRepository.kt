package com.example.myapplication.data.repository

import com.example.myapplication.data.remote.TmdbApi
import com.example.myapplication.data.remote.dto.MovieDto
import com.example.myapplication.model.Movie

import com.example.myapplication.BuildConfig

class MovieRepository(private val api: TmdbApi) {

    suspend fun getPopularMovies(): List<Movie> {
        val resp = api.getPopularMovies()
        return resp.results.map { it.toMovie() }
    }

    suspend fun getMovieDetails(movieId: Int): Movie {
        return api.getMovieDetails(movieId).toMovie()
    }

    private fun MovieDto.toMovie(): Movie {
        val year = releaseDate?.takeIf { it.length >= 4 }?.substring(0, 4)?.toIntOrNull()
        val posterUrl = posterPath?.let { "${BuildConfig.TMDB_IMAGE_BASE}w500$it" }
        return Movie(
            id = id,
            title = title,
            overview = overview,
            posterUrl = posterUrl,
            releaseYear = year
        )
    }
}