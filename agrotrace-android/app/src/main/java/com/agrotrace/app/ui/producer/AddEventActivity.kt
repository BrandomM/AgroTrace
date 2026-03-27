package com.agrotrace.app.ui.producer

import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.agrotrace.app.data.models.EventType
import com.agrotrace.app.databinding.ActivityAddEventBinding
import com.agrotrace.app.utils.Resource
import com.agrotrace.app.utils.gone
import com.agrotrace.app.utils.toast
import com.agrotrace.app.utils.visible
import com.agrotrace.app.viewmodel.LotViewModel
import com.agrotrace.app.viewmodel.ViewModelFactory

class AddEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEventBinding
    private val viewModel: LotViewModel by viewModels { ViewModelFactory() }
    private var lotId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEventBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Agregar Evento"

        lotId = intent.getStringExtra("LOT_ID") ?: ""

        // Spinner con tipos de eventos
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, EventType.labels())
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerEventType.adapter = adapter

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnAddEvent.setOnClickListener {
            val selectedEventType = EventType.fromIndex(binding.spinnerEventType.selectedItemPosition)
            val description = binding.etDescription.text.toString()
            val location    = binding.etLocation.text.toString()

            viewModel.addEvent(
                lotId       = lotId,
                eventType   = selectedEventType.value,
                description = description.takeIf { it.isNotBlank() },
                location    = location.takeIf { it.isNotBlank() }
            )
        }
    }

    private fun setupObservers() {
        viewModel.addEventState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visible()
                    binding.btnAddEvent.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.gone()
                    toast("Evento '${state.data.eventLabel ?: state.data.eventType}' registrado")
                    finish()
                }
                is Resource.Error -> {
                    binding.progressBar.gone()
                    binding.btnAddEvent.isEnabled = true
                    toast(state.message)
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
