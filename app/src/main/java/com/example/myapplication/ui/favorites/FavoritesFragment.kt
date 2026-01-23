package com.example.myapplication.ui.favorites

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.data.AppGraph
import com.example.myapplication.databinding.FragmentFavoritesBinding
import com.example.myapplication.ui.list.MovieAdapter

class FavoritesFragment : Fragment(R.layout.fragment_favorites) {

    private var _vb: FragmentFavoritesBinding? = null
    private val vb get() = _vb!!

    private val vm by viewModels<FavoritesViewModel> {
        FavoritesVmFactory(
            AppGraph.provideRepository(),
            AppGraph.provideFavorites(requireContext())
        )
    }

    private lateinit var adapter: MovieAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _vb = FragmentFavoritesBinding.bind(view)

        adapter = MovieAdapter(
            onClick = { /* optional: you can navigate to details too */ },
            onToggleFavorite = { movie -> vm.toggleFavorite(movie.id) }
        )

        vb.recycler.layoutManager = LinearLayoutManager(requireContext())
        vb.recycler.adapter = adapter

        vm.favoritesMovies.observe(viewLifecycleOwner) { favMovies ->
            vb.emptyText.visibility = if (favMovies.isEmpty()) View.VISIBLE else View.GONE
            adapter.submit(favMovies)
            // for correct stars:
            vm.favoriteIds.value?.let { adapter.setFavorites(it) }
        }

        vm.favoriteIds.observe(viewLifecycleOwner) { adapter.setFavorites(it) }

        vm.loadAll()
    }

    override fun onDestroyView() {
        _vb = null
        super.onDestroyView()
    }
}