package com.agrotrace.app.ui.producer

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.agrotrace.app.BuildConfig
import com.bumptech.glide.Glide
import com.agrotrace.app.databinding.ActivityLotDetailBinding
import com.agrotrace.app.utils.Resource
import com.agrotrace.app.utils.gone
import com.agrotrace.app.utils.toast
import com.agrotrace.app.utils.toReadableDate
import com.agrotrace.app.utils.visible
import com.agrotrace.app.viewmodel.LotViewModel
import com.agrotrace.app.viewmodel.ViewModelFactory

class LotDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLotDetailBinding
    private val viewModel: LotViewModel by viewModels { ViewModelFactory() }
    private lateinit var eventAdapter: EventAdapter
    private var lotId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLotDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        lotId = intent.getStringExtra("LOT_ID") ?: ""
        title = intent.getStringExtra("LOT_NAME") ?: "Detalle del Lote"

        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        // Recargar al volver de agregar un evento
        viewModel.loadLotDetail(lotId)
    }

    private fun setupRecyclerView() {
        eventAdapter = EventAdapter()
        binding.rvEvents.layoutManager = LinearLayoutManager(this)
        binding.rvEvents.adapter = eventAdapter
    }

    private fun setupListeners() {
        binding.fabAddEvent.setOnClickListener {
            val intent = Intent(this, AddEventActivity::class.java)
            intent.putExtra("LOT_ID", lotId)
            startActivity(intent)
        }
    }

    private fun setupObservers() {
        viewModel.lotDetail.observe(this) { state ->
            when (state) {
                is Resource.Loading -> binding.progressBar.visible()
                is Resource.Success -> {
                    binding.progressBar.gone()
                    val lot = state.data

                    binding.tvLotName.text = lot.name
                    binding.tvLotId.text = "ID: ${lot.lotId}"
                    binding.tvLocation.text = lot.location ?: "Sin ubicación"
                    binding.tvDescription.text = lot.description ?: "Sin descripción"
                    binding.tvSowingDate.text = lot.sowingDate?.toReadableDate() ?: "No registrada"
                    binding.tvHarvestDate.text = lot.harvestDate?.toReadableDate() ?: "No registrada"

                    // Mostrar código QR — construir URL desde BASE_URL local
                    // para evitar que la URL del servidor (localhost) no sea alcanzable
                    val qrUrl = BuildConfig.BASE_URL.trimEnd('/') + "/qr_codes/${lot.lotId}.png"
                    Glide.with(this).load(qrUrl).into(binding.ivQrCode)
                    binding.ivQrCode.visible()

                    // Mostrar eventos de trazabilidad
                    eventAdapter.submitList(lot.events ?: emptyList())
                    val count = lot.events?.size ?: 0
                    binding.tvEventsTitle.text = "Eventos de Trazabilidad ($count)"
                }
                is Resource.Error -> {
                    binding.progressBar.gone()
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
