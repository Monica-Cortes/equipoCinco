package com.example.dogapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dogapp.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    private val _loginResult = Channel<Boolean>(Channel.BUFFERED)
    val loginResult: Flow<Boolean> = _loginResult.receiveAsFlow()

    private val _registerResult = Channel<Boolean>(Channel.BUFFERED)
    val registerResult: Flow<Boolean> = _registerResult.receiveAsFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginResult.send(authRepository.login(email, password))
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _registerResult.send(authRepository.register(email, password))
        }
    }
}
