package com.example.proyectou4alumno

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ObjetoPerdidoAlumnoAdapter(
    private var objetosList: List<ObjetoPerdido>,
    private val numControlActual: String, // Recibimos quién es el alumno en sesión
    private val onMarcarEntregado: (ObjetoPerdido) -> Unit
) : RecyclerView.Adapter<ObjetoPerdidoAlumnoAdapter.ObjetoViewHolder>() {

    class ObjetoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombreObjeto)
        val tvDescripcion: TextView = itemView.findViewById(R.id.tvDescripcionObjeto)
        val tvEstatus: TextView = itemView.findViewById(R.id.tvBadgeEstatus)
        val tvRol: TextView = itemView.findViewById(R.id.tvBadgeRol)
        val tvFecha: TextView = itemView.findViewById(R.id.tvFechaObjeto)
        val btnEntregado: Button = itemView.findViewById(R.id.btnMarcarEntregado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ObjetoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_objeto_perdido, parent, false)
        return ObjetoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ObjetoViewHolder, position: Int) {
        val objeto = objetosList[position]

        holder.tvNombre.text = objeto.nombre_objeto
        holder.tvDescripcion.text = objeto.descripcion
        holder.tvFecha.text = objeto.fecha

        // Etiqueta visual de rol
        if (objeto.rol_publicador == "admin") {
            holder.tvRol.text = "Por: Administración"
        } else {
            holder.tvRol.text = "Por: Estudiante (${objeto.id_publicador})"
        }

        // Lógica SUPER IMPORTANTE para el alumno
        if (objeto.estatus == "perdido") {
            holder.tvEstatus.text = "PERDIDO"
            holder.tvEstatus.setBackgroundResource(R.drawable.bg_badge_perdido)

            // ¿Es este objeto del alumno que está viendo la pantalla?
            if (objeto.id_publicador == numControlActual) {
                holder.btnEntregado.visibility = View.VISIBLE // Sí, es suyo, puede entregarlo
            } else {
                holder.btnEntregado.visibility = View.GONE // No es suyo, no puede tocarlo
            }
        } else {
            holder.tvEstatus.text = "ENTREGADO"
            holder.tvEstatus.setBackgroundResource(R.drawable.bg_badge_entregado)
            holder.btnEntregado.visibility = View.GONE // Ya se entregó
        }

        holder.btnEntregado.setOnClickListener {
            onMarcarEntregado(objeto)
        }
    }

    override fun getItemCount(): Int = objetosList.size

    fun actualizarLista(nuevaLista: List<ObjetoPerdido>) {
        objetosList = nuevaLista
        notifyDataSetChanged()
    }
}