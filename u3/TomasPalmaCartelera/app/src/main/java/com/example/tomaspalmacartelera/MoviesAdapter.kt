package com.example.tomaspalmacartelera

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tomaspalmacartelera.databinding.ItemMovieBinding

/**
 * Adapter: conecta la lista de películas con el diseño de cada ítem (item_movie).
 *
 * @param movies lista de películas a mostrar
 * @param movieClicked lambda que se ejecuta al pulsar una película
 */
class MoviesAdapter(
    private val movies: List<Movie>,
    private val movieClicked: (Movie) -> Unit
) : RecyclerView.Adapter<MoviesAdapter.ViewHolder>() {

    /** RecyclerView pide un ViewHolder nuevo: se infla el diseño item_movie (aún sin datos). */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMovieBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    /** RecyclerView pide rellenar un ViewHolder con los datos de la posición indicada. */
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val movie = movies[position]
        holder.bind(movie)
        // Al pulsar el ítem se avisa a quien creó el Adapter (MainActivity)
        holder.itemView.setOnClickListener { movieClicked(movie) }
    }

    /** Número total de películas de la lista. */
    override fun getItemCount(): Int = movies.size

    /** ViewHolder: guarda las vistas de un ítem para no tener que buscarlas cada vez. */
    class ViewHolder(private val binding: ItemMovieBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(movie: Movie) {
            binding.title.text = movie.title
            // Glide descarga la imagen de la URL y la pone en el ImageView
            Glide.with(binding.root.context).load(movie.cover).into(binding.cover)
        }
    }
}
