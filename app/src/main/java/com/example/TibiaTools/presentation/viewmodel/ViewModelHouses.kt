package com.example.TibiaTools.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.example.TibiaTools.domain.model.HousesData
import com.example.TibiaTools.domain.usecase.GetHousesInformationUseCase
import com.example.TibiaTools.domain.usecase.GetWorldsUseCase
import com.example.TibiaTools.presentation.viewmodel.ViewModelGuilds.UIStateGuilds
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ViewModelHouses(
    private val getHousesInformationUseCase: GetHousesInformationUseCase,
    private val getWorldsUseCase: GetWorldsUseCase
) : ViewModel() {
    private val _worlds = MutableStateFlow<UIWorlds>(UIWorlds.Idle)
    val worlds = _worlds.asStateFlow()
    private val _town = MutableStateFlow("")
    private val _world = MutableStateFlow("")

    val houses: StateFlow<UIHouses> = combine(_world, _town) { world, town ->
        Pair(world, town)
    }.flatMapLatest { (world, town) ->
        flow {
            if (world.isNotEmpty() && town.isNotEmpty()) {
                emit(UIHouses.Loading)
                runCatching { getHousesInformationUseCase(world, town) }
                    .onSuccess { housesData ->
                        emit(UIHouses.Success(housesData.houses))
                    }
                    .onFailure { error ->
                        emit(UIHouses.Error(error.message ?: "Error desconocido"))
                    }
            } else {
                emit(UIHouses.Idle)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, UIHouses.Idle)

    init {
        loadWorlds()
    }

    private fun loadWorlds() {
        _worlds.value = UIWorlds.Loading
        viewModelScope.launch {
            runCatching { getWorldsUseCase() }
                .onSuccess { dataWords ->
                    val arrayWorlds = arrayListOf("Seleccione")
                    dataWords.worlds?.regularWorlds?.forEach { world ->
                        world.name.let { arrayWorlds.add(it) }
                    }
                    _worlds.value = UIWorlds.Success(arrayWorlds)
                }
                .onFailure { _worlds.value = UIWorlds.Error(it) }
        }
    }

    fun setHouses(world: String, town: String) {
        _world.value = world
        _town.value = town
//        viewModelScope.launch {
//            runCatching { getHousesInformationUseCase(world, town) }
//                .onSuccess { _houses.value = it.houses }
//                .onFailure { _houses.value = null }
//        }
    }

    sealed interface UIWorlds {
        object Idle: UIWorlds
        object Loading: UIWorlds
        data class Success(val worlds: ArrayList<String>): UIWorlds
        data class Error(val error: Throwable): UIWorlds
    }

    sealed interface UIHouses {
        object Idle: UIHouses
        object Loading: UIHouses
        data class Success(val houses: HousesData?): UIHouses
        data class Error(val error: String): UIHouses
    }
}
