package com.example.dogapp.repository

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class AuthRepositoryTest {

    lateinit var authRepository: AuthRepository

    @Mock
    lateinit var firebaseAuth: FirebaseAuth

    @Mock
    lateinit var authResult: AuthResult

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        authRepository = AuthRepository(firebaseAuth)
    }

    @Test
    fun `test método login devuelve true cuando Firebase confirma el acceso`() = runTest {
        `when`(firebaseAuth.signInWithEmailAndPassword(EMAIL, PASSWORD))
            .thenReturn(Tasks.forResult(authResult))

        assertTrue(authRepository.login(EMAIL, PASSWORD))
        verify(firebaseAuth).signInWithEmailAndPassword(EMAIL, PASSWORD)
    }

    @Test
    fun `test método login devuelve false cuando Firebase falla`() = runTest {
        `when`(firebaseAuth.signInWithEmailAndPassword(EMAIL, PASSWORD))
            .thenReturn(Tasks.forException(Exception("credenciales inválidas")))

        assertFalse(authRepository.login(EMAIL, PASSWORD))
    }

    @Test
    fun `test método register devuelve true cuando Firebase crea la cuenta`() = runTest {
        `when`(firebaseAuth.createUserWithEmailAndPassword(EMAIL, PASSWORD))
            .thenReturn(Tasks.forResult(authResult))

        assertTrue(authRepository.register(EMAIL, PASSWORD))
        verify(firebaseAuth).createUserWithEmailAndPassword(EMAIL, PASSWORD)
    }

    @Test
    fun `test método register devuelve false cuando Firebase falla`() = runTest {
        `when`(firebaseAuth.createUserWithEmailAndPassword(EMAIL, PASSWORD))
            .thenReturn(Tasks.forException(Exception("el email ya existe")))

        assertFalse(authRepository.register(EMAIL, PASSWORD))
    }

    companion object {
        private const val EMAIL = "admin@correounivalle.edu.co"
        private const val PASSWORD = "123456"
    }
}
