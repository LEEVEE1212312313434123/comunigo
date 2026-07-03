package com.example.comunigo.ui.contacts

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.comunigo.utils.SosLocalDataManager
import com.example.comunigo3.R
import com.bumptech.glide.Glide
import android.widget.ImageView

class FriendProfileFragment : Fragment() {

    private lateinit var tvFriendName: TextView
    private lateinit var tvFriendPhone: TextView
    private lateinit var tvFriendEmail: TextView
    private lateinit var tvTimestamp: TextView
    private lateinit var btnOpenMaps: Button
    private lateinit var btnCallPhone: Button
    private lateinit var llSosBanner: LinearLayout
    private lateinit var vHeaderBackground: View
    private lateinit var ivAvatar: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_friend_profile, container, false)

        tvFriendName = view.findViewById(R.id.tvFriendName)
        tvFriendPhone = view.findViewById(R.id.tvFriendPhone)
        tvFriendEmail = view.findViewById(R.id.tvFriendEmail)
        tvTimestamp = view.findViewById(R.id.tvTimestamp)
        btnOpenMaps = view.findViewById(R.id.btnOpenMaps)
        btnCallPhone = view.findViewById(R.id.btnCallPhone)
        llSosBanner = view.findViewById(R.id.llSosBanner)
        vHeaderBackground = view.findViewById(R.id.vHeaderBackground)
        ivAvatar = view.findViewById(R.id.ivAvatar)

        val timestamp = arguments?.getString("sos_timestamp")
        val friendName = arguments?.getString("friend_name")
        val friendPhone = arguments?.getString("friend_phone")
        val friendEmail = arguments?.getString("friend_email")
        
        var finalPhone = ""

        if (timestamp != null) {
            // Modo S.O.S
            var sosData = SosLocalDataManager(requireContext()).getAlertByTimestamp(timestamp)
            if (sosData == null) {
                val sName = arguments?.getString("sender_name")
                val sPhone = arguments?.getString("sender_phone")
                if (sName != null && sPhone != null) {
                    sosData = com.example.comunigo.data.model.SosAlert(
                        senderName = sName,
                        senderPhone = sPhone,
                        senderEmail = arguments?.getString("sender_email") ?: "",
                        latitude = arguments?.getString("lat")?.toDoubleOrNull() ?: 0.0,
                        longitude = arguments?.getString("lng")?.toDoubleOrNull() ?: 0.0,
                        timestamp = timestamp
                    )
                    // Guardar para futura referencia
                    SosLocalDataManager(requireContext()).saveSosAlert(sosData)
                } else {
                    Toast.makeText(requireContext(), "La alerta ha expirado o no existe", Toast.LENGTH_SHORT).show()
                    requireActivity().supportFragmentManager.popBackStack()
                    return view
                }
            }
            
            llSosBanner.visibility = View.VISIBLE
            btnOpenMaps.visibility = View.VISIBLE
            vHeaderBackground.setBackgroundColor(android.graphics.Color.parseColor("#D32F2F"))
            
            tvFriendName.text = sosData.senderName
            tvFriendPhone.text = sosData.senderPhone
            finalPhone = sosData.senderPhone
            
            if (!sosData.senderEmail.isNullOrEmpty()) {
                tvFriendEmail.text = sosData.senderEmail
            } else {
                tvFriendEmail.text = "No especificado"
            }
            
            tvTimestamp.text = "Hora de la alerta: ${sosData.timestamp}"
            
            btnOpenMaps.setOnClickListener {
                val geoUri = "geo:${sosData.latitude},${sosData.longitude}?q=${sosData.latitude},${sosData.longitude}(${Uri.encode("Ubicación SOS de ${sosData.senderName}")})"
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(geoUri))
                intent.setPackage("com.google.android.apps.maps")
                if (intent.resolveActivity(requireActivity().packageManager) != null) {
                    startActivity(intent)
                } else {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=${sosData.latitude},${sosData.longitude}"))
                    startActivity(browserIntent)
                }
            }
        } else {
            // Modo Perfil Normal
            llSosBanner.visibility = View.GONE
            btnOpenMaps.visibility = View.GONE
            vHeaderBackground.setBackgroundColor(android.graphics.Color.parseColor("#1976D2"))
            
            tvFriendName.text = friendName ?: "Desconocido"
            tvFriendPhone.text = friendPhone ?: "Desconocido"
            finalPhone = friendPhone ?: ""
            if (!friendEmail.isNullOrEmpty()) {
                tvFriendEmail.text = friendEmail
            }
        }

        // Acción: Llamar
        btnCallPhone.setOnClickListener {
            if (finalPhone.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$finalPhone"))
                startActivity(intent)
            } else {
                Toast.makeText(requireContext(), "No hay número de teléfono disponible", Toast.LENGTH_SHORT).show()
            }
        }

        return view
    }
}
