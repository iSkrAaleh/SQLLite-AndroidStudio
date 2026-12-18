package com.example.clasesita2android

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// formulario para registrar un medidor y guardarlo en sqlite
class MedidorActivity : AppCompatActivity() {

    private lateinit var etCodigo: EditText
    private lateinit var etNumero: EditText
    private lateinit var etBarrio: EditText
    private lateinit var etLatitud: EditText
    private lateinit var etLongitud: EditText
    private lateinit var db: MedidoresDbHelper
    private lateinit var locationManager: LocationManager

    // escucha una sola lectura del gps para llenar latitud y longitud
    private val escuchaUnaVez = object : LocationListener {
        override fun onLocationChanged(location: Location) {
            ponerCoordenadas(location)
            locationManager.removeUpdates(this)
        }

        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}

        // necesario en versiones viejas de android
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        }
    }

    // ventana del sistema que pide el permiso de ubicacion
    private val pedirPermiso = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) {
            leerUbicacion()
        } else {
            Toast.makeText(this, R.string.gps_sin_permiso, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // la pantalla se dibuja de borde a borde
        enableEdgeToEdge()
        // carga el diseño activity_medidor xml
        setContentView(R.layout.activity_medidor)
        // agrega padding para que nada quede debajo de las barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etCodigo = findViewById(R.id.etCodigo)
        etNumero = findViewById(R.id.etNumero)
        etBarrio = findViewById(R.id.etBarrio)
        etLatitud = findViewById(R.id.etLatitud)
        etLongitud = findViewById(R.id.etLongitud)
        db = MedidoresDbHelper.obtener(this)
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        findViewById<Button>(R.id.btnUbicacion).setOnClickListener {
            usarMiUbicacion()
        }

        findViewById<Button>(R.id.btnGuardar).setOnClickListener {
            guardar()
        }

        findViewById<Button>(R.id.btnVerRegistros).setOnClickListener {
            irALista()
        }

        findViewById<Button>(R.id.btnRegresar).setOnClickListener {
            regresar()
        }

        // si ya hay permiso, latitud y longitud se llenan solas con el gps al abrir
        if (tienePermiso()) leerUbicacion(avisar = false)
    }

    override fun onPause() {
        super.onPause()
        // si se sale antes de que llegue la ubicacion se deja de escuchar
        locationManager.removeUpdates(escuchaUnaVez)
    }

    // revisa los campos y guarda el medidor en la base sqlite
    private fun guardar() {
        val codigo = etCodigo.text.toString().trim()
        val numero = etNumero.text.toString().trim()
        val barrio = etBarrio.text.toString().trim()
        val latitud = etLatitud.text.toString().trim().replace(',', '.').toDoubleOrNull()
        val longitud = etLongitud.text.toString().trim().replace(',', '.').toDoubleOrNull()

        if (codigo.isEmpty() || numero.isEmpty() || barrio.isEmpty()) {
            Toast.makeText(this, R.string.med_faltan_campos, Toast.LENGTH_SHORT).show()
            return
        }
        if (latitud == null || longitud == null) {
            Toast.makeText(this, R.string.med_coords_invalidas, Toast.LENGTH_SHORT).show()
            return
        }

        // fecha y hora del momento en que se guarda
        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val id = db.insertar(codigo, numero, barrio, latitud, longitud, fecha)

        if (id == -1L) {
            Toast.makeText(this, R.string.med_error_guardar, Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, R.string.med_guardado, Toast.LENGTH_SHORT).show()
        limpiar()
        // despues de guardar lleva a la ventana con la lista
        irALista()
    }

    private fun limpiar() {
        etCodigo.text.clear()
        etNumero.text.clear()
        etBarrio.text.clear()
        etLatitud.text.clear()
        etLongitud.text.clear()
        etCodigo.requestFocus()
    }

    // pide permiso si hace falta y luego lee el gps
    private fun usarMiUbicacion() {
        if (tienePermiso()) {
            leerUbicacion()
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

    // usa la ultima ubicacion conocida y ademas pide una lectura nueva
    @SuppressLint("MissingPermission")
    private fun leerUbicacion(avisar: Boolean = true) {
        val proveedores = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { locationManager.isProviderEnabled(it) }

        if (proveedores.isEmpty()) {
            if (avisar) Toast.makeText(this, R.string.gps_apagado, Toast.LENGTH_LONG).show()
            return
        }

        val ultima = proveedores
            .mapNotNull { locationManager.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
        if (ultima != null) ponerCoordenadas(ultima)

        if (avisar) Toast.makeText(this, R.string.gps_esperando, Toast.LENGTH_SHORT).show()
        locationManager.removeUpdates(escuchaUnaVez)
        for (proveedor in proveedores) {
            locationManager.requestLocationUpdates(proveedor, 1000L, 0f, escuchaUnaVez)
        }
    }

    private fun ponerCoordenadas(location: Location) {
        etLatitud.setText(String.format(Locale.US, "%.6f", location.latitude))
        etLongitud.setText(String.format(Locale.US, "%.6f", location.longitude))
    }

    // abre la ventana con todos los medidores guardados
    private fun irALista() {
        startActivity(Intent(this, ListaMedidoresActivity::class.java))
    }

    // cierra esta ventana y vuelve a la anterior
    fun regresar() {
        finish()
    }
}
