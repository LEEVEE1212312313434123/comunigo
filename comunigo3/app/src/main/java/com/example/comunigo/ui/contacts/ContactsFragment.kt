package com.example.comunigo.ui.contacts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import android.widget.EditText
import android.widget.CheckBox
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.comunigo3.R
import com.example.comunigo.ui.scanner.ScannerActivity
import android.content.Intent
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.comunigo.data.model.FriendResponse
import com.example.comunigo.ui.home.SharedActionViewModel
import kotlinx.coroutines.launch

class ContactsFragment : Fragment() {

    private val viewModel: ContactsViewModel by viewModels()
    private val sharedActionViewModel: SharedActionViewModel by activityViewModels()
    private lateinit var rvContacts: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var adapter: ContactAdapter
    private var allContacts: List<FriendResponse> = emptyList()

    private lateinit var etSearchContact: EditText
    private lateinit var cbFilterFav: CheckBox
    private lateinit var cbFilterSos: CheckBox

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_contacts, container, false)
        rvContacts = view.findViewById(R.id.rvContacts)
        progressBar = view.findViewById(R.id.progressBar)
        
        val fabAddContact = view.findViewById<FloatingActionButton>(R.id.fabAddContact)
        fabAddContact.setOnClickListener {
            val intent = Intent(requireContext(), ScannerActivity::class.java)
            startActivity(intent)
        }
        
        etSearchContact = view.findViewById(R.id.etSearchContact)
        cbFilterFav = view.findViewById(R.id.cbFilterFav)
        cbFilterSos = view.findViewById(R.id.cbFilterSos)
        
        setupFilters()
        setupRecyclerView()
        observeViewModel()
        
        return view
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchContacts(requireContext())
    }

    private fun setupRecyclerView() {
        adapter = ContactAdapter(
            emptyList(),
            onStatusChanged = { contactId, isFav, isSos ->
                viewModel.updateContactStatus(requireContext(), contactId, isFav, isSos)
            },
            onDeleteClicked = { contactId ->
                viewModel.deleteContact(requireContext(), contactId)
            },
            onViewClicked = { contact ->
                val fragment = FriendProfileFragment().apply {
                    arguments = Bundle().apply {
                        putString("friend_name", contact.aliasName.ifEmpty { "Amigo" })
                        putString("friend_phone", contact.phone)
                        putString("friend_email", contact.email)
                    }
                }
                requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        )
        rvContacts.layoutManager = LinearLayoutManager(requireContext())
        rvContacts.adapter = adapter
    }

    private fun setupFilters() {
        etSearchContact.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterContacts()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        cbFilterFav.setOnCheckedChangeListener { _, _ -> filterContacts() }
        cbFilterSos.setOnCheckedChangeListener { _, _ -> filterContacts() }
    }

    private fun filterContacts() {
        val query = etSearchContact.text.toString().trim().lowercase()
        val onlyFavs = cbFilterFav.isChecked
        val onlySos = cbFilterSos.isChecked

        val filteredList = allContacts.filter { contact ->
            val matchesName = contact.aliasName.lowercase().contains(query)
            val matchesFav = if (onlyFavs) contact.isFavorite else true
            val matchesSos = if (onlySos) contact.isSosContact else true

            matchesName && matchesFav && matchesSos
        }

        adapter.updateData(filteredList)
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    when (state) {
                        is ContactsState.Loading -> {
                            progressBar.visibility = View.VISIBLE
                        }
                        is ContactsState.Success -> {
                            progressBar.visibility = View.GONE
                            allContacts = state.contacts
                            filterContacts()
                        }
                        is ContactsState.Error -> {
                            progressBar.visibility = View.GONE
                            Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                
                sharedActionViewModel.aiActionFlow.collect { actionResponse ->
                    when (actionResponse.action) {
                        "SEARCH_CONTACT" -> {
                            if (!actionResponse.target.isNullOrEmpty()) {
                                etSearchContact.setText(actionResponse.target)
                            }
                        }
                        "MANAGE_CONTACT" -> {
                            val targetName = actionResponse.target?.lowercase() ?: return@collect
                            val subAction = actionResponse.subAction
                            val contact = allContacts.find { it.aliasName.lowercase().contains(targetName) }
                            
                            if (contact != null) {
                                when (subAction) {
                                    "toggle_fav" -> viewModel.updateContactStatus(requireContext(), contact.id, !contact.isFavorite, contact.isSosContact)
                                    "toggle_sos" -> viewModel.updateContactStatus(requireContext(), contact.id, contact.isFavorite, !contact.isSosContact)
                                    "delete" -> viewModel.deleteContact(requireContext(), contact.id)
                                    "view" -> {
                                        val fragment = FriendProfileFragment().apply {
                                            arguments = Bundle().apply {
                                                putString("friend_name", contact.aliasName.ifEmpty { "Amigo" })
                                                putString("friend_phone", contact.phone)
                                                putString("friend_email", contact.email)
                                            }
                                        }
                                        requireActivity().supportFragmentManager.beginTransaction()
                                            .replace(R.id.fragment_container, fragment)
                                            .addToBackStack(null)
                                            .commit()
                                    }
                                }
                            } else {
                                Toast.makeText(requireContext(), "No se encontró a $targetName", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }
    }
}
