package com.example.myapplication.ui.details

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import coil.load
import com.example.myapplication.R
import com.example.myapplication.data.AppGraph
import com.example.myapplication.databinding.FragmentMovieDetailsBinding

class MovieDetailsFragment : Fragment(R.layout.fragment_movie_details) {

    private var _vb: FragmentMovieDetailsBinding? = null
    private val vb get() = _vb!!

    private val vm by viewModels<MovieDetailsViewModel> {
        MovieDetailsVmFactory(
            AppGraph.provideRepository(),
            AppGraph.provideFavorites(requireContext())
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        _vb = FragmentMovieDetailsBinding.bind(view)

        val movieId = requireArguments().getInt("movieId")

        vm.movie.observe(viewLifecycleOwner) { movie ->
            if (movie != null) {
                vb.poster.load(movie.posterUrl)
                vb.title.text = movie.title
                vb.year.text = movie.releaseYear?.let { "Year: $it" } ?: "Year: —"
                vb.overview.text = movie.overview
            }
        }

        vm.favoriteIds.observe(viewLifecycleOwner) { favs ->
            val isFav = favs.contains(movieId)
            vb.favBtn.setImageResource(
                if (isFav) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
            )
        }

        vb.favBtn.setOnClickListener { vm.toggleFavorite(movieId) }

        vm.loading.observe(viewLifecycleOwner) { vb.progress.visibility = if (it) View.VISIBLE else View.GONE }
        vm.error.observe(viewLifecycleOwner) {
            vb.errorText.visibility = if (it != null) View.VISIBLE else View.GONE
            vb.errorText.text = it ?: ""
        }

        vm.load(movieId)
    }

    override fun onDestroyView() {
        _vb = null
        super.onDestroyView()
    }
}