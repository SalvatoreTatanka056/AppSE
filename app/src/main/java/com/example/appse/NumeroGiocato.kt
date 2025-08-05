package com.example.appse

import android.graphics.Color

data class NumeroGiocato(
    val num1: String, val num2: String, val num3: String, val num4: String,
    val num5: String, val num6: String, val jolly: String, val star: String,
    var valoreVincita: String = "", // Default value: empty string
    var colori: MutableList<Int> = MutableList(10) { android.R.color.transparent } // Default value: list of transparent colors
){
    // Helper function to convert the NumeroGiocato object into a string for display in EditText
    fun toExtractedNumbersString(): String {
        val numbers = mutableListOf(num1, num2, num3, num4, num5, num6)
        if (jolly.isNotBlank()) numbers.add(jolly)
        if (star.isNotBlank()) numbers.add(star)
        return numbers.filter { it.isNotBlank() }.joinToString(" ")
    }

    // A utility function to get all number strings in order for easy iteration in adapter/logic
    fun getAllNumbersAsList(): List<String> {
        return listOf(num1, num2, num3, num4, num5, num6, jolly, star, "", "") // Two empty for win type/extra
    }
}