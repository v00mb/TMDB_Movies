package com.example.myapplication.ui.list

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.R
import com.example.myapplication.data.AppGraph
import com.example.myapplication.databinding.FragmentMovieListBinding

class MovieListFragment : Fragment(R.layout.fragment_movie_list) {

    private var _vb: FragmentMovieListBinding? = null
    private val vb get() = _vb!!

    private val vm by viewModels<MovieListViewModel> {
        MovieListVmFactory(
            AppGraph.provideRepository(),
            AppGraph.provideFavorites(requireContext())
        )
    }

    private lateinit var adapter: MovieAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _vb = FragmentMovieListBinding.bind(view)

        adapter = MovieAdapter(
            onClick = { movie ->
                val args = Bundle().apply { putInt("movieId", movie.id) }
                findNavController().navigate(R.id.action_movieListFragment_to_movieDetailsFragment, args)
            },
            onToggleFavorite = { movie -> vm.toggleFavorite(movie.id) }
        )

        vb.recycler.layoutManager = LinearLayoutManager(requireContext())
        vb.recycler.adapter = adapter

        vm.movies.observe(viewLifecycleOwner) { adapter.submit(it) }
        vm.favoriteIds.observe(viewLifecycleOwner) { adapter.setFavorites(it) }

        vm.loading.observe(viewLifecycleOwner) { vb.progress.visibility = if (it) View.VISIBLE else View.GONE }
        vm.error.observe(viewLifecycleOwner) {
            vb.errorText.visibility = if (it != null) View.VISIBLE else View.GONE
            vb.errorText.text = it ?: ""
        }

        vm.load()
    }

    override fun onDestroyView() {
        _vb = null
        super.onDestroyView()
    }
}