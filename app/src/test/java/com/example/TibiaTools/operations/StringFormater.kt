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

    @Test
    fun `Validate amount 0`(){
        val money = "0".toShortMoneyFormater()
        val result = "0"
        assertEquals(result,money)
    }

    @Test
    fun `Validate units, decenas, centenas, miles, millares`(){
        val unit = "1".toShortMoneyFormater()
        val result1 = "1"
        assertEquals(result1,unit)

        val tens = "10".toShortMoneyFormater()
        val result2 = "10"
        assertEquals(result2,tens)

        val hundreds = "100".toShortMoneyFormater()
        val result3 = "100"
        assertEquals(result3,hundreds)

        val thousands  = "1000".toShortMoneyFormater()
        val result4 = "1k"
        assertEquals(result4,thousands)

        val teenThousands  = "10000".toShortMoneyFormater()
        val result5 = "10k"
        assertEquals(result5,teenThousands)

        val billion  = "1000000".toShortMoneyFormater()
        val result6 = "1kk(s)"
        assertEquals(result6,billion)
    }
}