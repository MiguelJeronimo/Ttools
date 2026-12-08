package com.example.TibiaTools.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.TibiaTools.domain.model.GuildsData
import com.example.TibiaTools.domain.model.WorldsResponse
import com.example.TibiaTools.domain.usecase.GetGuildsInformationUseCase
import com.example.TibiaTools.domain.usecase.GetWorldsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelGuilds(
    private val getGuildsInformationUseCase: GetGuildsInformationUseCase,
    private val getWorldsUseCase: GetWorldsUseCase
) : ViewModel() {

    private val _worlds = MutableStateFlow<UIStateWords>(UIStateWords.Idle)
    val worlds = _worlds.asStateFlow()

    private val world = MutableStateFlow("")

    val guilds: StateFlow<UIStateGuilds> = world
        .filter { it.isNotBlank() }
        .flatMapLatest { selectedWorld ->
            flow {
                emit(UIStateGuilds.Loading)
                val result = runCatching { getGuildsInformationUseCase(selectedWorld) }
                if (result.isSuccess) {
                    emit(UIStateGuilds.Success(result.getOrNull()?.guilds))
                } else {
                    emit(UIStateGuilds.Error(result.exceptionOrNull() ?: Exception("Unknown error")))
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UIStateGuilds.Idle
        )

    init {
        loadWorlds()
    }

    fun setWorld(text: String) {
        world.value = text
    }

    fun onRetry(){
        world.value = world.value
    }

    private fun loadWorlds() {
        _worlds.value = UIStateWords.Loading
        viewModelScope.launch {
            runCatching { getWorldsUseCase() }
                .onSuccess { dataWords ->
                    _worlds.value = UIStateWords.Success(dataWords)
                    if (world.value.isNotEmpty()) {
                        dataWords.worlds?.regularWorlds?.firstOrNull()?.name?.let {
                            world.value = it
                        }
                    }
                }
                .onFailure { _worlds.value = UIStateWords.Error(it.message) }
        }
    }

    sealed interface UIStateWords {
        object Idle: UIStateWords
        object Loading: UIStateWords
        data class Success(val worlds: WorldsResponse? = null): UIStateWords
        data class Error(val message: String? = null) : UIStateWords
    }

    sealed interface UIStateGuilds {
        object Idle: UIStateGuilds
        object Loading: UIStateGuilds
        data class Success(val guilds: GuildsData? = null): UIStateGuilds
        data class Error(val message: Throwable) : UIStateGuilds
    }
}
