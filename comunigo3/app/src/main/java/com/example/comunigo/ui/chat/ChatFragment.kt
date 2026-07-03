package com.example.comunigo.ui.chat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.comunigo.data.model.ChatDto
import com.example.comunigo.ui.home.SharedActionViewModel
import com.example.comunigo3.R
import com.example.comunigo3.databinding.FragmentChatBinding
import com.example.comunigo3.databinding.ItemChatMessageBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import android.app.AlertDialog

class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ChatViewModel by viewModels()
    private val sharedActionViewModel: SharedActionViewModel by activityViewModels()
    private lateinit var adapter: ChatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter()
        binding.rvMessages.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        binding.rvMessages.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnSend.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isNotEmpty()) {
                viewModel.sendMessage(text)
                binding.etMessage.text.clear()
            }
        }
        binding.btnClearChat.setOnClickListener {
            viewModel.clearHistory()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.messages.collectLatest { list ->
                        val prevSize = adapter.currentList.size
                        adapter.submitList(list)
                        if (list.isNotEmpty()) {
                            binding.rvMessages.smoothScrollToPosition(list.size - 1)
                            // If a new message arrived and it's from the assistant, read it out loud
                            if (list.size > prevSize) {
                                val lastMsg = list.last()
                                if (lastMsg.role == "assistant") {
                                    binding.root.announceForAccessibility(lastMsg.content)
                                }
                            }
                        }
                    }
                }
                launch {
                    viewModel.isLoading.collectLatest { loading ->
                        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
                        binding.btnSend.isEnabled = !loading
                    }
                }
                launch {
                    viewModel.error.collectLatest { errorMsg ->
                        errorMsg?.let {
                            Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                            viewModel.clearError()
                        }
                    }
                }
                launch {
                    sharedActionViewModel.aiActionFlow.collectLatest { actionResponse ->
                        if (actionResponse.action == "SEND_CHAT_MESSAGE" && !actionResponse.target.isNullOrEmpty()) {
                            binding.etMessage.setText(actionResponse.target)
                            viewModel.sendMessage(actionResponse.target)
                            binding.etMessage.text.clear()
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class ChatAdapter : androidx.recyclerview.widget.ListAdapter<ChatDto, ChatAdapter.ChatVH>(
        object : androidx.recyclerview.widget.DiffUtil.ItemCallback<ChatDto>() {
            override fun areItemsTheSame(oldItem: ChatDto, newItem: ChatDto): Boolean {
                return oldItem.timestamp == newItem.timestamp && oldItem.content == newItem.content
            }
            override fun areContentsTheSame(oldItem: ChatDto, newItem: ChatDto): Boolean {
                return oldItem == newItem
            }
        }
    ) {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatVH {
            val itemBinding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ChatVH(itemBinding)
        }

        override fun onBindViewHolder(holder: ChatVH, position: Int) {
            holder.bind(getItem(position))
        }

        inner class ChatVH(private val itemBinding: ItemChatMessageBinding) : RecyclerView.ViewHolder(itemBinding.root) {
            fun bind(chat: ChatDto) {
                itemBinding.tvMessage.text = chat.content
                
                val params = itemBinding.tvMessage.layoutParams as ConstraintLayout.LayoutParams
                if (chat.role == "user") {
                    params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                    params.startToStart = ConstraintLayout.LayoutParams.UNSET
                    itemBinding.tvMessage.setBackgroundResource(R.drawable.bg_chat_bubble_sent)
                } else {
                    params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                    params.endToEnd = ConstraintLayout.LayoutParams.UNSET
                    itemBinding.tvMessage.setBackgroundResource(R.drawable.bg_chat_bubble_received)
                }
                itemBinding.tvMessage.layoutParams = params
                
                itemBinding.tvMessage.setOnLongClickListener {
                    AlertDialog.Builder(requireContext())
                        .setTitle("Eliminar mensaje")
                        .setMessage("¿Estás seguro de que quieres eliminar este mensaje?")
                        .setPositiveButton("Eliminar") { _, _ ->
                            viewModel.deleteMessage(chat)
                        }
                        .setNegativeButton("Cancelar", null)
                        .show()
                    true
                }
            }
        }
    }
}
