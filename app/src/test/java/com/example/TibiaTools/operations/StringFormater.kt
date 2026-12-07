package com.example.TibiaTools.operations

import com.example.TibiaTools.utils.ex.toShortMoneyFormater
import junit.framework.TestCase.assertEquals
import org.junit.Test

class StringFormater {
    @Test
    fun `Parsing amount string for KK's in Tibia`(){
        val money = "12000000".toShortMoneyFormater()
        val result = "12kk(s)"
        println(money)
        assertEquals(result,money)
    }

    @Test
    fun `Parsing amount string for K's in Tibia`(){
        val money = "2000".toShortMoneyFormater()
        val result = "2k"
        println(money)
        assertEquals(result,money)
    }
}