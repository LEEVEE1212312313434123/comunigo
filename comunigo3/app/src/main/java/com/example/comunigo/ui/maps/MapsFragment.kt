package com.example.comunigo.ui.maps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class MapsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val tv = android.widget.TextView(requireContext())
        tv.text = "Maps Fragment"
        tv.gravity = android.view.Gravity.CENTER
        return tv
    }
}
