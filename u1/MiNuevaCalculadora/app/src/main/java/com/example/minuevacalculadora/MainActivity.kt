package com.example.minuevacalculadora

import android.os.Bundle
import android.os.PersistableBundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.minuevacalculadora.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var binding: ActivityMainBinding
    private var primerNumero=0.0
    private var operador = ""
    private var nuevoNumero = true
    private var segundoNumeroIntroducido = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setMyListener()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
    private  fun setMyListener(){
        binding.bt0.setOnClickListener(this)
        binding.bt1.setOnClickListener(this)
        binding.bt2.setOnClickListener(this)
        binding.bt3.setOnClickListener(this)
        binding.bt4.setOnClickListener(this)
        binding.bt5.setOnClickListener(this)
        binding.bt6.setOnClickListener(this)
        binding.bt7.setOnClickListener(this)
        binding.bt8.setOnClickListener(this)
        binding.bt9.setOnClickListener(this)
        binding.btsuma.setOnClickListener(this)
        binding.btresta.setOnClickListener(this)
        binding.btmulti.setOnClickListener(this)
        binding.btdiv.setOnClickListener(this)
        binding.btcoma.setOnClickListener(this)
        binding.btce.setOnClickListener(this)
        binding.btigual.setOnClickListener(this)
    }
    override fun onClick(boton: View?) {
        when(boton){
            binding.bt0->onNumberPress(binding.bt0.text.toString())
            binding.bt1->onNumberPress(binding.bt1.text.toString())
            binding.bt2->onNumberPress(binding.bt2.text.toString())
            binding.bt3->onNumberPress(binding.bt3.text.toString())
            binding.bt4->onNumberPress(binding.bt4.text.toString())
            binding.bt5->onNumberPress(binding.bt5.text.toString())
            binding.bt6->onNumberPress(binding.bt6.text.toString())
            binding.bt7->onNumberPress(binding.bt7.text.toString())
            binding.bt8->onNumberPress(binding.bt8.text.toString())
            binding.bt9->onNumberPress(binding.bt9.text.toString())
            binding.btcoma->onNumberPress(binding.btcoma.text.toString())
            binding.btsuma->onOperationPress(binding.btsuma.text.toString())
            binding.btresta->onOperationPress(binding.btresta.text.toString())
            binding.btmulti->onOperationPress(binding.btmulti.text.toString())
            binding.btdiv->onOperationPress(binding.btdiv.text.toString())
            binding.btigual->onEqualPress()
            binding.btce->onClearPress()


        }
    }
    private fun onNumberPress(number: String){
        val pantalla = binding.numero.text.toString()

        if (pantalla == "0" || nuevoNumero ){
            binding.numero.text = number
        }else{

                binding.numero.text = pantalla + number

        }
        nuevoNumero = false
        if (operador.isNotEmpty()){
            segundoNumeroIntroducido  = true
        }

    }
    private fun onOperationPress(operation:String){
        //si el operador no está vacio hago el calculo
        //si el operador está vacío le asignno la operacion al operador
       //y asigno loque haya por pantalla al primer numero
        if (binding.numero.text.toString() != "No se puede dividir entre 0") {
            if (operador.isNotEmpty() && segundoNumeroIntroducido) {
                realizarCalculo(operation)

            } else {
                operador = operation
                primerNumero = binding.numero.text.toString().replace(",", ".").toDouble()
            }
            nuevoNumero = true
            segundoNumeroIntroducido = false
        }

    }
    private fun onClearPress(){
        binding.numero.text = "0"
        primerNumero = 0.0
        nuevoNumero = true
        segundoNumeroIntroducido=false
        operador=""

    }
    private fun onEqualPress(){
        if (operador.isNotEmpty() && segundoNumeroIntroducido) {
            realizarCalculo("")
            primerNumero = 0.0
            nuevoNumero = true
            segundoNumeroIntroducido=false
            operador=""
        }
    }
    private fun realizarCalculo(nextOperation: String){

        val segundoNumero = binding.numero.text.toString().replace(",",".").toDouble()
        if (operador=="/" && segundoNumero== 0.0){
            binding.numero.text ="No se puede dividir entre 0"
            primerNumero = 0.0
            operador=""
            nuevoNumero=true
            segundoNumeroIntroducido=false

        }else{
            val resultado = when (operador){
                "+"-> primerNumero+segundoNumero
                "-"-> primerNumero-segundoNumero
                "*"-> primerNumero*segundoNumero
                "/"-> primerNumero/segundoNumero
                else -> 0
            }

            binding.numero.text = resultado.toString().replace(".",",")
            operador=nextOperation
            primerNumero =resultado.toDouble()
        }

    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        //Contenido de la pantalla
        outState.putString("pantalla",binding.numero.text.toString())
        //Contenido de primerNumero
        outState.putDouble("primerNumero",primerNumero)
        //Contenido de Operador
        outState.putString("operador",operador)
        //contenido de los booleanos
        outState.putBoolean("nuevoNumero",nuevoNumero)
        outState.putBoolean("segundoNumeroIntroducido", segundoNumeroIntroducido)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        //Contenido de la pantalla
        binding.numero.text = savedInstanceState.getString("pantalla").toString()
        //Contenido de primerNumero
        primerNumero= savedInstanceState.getDouble("primerNumero")
        //Contenido de Operador
        operador = savedInstanceState.getString("operador").toString()
        //contenido de los booleanos
        nuevoNumero= savedInstanceState.getBoolean("nuevoNumero")
        segundoNumeroIntroducido= savedInstanceState.getBoolean("segundoNumeroIntroducido")
    }
}