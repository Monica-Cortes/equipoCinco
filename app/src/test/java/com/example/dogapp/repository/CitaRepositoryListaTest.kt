package com.example.dogapp.repository

import com.example.dogapp.model.Cita
import com.example.dogapp.webservice.ApiService
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

// Pruebas del método getListCitas del Repository (HU 2.0: lista desde Firestore)
class CitaRepositoryListaTest {

    lateinit var citaRepository: CitaRepository

    @Mock lateinit var db: FirebaseFirestore
    @Mock lateinit var auth: FirebaseAuth
    @Mock lateinit var apiService: ApiService
    @Mock lateinit var usuario: FirebaseUser
    @Mock lateinit var coleccionUsuarios: CollectionReference
    @Mock lateinit var documentoUsuario: DocumentReference
    @Mock lateinit var coleccionCitas: CollectionReference
    @Mock lateinit var consultaOrdenada: Query
    @Mock lateinit var resultado: QuerySnapshot

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        citaRepository = CitaRepository(db, auth, apiService)
        // ruta: users/{uid}/citas
        `when`(db.collection("users")).thenReturn(coleccionUsuarios)
        `when`(coleccionUsuarios.document(UID)).thenReturn(documentoUsuario)
        `when`(documentoUsuario.collection("citas")).thenReturn(coleccionCitas)
        `when`(coleccionCitas.orderBy("turno")).thenReturn(consultaOrdenada)
    }

    @Test
    fun `test método getListCitas devuelve las citas del usuario ordenadas por turno`() = runTest {
        // given: hay un usuario autenticado y Firestore devuelve dos citas
        `when`(auth.currentUser).thenReturn(usuario)
        `when`(usuario.uid).thenReturn(UID)
        val citas = mutableListOf(
            Cita(id = "a1", turno = 1, nombreMascota = "Max"),
            Cita(id = "b2", turno = 2, nombreMascota = "Luna")
        )
        `when`(consultaOrdenada.get()).thenReturn(Tasks.forResult(resultado))
        `when`(resultado.toObjects(Cita::class.java)).thenReturn(citas)

        // when: se pide la lista
        val lista = citaRepository.getListCitas()

        // then: se leyó users/{uid}/citas ordenado por turno y se devolvieron las citas
        verify(db).collection("users")
        verify(coleccionUsuarios).document(UID)
        verify(documentoUsuario).collection("citas")
        verify(coleccionCitas).orderBy("turno")
        assertEquals(citas, lista)
    }

    @Test
    fun `test método getListCitas devuelve lista vacía si el usuario no tiene citas`() = runTest {
        // given: Firestore no devuelve documentos
        `when`(auth.currentUser).thenReturn(usuario)
        `when`(usuario.uid).thenReturn(UID)
        `when`(consultaOrdenada.get()).thenReturn(Tasks.forResult(resultado))
        `when`(resultado.toObjects(Cita::class.java)).thenReturn(mutableListOf())

        // when / then: la lista llega vacía
        assertEquals(emptyList<Cita>(), citaRepository.getListCitas())
    }

    @Test
    fun `test método getListCitas falla si no hay un usuario autenticado`() = runTest {
        // given: nadie ha iniciado sesión
        `when`(auth.currentUser).thenReturn(null)

        // when / then: lanza el error (el ViewModel lo captura) y no consulta Firestore
        assertThrows(IllegalStateException::class.java) {
            kotlinx.coroutines.runBlocking { citaRepository.getListCitas() }
        }
    }

    @Test
    fun `test método getListCitas propaga el error cuando Firestore falla`() = runTest {
        // given: Firestore rechaza la lectura (por ejemplo, reglas de seguridad)
        `when`(auth.currentUser).thenReturn(usuario)
        `when`(usuario.uid).thenReturn(UID)
        `when`(consultaOrdenada.get()).thenReturn(Tasks.forException(Exception("permiso denegado")))

        // when / then: el error llega al ViewModel
        assertThrows(Exception::class.java) {
            kotlinx.coroutines.runBlocking { citaRepository.getListCitas() }
        }
    }

    companion object {
        private const val UID = "uid123"
    }
}
