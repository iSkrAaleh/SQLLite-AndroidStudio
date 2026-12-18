# Taller SQLite en Android Studio: registro de medidores

**Estudiante:** Alex Serrano · UTPL
**Lenguaje:** Kotlin · **Base de datos:** SQLite (`SQLiteOpenHelper`)

> Las capturas están en [`capturas/`](capturas/) y el proyecto completo de Android Studio está en [`Clasesita2Android/`](Clasesita2Android/).

---

## 1. Objetivo

Investigar y usar **SQLite** en Android Studio con una app de dos ventanas:

1. **Formulario:** se ingresan el código del medidor (por ejemplo `001-002-003`), el # de medidor, el barrio, la latitud y la longitud. El botón **Guardar** guarda todo en SQLite.
2. **Lista:** al guardar, se abre una ventana con todos los registros. Cada uno muestra **código / fecha** y el botón **Ver más** despliega los detalles de lo que se guardó.

---

## 2. Flujo de la app

```
Menú principal ── botón "Medidores · SQLite" ──► Formulario (MedidorActivity)
                                                   │  Guardar → INSERT en la tabla medidores
                                                   ▼
                                                 Lista (ListaMedidoresActivity)
                                                   │  código / fecha · Ver más
                                                   │  botón "Ver base de datos (SQLite)"
                                                   ▼
                                                 Tabla cruda (BaseDatosActivity) → SELECT * FROM medidores
```

| Archivo | Para qué sirve |
|---|---|
| `MedidoresDbHelper.kt` | Crea la base `medidores.db` y la tabla `medidores`, y hace el INSERT y los SELECT |
| `MedidorActivity.kt` · `activity_medidor.xml` | Formulario, validación, ubicación GPS y botón Guardar |
| `ListaMedidoresActivity.kt` · `activity_lista_medidores.xml` · `item_medidor.xml` | Lista de registros con código/fecha y Ver más |
| `BaseDatosActivity.kt` · `activity_base_datos.xml` | Muestra la tabla tal como está en SQLite |

Los archivos están en `Clasesita2Android/app/src/main/java/com/example/clasesita2android/` y `Clasesita2Android/app/src/main/res/layout/`.

---

## 3. Base de datos

- **Archivo:** `medidores.db` (en `/data/data/com.example.clasesita2android/databases/`)
- **Tabla:** `medidores`

| Columna | Tipo | Descripción |
|---|---|---|
| `id` | INTEGER PRIMARY KEY AUTOINCREMENT | Identificador automático |
| `codigo` | TEXT NOT NULL | Código del medidor (001-002-003) |
| `numero` | TEXT NOT NULL | Número del medidor |
| `barrio` | TEXT NOT NULL | Barrio |
| `latitud` | REAL | Latitud (GPS o escrita a mano) |
| `longitud` | REAL | Longitud (GPS o escrita a mano) |
| `fecha` | TEXT NOT NULL | Fecha y hora en que se guardó (dd/MM/yyyy HH:mm) |

---

## 4. Código importante

### 4.1 Crear la base y la tabla (`MedidoresDbHelper.kt`)

`SQLiteOpenHelper` crea la base la primera vez que se abre y ejecuta el `CREATE TABLE`:

```kotlin
class MedidoresDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE $TABLA (" +
                "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_CODIGO TEXT NOT NULL, " +
                "$COL_NUMERO TEXT NOT NULL, " +
                "$COL_BARRIO TEXT NOT NULL, " +
                "$COL_LATITUD REAL, " +
                "$COL_LONGITUD REAL, " +
                "$COL_FECHA TEXT NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA")
        onCreate(db)
    }
```

La app usa **una sola instancia** de la base y no la cierra. Así la conexión queda abierta y el **Database Inspector** de Android Studio puede ver la tabla:

```kotlin
    companion object {
        @Volatile
        private var instancia: MedidoresDbHelper? = null

        fun obtener(context: Context): MedidoresDbHelper {
            return instancia ?: synchronized(this) {
                instancia ?: MedidoresDbHelper(context.applicationContext).also {
                    it.writableDatabase
                    instancia = it
                }
            }
        }
    }
```

### 4.2 Guardar un medidor (INSERT)

```kotlin
    fun insertar(codigo: String, numero: String, barrio: String,
                 latitud: Double, longitud: Double, fecha: String): Long {
        val valores = ContentValues().apply {
            put(COL_CODIGO, codigo)
            put(COL_NUMERO, numero)
            put(COL_BARRIO, barrio)
            put(COL_LATITUD, latitud)
            put(COL_LONGITUD, longitud)
            put(COL_FECHA, fecha)
        }
        return writableDatabase.insert(TABLA, null, valores)
    }
```

En `MedidorActivity.kt`, el botón **Guardar** valida los campos, pone la fecha actual, llama a `insertar` y abre la lista:

```kotlin
    private fun guardar() {
        val codigo = etCodigo.text.toString().trim()
        val numero = etNumero.text.toString().trim()
        val barrio = etBarrio.text.toString().trim()
        val latitud = etLatitud.text.toString().trim().replace(',', '.').toDoubleOrNull()
        val longitud = etLongitud.text.toString().trim().replace(',', '.').toDoubleOrNull()

        if (codigo.isEmpty() || numero.isEmpty() || barrio.isEmpty()) { /* aviso */ return }
        if (latitud == null || longitud == null) { /* aviso */ return }

        val fecha = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val id = db.insertar(codigo, numero, barrio, latitud, longitud, fecha)
        if (id == -1L) { /* error */ return }

        limpiar()
        irALista()
    }
```

