package com.example.tresenraya

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.tresenraya.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var binding: ActivityMainBinding
    private lateinit var casillas: List<TextView>
    private var partida = Partida()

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
        casillas = listOf(
            binding.bt0, binding.bt1, binding.bt2,
            binding.bt3, binding.bt4, binding.bt5,
            binding.bt6, binding.bt7, binding.bt8
        )
        setMyListener()
        pintar()
    }

    private fun setMyListener() {
        casillas.forEach { it.setOnClickListener(this) }
        binding.btReset.setOnClickListener(this)
    }

    override fun onClick(boton: View?) {
        if (boton == binding.btReset) {
            partida.reiniciar()
            pintar()
            return
        }
        val posicion = casillas.indexOf(boton)
        if (posicion >= 0 && partida.marcar(posicion)) pintar()
    }

    /** Refleja el estado de la partida en el tablero y en el título. */
    private fun pintar() {
        casillas.forEachIndexed { i, casilla ->
            val ficha = partida.tablero[i]
            casilla.text = ficha.toString().trim()
            casilla.setTextColor(
                ContextCompat.getColor(this, if (ficha == 'X') R.color.color_x else R.color.color_o)
            )
        }
        val ganador = partida.ganador
        binding.titulo.setText(
            when {
                ganador == 'X' -> R.string.ganador_x
                ganador == 'O' -> R.string.ganador_o
                partida.hayEmpate -> R.string.empate
                partida.turno == 'X' -> R.string.turno_x
                else -> R.string.turno_o
            }
        )
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("tablero", partida.tablero)
        outState.putChar("turno", partida.turno)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        partida = Partida(
            savedInstanceState.getString("tablero") ?: Partida.VACIO.repeat(9),
            savedInstanceState.getChar("turno", 'X')
        )
        pintar()
    }
}
