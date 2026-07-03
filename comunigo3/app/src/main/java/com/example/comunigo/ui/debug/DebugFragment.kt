package com.example.comunigo.ui.debug

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.fragment.app.Fragment
import com.example.comunigo.utils.AppLogger
import com.example.comunigo3.R

class DebugFragment : Fragment() {

    private lateinit var tvLogs: TextView
    private lateinit var btnRefreshLogs: Button
    private lateinit var btnCopyLogs: Button
    private lateinit var btnClearLogs: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_debug, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvLogs = view.findViewById(R.id.tvLogs)
        btnRefreshLogs = view.findViewById(R.id.btnRefreshLogs)
        btnCopyLogs = view.findViewById(R.id.btnCopyLogs)
        btnClearLogs = view.findViewById(R.id.btnClearLogs)

        refreshLogs()

        btnRefreshLogs.setOnClickListener {
            refreshLogs()
        }

        btnCopyLogs.setOnClickListener {
            val logsText = tvLogs.text.toString()
            if (logsText.isNotEmpty() && logsText != "No hay logs.") {
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("App Logs", logsText)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(requireContext(), "Logs copiados al portapapeles", Toast.LENGTH_SHORT).show()
            }
        }

        btnClearLogs.setOnClickListener {
            AppLogger.clear()
            refreshLogs()
        }
    }

    private fun refreshLogs() {
        val logs = AppLogger.getLogs()
        tvLogs.text = if (logs.isNotEmpty()) logs else "No hay logs."
    }
}
