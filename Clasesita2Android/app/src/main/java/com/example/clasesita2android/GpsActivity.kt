package com.example.clasesita2android

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

// pantalla del gps: muestra latitud y longitud y se actualizan cuando te mueves
class GpsActivity : AppCompatActivity() {

    private lateinit var tvLatitud: TextView
    private lateinit var tvLongitud: TextView
    private lateinit var tvEstado: TextView
    private lateinit var locationManager: LocationManager

    // escucha los cambios de posicion del telefono
    private val escuchaUbicacion = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            mostrarCoordenadas(location)
        }

        override fun onProviderEnabled(provider: String) {
            tvEstado.text = getString(R.string.gps_esperando)
        }

        override fun onProviderDisabled(provider: String) {
            if (!ubicacionActiva()) tvEstado.text = getString(R.string.gps_apagado)
        }

        // necesario en versiones viejas de android
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        }
    }

    // ventana del sistema que pide el permiso de ubicacion
    private val pedirPermiso = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        val concedido = resultado[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            resultado[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedido) {
            empezarGps()
        } else {
            tvEstado.text = getString(R.string.gps_sin_permiso)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // la pantalla se dibuja de borde a borde
        enableEdgeToEdge()
        // carga el diseño activity_gps xml
        setContentView(R.layout.activity_gps)
        // agrega padding para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvLatitud = findViewById(R.id.tvLatitud)
        tvLongitud = findViewById(R.id.tvLongitud)
        tvEstado = findViewById(R.id.tvEstado)
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        // la brujula vuelve a pedir el permiso o reinicia el gps
        val btnBrujula = findViewById<FrameLayout>(R.id.btnBrujula)
        btnBrujula.setOnClickListener {
            btnBrujula.animate().rotationBy(360f).setDuration(600).start()
            revisarPermisoYEmpezar()
        }

        // boton regresar que vuelve a la botonera
        val btnRegresar = findViewById<Button>(R.id.btnRegresar)
        btnRegresar.setOnClickListener {
            regresar()
        }
    }

    override fun onResume() {
        super.onResume()
        // al entrar a la pantalla empieza a escuchar el gps
        revisarPermisoYEmpezar()
    }

    override fun onPause() {
        super.onPause()
        // al salir deja de usar el gps para no gastar bateria
        locationManager.removeUpdates(escuchaUbicacion)
    }

    // si ya hay permiso empieza, si no lo pide
    private fun revisarPermisoYEmpezar() {
        if (tienePermiso()) {
            empezarGps()
        } else {
            pedirPermiso.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun tienePermiso(): Boolean {
        val fino = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val aproximado = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fino == PackageManager.PERMISSION_GRANTED || aproximado == PackageManager.PERMISSION_GRANTED
    }

    private fun ubicacionActiva(): Boolean {
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
            locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    // pide actualizaciones cada segundo al gps y a la red
    @SuppressLint("MissingPermission")
    private fun empezarGps() {
        if (!tienePermiso()) return
        locationManager.removeUpdates(escuchaUbicacion)

        if (!ubicacionActiva()) {
            tvEstado.text = getString(R.string.gps_apagado)
            return
        }

        tvEstado.text = getString(R.string.gps_esperando)

        // muestra la ultima posicion conocida mientras llega una nueva
        val proveedores = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        val ultima = proveedores
            .filter { locationManager.isProviderEnabled(it) }
            .mapNotNull { locationManager.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
        if (ultima != null) mostrarCoordenadas(ultima)

        for (proveedor in proveedores) {
            if (locationManager.isProviderEnabled(proveedor)) {
                locationManager.requestLocationUpdates(
                    proveedor,
                    INTERVALO_MS,
                    DISTANCIA_MINIMA_M,
                    escuchaUbicacion
                )
            }
        }
    }

    // escribe la latitud y longitud con 6 decimales
    private fun mostrarCoordenadas(location: Location) {
        tvLatitud.text = String.format(Locale.US, "%.6f", location.latitude)
        tvLongitud.text = String.format(Locale.US, "%.6f", location.longitude)
        tvEstado.text = getString(R.string.gps_actualizado)
    }

    // cierra esta ventana y vuelve a la anterior
    fun regresar() {
        finish()
    }

    companion object {
        private const val INTERVALO_MS = 1000L
        private const val DISTANCIA_MINIMA_M = 0f
    }
}
