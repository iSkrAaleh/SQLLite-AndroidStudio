package com.example.clasesita2android

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// un registro de la tabla medidores
data class Medidor(
    val id: Long,
    val codigo: String,
    val numero: String,
    val barrio: String,
    val latitud: Double,
    val longitud: Double,
    val fecha: String
)

// clase que crea la base de datos sqlite y guarda o lee los medidores
// se usa una sola instancia para toda la app y no se cierra, asi la conexion
// queda abierta y el database inspector de android studio la puede ver
class MedidoresDbHelper private constructor(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    // se ejecuta una sola vez, la primera vez que se abre la base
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

    // si se cambia la version se borra la tabla y se crea de nuevo
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLA")
        onCreate(db)
    }

    // guarda un medidor nuevo y devuelve su id (-1 si fallo)
    fun insertar(
        codigo: String,
        numero: String,
        barrio: String,
        latitud: Double,
        longitud: Double,
        fecha: String
    ): Long {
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

    // lee todos los medidores, el mas nuevo primero
    fun obtenerTodos(): List<Medidor> {
        val lista = mutableListOf<Medidor>()
        val cursor = readableDatabase.query(
            TABLA, null, null, null, null, null, "$COL_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                lista.add(
                    Medidor(
                        id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                        codigo = it.getString(it.getColumnIndexOrThrow(COL_CODIGO)),
                        numero = it.getString(it.getColumnIndexOrThrow(COL_NUMERO)),
                        barrio = it.getString(it.getColumnIndexOrThrow(COL_BARRIO)),
                        latitud = it.getDouble(it.getColumnIndexOrThrow(COL_LATITUD)),
                        longitud = it.getDouble(it.getColumnIndexOrThrow(COL_LONGITUD)),
                        fecha = it.getString(it.getColumnIndexOrThrow(COL_FECHA))
                    )
                )
            }
        }
        return lista
    }

    // lee la tabla tal cual con select * : nombres de columnas y filas como texto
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

    companion object {
        @Volatile
        private var instancia: MedidoresDbHelper? = null

        // devuelve siempre la misma base para toda la app
        fun obtener(context: Context): MedidoresDbHelper {
            return instancia ?: synchronized(this) {
                instancia ?: MedidoresDbHelper(context.applicationContext).also {
                    // abre la conexion desde ya para que el inspector la encuentre
                    it.writableDatabase
                    instancia = it
                }
            }
        }

        const val NOMBRE_BD_PUBLICO = "medidores.db"
        private const val NOMBRE_BD = "medidores.db"
        private const val VERSION_BD = 1
        const val TABLA = "medidores"
        const val COL_ID = "id"
        const val COL_CODIGO = "codigo"
        const val COL_NUMERO = "numero"
        const val COL_BARRIO = "barrio"
        const val COL_LATITUD = "latitud"
        const val COL_LONGITUD = "longitud"
        const val COL_FECHA = "fecha"
    }
}
