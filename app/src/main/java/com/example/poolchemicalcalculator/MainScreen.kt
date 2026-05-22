package com.example.poolchemicalcalculator

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pool_data", Context.MODE_PRIVATE) }

    var pH by remember { mutableStateOf(prefs.getString("pH", "") ?: "") }
    var gallons by remember { mutableStateOf(prefs.getString("gallons", "") ?: "") }
    var isSaltwater by remember { mutableStateOf(prefs.getBoolean("isSaltwater", false)) }
    var chlorinePPM by remember { mutableStateOf(prefs.getString("chlorinePPM", "") ?: "") }
    var freeChlorine by remember { mutableStateOf(prefs.getString("freeChlorine", "") ?: "") }
    var tds by remember { mutableStateOf(prefs.getString("tds", "") ?: "") }
    var orp by remember { mutableStateOf(prefs.getString("orp", "") ?: "") }
    var salt by remember { mutableStateOf(prefs.getString("salt", "") ?: "") }
    var stabilizer by remember { mutableStateOf(prefs.getString("stabilizer", "") ?: "") }

    var showResults by remember { mutableStateOf(false) }
    var recommendations by remember { mutableStateOf("") }

    LaunchedEffect(pH, gallons, isSaltwater, chlorinePPM, freeChlorine, tds, orp, salt, stabilizer) {
        prefs.edit()
            .putString("pH", pH)
            .putString("gallons", gallons)
            .putBoolean("isSaltwater", isSaltwater)
            .putString("chlorinePPM", chlorinePPM)
            .putString("freeChlorine", freeChlorine)
            .putString("tds", tds)
            .putString("orp", orp)
            .putString("salt", salt)
            .putString("stabilizer", stabilizer)
            .apply()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pool Chemical Calculator",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SectionLabel("Pool Info")

                NumberField(
                    label = "Pool Volume (gallons)",
                    value = gallons,
                    onValueChange = { gallons = it }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isSaltwater = !isSaltwater }
                        .padding(vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = isSaltwater,
                        onCheckedChange = { isSaltwater = it }
                    )
                    Text(
                        text = "Saltwater Pool",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                SectionLabel("Water Chemistry")

                NumberField(
                    label = "pH",
                    value = pH,
                    onValueChange = { pH = it }
                )

                NumberField(
                    label = "Total Chlorine (ppm)",
                    value = chlorinePPM,
                    onValueChange = { chlorinePPM = it }
                )

                NumberField(
                    label = "Free Chlorine (ppm)",
                    value = freeChlorine,
                    onValueChange = { freeChlorine = it }
                )

                if (isSaltwater) {
                    NumberField(
                        label = "Salt – (ppm)",
                        value = salt,
                        onValueChange = { salt = it }
                    )
                }

                NumberField(
                    label = "Stabilizer – Cyanuric Acid (ppm)",
                    value = stabilizer,
                    onValueChange = { stabilizer = it }
                )

                NumberField(
                    label = "TDS – Total Dissolved Solids (ppm)",
                    value = tds,
                    onValueChange = { tds = it }
                )

                NumberField(
                    label = "ORP – Oxidation Reduction Potential (mV)",
                    value = orp,
                    onValueChange = { orp = it }
                )
            }

            Surface(shadowElevation = 8.dp) {
                Button(
                    onClick = {
                        val poolType = if (isSaltwater) PoolType.SALT_WATER else PoolType.CHLORINE
                        recommendations = buildRecommendations(
                            pH = pH.toDoubleOrNull() ?: 0.0,
                            gallons = gallons.toDoubleOrNull() ?: 0.0,
                            type = poolType,
                            chlorinePPM = chlorinePPM.toDoubleOrNull() ?: 0.0,
                            freeChlorine = freeChlorine.toDoubleOrNull() ?: 0.0,
                            tds = tds.toDoubleOrNull() ?: 0.0,
                            orp = orp.toDoubleOrNull() ?: 0.0,
                            salt = salt.toDoubleOrNull() ?: 0.0,
                            stabilizer = stabilizer.toDoubleOrNull() ?: -1.0
                        )
                        showResults = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(text = "Calculate", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showResults) {
        RecommendationsDialog(
            text = recommendations,
            onDismiss = { showResults = false }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp)
    )
    HorizontalDivider()
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RecommendationsDialog(text: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Recommendations",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(text = text, style = MaterialTheme.typography.bodyMedium)
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

private fun buildRecommendations(
    pH: Double,
    gallons: Double,
    type: PoolType,
    chlorinePPM: Double,
    freeChlorine: Double,
    tds: Double,
    orp: Double,
    salt: Double,
    stabilizer: Double
): String {
    val report = generatePoolChemicalReport(
        pH = pH,
        gallons = gallons,
        type = type,
        chlorinePPM = chlorinePPM,
        freeChlorine = freeChlorine,
        tds = tds,
        orp = orp,
        salt = salt,
        stabilizer = stabilizer
    )

    val sb = StringBuilder()

    if (report.summary.isNotBlank()) {
        sb.appendLine("Summary")
        sb.appendLine("─────────────────────")
        sb.appendLine(report.summary)
    }

    if (report.recommendations.isNotEmpty()) {
        if (sb.isNotEmpty()) sb.appendLine()
        sb.appendLine("Recommended Treatments")
        sb.appendLine("─────────────────────")
        report.recommendations.forEachIndexed { index, rec ->
            sb.appendLine("${index + 1}. ${rec.chemical}")
            sb.appendLine("   Amount: ${rec.amount}")
            sb.appendLine("   Why: ${rec.reason}")
            if (index < report.recommendations.lastIndex) sb.appendLine()
        }
    }

    if (sb.isEmpty()) {
        sb.append("All readings are within ideal ranges. No treatments needed.")
    }

    return sb.toString().trimEnd()
}
