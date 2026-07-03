package com.example.comunigo.ui.sos

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.example.comunigo3.databinding.ActivitySosBinding
import com.example.comunigo.ui.sos.SosState
import com.example.comunigo.ui.sos.SosViewModel
import kotlinx.coroutines.flow.collectLatest

class SosActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySosBinding
    private val viewModel = SosViewModel()

    private val requestLocationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            // Show simple error UI
            binding.progressBar.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Provide application context to ViewModel (required by LocationHelper)
        SosViewModel.appContext = applicationContext
        binding = ActivitySosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Request location permission if needed
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestLocationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        binding.btnSendSos.setOnClickListener {
            viewModel.triggerSos()
        }

        // Observe ViewModel state
        lifecycleScope.launchWhenStarted {
            viewModel.state.collectLatest { state ->
                when (state) {
                    is SosState.Idle -> binding.progressBar.visibility = View.GONE
                    is SosState.Sending -> binding.progressBar.visibility = View.VISIBLE
                    is SosState.Sent -> binding.progressBar.visibility = View.GONE
                    is SosState.Error -> binding.progressBar.visibility = View.GONE
                }
            }
        }
    }
}
