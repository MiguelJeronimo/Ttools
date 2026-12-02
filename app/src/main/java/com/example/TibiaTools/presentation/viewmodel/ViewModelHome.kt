package com.example.TibiaTools.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.TibiaTools.domain.model.BoostableBossesData
import com.example.TibiaTools.domain.model.CreaturesData
import com.example.TibiaTools.domain.model.NewsResponse
import com.example.TibiaTools.domain.model.NewsTickerResponse
import com.example.TibiaTools.domain.model.WorldsData
import com.example.TibiaTools.domain.usecase.GetBoostableBossesUseCase
import com.example.TibiaTools.domain.usecase.GetCreaturesUseCase
import com.example.TibiaTools.domain.usecase.GetNewsLatestUseCase
import com.example.TibiaTools.domain.usecase.GetNewsTickersUseCase
import com.example.TibiaTools.domain.usecase.GetRashidLocationUseCase
import com.example.TibiaTools.domain.usecase.GetWorldsUseCase
import com.example.TibiaTools.utils.RashidLocation
import com.example.TibiaTools.utils.RashidLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ViewModelHome(
    private val getWorldsUseCase: GetWorldsUseCase,
    private val getRashidLocationUseCase: GetRashidLocationUseCase,
    private val getCreaturesUseCase: GetCreaturesUseCase,
    private val getBoostableBossesUseCase: GetBoostableBossesUseCase,
    private val getNewsLatestUseCase: GetNewsLatestUseCase,
    private val getNewsTickersUseCase: GetNewsTickersUseCase
) : ViewModel() {

    private val _worlds = MutableStateFlow<UIState<WorldsData>>(UIState.Idle)
    val worlds = _worlds.asStateFlow()

    private val _playersOnline = MutableStateFlow<UIState<WorldsData>>(UIState.Idle)
    val playersOnline = _playersOnline.asStateFlow()

    private val _rashid = MutableStateFlow<UIState<RashidLocation>>(UIState.Idle)
    val rashid = _rashid.asStateFlow()

    private val _creatureBoss = MutableStateFlow<UIState<CreaturesData>>(UIState.Idle)
    val creatureBoss = _creatureBoss.asStateFlow()

    private val _boostedBoss = MutableStateFlow<UIState<BoostableBossesData>>(UIState.Idle)
    val boostedBoss = _boostedBoss.asStateFlow()

    private val _news = MutableStateFlow<UIState<NewsResponse>>(UIState.Idle)
    val news = _news.asStateFlow()

    private val _newTicker = MutableStateFlow<UIState<NewsTickerResponse>>(UIState.Idle)
    val newTicker = _newTicker.asStateFlow()

    init {
        setWorlds()
        setPlayersOnline()
        setRashirLocation()
        setCreatureBoss()
        setBostedBoss()
        setNews()
        setNewTicker()
    }

    fun setWorlds() {
        _worlds.value = UIState.Loader
        viewModelScope.launch {
            runCatching { getWorldsUseCase() }
                .onSuccess { _worlds.value = UIState.Success(it.worlds ?: WorldsData()) }
                .onFailure { _worlds.value = UIState.Error(it) }
        }
    }

    fun setPlayersOnline() {
        _playersOnline.value = UIState.Loader
        viewModelScope.launch {
            runCatching { getWorldsUseCase() }
                .onSuccess { _playersOnline.value = UIState.Success(it.worlds ?: WorldsData()) }
                .onFailure { _playersOnline.value = UIState.Error(it) }
        }
    }

    fun setRashirLocation() {
        _rashid.value = UIState.Loader
        viewModelScope.launch {
            val localRashid = RashidLocator.getCurrentRashidLocation()
            runCatching { getRashidLocationUseCase() }
                .onSuccess { 
                    val city = if (it.isNullOrBlank()) localRashid.city else it
                    _rashid.value = UIState.Success(localRashid.copy(city = city))
                }
                .onFailure { 
                    _rashid.value = UIState.Success(localRashid)
                }
        }
    }

    fun setCreatureBoss() {
        _creatureBoss.value = UIState.Loader
        viewModelScope.launch {
            runCatching { getCreaturesUseCase() }
                .onSuccess { _creatureBoss.value = UIState.Success(it.creatures ?: CreaturesData()) }
                .onFailure { _creatureBoss.value = UIState.Error(it) }
        }
    }

    fun setBostedBoss() {
        _boostedBoss.value = UIState.Loader
        viewModelScope.launch {
            runCatching { getBoostableBossesUseCase() }
                .onSuccess { _boostedBoss.value = UIState.Success(it.boostableBosses ?: BoostableBossesData()) }
                .onFailure { _boostedBoss.value = UIState.Error(it) }
        }
    }

    fun setNews() {
        _news.value = UIState.Loader
        viewModelScope.launch {
            runCatching { getNewsLatestUseCase() }
                .onSuccess { _news.value = UIState.Success(it) }
                .onFailure { _news.value = UIState.Error(it) }
        }
    }

    fun setNewTicker() {
        _newTicker.value = UIState.Loader
        viewModelScope.launch {
            runCatching { getNewsTickersUseCase() }
                .onSuccess { _newTicker.value = UIState.Success(it) }
                .onFailure { _newTicker.value = UIState.Error(it) }
        }
    }

    sealed interface UIState<out T> {
        object Idle : UIState<Nothing>
        object Loader : UIState<Nothing>
        data class Success<T>(val data: T) : UIState<T>
        data class Error(val e: Throwable) : UIState<Nothing>
    }
}
