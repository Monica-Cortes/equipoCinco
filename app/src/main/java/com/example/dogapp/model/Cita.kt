package com.example.dogapp.model

import com.google.firebase.firestore.DocumentId
import java.io.Serializable

// Documento de Firestore: users/{uid}/citas/{id}
// Todos los campos tienen valor por defecto: Firestore necesita un constructor vacío
data class Cita(
    @DocumentId
    val id: String = "",
    val turno: Int = 0,
    val nombreMascota: String = "",
    val raza: String = "",
    val nombrePropietario: String = "",
    val telefono: String = "",
    val sintoma: String = "",
    val imagenUrl: String = ""
) : Serializable
