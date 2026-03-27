package com.agrotrace.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.agrotrace.app.databinding.ActivityRegisterBinding
import com.agrotrace.app.ui.consumer.ConsumerScanActivity
import com.agrotrace.app.ui.producer.ProducerDashboardActivity
import com.agrotrace.app.utils.Resource
import com.agrotrace.app.utils.SessionManager
import com.agrotrace.app.utils.gone
import com.agrotrace.app.utils.toast
import com.agrotrace.app.utils.visible
import com.agrotrace.app.viewmodel.AuthViewModel
import com.agrotrace.app.viewmodel.ViewModelFactory

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var sessionManager: SessionManager
    private val viewModel: AuthViewModel by viewModels { ViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Spinner de roles
        val roles = arrayOf("Productor", "Consumidor")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roles)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerRole.adapter = adapter

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val username  = binding.etUsername.text.toString()
            val email     = binding.etEmail.text.toString()
            val fullName  = binding.etFullName.text.toString()
            val password  = binding.etPassword.text.toString()
            val roleIndex = binding.spinnerRole.selectedItemPosition
            val role      = if (roleIndex == 0) "producer" else "consumer"

            if (username.isBlank() || email.isBlank() || password.isBlank()) {
                toast("Completa los campos obligatorios")
                return@setOnClickListener
            }
            viewModel.register(username, email, password, role, fullName.takeIf { it.isNotBlank() })
        }

        binding.tvGoToLogin.setOnClickListener { finish() }
    }

    private fun setupObservers() {
        viewModel.registerState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visible()
                    binding.btnRegister.isEnabled = false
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
                    val intent = if (data.user.role == "producer") {
                        Intent(this, ProducerDashboardActivity::class.java)
                    } else {
                        Intent(this, ConsumerScanActivity::class.java)
                    }
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                is Resource.Error -> {
                    binding.progressBar.gone()
                    binding.btnRegister.isEnabled = true
                    toast(state.message)
                }
            }
        }
    }
}
