package com.example.comunigo.ui.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import com.example.comunigo.data.api.ChatActionResponse

class SharedActionViewModel : ViewModel() {
    private val _aiActionChannel = Channel<ChatActionResponse>(Channel.BUFFERED)
    val aiActionFlow = _aiActionChannel.receiveAsFlow()

    suspend fun emitAction(action: ChatActionResponse) {
        _aiActionChannel.send(action)
    }
}
