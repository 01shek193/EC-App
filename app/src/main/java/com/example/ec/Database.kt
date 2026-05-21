package com.example.ec

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppDatabaseHelper(context: Context) : SQLiteOpenHelper(context, "e_commerce.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        // 1. Creación de la tabla cliente
        db.execSQL("""
            CREATE TABLE cliente (
                id_cliente INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT,
                direccion TEXT,
                correo_electronico TEXT
            )
        """.trimIndent())

        // 2. Creación de la tabla usuario
        db.execSQL("""a
            CREATE TABLE usuario (
                id_usuario INTEGER PRIMARY KEY AUTOINCREMENT,
                correo_electronico TEXT,
                contrasena TEXT,
                id_cliente INTEGER,
                FOREIGN KEY(id_cliente) REFERENCES cliente(id_cliente) ON DELETE CASCADE
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS usuario")
        db.execSQL("DROP TABLE IF EXISTS cliente")
        onCreate(db)
    }


    suspend fun registrarUsuarioYCliente(nombre: String, direccion: String, email: String, contrasena: String): Boolean = withContext(Dispatchers.IO) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            // Paso 1: Insertar datos en la tabla operativa 'cliente'
            val valoresCliente = ContentValues().apply {
                put("nombre", nombre)
                put("direccion", direccion)
                put("correo_electronico", email)
            }
            val idClienteGenerado = db.insert("cliente", null, valoresCliente)

            if (idClienteGenerado == -1L) return@withContext false

            // Paso 2: Insertar datos de acceso en 'usuario' amarrando el id_cliente generado
            val valoresUsuario = ContentValues().apply {
                put("correo_electronico", email)
                put("contrasena", contrasena)
                put("id_cliente", idClienteGenerado.toInt())
            }
            val idUsuarioGenerado = db.insert("usuario", null, valoresUsuario)

            if (idUsuarioGenerado == -1L) return@withContext false

            db.setTransactionSuccessful() // Si ambos pasos salen bien, se guardan los cambios
            true
        } catch (e: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    // --- PROCESO DE VALIDACIÓN DE CREDENCIALES (LOGIN) ---
    suspend fun validarLogin(email: String, contrasena: String): Boolean = withContext(Dispatchers.IO) {
        val db = readableDatabase
        val query = "SELECT * FROM usuario WHERE correo_electronico = ? AND contrasena = ?"
        val cursor = db.rawQuery(query, arrayOf(email, contrasena))
        val existe = cursor.count > 0
        cursor.close()
        existe
    }
}