package com.example.poolchemicalcalculator

data class PoolReadings(
    val pH: Double,
    val gallons: Double,
    val type: PoolType,
    val chlorinePPM: Double,
    val freeChlorine: Double,
    val tds: Double,
    val orp: Double,
    val ec: Double
)
