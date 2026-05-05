package com.emotionaldiary.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emotionaldiary.data.local.DiaryEntity
import com.emotionaldiary.data.repository.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val entry: DiaryEntity? = null,
    val isLoading: Boolean = true,
    val isRefreshingSocial: Boolean = false,
    val error: String? = null,
)

class DetailViewModel(
    private val repository: DiaryRepository,
    private val entryId: String,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            val e = repository.getEntry(entryId)
            _state.update {
                it.copy(entry = e, isLoading = false, error = if (e == null) "일기를 찾을 수 없습니다." else null)
            }
        }
    }

    fun refreshSocialCopy() {
        viewModelScope.launch {
            _state.update { it.copy(isRefreshingSocial = true, error = null) }
            val result = repository.refreshSocialCopy(entryId)
            result.fold(
                onSuccess = { updated ->
                    _state.update { it.copy(entry = updated, isRefreshingSocial = false) }
                },
                onFailure = { e ->
                    _state.update {
                        it.copy(isRefreshingSocial = false, error = e.message ?: "생성 실패")
                    }
                },
            )
        }
    }
}
