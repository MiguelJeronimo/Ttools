package com.example.TibiaTools.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.TibiaTools.domain.model.WorldsData
import com.example.TibiaTools.domain.usecase.GetWorldsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ViewModelWorlds(
    private val getWorldsUseCase: GetWorldsUseCase
) : ViewModel() {

    sealed interface UIWorldsState {
        object Idle : UIWorldsState
        object Loading : UIWorldsState
        data class Success(val worldsData: WorldsData) : UIWorldsState
        data class Error(val throwable: Throwable) : UIWorldsState
    }

    private val _worldsState = MutableStateFlow<UIWorldsState>(UIWorldsState.Idle)
    val worldsState = _worldsState.asStateFlow()

    init {
        loadWorlds()
    }

    fun loadWorlds() {
        _worldsState.value = UIWorldsState.Loading
        viewModelScope.launch {
            runCatching { getWorldsUseCase() }
                .onSuccess {
                    _worldsState.value = UIWorldsState.Success(it.worlds ?: WorldsData())
                }
                .onFailure {
                    _worldsState.value = UIWorldsState.Error(it)
                }
        }
    }
}
