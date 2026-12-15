package com.example.dogapp.viewmodel

import com.example.dogapp.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class LoginViewModelTest {

    lateinit var loginViewModel: LoginViewModel

    @Mock
    lateinit var authRepository: AuthRepository

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        loginViewModel = LoginViewModel(authRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test método login emite true cuando el repositorio confirma el acceso`() = runTest {
        `when`(authRepository.login(EMAIL, PASSWORD)).thenReturn(true)

        loginViewModel.login(EMAIL, PASSWORD)

        assertTrue(loginViewModel.loginResult.first())
        verify(authRepository).login(EMAIL, PASSWORD)
    }

    @Test
    fun `test método login emite false cuando el repositorio falla`() = runTest {
        `when`(authRepository.login(EMAIL, PASSWORD)).thenReturn(false)

        loginViewModel.login(EMAIL, PASSWORD)

        assertFalse(loginViewModel.loginResult.first())
    }

    @Test
    fun `test método register emite true cuando el repositorio crea la cuenta`() = runTest {
        `when`(authRepository.register(EMAIL, PASSWORD)).thenReturn(true)

        loginViewModel.register(EMAIL, PASSWORD)

        assertTrue(loginViewModel.registerResult.first())
        verify(authRepository).register(EMAIL, PASSWORD)
    }

    @Test
    fun `test método register emite false cuando el repositorio falla`() = runTest {
        `when`(authRepository.register(EMAIL, PASSWORD)).thenReturn(false)

        loginViewModel.register(EMAIL, PASSWORD)

        assertFalse(loginViewModel.registerResult.first())
    }

    @Test
    fun `test método camposCompletos devuelve true cuando email y password tienen texto`() {
        assertTrue(loginViewModel.camposCompletos(EMAIL, PASSWORD))
    }

    @Test
    fun `test método camposCompletos devuelve false cuando el email está vacío`() {
        assertFalse(loginViewModel.camposCompletos("", PASSWORD))
    }

    @Test
    fun `test método camposCompletos devuelve false cuando la password está vacía`() {
        assertFalse(loginViewModel.camposCompletos(EMAIL, ""))
    }

    @Test
    fun `test método camposCompletos devuelve false cuando solo hay espacios`() {
        assertFalse(loginViewModel.camposCompletos("   ", "   "))
    }

    companion object {
        private const val EMAIL = "admin@correounivalle.edu.co"
        private const val PASSWORD = "123456"
    }
}
