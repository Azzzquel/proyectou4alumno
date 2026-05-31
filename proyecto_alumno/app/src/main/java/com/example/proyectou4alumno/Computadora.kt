package com.example.proyectou4alumno

data class Computadora(
    val id: String = "",
    val estado: String = "disponible",
    val numControl: String = "",
    val horaReserva: String = "",
    val fechaReserva: String = ""      // NUEVO: Para saber qué día se apartó
)