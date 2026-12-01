package com.example.tomaspalmacartelera

import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.tomaspalmacartelera.databinding.ActivityDetailBinding

/** Pantalla de detalle: muestra el cartel grande y la descripción de la película elegida. */
class DetailActivity : AppCompatActivity() {

    companion object {
        /** Clave con la que MainActivity envía la película dentro del Intent. */
        const val EXTRA_MOVIE = "DetailActivity:movie"
    }

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // A partir de Android 13 (TIRAMISU) getParcelableExtra necesita indicar la clase;
        // la versión sin clase está deprecada, pero se usa en versiones anteriores.
        val movie = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_MOVIE, Movie::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra<Movie>(EXTRA_MOVIE)
        }

        if (movie != null) {
            title = movie.title // el título de la película aparece en la topBar
            Glide.with(this).load(movie.cover).into(binding.backdrop)
            binding.summary.text = movie.description
        }
    }
}
