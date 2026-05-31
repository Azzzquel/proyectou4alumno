package com.example.proyectou4alumno

data class ObjetoPerdido(var id: String? = null,
                         var nombre_objeto: String? = null,
                         var descripcion: String? = null,
                         var estatus: String? = null, // "perdido" o "entregado"
                         var fecha: String? = null,
                         var id_publicador: String? = null,
                         var rol_publicador: String? = null // "admin" o "estudiante"
)
