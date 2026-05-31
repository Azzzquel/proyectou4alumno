package com.example.proyectou4alumno

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ObjetosPerdidosAlumnoActivity : AppCompatActivity() {

    private lateinit var rvObjetos: RecyclerView
    private lateinit var tabLayout: TabLayout
    private lateinit var fabAgregar: FloatingActionButton
    private lateinit var adapter: ObjetoPerdidoAlumnoAdapter

    // Lista completa y variable para saber qué pestaña estamos viendo
    private val objetosListCompleta = mutableListOf<ObjetoPerdido>()
    private var tabActivo = 0 // 0 = Comunidad, 1 = Mis Reportes

    // IMPORTANTE: Por ahora usamos un número de control fijo para pruebas.
    // Cuando enlaces el Login, esto lo sacarás de tus SharedPreferences o variables globales.
    private val miNumeroControl = "242310168"

    private val databaseReference = FirebaseDatabase.getInstance().getReference("objetos_perdidos")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_objetos_perdidos_alumno)

        val toolbar = findViewById<Toolbar>(R.id.toolbarAlumno)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        rvObjetos = findViewById(R.id.rvObjetosAlumno)
        tabLayout = findViewById(R.id.tabLayoutObjetos)
        fabAgregar = findViewById(R.id.fabAgregarObjetoAlumno)

        // Inicializar Adapter pasándole mi número de control
        rvObjetos.layoutManager = LinearLayoutManager(this)
        adapter = ObjetoPerdidoAlumnoAdapter(emptyList(), miNumeroControl) { objeto ->
            marcarComoEntregado(objeto)
        }
        rvObjetos.adapter = adapter

        // Lógica de las Pestañas (Tabs)
        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tabActivo = tab?.position ?: 0
                aplicarFiltroTabs()
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // Lógica del botón flotante
        fabAgregar.setOnClickListener {
            mostrarDialogoAgregarObjeto()
        }

        cargarObjetosPerdidos()
    }

    private fun cargarObjetosPerdidos() {
        databaseReference.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                objetosListCompleta.clear()
                for (data in snapshot.children) {
                    val objeto = data.getValue(ObjetoPerdido::class.java)
                    if (objeto != null) {
                        objeto.id = data.key
                        objetosListCompleta.add(objeto)
                    }
                }
                objetosListCompleta.reverse() // Más recientes arriba
                aplicarFiltroTabs() // Filtrar dependiendo de la pestaña actual
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@ObjetosPerdidosAlumnoActivity, "Error al cargar datos", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun aplicarFiltroTabs() {
        val listaFiltrada = if (tabActivo == 0) {
            // Pestaña "Comunidad": Mostramos TODO
            objetosListCompleta
        } else {
            // Pestaña "Mis Reportes": Filtramos solo los de este alumno
            objetosListCompleta.filter { it.id_publicador == miNumeroControl }
        }
        adapter.actualizarLista(listaFiltrada)
    }

    private fun marcarComoEntregado(objeto: ObjetoPerdido) {
        objeto.id?.let { id ->
            databaseReference.child(id).child("estatus").setValue("entregado")
                .addOnSuccessListener {
                    Toast.makeText(this, "Has marcado tu objeto como entregado", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun mostrarDialogoAgregarObjeto() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_agregar_objeto, null)
        val etNombre = dialogView.findViewById<EditText>(R.id.etNombreObjeto)
        val etDescripcion = dialogView.findViewById<EditText>(R.id.etDescripcionObjeto)

        val builder = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton("Publicar") { _, _ ->
                val nombre = etNombre.text.toString().trim()
                val descripcion = etDescripcion.text.toString().trim()

                if (nombre.isNotEmpty() && descripcion.isNotEmpty()) {
                    guardarObjetoEnFirebase(nombre, descripcion)
                } else {
                    Toast.makeText(this, "Llena todos los campos", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar") { dialog, _ -> dialog.dismiss() }

        builder.create().show()
    }

    private fun guardarObjetoEnFirebase(nombre: String, descripcion: String) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaActual = sdf.format(Date())

        val nuevoObjetoRef = databaseReference.push()
        val nuevoObjeto = ObjetoPerdido(
            id = nuevoObjetoRef.key,
            nombre_objeto = nombre,
            descripcion = descripcion,
            estatus = "perdido",
            fecha = fechaActual,
            id_publicador = miNumeroControl, // AQUÍ ESTÁ LA MAGIA: Registra su número de control
            rol_publicador = "estudiante"
        )

        nuevoObjetoRef.setValue(nuevoObjeto)
            .addOnSuccessListener {
                Toast.makeText(this, "Reporte publicado", Toast.LENGTH_SHORT).show()
                // Al publicar, mandamos al alumno a "Mis Reportes" para que vea su publicación
                tabLayout.getTabAt(1)?.select()
            }
    }
}