package com.example.clasesita2android

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// ejercicio 3 constraintlayout con la pantalla de login
class Ejercicio3Activity : AppCompatActivity() {

    // campos del formulario
    private lateinit var etCorreo: EditText
    private lateinit var etClave: EditText
    private lateinit var cbRecordarme: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // la pantalla se dibuja de borde a borde
        enableEdgeToEdge()
        // carga el diseño ejercicio3 xml
        setContentView(R.layout.ejercicio3)
        // agrega padding para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // enlaza los campos con las vistas del xml
        etCorreo = findViewById(R.id.etCorreo)
        etClave = findViewById(R.id.etClave)
        cbRecordarme = findViewById(R.id.cbRecordarme)

        val btnIngresar = findViewById<Button>(R.id.btnIngresar)
        val btnCancelar = findViewById<Button>(R.id.btnCancelar)
        val btnRegresar = findViewById<Button>(R.id.btnRegresar)

        // ingresar valida los datos
        btnIngresar.setOnClickListener {
            ingresar()
        }

        // cancelar limpia el formulario
        btnCancelar.setOnClickListener {
            cancelar()
        }

        // regresar vuelve a la botonera
        btnRegresar.setOnClickListener {
            regresar()
        }
    }

    // revisa que correo y contraseña no esten vacios y saluda al usuario
    fun ingresar() {
        val correo = etCorreo.text.toString().trim()
        // si falta algun campo muestra un aviso y no continua
        if (correo.isEmpty() || etClave.text.isEmpty()) {
            Toast.makeText(this, getString(R.string.ej3_campos_vacios), Toast.LENGTH_SHORT).show()
            return
        }
        // si el checkbox esta marcado agrega el texto de recordado
        val recordar = if (cbRecordarme.isChecked) getString(R.string.ej3_recordado) else ""
        Toast.makeText(this, getString(R.string.ej3_bienvenido, correo) + recordar, Toast.LENGTH_SHORT).show()
    }

    // borra los campos y desmarca el checkbox
    fun cancelar() {
        etCorreo.text.clear()
        etClave.text.clear()
        cbRecordarme.isChecked = false
    }

    // cierra esta ventana y vuelve a la anterior
    fun regresar() {
        finish()
    }
}
