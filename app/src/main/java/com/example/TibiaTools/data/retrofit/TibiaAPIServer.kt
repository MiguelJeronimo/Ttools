package com.example.TibiaTools.data.retrofit

import com.example.TibiaTools.data.dto.*
import retrofit2.http.GET
import retrofit2.http.Path

interface TibiaAPIServer {
    @GET("/v5/character/{name}")
    suspend fun getPersonajes(@Path("name") name: String): CharacterInformationDto

    @GET("/v5/worlds")
    suspend fun getWorlds(): WorldsResponseDto

    @GET("/v5/creatures")
    suspend fun getCreature(): CreaturesResponseDto

    @GET("/v5/boostablebosses")
    suspend fun getBoostableBosses(): BoostableBossesResponseDto

    @GET("/v5/creature/{race}")
    suspend fun getCriatureInformation(@Path("race") race: String): CreatureInformationResponseDto

    @GET("/v5/guilds/{world}")
    suspend fun getGuildsInformation(@Path("world") world: String): GuildsResponseDto

    @GET("/v5/guild/{name}")
    suspend fun getGuildsInformationName(@Path("name") name: String): GuildNameResponseDto

    @GET("/v5/spells")
    suspend fun getSpells(): SpellsResponseDto

    @GET("/v5/spell/{spell}")
    suspend fun getSpellInformation(@Path("spell") spell: String): SpellInformationResponseDto

    @GET("https://api.tibialabs.com/v2/rashid")
    suspend fun getRashidLocalitation(): String

    @GET("/v5/news/latest")
    suspend fun getNewsLatest(): NewsResponseDto

    @GET("/v5/news/newsticker")
    suspend fun getNewsTickers(): NewsTickerResponseDto

    @GET("/v5/highscores/{world}/{category}/{vocation}/{page}")
    suspend fun getHighScoreInformation(
        @Path("world") world: String,
        @Path("category") category: String,
        @Path("vocation") vocation: String,
        @Path("page") page: Int = 1
    ): HighScoresResponseDto

    @GET("/v5/houses/{world}/{town}")
    suspend fun getHousesInformation(
        @Path("world") world: String,
        @Path("town") town: String
    ): HousesResponseDto

    @GET("/v5/house/{world}/{house_id}")
    suspend fun getHouseInformation(
        @Path("world") world: String,
        @Path("house_id") houseId: String
    ): HouseInformationResponseDto
}
