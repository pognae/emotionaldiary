package com.emotionaldiary.ui.compose

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emotionaldiary.data.repository.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ComposeUiState(
    val userText: String = "",
    val selectedImage: Uri? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val savedEntryId: String? = null,
)

class ComposeEntryViewModel(
    private val repository: DiaryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(ComposeUiState())
    val state: StateFlow<ComposeUiState> = _state.asStateFlow()

    fun onTextChange(value: String) {
        _state.update { it.copy(userText = value, errorMessage = null) }
    }

    fun onImageSelected(uri: Uri?) {
        _state.update { it.copy(selectedImage = uri) }
    }

    fun appendVoiceText(spoken: String) {
        _state.update { prev ->
            val base = prev.userText.trim()
            val next = if (base.isEmpty()) spoken else "$base $spoken"
            prev.copy(userText = next.trim())
        }
    }

    fun save(onSaved: (String) -> Unit) {
        val text = _state.value.userText.trim()
        if (text.isEmpty() && _state.value.selectedImage == null) {
            _state.update { it.copy(errorMessage = "글을 적거나 사진·음성 중 하나를 남겨주세요.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, errorMessage = null) }
            val result = repository.saveDiary(
                userText = text.ifBlank { "오늘의 사진" },
                imageUri = _state.value.selectedImage,
            )
            result.fold(
                onSuccess = { id ->
                    _state.update { it.copy(isSaving = false, savedEntryId = id) }
                    onSaved(id)
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = e.message ?: "저장에 실패했습니다.",
                        )
                    }
                },
            )
        }
    }

    fun consumeSaved() {
        _state.update { it.copy(savedEntryId = null) }
    }
}
