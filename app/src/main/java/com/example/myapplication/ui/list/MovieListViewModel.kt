package com.example.myapplication.ui.list

import androidx.lifecycle.*
import com.example.myapplication.data.favorites.FavoritesStore
import com.example.myapplication.data.repository.MovieRepository
import com.example.myapplication.model.Movie
import kotlinx.coroutines.launch

class MovieListViewModel(
    private val repo: MovieRepository,
    private val favorites: FavoritesStore
) : ViewModel() {

    private val _movies = MutableLiveData<List<Movie>>()
    val movies: LiveData<List<Movie>> = _movies

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    val favoriteIds: LiveData<Set<Int>> = favorites.favoriteIds.asLiveData()

    fun load() {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = null
                _movies.value = repo.getPopularMovies()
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

class MovieListVmFactory(
    private val repo: MovieRepository,
    private val favorites: FavoritesStore
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MovieListViewModel(repo, favorites) as T
    }
}