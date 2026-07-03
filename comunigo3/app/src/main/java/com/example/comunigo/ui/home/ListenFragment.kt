package com.example.comunigo.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.api.ChatActionRequest
import com.example.comunigo3.R
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ListenFragment : Fragment() {

    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var tvListenStatus: TextView
    private lateinit var tvTranscribedText: TextView
    private lateinit var fabBigMic: FloatingActionButton
    private lateinit var pbProcessing: ProgressBar
    
    private val sharedActionViewModel: SharedActionViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_listen, container, false)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        tvListenStatus = view.findViewById(R.id.tvListenStatus)
        tvTranscribedText = view.findViewById(R.id.tvTranscribedText)
        fabBigMic = view.findViewById(R.id.fabBigMic)
        pbProcessing = view.findViewById(R.id.pbProcessing)
        
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        } else {
            setupSpeechRecognizer()
        }

        fabBigMic.setOnTouchListener { _, event ->
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(context, "Permiso de micrófono requerido", Toast.LENGTH_SHORT).show()
                return@setOnTouchListener false
            }

            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startListening()
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopListening()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupSpeechRecognizer() {
        if (SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext())
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {}
                
                override fun onError(error: Int) {
                    val errorMsg = when(error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "No te entendí, intenta de nuevo"
                        SpeechRecognizer.ERROR_NETWORK -> "Error de red"
                        else -> "Error al escuchar"
                    }
                    tvListenStatus.text = errorMsg
                    fabBigMic.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#1976D2")) // Regresar a azul
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        val text = matches[0]
                        tvTranscribedText.text = text
                        processTextWithAi(text)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        } else {
            Toast.makeText(context, "Reconocimiento de voz no disponible", Toast.LENGTH_LONG).show()
        }
    }

    private fun startListening() {
        tvListenStatus.text = "Escuchando..."
        tvTranscribedText.text = ""
        fabBigMic.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#4CAF50")) // Verde
        
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
        }
        speechRecognizer?.startListening(intent)
    }

    private fun stopListening() {
        tvListenStatus.text = "Procesando..."
        fabBigMic.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#1976D2")) // Regresa a azul
        speechRecognizer?.stopListening()
    }

    private fun processTextWithAi(text: String) {
        pbProcessing.visibility = View.VISIBLE
        tvListenStatus.text = "Analizando intención..."
        
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val api = ApiClient.getClient(requireContext()).create(ApiService::class.java)
                val response = api.processAiAction(ChatActionRequest(text))
                
                withContext(Dispatchers.Main) {
                    pbProcessing.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        tvListenStatus.text = "Acción enviada"
                        val actionResponse = response.body()!!
                        // Llamar directamente a la actividad principal para que maneje la navegación
                        if (activity is HomeActivity) {
                            (activity as HomeActivity).handleAiAction(actionResponse)
                        }
                    } else {
                        tvListenStatus.text = "Error del servidor"
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    pbProcessing.visibility = View.GONE
                    tvListenStatus.text = "Error de conexión"
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
    }
}
