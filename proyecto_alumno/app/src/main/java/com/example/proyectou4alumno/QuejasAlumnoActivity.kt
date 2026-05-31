package com.example.proyectou4alumno

import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.google.firebase.database.FirebaseDatabase
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class QuejasAlumnoActivity : AppCompatActivity() {

    private lateinit var etDescripcion: EditText
    private lateinit var cbAnonimo: CheckBox
    private lateinit var btnEnviar: Button

    // Datos simulados de la sesión activa del alumno
    private val miNombre = "Bruno Alan Rosales Ruiz"
    private val miNumeroControl = "242310168"

    private val databaseReference = FirebaseDatabase.getInstance().getReference("quejas")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quejas_alumno)

        val toolbar = findViewById<Toolbar>(R.id.toolbarQuejasAlumno)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        etDescripcion = findViewById(R.id.etDescripcionQueja)
        cbAnonimo = findViewById(R.id.cbAnonimo)
        btnEnviar = findViewById(R.id.btnEnviarQueja)

        btnEnviar.setOnClickListener {
            enviarQueja()
        }
    }

    private fun enviarQueja() {
        val descripcion = etDescripcion.text.toString().trim()

        if (descripcion.isEmpty()) {
            Toast.makeText(this, "Escribe tu reporte antes de enviar", Toast.LENGTH_SHORT).show()
            return
        }

        // Lógica de anonimato
        val remitente = if (cbAnonimo.isChecked) {
            "Anónimo"
        } else {
            "$miNombre ($miNumeroControl)"
        }

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaActual = sdf.format(Date())

        val nuevaQuejaRef = databaseReference.push()
        val nuevaQueja = Queja(
            id = nuevaQuejaRef.key,
            descripcion = descripcion,
            estatus = "pendiente",
            fecha = fechaActual,
            remitente = remitente
        )

        nuevaQuejaRef.setValue(nuevaQueja)
            .addOnSuccessListener {
                Toast.makeText(this, "Queja enviada con éxito", Toast.LENGTH_LONG).show()
                etDescripcion.text.clear()
                cbAnonimo.isChecked = false
                finish() // Cierra la pantalla y regresa al menú
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error de red al enviar", Toast.LENGTH_SHORT).show()
            }
    }
}