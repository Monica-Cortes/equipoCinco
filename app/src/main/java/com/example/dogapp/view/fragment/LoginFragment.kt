package com.example.dogapp.view.fragment

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.dogapp.R
import com.example.dogapp.databinding.FragmentLoginBinding
import com.example.dogapp.viewmodel.LoginViewModel
import kotlinx.coroutines.launch
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private lateinit var binding: FragmentLoginBinding
    private val loginViewModel: LoginViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLoginBinding.inflate(inflater)
        binding.lifecycleOwner = this
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controladores()
        observarResultados()
    }

    private fun controladores() {
        val colorPlaceholder = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.grisPlaceholder))
        binding.tilEmail.setDefaultHintTextColor(colorPlaceholder)
        binding.tilPassword.setDefaultHintTextColor(colorPlaceholder)

        binding.etEmail.doAfterTextChanged { actualizarBotones() }
        binding.etPassword.doAfterTextChanged { actualizarBotones() }

        binding.btnLogin.setOnClickListener {
            loginViewModel.login(emailIngresado(), passwordIngresado())
        }

        binding.tvRegistrate.setOnClickListener {
            loginViewModel.register(emailIngresado(), passwordIngresado())
        }

        actualizarBotones()
    }

    // Activa el login y el registro solo cuando email y contraseña tienen texto
    private fun actualizarBotones() {
        val camposLlenos = loginViewModel.camposCompletos(emailIngresado(), passwordIngresado())
        binding.btnLogin.isEnabled = camposLlenos
        binding.tvRegistrate.isEnabled = camposLlenos
        binding.tvRegistrate.alpha = if (camposLlenos) 1f else 0.5f
    }

    private fun observarResultados() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    loginViewModel.loginResult.collect { exitoso ->
                        if (exitoso) {
                            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                        } else {
                            Toast.makeText(context, getString(R.string.login_incorrecto), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                launch {
                    loginViewModel.registerResult.collect { exitoso ->
                        if (exitoso) {
                            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                        } else {
                            Toast.makeText(context, getString(R.string.error_registro), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun emailIngresado(): String = binding.etEmail.text?.toString()?.trim().orEmpty()

    private fun passwordIngresado(): String = binding.etPassword.text?.toString().orEmpty()
}
