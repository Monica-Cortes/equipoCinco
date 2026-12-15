package com.example.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.dogapp.model.Cita
import com.example.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

// Pruebas del método getListCitas del ViewModel (HU 2.0: Home Administrador de Citas)
class CitaViewModelListaTest {

    @get:Rule
    val rule = InstantTaskExecutorRule() // código que involucra LiveData y ViewModel

    lateinit var citaViewModel: CitaViewModel

    @Mock
    lateinit var citaRepository: CitaRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        // simula el hilo principal para las corrutinas del ViewModel
        Dispatchers.setMain(UnconfinedTestDispatcher())
        citaViewModel = CitaViewModel(citaRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test método getListCitas publica las citas del repositorio`() = runBlocking {
        // given: el repositorio devuelve dos citas
        val mockCitas = mutableListOf(
            Cita(id = "a1", turno = 1, nombreMascota = "Max", sintoma = "No come"),
            Cita(id = "b2", turno = 2, nombreMascota = "Luna", sintoma = "Tiene pulgas")
        )
        `when`(citaRepository.getListCitas()).thenReturn(mockCitas)

        // when: el ViewModel pide la lista
        citaViewModel.getListCitas()

        // then: el LiveData listCitas tiene esas citas, en el mismo orden
        verify(citaRepository).getListCitas()
        assertEquals(mockCitas, citaViewModel.listCitas.value)
    }

    @Test
    fun `test método getListCitas con lista vacía publica una lista vacía`() = runBlocking {
        // given: el usuario todavía no tiene citas
        `when`(citaRepository.getListCitas()).thenReturn(mutableListOf())

        // when: el ViewModel pide la lista
        citaViewModel.getListCitas()

        // then: listCitas es una lista vacía (el Home muestra el aviso de que no hay citas)
        assertEquals(emptyList<Cita>(), citaViewModel.listCitas.value)
    }

    @Test
    fun `test método getListCitas no publica nada si el repositorio falla`() = runBlocking {
        // given: el repositorio falla (por ejemplo, sin internet)
        `when`(citaRepository.getListCitas()).thenThrow(RuntimeException("sin conexión"))

        // when: el ViewModel pide la lista
        citaViewModel.getListCitas()

        // then: no se rompe y listCitas queda sin valor
        assertNull(citaViewModel.listCitas.value)
    }

    @Test
    fun `test método getListCitas enciende y apaga progresState`() = runBlocking {
        // given: se registran todos los valores que toma progresState
        val estados = mutableListOf<Boolean>()
        citaViewModel.progresState.observeForever { estados.add(it) }
        `when`(citaRepository.getListCitas()).thenReturn(mutableListOf(Cita(id = "a1")))

        // when: el ViewModel pide la lista
        citaViewModel.getListCitas()

        // then: empieza apagado, se enciende al cargar y termina apagado
        assertEquals(listOf(false, true, false), estados)
    }

    @Test
    fun `test método getListCitas apaga progresState aunque el repositorio falle`() = runBlocking {
        // given: el repositorio falla
        val estados = mutableListOf<Boolean>()
        citaViewModel.progresState.observeForever { estados.add(it) }
        `when`(citaRepository.getListCitas()).thenThrow(RuntimeException("sin permisos"))

        // when: el ViewModel pide la lista
        citaViewModel.getListCitas()

        // then: el loading no se queda encendido
        assertEquals(listOf(false, true, false), estados)
    }
}
