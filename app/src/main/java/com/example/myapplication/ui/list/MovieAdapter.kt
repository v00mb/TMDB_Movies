package com.example.myapplication.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.myapplication.R
import com.example.myapplication.databinding.ItemMovieBinding
import com.example.myapplication.model.Movie

class MovieAdapter(
    private val onClick: (Movie) -> Unit,
    private val onToggleFavorite: (Movie) -> Unit
) : RecyclerView.Adapter<MovieAdapter.VH>() {

    private val items = mutableListOf<Movie>()
    private var favoriteIds: Set<Int> = emptySet()

    fun submit(movies: List<Movie>) {
        items.clear()
        items.addAll(movies)
        notifyDataSetChanged()
    }

    fun setFavorites(ids: Set<Int>) {
        favoriteIds = ids
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val vb = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(vb)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], favoriteIds.contains(items[position].id), onClick, onToggleFavorite)
    }

    class VH(private val vb: ItemMovieBinding) : RecyclerView.ViewHolder(vb.root) {
        fun bind(
            movie: Movie,
            isFav: Boolean,
            onClick: (Movie) -> Unit,
            onToggleFavorite: (Movie) -> Unit
        ) {
            vb.title.text = movie.title
            vb.overview.text = movie.overview
            vb.poster.load(movie.posterUrl)

            vb.favBtn.setImageResource(
                if (isFav) android.R.drawable.btn_star_big_on else android.R.drawable.btn_star_big_off
            )

            vb.root.setOnClickListener { onClick(movie) }
            vb.favBtn.setOnClickListener { onToggleFavorite(movie) }
        }
    }
}