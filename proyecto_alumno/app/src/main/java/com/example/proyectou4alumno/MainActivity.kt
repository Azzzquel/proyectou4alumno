package com.example.proyectou4alumno

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Cambiado al layout principal

        val etNumControl = findViewById<EditText>(R.id.etNumControl)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        val databaseRef = FirebaseDatabase.getInstance().getReference("usuarios_estudiantes")

        btnLogin.setOnClickListener {
            val numControl = etNumControl.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            if (numControl.isEmpty() || contrasena.isEmpty()) {
                Toast.makeText(this, "Por favor, llena todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            databaseRef.child(numControl).addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val dbContrasena = snapshot.child("contrasena").getValue(String::class.java)
                        val dbNombre = snapshot.child("nombre").getValue(String::class.java)

                        if (dbContrasena == contrasena) {
                            Toast.makeText(this@MainActivity, "¡Bienvenido, $dbNombre!", Toast.LENGTH_LONG).show()

                            // Al loguearse con éxito, lo mandamos al Home de la aplicación
                            // Nota: Recuerda crear la clase 'HomeActivity' en tu proyecto para que no marque error aquí
                            val intent = Intent(this@MainActivity, HomeActivity::class.java).apply {
                                putExtra("NUM_CONTROL", numControl)
                                putExtra("NOMBRE_ALUMNO", dbNombre)
                            }
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this@MainActivity, "Contraseña incorrecta", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(this@MainActivity, "No formas parte de la universidad", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(this@MainActivity, "Error de red: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        }
    }
}