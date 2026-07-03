package com.example.comunigo.ui.sos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.comunigo3.databinding.FragmentSosBinding
import kotlinx.coroutines.launch

class SosFragment : Fragment() {

    private var _binding: FragmentSosBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SosViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        SosViewModel.appContext = requireContext().applicationContext

        binding.btnSendSos.setOnClickListener {
            showConfirmationDialog()
        }

        observeViewModel()
    }

    private fun showConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmar SOS")
            .setMessage("¿Estás seguro de que quieres enviar una alerta de emergencia a todos tus contactos SOS?")
            .setPositiveButton("Sí, ENVIAR") { _, _ ->
                viewModel.triggerSos()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.state.collect { state ->
                when (state) {
                    is SosState.Idle -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSendSos.isEnabled = true
                    }
                    is SosState.Sending -> {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.btnSendSos.isEnabled = false
                    }
                    is SosState.Sent -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSendSos.isEnabled = true
                        val msg = "Alerta SOS enviada correctamente"
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                        view?.announceForAccessibility(msg)
                    }
                    is SosState.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSendSos.isEnabled = true
                        Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                        view?.announceForAccessibility(state.message)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
