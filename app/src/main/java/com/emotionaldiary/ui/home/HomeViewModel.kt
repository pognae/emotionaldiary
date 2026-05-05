package com.emotionaldiary.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emotionaldiary.data.local.DiaryEntity
import com.emotionaldiary.data.repository.DiaryRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    repository: DiaryRepository,
) : ViewModel() {

    val entries: StateFlow<List<DiaryEntity>> =
        repository.observeEntries()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