### 4.3 Leer los medidores (SELECT)

```kotlin
    fun obtenerTodos(): List<Medidor> {
        val lista = mutableListOf<Medidor>()
        val cursor = readableDatabase.query(TABLA, null, null, null, null, null, "$COL_ID DESC")
        cursor.use {
            while (it.moveToNext()) {
                lista.add(Medidor(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                    codigo = it.getString(it.getColumnIndexOrThrow(COL_CODIGO)),
                    numero = it.getString(it.getColumnIndexOrThrow(COL_NUMERO)),
                    barrio = it.getString(it.getColumnIndexOrThrow(COL_BARRIO)),
                    latitud = it.getDouble(it.getColumnIndexOrThrow(COL_LATITUD)),
                    longitud = it.getDouble(it.getColumnIndexOrThrow(COL_LONGITUD)),
                    fecha = it.getString(it.getColumnIndexOrThrow(COL_FECHA))
                ))
            }
        }
        return lista
    }
```

La pantalla **Ver base de datos** usa la consulta cruda `SELECT * FROM medidores`:

```kotlin
    fun consultaCruda(): Pair<List<String>, List<List<String>>> {
        val filas = mutableListOf<List<String>>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM $TABLA ORDER BY $COL_ID", null)
        cursor.use {
            val columnas = it.columnNames.toList()
            while (it.moveToNext()) {
                filas.add(columnas.indices.map { i -> it.getString(i) ?: "NULL" })
            }
            return Pair(columnas, filas)
        }
    }
```

### 4.4 Lista con "Ver más" (`ListaMedidoresActivity.kt`)

Por cada medidor se crea una tarjeta (`item_medidor.xml`). Ver más muestra u oculta los detalles:

```kotlin
        for (medidor in medidores) {
            val tarjeta = inflater.inflate(R.layout.item_medidor, contenedor, false)
            tarjeta.findViewById<TextView>(R.id.tvCodigo).text = medidor.codigo
            tarjeta.findViewById<TextView>(R.id.tvFecha).text = medidor.fecha
            // tvDetalles: # medidor, barrio, latitud y longitud
            btnVerMas.setOnClickListener {
                val abierto = tvDetalles.visibility == View.VISIBLE
                tvDetalles.visibility = if (abierto) View.GONE else View.VISIBLE
                btnVerMas.setText(if (abierto) R.string.lista_ver_mas else R.string.lista_ver_menos)
            }
            contenedor.addView(tarjeta)
        }
```

### 4.5 Latitud y longitud con el GPS del teléfono

En `AndroidManifest.xml` se declaran los permisos:

```xml
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
```

En tiempo de ejecución se pide el permiso con `registerForActivityResult`. Luego `LocationManager` entrega la posición y se llenan los campos del formulario:

```kotlin
    private val pedirPermiso = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado -> if (resultado.values.any { it }) leerUbicacion() }

    locationManager.requestLocationUpdates(proveedor, 1000L, 0f, escuchaUbicacion)

    override fun onLocationChanged(location: Location) {
        etLatitud.setText(String.format(Locale.US, "%.6f", location.latitude))
        etLongitud.setText(String.format(Locale.US, "%.6f", location.longitude))
    }
```

---

## 5. Capturas

### 5.1 App funcionando

**Menú principal con el botón "Medidores · SQLite"**

![Menú principal](capturas/01_menu.png)

**Formulario lleno antes de guardar**

![Formulario](capturas/02_formulario.png)

**Lista de medidores guardados (código / fecha)**

![Lista de medidores](capturas/03_lista.png)

**Detalle con "Ver más" abierto**

![Ver más](capturas/04_ver_mas.png)

### 5.2 Base de datos SQLite

**Tabla `medidores` vista desde la app (SELECT * FROM medidores)**

![Tabla en la app](capturas/05_tabla_app.png)

**Database Inspector de Android Studio: `medidores.db` → tabla `medidores`**

![Database Inspector](capturas/06_database_inspector.png)

---

## 6. Cómo ejecutarlo

1. Abrir la carpeta `Clasesita2Android/` en Android Studio y esperar el Gradle Sync.
2. Dar **Run ▶**. En el menú, tocar **Medidores · SQLite**, llenar el formulario y tocar **Guardar**.
3. Revisar la lista y tocar **Ver más**.
4. Ver los datos en **View → Tool Windows → App Inspection → Database Inspector** → `medidores.db` → `medidores`.

---

## 7. Conclusiones

- `SQLiteOpenHelper` facilita trabajar con una base local: crea la tabla la primera vez (`onCreate`) y permite cambiar su estructura subiendo la versión (`onUpgrade`).
- `ContentValues` con `insert()` sirve para guardar datos sin escribir el SQL a mano. Para leer se usan `query()` o `rawQuery("SELECT * ...")` junto con un `Cursor`.
- Mantener una sola conexión abierta (instancia única) permite ver los datos en vivo con el Database Inspector.
- Con el GPS se llenan la latitud y la longitud sin escribirlas a mano, y así hay menos errores al registrar un medidor.
