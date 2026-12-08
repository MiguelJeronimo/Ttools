package com.example.TibiaTools.utils

import java.util.Calendar
import java.util.TimeZone

data class RashidLocation(
    val city: String,
    val tavern: String,
    val imageUrl: String = "https://static.wikia.nocookie.net/tibia/images/f/f5/Rashid.gif/revision/latest?cb=20101109180920&path-prefix=es"
)

object RashidLocator {
    fun getCurrentRashidLocation(): RashidLocation {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("Europe/Berlin"))
        val hour = calendar.get(Calendar.HOUR_OF_DAY)

        if (hour < 10) {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)

        return when (dayOfWeek) {
            Calendar.MONDAY -> RashidLocation("Svargrond", "Dankwart's Tavern (south of the temple)")
            Calendar.TUESDAY -> RashidLocation("Liberty Bay", "Lyonel's Tavern (west of the depot)")
            Calendar.WEDNESDAY -> RashidLocation("Port Hope", "Clyde's Tavern (west of the depot)")
            Calendar.THURSDAY -> RashidLocation("Ankrahmun", "Arito's Tavern (above the post office)")
            Calendar.FRIDAY -> RashidLocation("Darashia", "Miraia's Tavern (south of the guildhalls)")
            Calendar.SATURDAY -> RashidLocation("Edron", "Mirabell's Tavern (above the depot)")
            Calendar.SUNDAY -> RashidLocation("Carlin", "Carlin Depot (one floor up)")
            else -> RashidLocation("Carlin", "Carlin Depot (one floor up)")
        }
    }
}
