package com.example.TibiaTools.utils.ex

fun String?.toSpaceReplace(): String {
    val replace = this?.replace(" ", "") ?: ""
    return replace.lowercase()
}

fun String.toShortMoneyFormater(): String {
    val digit = this
    val cipher = digit.length
    return if (digit.all { it.isDigit() } && digit.toInt() > 0){
        when{
            cipher > 6-> "${digit.toInt()/1000000}kk(s)"
            cipher in 4..6-> { "${digit.toInt()/1000}k" }
            else-> digit
        }
    } else {
        digit
    }
}