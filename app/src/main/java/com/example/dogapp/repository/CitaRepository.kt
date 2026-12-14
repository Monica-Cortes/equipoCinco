package com.example.dogapp.repository

import com.example.dogapp.model.Cita
import com.example.dogapp.utils.Constants.CAMPO_ULTIMO_TURNO
import com.example.dogapp.utils.Constants.COLECCION_CITAS
import com.example.dogapp.utils.Constants.COLECCION_USUARIOS
import com.example.dogapp.webservice.ApiService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CitaRepository @Inject constructor(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val apiService: ApiService
) {

    // Documento del usuario autenticado: users/{uid}
    private fun usuarioRef(): DocumentReference {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("No hay un usuario autenticado")
        return db.collection(COLECCION_USUARIOS).document(uid)
    }

    // Citas del usuario autenticado: users/{uid}/citas
    private fun citasRef(): CollectionReference = usuarioRef().collection(COLECCION_CITAS)

    suspend fun saveCita(cita: Cita, messageResponse: (String) -> Unit) {
        withContext(Dispatchers.IO) {
            try {
                guardarConTurno(cita)
                withContext(Dispatchers.Main) {
                    messageResponse("Cita guardada correctamente")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    messageResponse("Error al guardar la cita: ${e.message}")
                }
            }
        }
    }

    suspend fun getListCitas(): MutableList<Cita> {
        return withContext(Dispatchers.IO) {
            citasRef().orderBy("turno").get().await().toObjects(Cita::class.java)
        }
    }

    suspend fun deleteCita(cita: Cita, messageResponse: (Boolean, String) -> Unit) {
        withContext(Dispatchers.IO) {
            try {
                citasRef().document(cita.id).delete().await()
                withContext(Dispatchers.Main) {
                    messageResponse(true, "Cita eliminada correctamente")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    messageResponse(false, "Error al eliminar la cita: ${e.message}")
                }
            }
        }
    }

    suspend fun updateCita(cita: Cita, messageResponse: (Boolean, String) -> Unit) {
        withContext(Dispatchers.IO) {
            try {
                citasRef().document(cita.id).set(cita).await()
                withContext(Dispatchers.Main) {
                    messageResponse(true, "Cita actualizada correctamente")
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    messageResponse(false, "Error al actualizar la cita: ${e.message}")
                }
            }
        }
    }

    // Asigna el siguiente turno con un contador por usuario, dentro de una transacción
    private suspend fun guardarConTurno(cita: Cita) {
        val usuario = usuarioRef()
        val nuevaCita = usuario.collection(COLECCION_CITAS).document()
        db.runTransaction { transaccion ->
            val ultimoTurno = transaccion.get(usuario).getLong(CAMPO_ULTIMO_TURNO) ?: 0L
            val turno = ultimoTurno + 1
            transaccion.set(usuario, mapOf(CAMPO_ULTIMO_TURNO to turno), SetOptions.merge())
            transaccion.set(nuevaCita, cita.copy(turno = turno.toInt()))
        }.await()
    }

    // Devuelve las razas (keys del Map) ordenadas alfabéticamente
    suspend fun getBreeds(): MutableList<String> {
        return withContext(Dispatchers.IO) {
            apiService.getBreeds().message.keys.sorted().toMutableList()
        }
    }

    // Devuelve la URL de una imagen aleatoria de la raza, o "" si falla
    suspend fun getImageByBreed(breed: String): String {
        return withContext(Dispatchers.IO) {
            try {
                apiService.getImageByBreed(breed).message
            } catch (e: Exception) {
                ""
            }
        }
    }
}