package com.example.clasesita2android

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// ejercicio 5 gridlayout con una calculadora basica que opera de izquierda a derecha
class Ejercicio5Activity : AppCompatActivity() {

    // pantalla donde se ven los numeros
    private lateinit var tvPantalla: TextView
    // resultado guardado hasta ahora
    private var acumulado = 0.0
    // operacion pendiente o null si no hay ninguna
    private var operador: String? = null
    // true cuando el siguiente digito empieza un numero nuevo
    private var nuevoNumero = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // la pantalla se dibuja de borde a borde
        enableEdgeToEdge()
        // carga el diseño ejercicio5 xml
        setContentView(R.layout.ejercicio5)
        // agrega padding para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvPantalla = findViewById(R.id.tvPantalla)

        // todos los botones de digitos escriben su numero en la pantalla
        val digitos = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )
        for (id in digitos) {
            val boton = findViewById<Button>(id)
            boton.setOnClickListener { escribirDigito(boton.text.toString()) }
        }

        // los botones de operacion guardan la operacion elegida
        val operadores = listOf(R.id.btnSumar, R.id.btnRestar, R.id.btnMultiplicar, R.id.btnDividir)
        for (id in operadores) {
            val boton = findViewById<Button>(id)
            boton.setOnClickListener { elegirOperador(boton.text.toString()) }
        }

        // botones especiales punto igual limpiar borrar y regresar
        findViewById<Button>(R.id.btnPunto).setOnClickListener { escribirPunto() }
        findViewById<Button>(R.id.btnIgual).setOnClickListener { igual() }
        findViewById<Button>(R.id.btnC).setOnClickListener { limpiar() }
        findViewById<Button>(R.id.btnBorrar).setOnClickListener { borrar() }
        findViewById<Button>(R.id.btnRegresar).setOnClickListener { regresar() }
    }

    // agrega un digito o reemplaza el cero inicial
    fun escribirDigito(digito: String) {
        val actual = tvPantalla.text.toString()
        tvPantalla.text = if (nuevoNumero || actual == "0" || actual == ERROR) digito else actual + digito
        nuevoNumero = false
    }

    // agrega el punto decimal solo una vez por numero
    fun escribirPunto() {
        val actual = tvPantalla.text.toString()
        if (nuevoNumero || actual == ERROR) {
            tvPantalla.text = "0."
            nuevoNumero = false
        } else if (!actual.contains(".")) {
            tvPantalla.text = "$actual."
        }
    }

    // guarda la operacion y si ya habia una pendiente la calcula primero
    fun elegirOperador(op: String) {
        if (tvPantalla.text.toString() == ERROR) return
        if (operador != null && !nuevoNumero) {
            if (!calcular()) return
        } else {
            acumulado = valorPantalla()
        }
        operador = op
        nuevoNumero = true
    }

    // muestra el resultado de la operacion pendiente
    fun igual() {
        if (operador == null || tvPantalla.text.toString() == ERROR) return
        calcular()
        operador = null
        nuevoNumero = true
    }

    // aplica la operacion pendiente y devuelve false si hubo division entre cero
    private fun calcular(): Boolean {
        val b = valorPantalla()
        val resultado = when (operador) {
            "+" -> acumulado + b
            "-" -> acumulado - b
            "×" -> acumulado * b
            // dividir entre cero da null para mostrar error
            "÷" -> if (b == 0.0) null else acumulado / b
            else -> b
        }
        if (resultado == null) {
            limpiar()
            tvPantalla.text = ERROR
            return false
        }
        acumulado = resultado
        tvPantalla.text = formatear(resultado)
        return true
    }

    // reinicia la calculadora y deja la pantalla en cero
    fun limpiar() {
        acumulado = 0.0
        operador = null
        nuevoNumero = true
        tvPantalla.text = getString(R.string.ej5_cero)
    }

    // borra el ultimo digito escrito
    fun borrar() {
        val actual = tvPantalla.text.toString()
        if (nuevoNumero || actual == ERROR) return
        tvPantalla.text = if (actual.length <= 1) "0" else actual.dropLast(1)
    }

    // cierra esta ventana y vuelve a la anterior
    fun regresar() {
        finish()
    }

    // convierte el texto de la pantalla en numero
    private fun valorPantalla(): Double = tvPantalla.text.toString().toDoubleOrNull() ?: 0.0

    // quita el punto cero cuando el resultado es entero
    private fun formatear(valor: Double): String =
        if (valor % 1.0 == 0.0 && kotlin.math.abs(valor) < 1e15) valor.toLong().toString()
        else valor.toString()

    // texto que se muestra cuando hay un error
    companion object {
        private const val ERROR = "Error"
    }
}
