package com.example.TibiaTools.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.TibiaTools.domain.model.GuildDetail
import com.example.TibiaTools.domain.usecase.GetGuildsInformationNameUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class ViewModelGuildInformation(
    private val getGuildsInformationNameUseCase: GetGuildsInformationNameUseCase
) : ViewModel() {
    private val _guild = MutableStateFlow<UIStateGuild>(UIStateGuild.Idle)
    val guild = _guild

    fun setGuild(guildName: String) {
        viewModelScope.launch {
            _guild.value = UIStateGuild.Loading
            runCatching { getGuildsInformationNameUseCase(guildName) }
                .onSuccess { _guild.value = UIStateGuild.Success(it.guild) }
                .onFailure { _guild.value = UIStateGuild.Error(it) }
        }
    }

    sealed interface UIStateGuild {
        object Idle: UIStateGuild
        object Loading: UIStateGuild
        data class Success(val guilds: GuildDetail? = null): UIStateGuild
        data class Error(val message: Throwable) : UIStateGuild
    }
}
