package com.example.proyectou4alumno

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.database.*

class MuroAvisosActivity : AppCompatActivity() {

    private lateinit var databaseRef: DatabaseReference
    private val listaAvisos = ArrayList<Aviso>()
    private lateinit var adapter: AlumnoAvisosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_muro_avisos)

        // Conectar al nodo "avisos" de la base de datos
        databaseRef = FirebaseDatabase.getInstance().getReference("avisos")

        val rvAvisos = findViewById<RecyclerView>(R.id.rvAvisosAlumno)
        rvAvisos.layoutManager = LinearLayoutManager(this)

        adapter = AlumnoAvisosAdapter(listaAvisos)
        rvAvisos.adapter = adapter

        // Escuchar datos de Firebase
        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaAvisos.clear()
                for (data in snapshot.children) {
                    val aviso = data.getValue(Aviso::class.java)
                    if (aviso != null) {
                        listaAvisos.add(aviso)
                    }
                }
                listaAvisos.reverse() // Mostrar los más nuevos hasta arriba
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@MuroAvisosActivity, "Error al cargar avisos", Toast.LENGTH_SHORT).show()
            }
        })
    }

    // Adaptador del Alumno (Usa Glide para las imágenes)
    private class AlumnoAvisosAdapter(
        private val avisos: List<Aviso>
    ) : RecyclerView.Adapter<AlumnoAvisosAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvTitulo: TextView = view.findViewById(R.id.tvAvisoTitulo)
            val tvFecha: TextView = view.findViewById(R.id.tvAvisoFecha)
            val tvContenido: TextView = view.findViewById(R.id.tvAvisoContenido)
            val ivImagen: ImageView = view.findViewById(R.id.ivAvisoImagen)
            val btnLink: Button = view.findViewById(R.id.btnAbrirLink)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_aviso_alumno, parent, false)
            return ViewHolder(v)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val aviso = avisos[position]
            holder.tvTitulo.text = aviso.titulo
            holder.tvFecha.text = "Publicado: ${aviso.fecha}"
            holder.tvContenido.text = aviso.contenido

            // Cargar imagen con Glide si hay URL, si no, ocultar el espacio
            if (aviso.imagen_url.isNotEmpty()) {
                holder.ivImagen.visibility = View.VISIBLE
                Glide.with(holder.itemView.context)
                    .load(aviso.imagen_url)
                    .into(holder.ivImagen)
            } else {
                holder.ivImagen.visibility = View.GONE
            }

            // Mostrar el botón de link si hay uno configurado
            if (aviso.link_externo.isNotEmpty()) {
                holder.btnLink.visibility = View.VISIBLE
                holder.btnLink.setOnClickListener {
                    val urlIntent = Intent(Intent.ACTION_VIEW, Uri.parse(aviso.link_externo))
                    holder.itemView.context.startActivity(urlIntent)
                }
            } else {
                holder.btnLink.visibility = View.GONE
            }
        }

        override fun getItemCount() = avisos.size
    }
}