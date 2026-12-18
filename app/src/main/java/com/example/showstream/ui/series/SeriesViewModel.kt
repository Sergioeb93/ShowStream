package com.example.showstream.ui.series

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import coil3.compose.AsyncImagePainter
import com.example.showstream.data.ShowRepository
import com.example.showstream.data.local.AppDatabase
import com.example.showstream.data.local.SessionManager
import com.example.showstream.data.local.ShowEntity
import com.example.showstream.data.remote.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SeriesUiState(
    val shows: List<ShowEntity> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)

class SeriesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ShowRepository(
        ApiClient.tvMazeApi,
        AppDatabase.getInstance(application)
    )

    private val session = SessionManager(application)

    private val isLoading = MutableStateFlow(true)
    private val hasError = MutableStateFlow(false)
    private var refreshing = false

    val uiState: StateFlow<SeriesUiState> =
        combine(repository.shows, isLoading, hasError) { shows, loading, error ->
            SeriesUiState(shows, loading, error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SeriesUiState())

    init {
        refresh()
    }

    fun refresh() {
        if (refreshing) return
        refreshing = true
        viewModelScope.launch {
            isLoading.value = true
            hasError.value = false
            val ok = repository.refresh()
            hasError.value = !ok
            isLoading.value = false
            refreshing = false
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.clearLocalData()
            session.clear()
            onDone()
        }
    }
}