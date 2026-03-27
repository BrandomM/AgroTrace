package com.agrotrace.app.ui.consumer

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.agrotrace.app.databinding.ActivityConsumerScanBinding
import com.agrotrace.app.ui.auth.LoginActivity
import com.agrotrace.app.utils.SessionManager
import com.agrotrace.app.utils.toast
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanIntentResult
import com.journeyapps.barcodescanner.ScanOptions

/**
 * Pantalla principal del consumidor.
 * Permite escanear un QR o ingresar el ID del lote manualmente.
 */
class ConsumerScanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConsumerScanBinding
    private lateinit var sessionManager: SessionManager

    // Patrón UUID v4: 8-4-4-4-12 caracteres hexadecimales
    private val uuidRegex = Regex(
        "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    )

    // Launcher para el escáner de QR
    private val qrScanLauncher = registerForActivityResult(ScanContract()) { result: ScanIntentResult ->
        result.contents?.let { rawContent ->
            // El QR contiene una URL como: http://host/api/consumer/trace/{lot_id}
            // Limpiamos query params y fragmentos antes de extraer el lot_id
            val cleanContent = rawContent.substringBefore("?").substringBefore("#")
            val lotId = cleanContent.substringAfterLast("/")

            if (uuidRegex.matches(lotId)) {
                openTraceDetail(lotId)
            } else {
                toast("QR inválido o no pertenece a AgroTrace")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConsumerScanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupListeners()
    }

    private fun setupListeners() {
        // Escanear con cámara
        binding.btnScanQr.setOnClickListener {
            val options = ScanOptions().apply {
                setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                setPrompt("Apunta la cámara al código QR del producto")
                setBeepEnabled(true)
                setOrientationLocked(false)
            }
            qrScanLauncher.launch(options)
        }

        // Ingresar ID manualmente (útil para pruebas)
        binding.btnManualSearch.setOnClickListener {
            val lotId = binding.etManualId.text.toString().trim()
            if (lotId.isBlank()) {
                toast("Ingresa el ID del lote")
                return@setOnClickListener
            }
            openTraceDetail(lotId)
        }

        // Cerrar sesión
        binding.btnLogout.setOnClickListener {
            sessionManager.clearSession()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun openTraceDetail(lotId: String) {
        val intent = Intent(this, TraceDetailActivity::class.java)
        intent.putExtra("LOT_ID", lotId)
        startActivity(intent)
    }
}
