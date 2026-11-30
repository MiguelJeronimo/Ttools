package com.example.TibiaTools.domain.model

data class CreaturesResponse(
    val creatures: CreaturesData? = null,
    val information: InformationInfo? = null
)

data class CreatureInformationResponse(
    val creature: CreatureDetail? = null,
    val information: InformationInfo? = null
)

data class BoostableBossesResponse(
    val boostableBosses: BoostableBossesData? = null
)

data class CreaturesData(
    val boosted: BoostedData? = null,
    val creatureList: List<CreatureListItem> = emptyList()
) {
    val creature_list: List<CreatureListItem> get() = listOf(CreatureListItem(
        name = boosted?.name?: "",
        race = boosted?.race?: "",
        imageUrl = boosted?.imageUrl?: "",
        featured = boosted?.featured == true
    )) + creatureList
}

data class CreatureListItem(
    val name: String = "",
    val race: String = "",
    val imageUrl: String = "",
    val featured: Boolean = false
) {
    val image_url: String get() = imageUrl
}

data class CreatureDetail(
    val name: String = "",
    val race: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val behaviour: String = "",
    val hitpoints: String = "",
    val experiencePoints: String = "",
    val lootList: List<String> = emptyList(),
    val immune: List<String> = emptyList(),
    val strong: List<String> = emptyList(),
    val weakness: List<String> = emptyList(),
    val healed: List<String> = emptyList(),
    val beParalysed: Boolean = false,
    val beSummoned: Boolean = false,
    val summonedMana: Int = 0,
    val beConvinced: Boolean = false,
    val convincedMana: Int = 0,
    val seeInvisible: Boolean = false,
    val isLootable: Boolean = false,
    val featured: Boolean = false
) {
    val image_url: String get() = imageUrl
    val experience_points: String get() = experiencePoints
    val loot_list: List<String> get() = lootList
}

data class BoostableBossesData(
    val boosted: BoostedData? = null
)

data class BoostedData(
    val name: String = "",
    val race: String = "",
    val imageUrl: String = "",
    val featured: Boolean = false
) {
    val image_url: String get() = imageUrl
}
