package com.example.clasesita2android

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

// ventana que muestra todos los medidores guardados en sqlite
class ListaMedidoresActivity : AppCompatActivity() {

    private lateinit var contenedor: LinearLayout
    private lateinit var tvTotal: TextView
    private lateinit var tvVacio: TextView
    private lateinit var db: MedidoresDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // la pantalla se dibuja de borde a borde
        enableEdgeToEdge()
        // carga el diseño activity_lista_medidores xml
        setContentView(R.layout.activity_lista_medidores)
        // agrega padding para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        contenedor = findViewById(R.id.contenedorLista)
        tvTotal = findViewById(R.id.tvTotal)
        tvVacio = findViewById(R.id.tvVacio)
        db = MedidoresDbHelper.obtener(this)

        // abre la tabla cruda de sqlite
        findViewById<Button>(R.id.btnVerBase).setOnClickListener {
            startActivity(Intent(this, BaseDatosActivity::class.java))
        }

        findViewById<Button>(R.id.btnRegresar).setOnClickListener {
            regresar()
        }
    }

    override fun onResume() {
        super.onResume()
        // cada vez que se entra se vuelve a leer la base
        cargarLista()
    }

    // lee los medidores y crea una tarjeta por cada uno
    private fun cargarLista() {
        val medidores = db.obtenerTodos()
        contenedor.removeAllViews()
        tvTotal.text = resources.getQuantityString(R.plurals.lista_total, medidores.size, medidores.size)
        tvVacio.visibility = if (medidores.isEmpty()) View.VISIBLE else View.GONE

        val inflater = LayoutInflater.from(this)
        for (medidor in medidores) {
            val tarjeta = inflater.inflate(R.layout.item_medidor, contenedor, false)
            val tvCodigo = tarjeta.findViewById<TextView>(R.id.tvCodigo)
            val tvFecha = tarjeta.findViewById<TextView>(R.id.tvFecha)
            val tvDetalles = tarjeta.findViewById<TextView>(R.id.tvDetalles)
            val btnVerMas = tarjeta.findViewById<Button>(R.id.btnVerMas)

            tvCodigo.text = medidor.codigo
            tvFecha.text = medidor.fecha
            tvDetalles.text = getString(
                R.string.lista_detalles,
                medidor.numero,
                medidor.barrio,
                String.format(Locale.US, "%.6f", medidor.latitud),
                String.format(Locale.US, "%.6f", medidor.longitud)
            )

            // ver mas muestra u oculta los detalles de lo que se guardo
            btnVerMas.setOnClickListener {
                val abierto = tvDetalles.visibility == View.VISIBLE
                tvDetalles.visibility = if (abierto) View.GONE else View.VISIBLE
                btnVerMas.setText(if (abierto) R.string.lista_ver_mas else R.string.lista_ver_menos)
            }

            contenedor.addView(tarjeta)
        }
    }

    // cierra esta ventana y vuelve a la anterior
    fun regresar() {
        finish()
    }
}
