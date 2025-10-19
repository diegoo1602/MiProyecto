package com.example.regitronotasapp

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etNota1: EditText
    private lateinit var etNota2: EditText
    private lateinit var etNota3: EditText
    private lateinit var btnCalcular: Button
    private lateinit var btnLimpiar: Button
    private lateinit var btnGuardar: Button
    private lateinit var btnMostrar: Button
    private lateinit var tvResultado: TextView

    private val df = DecimalFormat("#0.00")

    // Preferencias para guardar el último registro
    private val PREFS_NAME = "registro_notas_prefs"
    private val KEY_NOMBRE = "nombre"
    private val KEY_PROMEDIO = "promedio"
    private val KEY_ESTADO = "estado"
    private val KEY_TIMESTAMP = "timestamp"

    // Último cálculo en memoria (evita parsear el TextView)
    private var ultimoNombre: String? = null
    private var ultimoPromedio: Double? = null
    private var ultimoEstado: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Referencias UI
        etNombre = findViewById(R.id.etNombre)
        etNota1 = findViewById(R.id.etNota1)
        etNota2 = findViewById(R.id.etNota2)
        etNota3 = findViewById(R.id.etNota3)
        btnCalcular = findViewById(R.id.btnCalcular)
        btnLimpiar = findViewById(R.id.btnLimpiar)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnMostrar = findViewById(R.id.btnMostrar)
        tvResultado = findViewById(R.id.tvResultado)

        // Listeners
        btnCalcular.setOnClickListener { calcularPromedio() }
        btnLimpiar.setOnClickListener { limpiarCampos() }
        btnGuardar.setOnClickListener { guardarRegistro() }
        btnMostrar.setOnClickListener { mostrarRegistro() }
    }

    private fun calcularPromedio() {
        val nombre = etNombre.text.toString().trim()
        val n1 = etNota1.text.toString().trim().toDoubleOrNull()
        val n2 = etNota2.text.toString().trim().toDoubleOrNull()
        val n3 = etNota3.text.toString().trim().toDoubleOrNull()

        // Validaciones básicas
        if (nombre.isEmpty()) {
            etNombre.error = "Ingrese el nombre"
            etNombre.requestFocus()
            return
        }
        if (n1 == null) {
            etNota1.error = "Ingrese un número válido"
            etNota1.requestFocus()
            return
        }
        if (n2 == null) {
            etNota2.error = "Ingrese un número válido"
            etNota2.requestFocus()
            return
        }
        if (n3 == null) {
            etNota3.error = "Ingrese un número válido"
            etNota3.requestFocus()
            return
        }

        // (Opcional) Validar rango 0..100
        if (!esNotaValida(n1) || !esNotaValida(n2) || !esNotaValida(n3)) {
            Toast.makeText(this, "Las notas deben estar entre 0 y 100", Toast.LENGTH_SHORT).show()
            return
        }

        val promedio = (n1 + n2 + n3) / 3.0
        val estado = if (promedio >= 60.0) "Aprobado" else "Reprobado"

        // Guardar como "último cálculo" en memoria
        ultimoNombre = nombre
        ultimoPromedio = promedio
        ultimoEstado = estado

        tvResultado.text = "Resultado: $nombre — Promedio: ${df.format(promedio)} — $estado"
    }

    private fun limpiarCampos() {
        etNombre.text?.clear()
        etNota1.text?.clear()
        etNota2.text?.clear()
        etNota3.text?.clear()
        tvResultado.text = "Resultado: —"

        // Limpiar el último cálculo en memoria
        ultimoNombre = null
        ultimoPromedio = null
        ultimoEstado = null

        etNombre.requestFocus()
    }

    private fun guardarRegistro() {
        // Verificar que exista un cálculo reciente válido
        val nombre = ultimoNombre
        val promedio = ultimoPromedio
        val estado = ultimoEstado

        if (nombre == null || promedio == null || estado == null) {
            Toast.makeText(this, "Primero calcule el promedio", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_NOMBRE, nombre)
            .putString(KEY_PROMEDIO, df.format(promedio))
            .putString(KEY_ESTADO, estado)
            .putLong(KEY_TIMESTAMP, System.currentTimeMillis())
            .apply()

        Toast.makeText(this, "Registro guardado", Toast.LENGTH_SHORT).show()
    }

    private fun mostrarRegistro() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val nombre = prefs.getString(KEY_NOMBRE, null)
        val promedio = prefs.getString(KEY_PROMEDIO, null)
        val estado = prefs.getString(KEY_ESTADO, null)

        if (nombre == null || promedio == null || estado == null) {
            Toast.makeText(this, "No hay registros guardados", Toast.LENGTH_SHORT).show()
            return
        }

        tvResultado.text = "Resultado: $nombre — Promedio: $promedio — $estado"
    }

    private fun esNotaValida(n: Double): Boolean = n in 0.0..100.0
}