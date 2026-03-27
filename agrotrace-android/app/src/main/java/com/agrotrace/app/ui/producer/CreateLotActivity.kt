package com.agrotrace.app.ui.producer

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.agrotrace.app.data.models.CreateLotRequest
import com.agrotrace.app.databinding.ActivityCreateLotBinding
import com.agrotrace.app.utils.Resource
import com.agrotrace.app.utils.gone
import com.agrotrace.app.utils.toast
import com.agrotrace.app.utils.visible
import com.agrotrace.app.viewmodel.LotViewModel
import com.agrotrace.app.viewmodel.ViewModelFactory

class CreateLotActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateLotBinding
    private val viewModel: LotViewModel by viewModels { ViewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateLotBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupObservers()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnCreateLot.setOnClickListener {
            val name = binding.etLotName.text.toString()
            if (name.isBlank()) {
                toast("El nombre del lote es obligatorio")
                return@setOnClickListener
            }
            val request = CreateLotRequest(
                name        = name,
                description = binding.etDescription.text.toString().takeIf { it.isNotBlank() },
                location    = binding.etLocation.text.toString().takeIf { it.isNotBlank() },
                sowingDate  = binding.etSowingDate.text.toString().takeIf { it.isNotBlank() }
                                  ?.let { "$it:00" }, // Añadir segundos si falta
                harvestDate = binding.etHarvestDate.text.toString().takeIf { it.isNotBlank() }
                                  ?.let { "$it:00" }
            )
            viewModel.createLot(request)
        }
    }

    private fun setupObservers() {
        viewModel.createLotState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> {
                    binding.progressBar.visible()
                    binding.btnCreateLot.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.gone()
                    toast("Lote '${state.data.name}' creado exitosamente")
                    finish()
                }
                is Resource.Error -> {
                    binding.progressBar.gone()
                    binding.btnCreateLot.isEnabled = true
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
