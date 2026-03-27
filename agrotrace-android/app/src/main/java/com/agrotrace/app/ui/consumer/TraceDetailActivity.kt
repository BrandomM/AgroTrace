package com.agrotrace.app.ui.consumer

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.agrotrace.app.databinding.ActivityTraceDetailBinding
import com.agrotrace.app.ui.producer.EventAdapter
import com.agrotrace.app.utils.Resource
import com.agrotrace.app.utils.gone
import com.agrotrace.app.utils.toast
import com.agrotrace.app.utils.toReadableDate
import com.agrotrace.app.utils.visible
import com.agrotrace.app.viewmodel.LotViewModel
import com.agrotrace.app.viewmodel.ViewModelFactory

/**
 * Pantalla de trazabilidad para el consumidor.
 * Muestra todos los datos del lote y su cadena de eventos.
 */
class TraceDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTraceDetailBinding
    private val viewModel: LotViewModel by viewModels { ViewModelFactory() }
    private lateinit var eventAdapter: EventAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTraceDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = "Trazabilidad del Producto"

        val lotId = intent.getStringExtra("LOT_ID") ?: ""

        setupRecyclerView()
        setupObservers()
        viewModel.loadTrace(lotId)
    }

    private fun setupRecyclerView() {
        eventAdapter = EventAdapter()
        binding.rvEvents.layoutManager = LinearLayoutManager(this)
        binding.rvEvents.adapter = eventAdapter
    }

    private fun setupObservers() {
        viewModel.traceState.observe(this) { state ->
            when (state) {
                is Resource.Loading -> binding.progressBar.visible()
                is Resource.Success -> {
                    binding.progressBar.gone()
                    val lot = state.data
                    binding.contentLayout.visible()

                    binding.tvProductName.text = lot.name
                    binding.tvProducerName.text = "Productor: ${lot.producerName ?: "Desconocido"}"
                    binding.tvLotId.text = "Lote: ${lot.lotId}"
                    binding.tvLocation.text = "Origen: ${lot.location ?: "No especificado"}"
                    binding.tvDescription.text = lot.description ?: "Sin descripción"
                    binding.tvSowingDate.text = "Siembra: ${lot.sowingDate?.toReadableDate() ?: "N/A"}"
                    binding.tvHarvestDate.text = "Cosecha: ${lot.harvestDate?.toReadableDate() ?: "N/A"}"

                    val events = lot.events ?: emptyList()
                    eventAdapter.submitList(events)
                    binding.tvEventsTitle.text = "Historia del Producto (${events.size} etapas)"

                    if (events.isEmpty()) {
                        binding.tvNoEvents.visible()
                    } else {
                        binding.tvNoEvents.gone()
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.gone()
                    toast(state.message)
                    finish()
                }
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
