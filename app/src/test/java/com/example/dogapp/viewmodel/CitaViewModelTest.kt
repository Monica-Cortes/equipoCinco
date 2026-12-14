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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class CitaViewModelTest {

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
    fun `test método getBreeds`() = runBlocking {
        // given: el repositorio falso devuelve esta lista de razas
        val mockRazas = mutableListOf("akita", "beagle", "pitbull")
        `when`(citaRepository.getBreeds()).thenReturn(mockRazas)

        // when: el ViewModel pide las razas
        citaViewModel.getBreeds()

        // then: el LiveData listBreeds tiene las razas del repositorio
        assertEquals(mockRazas, citaViewModel.listBreeds.value)
    }

    @Test
    fun `test método saveCita`() = runBlocking {
        // given: una cita y la URL que devuelve el repositorio para su raza
        val cita = Cita(
            nombreMascota = "Max",
            raza = "akita",
            nombrePropietario = "Ana",
            telefono = "3001234567",
            sintoma = "No come"
        )
        val url = "https://images.dog.ceo/breeds/akita/akita.jpg"
        val message: (String) -> Unit = {}
        `when`(citaRepository.getImageByBreed("akita")).thenReturn(url)

        // when: el ViewModel guarda la cita
        citaViewModel.saveCita(cita, message)

        // then: se pidió la imagen de la raza y se guardó la cita con esa imagen
        verify(citaRepository).getImageByBreed("akita")
        verify(citaRepository).saveCita(cita.copy(imagenUrl = url), message)
    }

    @Test
    fun `test método deleteCita`() = runBlocking {
        // given: una cita que ya está guardada
        val cita = Cita(id = "abc123", nombreMascota = "Max", raza = "akita")
        val message: (Boolean, String) -> Unit = { _, _ -> }

        // when: el ViewModel elimina la cita
        citaViewModel.deleteCita(cita, message)

        // then: el repositorio elimina esa misma cita
        verify(citaRepository).deleteCita(cita, message)
    }

    @Test
    fun `test método updateCita`() = runBlocking {
        // given: una cita editada con otra raza y la URL de la nueva raza
        val cita = Cita(
            id = "abc123",
            raza = "pug",
            imagenUrl = "https://images.dog.ceo/breeds/akita/akita.jpg"
        )
        val url = "https://images.dog.ceo/breeds/pug/pug.jpg"
        val message: (Boolean, String) -> Unit = { _, _ -> }
        `when`(citaRepository.getImageByBreed("pug")).thenReturn(url)

        // when: el ViewModel actualiza la cita
        citaViewModel.updateCita(cita, message)

        // then: se actualiza la cita con la imagen de la nueva raza
        verify(citaRepository).updateCita(cita.copy(imagenUrl = url), message)
    }

    @Test
    fun `test método updateCita conserva la imagen si la API falla`() = runBlocking {
        // given: una cita con imagen y una API que no devuelve ninguna URL
        val cita = Cita(
            id = "abc123",
            raza = "pug",
            imagenUrl = "https://images.dog.ceo/breeds/pug/pug.jpg"
        )
        val message: (Boolean, String) -> Unit = { _, _ -> }
        `when`(citaRepository.getImageByBreed("pug")).thenReturn("")

        // when: el ViewModel actualiza la cita
        citaViewModel.updateCita(cita, message)

        // then: la cita mantiene la imagen que ya tenía
        verify(citaRepository).updateCita(cita, message)
    }
}