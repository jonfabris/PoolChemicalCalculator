package com.example.poolchemicalcalculator

data class ChemicalRecommendation(
    val chemical: String,
    val amount: String,
    val reason: String
)

data class PoolReport(
    val summary: String,
    val recommendations: List<ChemicalRecommendation>
)

private fun formatAmount(oz: Double): String {
    val lbs = oz / 16.0
    return "%.1f oz (%.2f lbs)".format(oz, lbs)
}

private fun formatAmountFromLbs(lbs: Double): String {
    val oz = lbs * 16.0
    return "%.1f oz (%.2f lbs)".format(oz, lbs)
}

private fun formatSaltAmount(lbs: Double): String {
    val bags = lbs / 40.0
    return "%.1f lbs (%.1f × 40 lb bags)".format(lbs, bags)
}

fun generatePoolChemicalReport(
    pH: Double,
    gallons: Double,
    type: PoolType,
    chlorinePPM: Double,
    freeChlorine: Double,
    tds: Double,
    orp: Double,
    salt: Double,
    stabilizer: Double = -1.0
): PoolReport {
    val recommendations = mutableListOf<ChemicalRecommendation>()
    val summaryNotes = mutableListOf<String>()

    val idealPHLow = 7.2
    val idealPHHigh = 7.6
    val idealFreeChlorineLow = if (type == PoolType.SALT_WATER) 3.0 else 2.0
    val idealFreeChlorineHigh = if (type == PoolType.SALT_WATER) 5.0 else 4.0
    val idealORPLow = 650.0
    val idealORPHigh = 750.0

    // pH Adjustment
    if (pH < idealPHLow) {
        val sodaAshOunces = ((idealPHLow - pH) / 0.2) * 6.0 * (gallons / 10000.0)
        recommendations.add(ChemicalRecommendation(
            chemical = "Baking soda (Sodium Carbonate)",
            amount = formatAmount(sodaAshOunces),
            reason = "Raise pH from $pH to ideal range (7.2–7.6)"
        ))
    } else if (pH > idealPHHigh) {
        val acidOunces = ((pH - idealPHHigh) / 0.2) * 12.0 * (gallons / 10000.0)
        recommendations.add(ChemicalRecommendation(
            chemical = "Muriatic Acid",
            amount = formatAmount(acidOunces),
            reason = "Lower pH from $pH to ideal range (7.2–7.6)"
        ))
    } else {
        summaryNotes.add("pH is balanced.")
    }

    // Free Chlorine Adjustment
    if (freeChlorine < idealFreeChlorineLow) {
        val liquidChlorineOunces = (idealFreeChlorineLow - freeChlorine) * 13.0 * (gallons / 10000.0)
        recommendations.add(ChemicalRecommendation(
            chemical = "Liquid Chlorine (Sodium Hypochlorite)",
            amount = formatAmount(liquidChlorineOunces),
            reason = "Increase free chlorine to safe level"
        ))
    } else if (freeChlorine > idealFreeChlorineHigh) {
        summaryNotes.add("Free chlorine is high; avoid adding chlorine and allow sunlight or dilution.")
    } else {
        summaryNotes.add("Free chlorine is in range.")
    }

    // Combined Chlorine / Shock Check
    val combinedChlorine = chlorinePPM - freeChlorine
    if (combinedChlorine > 0.5) {
        val shockPounds = 1.0 * (gallons / 10000.0)
        recommendations.add(ChemicalRecommendation(
            chemical = "Pool Shock (Calcium Hypochlorite or Non-Chlorine Shock)",
            amount = formatAmountFromLbs(shockPounds),
            reason = "Reduce combined chlorine (chloramines)"
        ))
    }

    // Saltwater Salt Level
    if (type == PoolType.SALT_WATER) {
        when {
            salt < 2700 -> {
                val saltNeeded = ((3000 - salt) / 1000.0) * (gallons * 0.00834)
                recommendations.add(ChemicalRecommendation(
                    chemical = "Pool Salt",
                    amount = formatSaltAmount(saltNeeded),
                    reason = "Increase salinity for salt chlorine generator"
                ))
            }
            salt > 3800 -> summaryNotes.add("Salt is high; partial drain and refill may be needed.")
            else -> summaryNotes.add("Salt level appears acceptable.")
        }
    }

    // ORP
    when {
        orp < idealORPLow -> summaryNotes.add("ORP is low; sanitizer efficiency may be reduced.")
        orp > idealORPHigh -> summaryNotes.add("ORP is high; water may be over-oxidized.")
        else -> summaryNotes.add("ORP is in acceptable range.")
    }

    // Stabilizer / Cyanuric Acid
    if (stabilizer >= 0) {
        when {
            stabilizer < 30 -> {
                val ozNeeded = ((30 - stabilizer) / 10.0) * 13.0 * (gallons / 10000.0)
                recommendations.add(ChemicalRecommendation(
                    chemical = "Stabilizer (Cyanuric Acid)",
                    amount = formatAmount(ozNeeded),
                    reason = "Raise stabilizer from ${stabilizer.toInt()} ppm to 30–50 ppm to protect chlorine from UV"
                ))
            }
            stabilizer > 50 -> summaryNotes.add("Stabilizer is high (${stabilizer.toInt()} ppm); partial drain and refill may be needed to lower it.")
            else -> summaryNotes.add("Stabilizer is in the ideal range (30–50 ppm).")
        }
    }

    // TDS (chlorine pools)
    if (tds > 2500 && type == PoolType.CHLORINE) {
        summaryNotes.add("High TDS may require partial water replacement.")
    }

    return PoolReport(
        summary = summaryNotes.joinToString(" "),
        recommendations = recommendations
    )
}
