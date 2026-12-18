package com.example.clasesita2android

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// pantalla principal con la botonera que abre cada ventana
class MainActivity : AppCompatActivity() {

    // titulo de la pantalla principal
    private lateinit var tvTitle: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // la pantalla se dibuja de borde a borde
        enableEdgeToEdge()
        // carga el diseño activity_main xml
        setContentView(R.layout.activity_main)
        // agrega padding para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvTitle = findViewById(R.id.tvTitle)

        // botones de las ventanas hechas en clase
        val btnManagerVentana = findViewById<Button>(R.id.btnManagerVentana)
        val btnButton2 = findViewById<Button>(R.id.btnButton2)
        val btnButton3 = findViewById<Button>(R.id.btnButton3)
        // botones nuevos uno por cada ejercicio del taller
        val btnEjercicio1 = findViewById<Button>(R.id.btnEjercicio1)
        val btnEjercicio2 = findViewById<Button>(R.id.btnEjercicio2)
        val btnEjercicio3 = findViewById<Button>(R.id.btnEjercicio3)
        val btnEjercicio4 = findViewById<Button>(R.id.btnEjercicio4)
        val btnEjercicio5 = findViewById<Button>(R.id.btnEjercicio5)
        // boton del gps con la brujula
        val btnGps = findViewById<Button>(R.id.btnGps)
        // boton de medidores con sqlite
        val btnMedidores = findViewById<Button>(R.id.btnMedidores)

        // cada boton llama a la funcion que abre su ventana
        btnManagerVentana.setOnClickListener {
            irVentanaHome()
        }

        btnButton2.setOnClickListener {
            irVentana2()
        }

        btnButton3.setOnClickListener {
            irVentana3()
        }

        btnEjercicio1.setOnClickListener {
            irEjercicio1()
        }

        btnEjercicio2.setOnClickListener {
            irEjercicio2()
        }

        btnEjercicio3.setOnClickListener {
            irEjercicio3()
        }

        btnEjercicio4.setOnClickListener {
            irEjercicio4()
        }

        btnEjercicio5.setOnClickListener {
            irEjercicio5()
        }

        btnGps.setOnClickListener {
            irGps()
        }

        btnMedidores.setOnClickListener {
            irMedidores()
        }
    }

    // cambia el titulo y muestra un mensaje corto
    fun saludar() {
        tvTitle.text = getString(R.string.bienvenido_utpl)
        Toast.makeText(this, "¡Hola! Bienvenido UTPL", Toast.LENGTH_SHORT).show()
    }

    // muestra otro mensaje corto
    fun saludar2() {
        Toast.makeText(this, getString(R.string.saludar2_msg), Toast.LENGTH_SHORT).show()
    }

    // abre la ventana home hecha en clase
    fun irVentanaHome() {
        val irHome = Intent(this, MainActivity2::class.java)
        startActivity(irHome)
    }

    // abre la ventana perfil hecha en clase
    fun irVentana2() {
        val intent = Intent(this, MainActivity3::class.java)
        startActivity(intent)
    }

    // abre la ventana ajustes hecha en clase
    fun irVentana3() {
        val intent = Intent(this, MainActivity4::class.java)
        startActivity(intent)
    }

    // abre el ejercicio 1 linearlayout
    fun irEjercicio1() {
        val intent = Intent(this, Ejercicio1Activity::class.java)
        startActivity(intent)
    }

    // abre el ejercicio 2 relativelayout
    fun irEjercicio2() {
        val intent = Intent(this, Ejercicio2Activity::class.java)
        startActivity(intent)
    }

    // abre el ejercicio 3 constraintlayout
    fun irEjercicio3() {
        val intent = Intent(this, Ejercicio3Activity::class.java)
        startActivity(intent)
    }

    // abre el ejercicio 4 framelayout
    fun irEjercicio4() {
        val intent = Intent(this, Ejercicio4Activity::class.java)
        startActivity(intent)
    }

    // abre el ejercicio 5 gridlayout
    fun irEjercicio5() {
        val intent = Intent(this, Ejercicio5Activity::class.java)
        startActivity(intent)
    }

    // abre la pantalla del gps con las coordenadas
    fun irGps() {
        val intent = Intent(this, GpsActivity::class.java)
        startActivity(intent)
    }

    // abre el formulario de medidores que guarda en sqlite
    fun irMedidores() {
        val intent = Intent(this, MedidorActivity::class.java)
        startActivity(intent)
    }
}
