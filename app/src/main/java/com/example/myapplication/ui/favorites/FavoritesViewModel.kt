package com.example.myapplication.ui.favorites

import androidx.lifecycle.*
import com.example.myapplication.data.favorites.FavoritesStore
import com.example.myapplication.data.repository.MovieRepository
import com.example.myapplication.model.Movie
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val repo: MovieRepository,
    private val favorites: FavoritesStore
) : ViewModel() {

    val favoriteIds: LiveData<Set<Int>> = favorites.favoriteIds.asLiveData()

    private val _allMovies = MutableLiveData<List<Movie>>(emptyList())
    val favoritesMovies: LiveData<List<Movie>> = MediatorLiveData<List<Movie>>().apply {
        fun recompute() {
            val all = _allMovies.value.orEmpty()
            val favs = favoriteIds.value.orEmpty()
            value = all.filter { favs.contains(it.id) }
        }
        addSource(_allMovies) { recompute() }
        addSource(favoriteIds) { recompute() }
    }

    fun loadAll() {
        viewModelScope.launch {
            // simplest: reuse popular list as "universe"
            _allMovies.value = repo.getPopularMovies()
        }
    }

    fun toggleFavorite(movieId: Int) {
        viewModelScope.launch { favorites.toggle(movieId) }
    }
}

class FavoritesVmFactory(
    private val repo: MovieRepository,
    private val favorites: FavoritesStore
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return FavoritesViewModel(repo, favorites) as T
    }
}