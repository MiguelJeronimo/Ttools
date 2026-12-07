package com.example.TibiaTools.utils.ex

import androidx.core.text.isDigitsOnly

fun String?.toSpaceReplace(): String {
    val replace = this?.replace(" ", "") ?: ""
    return replace.lowercase()
}

fun String.toShortMoneyFormater(): String {
    val digit = this
    val cipher = digit.length
    return if (digit.all { it.isDigit() }){
        if (cipher >= 6){
            "${digit.toInt()/1000000}kk(s)"
        } else {
            "${digit.toInt()/1000}k"
        }
    } else {
        digit
    }
}