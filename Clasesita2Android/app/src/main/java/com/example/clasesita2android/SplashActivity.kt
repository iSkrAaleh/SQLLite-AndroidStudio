package com.example.clasesita2android

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

// pantalla de inicio que muestra el logo del robot y luego abre la botonera
class SplashActivity : AppCompatActivity() {

    // sirve para esperar unos segundos antes de pasar a la botonera
    private val handler = Handler(Looper.getMainLooper())
    private val irAlMenu = Runnable { abrirMenu() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // la pantalla se dibuja de borde a borde
        enableEdgeToEdge()
        // carga el diseño activity_splash xml
        setContentView(R.layout.activity_splash)

        val logo = findViewById<FrameLayout>(R.id.logoContainer)
        val titulo = findViewById<TextView>(R.id.tvSplashTitle)
        val subtitulo = findViewById<TextView>(R.id.tvSplashSub)

        animarEntrada(logo, titulo, subtitulo)

        // despues de 2.5 segundos pasa a la botonera
        handler.postDelayed(irAlMenu, DURACION_SPLASH)
    }

    // el logo crece con un pequeño rebote y los textos aparecen poco a poco
    private fun animarEntrada(logo: View, titulo: View, subtitulo: View) {
        logo.scaleX = 0.3f
        logo.scaleY = 0.3f
        logo.alpha = 0f
        logo.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(900)
            .setInterpolator(OvershootInterpolator())
            .start()

        titulo.alpha = 0f
        titulo.translationY = 40f
        titulo.animate().alpha(1f).translationY(0f).setStartDelay(600).setDuration(600).start()

        subtitulo.alpha = 0f
        subtitulo.animate().alpha(1f).setStartDelay(1000).setDuration(600).start()
    }

    // abre la botonera y cierra el inicio para que no se vuelva aqui con atras
    private fun abrirMenu() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    override fun onDestroy() {
        // si se cierra antes de tiempo se cancela el salto
        handler.removeCallbacks(irAlMenu)
        super.onDestroy()
    }

    companion object {
        private const val DURACION_SPLASH = 2500L
    }
}
