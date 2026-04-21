package com.example.love.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.love.data.model.ChatMessage
import com.example.love.data.repository.AuthRepository
import com.example.love.data.repository.ChatRepository
import com.example.love.data.repository.CoupleRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val authRepository: AuthRepository = AuthRepository(),
    private val coupleRepository: CoupleRepository = CoupleRepository(),
    private val chatRepository: ChatRepository = ChatRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState(isLoading = true))
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var messagesJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        messagesJob?.cancel()
        viewModelScope.launch {
            _uiState.value = ChatUiState(isLoading = true)

            val user = authRepository.currentUser
            if (user == null) {
                _uiState.value = ChatUiState(
                    isLoading = false,
                    errorMessage = "Вы не авторизованы.",
                    currentUserId = null
                )
                return@launch
            }

            val couple = coupleRepository.getCoupleByUserId(user.uid).getOrNull()
            if (couple == null) {
                _uiState.value = ChatUiState(
                    isLoading = false,
                    currentUserId = user.uid,
                    coupleId = null,
                    hasPartner = false,
                    errorMessage = "Пара ещё не создана. Пригласите партнёра по коду."
                )
                return@launch
            }

            val hasPartner = couple.partner2Id != null

            _uiState.value = ChatUiState(
                isLoading = true,
                currentUserId = user.uid,
                coupleId = couple.id,
                hasPartner = hasPartner
            )

            messagesJob = viewModelScope.launch {
                chatRepository.messagesFlow(couple.id).collect { messages ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        messages = messages,
                        errorMessage = null
                    )
                }
            }
        }
    }

    fun sendMessage(text: String) {
        val state = _uiState.value
        val userId = state.currentUserId
        val coupleId = state.coupleId

        if (text.isBlank() || userId.isNullOrBlank() || coupleId.isNullOrBlank()) return

        viewModelScope.launch {
            chatRepository.sendMessage(
                ChatMessage(
                    coupleId = coupleId,
                    senderId = userId,
                    text = text.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }
}

data class ChatUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val currentUserId: String? = null,
    val coupleId: String? = null,
    val hasPartner: Boolean = false,
    val messages: List<ChatMessage> = emptyList()
)

