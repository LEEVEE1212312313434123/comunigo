package com.example.comunigo.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.comunigo.ui.communication.CommunicationActivity
import com.example.comunigo.ui.maps.MapsActivity
import com.example.comunigo.ui.payments.PaymentsActivity
import com.example.comunigo.ui.scanner.ScannerActivity
import com.example.comunigo3.R

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.cardMaps).setOnClickListener {
            startActivity(Intent(requireContext(), MapsActivity::class.java))
        }

        view.findViewById<View>(R.id.cardScanner).setOnClickListener {
            startActivity(Intent(requireContext(), ScannerActivity::class.java))
        }

        view.findViewById<View>(R.id.cardCommunication).setOnClickListener {
            startActivity(Intent(requireContext(), CommunicationActivity::class.java))
        }

        view.findViewById<View>(R.id.cardPayments).setOnClickListener {
            startActivity(Intent(requireContext(), PaymentsActivity::class.java))
        }
    }
}
