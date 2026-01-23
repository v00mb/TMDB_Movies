package com.example.myapplication.ui.details

import androidx.lifecycle.*
import com.example.myapplication.data.favorites.FavoritesStore
import com.example.myapplication.data.repository.MovieRepository
import com.example.myapplication.model.Movie
import kotlinx.coroutines.launch

class MovieDetailsViewModel(
    private val repo: MovieRepository,
    private val favorites: FavoritesStore
) : ViewModel() {

    private val _movie = MutableLiveData<Movie?>()
    val movie: LiveData<Movie?> = _movie

    val favoriteIds: LiveData<Set<Int>> = favorites.favoriteIds.asLiveData()

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun load(movieId: Int) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = null
                _movie.value = repo.getMovieDetails(movieId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _loading.value = false
            }
        }
    }

    fun toggleFavorite(movieId: Int) {
        viewModelScope.launch { favorites.toggle(movieId) }
    }
}

class MovieDetailsVmFactory(
    private val repo: MovieRepository,
    private val favorites: FavoritesStore
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MovieDetailsViewModel(repo, favorites) as T
    }
}