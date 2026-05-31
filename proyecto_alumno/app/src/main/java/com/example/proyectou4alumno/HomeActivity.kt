package com.example.proyectou4alumno

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        // Atrapar los datos enviados desde el Login
        val nombreAlumno = intent.getStringExtra("NOMBRE_ALUMNO") ?: "Estudiante"
        val numControl = intent.getStringExtra("NUM_CONTROL") ?: ""

        // Colocar el nombre en el saludo superior
        val tvBienvenida = findViewById<TextView>(R.id.tvBienvenida)
        tvBienvenida.text = "¡Hola, $nombreAlumno!"

        // Vincular las tarjetas desde el XML
        val cardAvisos = findViewById<CardView>(R.id.cardAvisos)
        val cardComputo = findViewById<CardView>(R.id.cardComputo)
        val cardBiblioteca = findViewById<CardView>(R.id.cardBiblioteca) // CORREGIDO: Buscamos la tarjeta en el XML (Verifica que este sea su ID)
        val cardObjetosP = findViewById<CardView>(R.id.cardObjetos)
        val cardQuejas = findViewById<CardView>(R.id.cardQuejas)

        // Acción al presionar la tarjeta de avisos
        cardAvisos.setOnClickListener {
            val intent = Intent(this, MuroAvisosActivity::class.java)
            startActivity(intent)
        }

        // Acción para el Centro de Cómputo
        cardComputo.setOnClickListener {
            val intent = Intent(this, ComputoAlumnoActivity::class.java)
            intent.putExtra("NUM_CONTROL", numControl)
            startActivity(intent)
        }

        cardBiblioteca.setOnClickListener {
            val intent = Intent(this, BibliotecaAlumnoActivity::class.java)
            intent.putExtra("NUM_CONTROL", numControl) // CORREGIDO: Usamos 'numControl' que es la variable real
            startActivity(intent)
        }

        // Suponiendo que tu botón o CardView en el XML tiene el ID 'cvObjetosPerdidosAlumno'


        cardObjetosP.setOnClickListener {
            val intent = Intent(this, ObjetosPerdidosAlumnoActivity::class.java)
            startActivity(intent)
        }
        cardQuejas.setOnClickListener {
            val intent = Intent(this, QuejasAlumnoActivity::class.java)
            startActivity(intent)
        }

    }
}