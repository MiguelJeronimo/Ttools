package com.example.TibiaTools.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.TibiaTools.domain.model.CreatureDetail
import com.example.TibiaTools.domain.usecase.GetCreatureInformationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ViewModelCreature(
    private val getCreatureInformationUseCase: GetCreatureInformationUseCase
) : ViewModel() {
    val _creature = MutableStateFlow<UIState>(UIState.Idle)
    val creature = _creature.asStateFlow()

    fun setCreature(creatureRace: String) {
        _creature.value = UIState.Loader
        viewModelScope.launch {
            runCatching { getCreatureInformationUseCase(creatureRace) }
                .onSuccess { _creature.value = UIState.Success(data = it.creature) }
                .onFailure { _creature.value = UIState.Error(e = it) }
        }
    }


    sealed interface UIState {
        object Idle: UIState
        object Loader: UIState
        data class Success(val data: CreatureDetail?): UIState
        data class Error(val e: Throwable): UIState
    }
}
