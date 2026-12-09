package com.example.TibiaTools.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.TibiaTools.domain.model.HouseDetail
import com.example.TibiaTools.domain.usecase.GetHouseInformationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ViewModelHouseInformation(
    private val getHouseInformationUseCase: GetHouseInformationUseCase
) : ViewModel() {
    private val _house = MutableStateFlow<UIStateHouse>(UIStateHouse.Idle)
    val house = _house.asStateFlow()

    fun setHouse(world: String, idHouse: String) {
        _house.value = UIStateHouse.Loading
        viewModelScope.launch {
            runCatching { getHouseInformationUseCase(world, idHouse) }
                .onSuccess { _house.value = UIStateHouse.Success(it.house) }
                .onFailure { _house.value = UIStateHouse.Error(it) }
        }
    }

    sealed interface UIStateHouse {
        object Idle: UIStateHouse
        object Loading: UIStateHouse
        data class Success(val house: HouseDetail?): UIStateHouse
        data class Error(val error: Throwable): UIStateHouse
    }
}
