package com.example.TibiaTools.presentation.routes

import android.os.Parcelable
import androidx.navigation3.runtime.NavKey
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

sealed interface AppRoute : NavKey {
    val showBottomBar: Boolean
}

sealed class HomeRoutes: AppRoute, Parcelable {
    @Serializable
    @Parcelize
    data class Home(override val showBottomBar: Boolean = true): HomeRoutes()
    @Serializable
    @Parcelize
    data class Tools(val selectedToolId: Int = 1, override val showBottomBar: Boolean = true) : HomeRoutes()
    @Serializable
    @Parcelize
    data class Players(val characterName: String? = null,override val showBottomBar: Boolean = true) : HomeRoutes()
    @Serializable
    @Parcelize
    data class Ranks(override val showBottomBar: Boolean = true) : HomeRoutes()
    @Serializable
    @Parcelize
    data class Library(val selectedTab: String = "CREATURES", override val showBottomBar: Boolean = true) : HomeRoutes()
    @Serializable
    @Parcelize
    data class SpellProfile(val spellId: String, override val showBottomBar: Boolean = false): HomeRoutes()
    @Serializable
    @Parcelize
    data class CreatureProfile(val name: String, override val showBottomBar: Boolean = false): HomeRoutes()
    @Serializable
    @Parcelize
    data class Guilds(override val showBottomBar: Boolean): HomeRoutes()
    @Serializable
    @Parcelize
    data class Guild(val guildName:String,override val showBottomBar: Boolean): HomeRoutes()
    @Serializable
    @Parcelize
    data class Houses(override val showBottomBar: Boolean): HomeRoutes()
    @Serializable
    @Parcelize
    data class HouseProfile(val world: String, val houseId: Int, override val showBottomBar: Boolean): HomeRoutes()
    @Serializable
    @Parcelize
    data class About(override val showBottomBar: Boolean = false): HomeRoutes()
    @Serializable
    @Parcelize
    data class TibiaMaps(override val showBottomBar: Boolean = false): HomeRoutes()
    @Serializable
    @Parcelize
    data class Worlds(override val showBottomBar: Boolean = false): HomeRoutes()
}
