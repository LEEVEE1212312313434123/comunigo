package com.example.comunigo.ui.communication

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.comunigo3.databinding.ActivityCommunicationBinding
import kotlinx.coroutines.launch
import java.util.Locale

class CommunicationActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityCommunicationBinding
    private val viewModel: CommunicationViewModel by viewModels()
    private lateinit var adapter: PhraseAdapter
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCommunicationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        tts = TextToSpeech(this, this)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
        
        viewModel.loadPhrases()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            // We set the default to Spanish if not loaded yet
            setTtsLanguage(viewModel.language.value)
        } else {
            Toast.makeText(this, "Error inicializando Text-To-Speech", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setTtsLanguage(langCode: String) {
        if (tts != null) {
            val locale = if (langCode.equals("en", ignoreCase = true)) {
                Locale.US
            } else {
                Locale("es", "ES")
            }
            val result = tts!!.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "El idioma para TTS no está soportado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = PhraseAdapter(
            onPlayClicked = { phrase ->
                speakText(phrase.metadata.text)
            },
            onFavoriteClicked = { phrase ->
                viewModel.toggleFavorite(phrase)
            },
            onDeleteClicked = { phrase ->
                viewModel.deletePhrase(phrase)
            },
            onItemsReordered = { newList ->
                viewModel.updatePositions(newList)
            }
        )
        binding.rvPhrases.layoutManager = LinearLayoutManager(this)
        binding.rvPhrases.adapter = adapter

        // Setup Drag and Drop
        val callback = ItemMoveCallback(adapter)
        val touchHelper = ItemTouchHelper(callback)
        touchHelper.attachToRecyclerView(binding.rvPhrases)
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.btnSavePhrase.setOnClickListener {
            val text = binding.etPhraseInput.text.toString().trim()
            if (text.isNotEmpty()) {
                viewModel.savePhrase(text)
                binding.etPhraseInput.text.clear()
            }
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.search(query ?: "")
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.search(newText ?: "")
                return true
            }
        })
        
        binding.tbFilterFavs.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setFavOnly(isChecked)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.state.collect { state ->
                        when (state) {
                            is CommunicationState.Loaded -> {
                                adapter.submitList(state.phrases)
                            }
                            is CommunicationState.Error -> {
                                Toast.makeText(this@CommunicationActivity, state.message, Toast.LENGTH_SHORT).show()
                            }
                            else -> {}
                        }
                    }
                }
                
                launch {
                    viewModel.language.collect { langCode ->
                        setTtsLanguage(langCode)
                    }
                }
            }
        }
    }

    private fun speakText(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onDestroy() {
        if (tts != null) {
            tts!!.stop()
            tts!!.shutdown()
        }
        super.onDestroy()
    }
}
