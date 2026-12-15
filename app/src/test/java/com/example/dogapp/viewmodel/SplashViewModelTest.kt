package com.example.dogapp.viewmodel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `test navegarLogin no emite antes de 5 segundos`() = runTest(dispatcher) {
        val splashViewModel = SplashViewModel()
        val eventos = mutableListOf<Unit>()
        val recolector = launch { splashViewModel.navegarLogin.collect { eventos.add(it) } }

        advanceTimeBy(SplashViewModel.SPLASH_DURATION_MS - 1)
        runCurrent()

        assertTrue(eventos.isEmpty())
        recolector.cancel()
    }

    @Test
    fun `test navegarLogin emite a los 5 segundos`() = runTest(dispatcher) {
        val splashViewModel = SplashViewModel()
        val eventos = mutableListOf<Unit>()
        val recolector = launch { splashViewModel.navegarLogin.collect { eventos.add(it) } }

        advanceTimeBy(SplashViewModel.SPLASH_DURATION_MS)
        runCurrent()

        assertEquals(1, eventos.size)
        recolector.cancel()
    }
}
