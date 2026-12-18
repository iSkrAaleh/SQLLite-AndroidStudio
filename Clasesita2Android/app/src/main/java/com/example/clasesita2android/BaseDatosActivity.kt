package com.example.clasesita2android

import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

// muestra la tabla medidores de sqlite tal cual, con select *
class BaseDatosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // la pantalla se dibuja de borde a borde
        enableEdgeToEdge()
        // carga el diseño activity_base_datos xml
        setContentView(R.layout.activity_base_datos)
        // agrega padding para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left + dp(16), systemBars.top + dp(16),
                systemBars.right + dp(16), systemBars.bottom + dp(16)
            )
            insets
        }

        findViewById<Button>(R.id.btnRegresar).setOnClickListener {
            regresar()
        }

        mostrarTabla()
    }

    // ejecuta select * y dibuja una fila por cada registro
    private fun mostrarTabla() {
        val db = MedidoresDbHelper.obtener(this)
        val (columnas, filas) = db.consultaCruda()
        val tabla = MedidoresDbHelper.TABLA

        findViewById<TextView>(R.id.tvConsulta).text = getString(R.string.bd_consulta, tabla)
        findViewById<TextView>(R.id.tvInfo).text = getString(
            R.string.bd_info,
            MedidoresDbHelper.NOMBRE_BD_PUBLICO,
            tabla,
            columnas.joinToString(", "),
            filas.size
        )
        findViewById<TextView>(R.id.tvVacia).visibility =
            if (filas.isEmpty()) View.VISIBLE else View.GONE

        val tablaDatos = findViewById<TableLayout>(R.id.tablaDatos)
        tablaDatos.removeAllViews()

        // encabezado con los nombres de las columnas
        tablaDatos.addView(crearFila(columnas, esEncabezado = true, par = false))
        // una fila por cada medidor guardado
        filas.forEachIndexed { i, fila ->
            tablaDatos.addView(crearFila(fila, esEncabezado = false, par = i % 2 == 0))
        }
    }

    private fun crearFila(valores: List<String>, esEncabezado: Boolean, par: Boolean): TableRow {
        val fila = TableRow(this)
        for (valor in valores) {
            val celda = TextView(this).apply {
                text = valor
                textSize = 13f
                typeface = Typeface.MONOSPACE
                setPadding(dp(10), dp(8), dp(10), dp(8))
                if (esEncabezado) {
                    setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
                    setTextColor(ContextCompat.getColor(context, R.color.white))
                    setBackgroundColor(ContextCompat.getColor(context, R.color.primary_blue))
                } else {
                    setTextColor(ContextCompat.getColor(context, R.color.black))
                    val fondo = if (par) R.color.card_bg else R.color.icon_circle_bg
                    setBackgroundColor(ContextCompat.getColor(context, fondo))
                }
            }
            // 1dp de separacion para que se vean las lineas de la tabla
            val params = TableRow.LayoutParams(
                TableRow.LayoutParams.WRAP_CONTENT,
                TableRow.LayoutParams.MATCH_PARENT
            ).apply { setMargins(1, 1, 1, 1) }
            fila.addView(celda, params)
        }
        return fila
    }

    private fun dp(valor: Int): Int = (valor * resources.displayMetrics.density).toInt()

    // cierra esta ventana y vuelve a la anterior
    fun regresar() {
        finish()
    }
}
