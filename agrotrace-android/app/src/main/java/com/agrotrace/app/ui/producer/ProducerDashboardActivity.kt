package com.agrotrace.app.ui.producer

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.agrotrace.app.databinding.ActivityProducerDashboardBinding
import com.agrotrace.app.ui.auth.LoginActivity
import com.agrotrace.app.utils.Resource
import com.agrotrace.app.utils.SessionManager
import com.agrotrace.app.utils.gone
import com.agrotrace.app.utils.toast
import com.agrotrace.app.utils.visible
import com.agrotrace.app.viewmodel.LotViewModel
import com.agrotrace.app.viewmodel.ViewModelFactory

class ProducerDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProducerDashboardBinding
    private lateinit var sessionManager: SessionManager
    private val viewModel: LotViewModel by viewModels { ViewModelFactory() }
    private lateinit var adapter: LotAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProducerDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        binding.tvWelcome.text = "Hola, ${sessionManager.getUsername()}"

        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        // Cargar/recargar lotes al entrar y al volver de crear/detallar un lote
        viewModel.loadMyLots()
    }

    private fun setupRecyclerView() {
        adapter = LotAdapter { lot ->
            val intent = Intent(this, LotDetailActivity::class.java)
            intent.putExtra("LOT_ID", lot.lotId)
            intent.putExtra("LOT_NAME", lot.name)
            startActivity(intent)
        }
        binding.rvLots.layoutManager = LinearLayoutManager(this)
        binding.rvLots.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddLot.setOnClickListener {
            startActivity(Intent(this, CreateLotActivity::class.java))
        }

        binding.btnLogout.setOnClickListener {
            sessionManager.clearSession()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadMyLots()
        }
    }

    private fun setupObservers() {
        viewModel.lots.observe(this) { state ->
            binding.swipeRefresh.isRefreshing = false
            when (state) {
                is Resource.Loading -> binding.progressBar.visible()
                is Resource.Success -> {
                    binding.progressBar.gone()
                    val lots = state.data
                    if (lots.isEmpty()) {
                        binding.tvEmpty.visible()
                        binding.rvLots.gone()
                    } else {
                        binding.tvEmpty.gone()
                        binding.rvLots.visible()
                        adapter.submitList(lots)
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.gone()
                    toast(state.message)
                }
            }
        }
    }
}
