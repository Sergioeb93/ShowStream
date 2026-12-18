package com.example.showstream.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.showstream.data.ShowRepository
import com.example.showstream.data.local.AppDatabase
import com.example.showstream.data.local.ShowEntity
import com.example.showstream.data.remote.ApiClient
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class DetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {

    //Navigation guarda los argunmentos de la ruta aqui
    private val showId: Int = checkNotNull(savedStateHandle.get<Int>("showId"))

    private val repository = ShowRepository(
        ApiClient.tvMazeApi,
        AppDatabase.getInstance(application)
    )

    val show: StateFlow<ShowEntity?> = repository.observeShow(showId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}