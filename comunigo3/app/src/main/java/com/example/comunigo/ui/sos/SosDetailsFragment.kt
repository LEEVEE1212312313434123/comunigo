package com.example.comunigo.ui.sos

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.comunigo.utils.SosLocalDataManager
import com.example.comunigo3.R

class SosDetailsFragment : Fragment() {

    private lateinit var tvSenderName: TextView
    private lateinit var tvSenderPhone: TextView
    private lateinit var tvTimestamp: TextView
    private lateinit var btnOpenMaps: Button
    private lateinit var btnCallPhone: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.activity_sos_details, container, false)

        tvSenderName = view.findViewById(R.id.tvSenderName)
        tvSenderPhone = view.findViewById(R.id.tvSenderPhone)
        tvTimestamp = view.findViewById(R.id.tvTimestamp)
        btnOpenMaps = view.findViewById(R.id.btnOpenMaps)
        btnCallPhone = view.findViewById(R.id.btnCallPhone)

        val timestamp = arguments?.getString("sos_timestamp")
        if (timestamp == null) {
            Toast.makeText(requireContext(), "Datos de alerta no encontrados", Toast.LENGTH_SHORT).show()
            requireActivity().supportFragmentManager.popBackStack()
            return view
        }

        val sosData = SosLocalDataManager(requireContext()).getAlertByTimestamp(timestamp)
        if (sosData == null) {
            Toast.makeText(requireContext(), "La alerta ha expirado o no existe", Toast.LENGTH_SHORT).show()
            requireActivity().supportFragmentManager.popBackStack()
            return view
        }

        // Mostrar datos del perfil del amigo
        tvSenderName.text = sosData.senderName
        tvSenderPhone.text = "Teléfono: ${sosData.senderPhone}"
        tvTimestamp.text = "Hora de la alerta: ${sosData.timestamp}"

        // Acción: Abrir en Google Maps
        btnOpenMaps.setOnClickListener {
            val geoUri = "geo:${sosData.latitude},${sosData.longitude}?q=${sosData.latitude},${sosData.longitude}(${Uri.encode("Ubicación SOS de ${sosData.senderName}")})"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri))
            intent.setPackage("com.google.android.apps.maps")
            if (intent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(intent)
            } else {
                // Fallback si no tiene google maps
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=${sosData.latitude},${sosData.longitude}"))
                startActivity(browserIntent)
            }
        }

        // Acción: Llamar
        btnCallPhone.setOnClickListener {
            if (sosData.senderPhone.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${sosData.senderPhone}"))
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), "No hay número de teléfono disponible", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}
