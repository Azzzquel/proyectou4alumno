package com.example.proyectou4alumno

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*

class BibliotecaAlumnoActivity : AppCompatActivity() {

    private lateinit var databaseRef: DatabaseReference
    private var firebaseListener: ValueEventListener? = null

    private lateinit var gridLayout: GridLayout
    private lateinit var spinnerHorarios: Spinner

    private var horaActualSeleccionada = "07:00-08:00"
    private var numControlAlumno = ""

    private val listaComputadoras = mutableMapOf<String, Computadora>()
    private val iconosViews = mutableMapOf<String, ImageView>()

    private val bloquesHorarios = arrayOf(
        "07:00-08:00", "08:00-09:00", "09:00-10:00", "10:00-11:00",
        "11:00-12:00", "12:00-13:00", "13:00-14:00", "14:00-15:00",
        "15:00-16:00", "16:00-17:00", "17:00-18:00", "18:00-19:00",
        "19:00-20:00", "20:00-21:00", "21:00-22:00"
    )

    // Bloque sólido de 4 Filas x 6 Columnas = 24 Equipos
    private val mapaBiblioteca = arrayOf(
        intArrayOf(1, 1, 1, 1, 1, 1),
        intArrayOf(1, 1, 1, 1, 1, 1),
        intArrayOf(1, 1, 1, 1, 1, 1),
        intArrayOf(1, 1, 1, 1, 1, 1)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_biblioteca_alumno)

        // Recuperar número de control enviado desde el Home/Login
        numControlAlumno = intent.getStringExtra("NUM_CONTROL") ?: "Desconocido"

        gridLayout = findViewById(R.id.gridBibliotecaAlumno)
        spinnerHorarios = findViewById(R.id.spinnerHorariosBiblioAlumno)

        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_item, bloquesHorarios)
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerHorarios.adapter = adapterSpinner

        generarCuadriculaBiblioteca()

        spinnerHorarios.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                horaActualSeleccionada = bloquesHorarios[position]
                conectarABloqueHorario(horaActualSeleccionada)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun generarCuadriculaBiblioteca() {
        var pcCounter = 1
        val inflater = LayoutInflater.from(this)

        for (fila in mapaBiblioteca.indices) {
            for (columna in mapaBiblioteca[fila].indices) {
                val viewItem = inflater.inflate(R.layout.item_pc_estado, gridLayout, false) as LinearLayout
                val ivIcono = viewItem.findViewById<ImageView>(R.id.ivIconoPC)
                val tvNumero = viewItem.findViewById<TextView>(R.id.tvNumeroPC)

                val params = GridLayout.LayoutParams().apply {
                    rowSpec = GridLayout.spec(fila)
                    columnSpec = GridLayout.spec(columna)
                    setMargins(12, 12, 12, 12)
                }
                viewItem.layoutParams = params

                if (mapaBiblioteca[fila][columna] == 1) {
                    val pcId = "PC-${pcCounter.toString().padStart(2, '0')}"
                    tvNumero.text = pcCounter.toString()
                    iconosViews[pcId] = ivIcono

                    viewItem.setOnClickListener {
                        gestionarClicAlumno(pcId)
                    }
                    pcCounter++
                }
                gridLayout.addView(viewItem)
            }
        }
    }

    private fun conectarABloqueHorario(bloqueHora: String) {
        firebaseListener?.let { databaseRef.removeEventListener(it) }

        databaseRef = FirebaseDatabase.getInstance().getReference("biblioteca/horarios/$bloqueHora")

        firebaseListener = databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listaComputadoras.clear()
                for (data in snapshot.children) {
                    var pc = data.getValue(Computadora::class.java)
                    if (pc != null) {
                        pc = limpiarReservaDiaInvalido(pc)
                        listaComputadoras[pc.id] = pc
                        actualizarColorIcono(pc)
                    }
                }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun limpiarReservaDiaInvalido(pc: Computadora): Computadora {
        if (pc.estado != "disponible" && pc.fechaReserva.isNotEmpty()) {
            val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            if (pc.fechaReserva != fechaHoy) {
                databaseRef.child(pc.id).setValue(Computadora(pc.id, "disponible", "", pc.horaReserva, ""))
                return pc.copy(estado = "disponible", numControl = "", fechaReserva = "")
            }
        }
        return pc
    }

    private fun actualizarColorIcono(pc: Computadora) {
        val ivIcono = iconosViews[pc.id] ?: return

        val colorRes = when {
            pc.estado == "apartada" && pc.numControl == numControlAlumno -> R.color.estado_apartada
            pc.estado == "ocupada" || pc.estado == "apartada" -> R.color.estado_ocupada
            else -> R.color.estado_disponible
        }
        ivIcono.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(this, colorRes))
    }

    private fun gestionarClicAlumno(pcId: String) {
        val pc = listaComputadoras[pcId]
        if (pc == null) {
            Toast.makeText(this, "Error: $pcId no cargada aún de Firebase", Toast.LENGTH_SHORT).show()
            return
        }

        if (pc.estado != "disponible") {
            if (pc.numControl == numControlAlumno) {
                Toast.makeText(this, "Ya reservaste este equipo en este horario", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Equipo ocupado en este bloque", Toast.LENGTH_SHORT).show()
            }
            return
        }

        // CONTROL DE TIEMPO COMENTADO PARA PRUEBAS LIBRES
        /*
        val horaActual = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val partesHora = horaActualSeleccionada.split("-")
        val horaFinBloque = partesHora[1].split(":")[0].toIntOrNull() ?: 0

        if (horaActual >= horaFinBloque) {
            Toast.makeText(this, "Este bloque de horario ya expiró.", Toast.LENGTH_LONG).show()
            return
        }
        */

        AlertDialog.Builder(this)
            .setTitle("Confirmar Reserva Biblioteca")
            .setMessage("¿Deseas apartar el equipo $pcId en el horario de $horaActualSeleccionada?")
            .setPositiveButton("Confirmar") { _, _ ->
                confirmarReservaEnNube(pcId)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarReservaEnNube(pcId: String) {
        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        val nuevaReserva = Computadora(
            id = pcId,
            estado = "apartada",
            numControl = numControlAlumno,
            horaReserva = horaActualSeleccionada,
            fechaReserva = fechaHoy
        )

        databaseRef.child(pcId).setValue(nuevaReserva).addOnSuccessListener {
            Toast.makeText(this, "¡Equipo $pcId reservado con éxito en Biblioteca!", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        firebaseListener?.let { databaseRef.removeEventListener(it) }
    }
}