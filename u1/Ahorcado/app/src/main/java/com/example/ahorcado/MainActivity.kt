package com.example.ahorcado

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.ahorcado.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var binding: ActivityMainBinding
    private lateinit var cajas: List<TextView>
    private lateinit var partida: Ahorcado

    /** Imagen del ahorcado según los fallos cometidos (0 a 6). */
    private val imagenesFallos = intArrayOf(
        R.drawable.ahorcado_0, R.drawable.ahorcado_1, R.drawable.ahorcado_2, R.drawable.ahorcado_3,
        R.drawable.ahorcado_4, R.drawable.ahorcado_5, R.drawable.ahorcado_6
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        cajas = listOf(binding.letra0, binding.letra1, binding.letra2, binding.letra3, binding.letra4)
        partida = savedInstanceState?.let(::restaurarPartida) ?: nuevaPartida()
        setMyListener()
        pintar()
    }

    private fun setMyListener() {
        binding.btEnviar.setOnClickListener(this)
        binding.btReset.setOnClickListener(this)
        binding.etLetra.setOnEditorActionListener { _, accion, _ ->
            (accion == EditorInfo.IME_ACTION_DONE).also { if (it) enviarLetra() }
        }
    }

    override fun onClick(boton: View?) {
        when (boton) {
            binding.btReset -> reiniciar()
            binding.btEnviar -> enviarLetra()
        }
    }

    private fun nuevaPartida(): Ahorcado =
        Ahorcado.nueva(resources.getStringArray(R.array.palabras).toList())

    private fun restaurarPartida(estado: Bundle): Ahorcado? {
        val palabra = estado.getString(CLAVE_PALABRA) ?: return null
        return Ahorcado.restaurar(
            palabra,
            estado.getString(CLAVE_ACIERTOS).orEmpty(),
            estado.getString(CLAVE_ERRORES).orEmpty()
        )
    }

    private fun reiniciar() {
        partida = nuevaPartida()
        binding.etLetra.text.clear()
        pintar()
    }

    private fun enviarLetra() {
        val texto = binding.etLetra.text.toString().trim()
        if (texto.isEmpty()) {
            avisar(getString(R.string.msg_vacia))
            return
        }
        val intento = partida.probar(texto.first())
        partida = intento.partida
        when (intento.resultado) {
            Resultado.REPETIDA -> avisar(getString(R.string.msg_repetida, texto.first().uppercase()))
            Resultado.INVALIDA -> avisar(getString(R.string.msg_invalida))
            else -> Unit
        }
        binding.etLetra.text.clear()
        ocultarTeclado()
        pintar()
    }

    private fun avisar(mensaje: String) = Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()

    private fun ocultarTeclado() {
        binding.etLetra.clearFocus()
        WindowCompat.getInsetsController(window, binding.etLetra).hide(WindowInsetsCompat.Type.ime())
    }

    /** Refleja el estado de la partida en las cajas, los errores, los intentos y la imagen. */
    private fun pintar() {
        val letras = if (partida.estado == Estado.PERDIDO) partida.letrasReveladas else partida.letrasVisibles
        cajas.forEachIndexed { i, caja -> caja.text = letras[i]?.toString().orEmpty() }
        binding.tvErrores.text = partida.errores.joinToString(" ")
        binding.tvIntentos.text = when (partida.estado) {
            Estado.GANADO -> getString(R.string.has_ganado)
            Estado.PERDIDO -> getString(R.string.has_perdido)
            Estado.JUGANDO -> resources.getQuantityString(
                R.plurals.intentos, partida.intentosRestantes, partida.intentosRestantes
            )
        }
        binding.imgAhorcado.setImageResource(
            if (partida.estado == Estado.GANADO) R.drawable.ahorcado_ganado
            else imagenesFallos[partida.errores.size]
        )
        val jugando = partida.estado == Estado.JUGANDO
        binding.etLetra.isEnabled = jugando
        binding.btEnviar.isEnabled = jugando
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(CLAVE_PALABRA, partida.palabra)
        outState.putString(CLAVE_ACIERTOS, partida.aciertos.joinToString(""))
        outState.putString(CLAVE_ERRORES, partida.errores.joinToString(""))
    }

    private companion object {
        const val CLAVE_PALABRA = "palabra"
        const val CLAVE_ACIERTOS = "aciertos"
        const val CLAVE_ERRORES = "errores"
    }
}
