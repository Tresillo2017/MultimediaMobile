package com.example.tomaspalmacartelera

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.tomaspalmacartelera.databinding.ActivityMainBinding

/** Pantalla principal: muestra el logo y la cartelera en una cuadrícula de 2 columnas. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // ViewBinding: acceso directo a las vistas del layout sin findViewById
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Lista de películas (datos tomados de https://www.lahiguera.net/cinemania/carteles.php)
        val movies: List<Movie> = listOf(
            Movie(
                title = "Star Wars: Starfighter",
                cover = "https://www.lahiguera.net/cinemania/pelicula/11768/star_wars_starfighter-cartel-13629.jpg",
                description = "Película de la saga Star Wars dirigida por Shawn Levy. Reparto: Ryan Gosling y Amy Adams."
            ),
            Movie(
                title = "Jumanji: Mundo abierto",
                cover = "https://www.lahiguera.net/cinemania/pelicula/12396/jumanji_mundo_abierto-cartel-13626.jpg",
                description = "Nueva entrega de la saga Jumanji dirigida por Jake Kasdan. Reparto: Dwayne Johnson y Rhys Darby."
            ),
            Movie(
                title = "Vengadores: Doomsday",
                cover = "https://www.lahiguera.net/cinemania/pelicula/12416/vengadores_doomsday-cartel-13614.jpg",
                description = "Película de superhéroes de Marvel dirigida por Anthony y Joe Russo. Reparto: Robert Downey Jr. y Pedro Pascal."
            ),
            Movie(
                title = "Ice Age: En ebullición",
                cover = "https://www.lahiguera.net/cinemania/pelicula/12364/ice_age_en_ebullicion-cartel-13611.jpg",
                description = "Nueva película de animación de la saga Ice Age, dirigida por John Donkin. Con las voces de Denis Leary y John Leguizamo."
            ),
            Movie(
                title = "Angry Birds 3: La película",
                cover = "https://www.lahiguera.net/cinemania/pelicula/12394/angry_birds_3_la_pelicula-cartel-13609.jpg",
                description = "Tercera película de animación de los Angry Birds, dirigida por John Rice. Con las voces de Jason Sudeikis y Keke Palmer."
            ),
            Movie(
                title = "Vaya tropa",
                cover = "https://www.lahiguera.net/cinemania/pelicula/12593/vaya_tropa-cartel-13603.jpg",
                description = "Comedia española dirigida por Curro Velázquez. Reparto: Alexandra Jiménez y Carlos Santos."
            ),
            Movie(
                title = "Narnia: El sobrino del mago",
                cover = "https://www.lahiguera.net/cinemania/pelicula/12580/narnia_el_sobrino_del_mago-cartel-13521.jpg",
                description = "Adaptación de Las crónicas de Narnia dirigida por Greta Gerwig. Reparto: Daniel Craig y Carey Mulligan."
            ),
            Movie(
                title = "El exorcista: Mártires",
                cover = "https://www.lahiguera.net/cinemania/pelicula/12581/el_exorcista_martires-cartel-13551.jpg",
                description = "Película de terror de la saga El exorcista dirigida por Mike Flanagan. Reparto: Scarlett Johansson y Chiwetel Ejiofor."
            )
        )

        // Se asigna el Adapter al RecyclerView; la lambda se ejecuta al pulsar una película
        binding.recycler.adapter = MoviesAdapter(movies) { movie ->
            navigateTo(movie)
        }
    }

    /** Abre DetailActivity enviando la película pulsada dentro del Intent. */
    private fun navigateTo(movie: Movie) {
        val intent = Intent(this, DetailActivity::class.java)
        intent.putExtra(DetailActivity.EXTRA_MOVIE, movie)
        startActivity(intent)
    }
}
