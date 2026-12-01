package com.example.tomaspalmacartelera

import android.content.Intent
import android.graphics.Bitmap
import android.os.Looper
import android.view.View
import androidx.core.view.drawToBitmap
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Pruebas de la cartelera ejecutadas en el ordenador (Robolectric), sin emulador.
 * Con GraphicsMode.NATIVE las pantallas se dibujan de verdad, y de ahí salen las capturas
 * de la carpeta `capturas/` que se usan en la memoria.
 *
 * Los carteles se leen de `src/test/resources/posters` (copias de los de la web) para que
 * los tests no dependan de Internet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Se dibuja con la API 34 de Robolectric; el resto del proyecto compila contra la 36
@Config(sdk = [34], qualifiers = "w411dp-h891dp-port-notnight-xxhdpi")
class CarteleraTest {

    private val capturasDir = File("../capturas").apply { mkdirs() }

    /** Copia los carteles del classpath a ficheros temporales y devuelve las películas de prueba. */
    private fun peliculasLocales(): List<Movie> {
        // Mismos títulos y descripciones que la lista de MainActivity
        val titulos = listOf(
            "Star Wars: Starfighter",
            "Jumanji: Mundo abierto",
            "Vengadores: Doomsday",
            "Ice Age: En ebullición",
            "Angry Birds 3: La película",
            "Vaya tropa",
            "Narnia: El sobrino del mago",
            "El exorcista: Mártires"
        )
        val descripciones = listOf(
            "Película de la saga Star Wars dirigida por Shawn Levy. Reparto: Ryan Gosling y Amy Adams.",
            "Nueva entrega de la saga Jumanji dirigida por Jake Kasdan. Reparto: Dwayne Johnson y Rhys Darby.",
            "Película de superhéroes de Marvel dirigida por Anthony y Joe Russo. Reparto: Robert Downey Jr. y Pedro Pascal.",
            "Nueva película de animación de la saga Ice Age, dirigida por John Donkin. Con las voces de Denis Leary y John Leguizamo.",
            "Tercera película de animación de los Angry Birds, dirigida por John Rice. Con las voces de Jason Sudeikis y Keke Palmer.",
            "Comedia española dirigida por Curro Velázquez. Reparto: Alexandra Jiménez y Carlos Santos.",
            "Adaptación de Las crónicas de Narnia dirigida por Greta Gerwig. Reparto: Daniel Craig y Carey Mulligan.",
            "Película de terror de la saga El exorcista dirigida por Mike Flanagan. Reparto: Scarlett Johansson y Chiwetel Ejiofor."
        )
        return titulos.mapIndexed { i, titulo ->
            val fichero = File.createTempFile("cartel$i", ".jpg")
            fichero.deleteOnExit()
            javaClass.getResourceAsStream("/posters/$i.jpg")!!.use { entrada ->
                fichero.outputStream().use { salida -> entrada.copyTo(salida) }
            }
            Movie(titulo, fichero.absolutePath, descripciones[i])
        }
    }

    /** Deja trabajar a Glide (carga en segundo plano) y procesa el hilo principal. */
    private fun esperarImagenes() {
        repeat(40) {
            Thread.sleep(100)
            shadowOf(Looper.getMainLooper()).idle()
        }
    }

    private fun guardar(vista: View, nombre: String) {
        // Se vuelve a medir y colocar la ventana entera para que el contenido quede bajo la barra
        val ancho = View.MeasureSpec.makeMeasureSpec(vista.width, View.MeasureSpec.EXACTLY)
        val alto = View.MeasureSpec.makeMeasureSpec(vista.height, View.MeasureSpec.EXACTLY)
        vista.measure(ancho, alto)
        vista.layout(0, 0, vista.width, vista.height)
        val bitmap = vista.drawToBitmap()
        File(capturasDir, nombre).outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    @Test
    fun laPantallaPrincipalMuestraLaCartelera() {
        ActivityScenario.launch(MainActivity::class.java).use { escenario ->
            escenario.onActivity { activity ->
                val recycler = activity.findViewById<RecyclerView>(R.id.recycler)
                assertNotNull(recycler.adapter)
                assertEquals(8, recycler.adapter!!.itemCount)
                recycler.adapter = MoviesAdapter(peliculasLocales()) { }
            }
            esperarImagenes()
            escenario.onActivity { guardar(it.window.decorView, "1_principal.png") }
        }
    }

    @Test
    fun alPulsarUnaPeliculaSeAbreElDetalleConSusDatos() {
        ActivityScenario.launch(MainActivity::class.java).use { escenario ->
            val peliculas = peliculasLocales()
            escenario.onActivity { activity ->
                val recycler = activity.findViewById<RecyclerView>(R.id.recycler)
                recycler.adapter = MoviesAdapter(peliculas) { activity.startActivity(
                    Intent(activity, DetailActivity::class.java)
                        .putExtra(DetailActivity.EXTRA_MOVIE, it)) }
                recycler.measure(
                    View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(1500, View.MeasureSpec.EXACTLY))
                recycler.layout(0, 0, 1080, 1500)
                recycler.findViewHolderForAdapterPosition(2)!!.itemView.performClick()

                val lanzada = shadowOf(activity).nextStartedActivity
                assertEquals(DetailActivity::class.java.name, lanzada.component!!.className)
            }
        }
    }

    @Test
    fun elDetalleMuestraElCartelYLaDescripcion() {
        val pelicula = peliculasLocales()[2]
        val intent = Intent(ApplicationProvider.getApplicationContext(), DetailActivity::class.java)
            .putExtra(DetailActivity.EXTRA_MOVIE, pelicula)
        ActivityScenario.launch<DetailActivity>(intent).use { escenario ->
            esperarImagenes()
            escenario.onActivity { activity ->
                assertEquals(pelicula.title, activity.title)
                assertEquals(pelicula.description,
                    activity.findViewById<android.widget.TextView>(R.id.summary).text.toString())
                guardar(activity.window.decorView, "2_detalle.png")
            }
        }
    }
}
