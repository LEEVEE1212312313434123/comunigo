package com.example.comunigo.ui.scanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.comunigo3.databinding.ActivityScannerBinding
import com.example.comunigo.ui.payments.PaymentsActivity
import com.example.comunigo.utils.QrCodeAnalyzer
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.model.AddFriendRequest
import com.example.comunigo.utils.AppLogger
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ScannerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScannerBinding
    private val viewModel: ScannerViewModel by viewModels()

    private lateinit var cameraExecutor: ExecutorService

    private val cameraPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScannerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cameraExecutor = Executors.newSingleThreadExecutor()

        checkCameraPermission()
        observeViewModel()
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            cameraPermissionRequest.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(binding.previewView.surfaceProvider)
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, QrCodeAnalyzer { rawValue ->
                        runOnUiThread { viewModel.processQrCode(rawValue) }
                    })
                }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalyzer)
            } catch (e: Exception) {
                Toast.makeText(this, "Error al iniciar la cámara: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.scannerState.collect { state ->
                    when (state) {
                        is ScannerState.Idle -> {
                            binding.progressBar.visibility = View.GONE
                        }
                        is ScannerState.Processing -> {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        is ScannerState.Success -> {
                            binding.progressBar.visibility = View.GONE
                            val payload = state.payload
                            if (payload.type == "profile") {
                                showAddFriendDialog(payload.userId, payload.name, payload.phone, payload.email)
                            } else {
                                showPaymentConfirmDialog(payload.unitId, payload.amount)
                            }
                        }
                        is ScannerState.Error -> {
                            binding.progressBar.visibility = View.GONE
                            Toast.makeText(this@ScannerActivity, state.message, Toast.LENGTH_SHORT).show()
                            viewModel.resetScanner()
                        }
                    }
                }
            }
        }
    }

    private fun showPaymentConfirmDialog(unitId: String, amount: Double) {
        val myUserId = com.example.comunigo.utils.TokenManager(this).getUserId()
        if (unitId == myUserId) {
            Toast.makeText(this, "Acción no se puede realizar: debe ser de usuario a distinto usuario", Toast.LENGTH_LONG).show()
            viewModel.resetScanner()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Confirmar Pago")
            .setMessage("Unidad: $unitId\nMonto: \$${"%.2f".format(amount)}")
            .setPositiveButton("Confirmar") { _, _ ->
                // Navegar a PaymentsActivity y pasar el payload
                val intent = Intent(this, PaymentsActivity::class.java).apply {
                    putExtra(PaymentsActivity.EXTRA_UNIT_ID, unitId)
                    putExtra(PaymentsActivity.EXTRA_AMOUNT, amount)
                }
                startActivity(intent)
                finish()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
                viewModel.resetScanner()
            }
            .show()
    }

    private fun showAddFriendDialog(friendUserId: String, name: String, phone: String, email: String) {
        AlertDialog.Builder(this)
            .setTitle("Añadir Amigo")
            .setMessage("¿Deseas agregar a $name ($phone) como amigo?")
            .setPositiveButton("Agregar") { _, _ ->
                addFriend(friendUserId, name, phone, email)
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
                viewModel.resetScanner()
            }
            .show()
    }

    private fun addFriend(friendUserId: String, name: String, phone: String, email: String) {
        binding.progressBar.visibility = View.VISIBLE
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val apiService = ApiClient.getClient(this@ScannerActivity).create(ApiService::class.java)
                val request = AddFriendRequest(
                    aliasName = name, 
                    phone = phone, 
                    friendUserId = if (friendUserId.isBlank()) null else friendUserId, 
                    email = if (email.isBlank()) null else email
                )
                val response = apiService.addFriend(request)
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    if (response.isSuccessful) {
                        Toast.makeText(this@ScannerActivity, "Amigo añadido correctamente", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this@ScannerActivity, "Error al añadir amigo", Toast.LENGTH_SHORT).show()
                        viewModel.resetScanner()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    AppLogger.log("Scanner Error: ${e.message}")
                    Toast.makeText(this@ScannerActivity, "Excepción: ${e.message}", Toast.LENGTH_SHORT).show()
                    viewModel.resetScanner()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
