package com.agrotrace.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.agrotrace.app.databinding.ActivityLoginBinding
import com.agrotrace.app.ui.consumer.ConsumerScanActivity
import com.agrotrace.app.ui.producer.ProducerDashboardActivity
import com.agrotrace.app.utils.Resource
import com.agrotrace.app.utils.SessionManager
import com.agrotrace.app.utils.gone
import com.agrotrace.app.utils.toast
import com.agrotrace.app.utils.visible
import com.agrotrace.app.viewmodel.AuthViewModel
import com.agrotrace.app.viewmodel.ViewModelFactory
import com.agrotrace.app.data.api.RetrofitClient

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager
    private val viewModel: AuthViewModel by viewModels { ViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        RetrofitClient.init(sessionManager)

        // Si ya hay sesión activa, redirigir directamente
        if (sessionManager.isLoggedIn()) {
            navigateByRole()
            return
        }

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()

            if (username.isBlank() || password.isBlank()) {
                toast("Completa todos los campos")
                return@setOnClickListener
            }
            viewModel.login(username, password)
        }

        binding.tvGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun setupObservers() {
        viewModel.loginState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visible()
                    binding.btnLogin.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.gone()
                    val data = state.data
                    sessionManager.saveSession(
                        token    = data.accessToken,
                        username = data.user.username,
                        role     = data.user.role,
                        userId   = data.user.id,
                        email    = data.user.email
                    )
                    navigateByRole()
                }
                is Resource.Error -> {
                    binding.progressBar.gone()
                    binding.btnLogin.isEnabled = true
                    toast(state.message)
                }
            }
        }
    }

    private fun navigateByRole() {
        val intent = if (sessionManager.isProducer()) {
            Intent(this, ProducerDashboardActivity::class.java)
        } else {
            Intent(this, ConsumerScanActivity::class.java)
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
