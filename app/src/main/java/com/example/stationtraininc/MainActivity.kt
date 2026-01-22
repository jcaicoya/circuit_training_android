package com.example.stationtraininc

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SetupScreen()
                }
            }
        }
    }
}

@Composable
private fun SetupScreen() {
    // Guardamos el texto tal como lo escribe el usuario (más fácil para TextField)
    var roundsText by remember { mutableStateOf("3") }
    var stationsText by remember { mutableStateOf("6") }
    var trainingText by remember { mutableStateOf("30") }
    var restText by remember { mutableStateOf("18") }

    // Helpers: convierten a int con mínimo 1
    fun parseMin1(value: String): Int {
        val n = value.toIntOrNull() ?: 1
        return if (n < 1) 1 else n
    }

    val rounds = parseMin1(roundsText)
    val stations = parseMin1(stationsText)
    val training = parseMin1(trainingText)
    val rest = parseMin1(restText)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Station Trainer", fontSize = 22.sp)

        NumberField(
            label = "Rounds",
            value = roundsText,
            onValueChange = { roundsText = it.onlyDigitsOrEmpty() }
        )

        NumberField(
            label = "Stations",
            value = stationsText,
            onValueChange = { stationsText = it.onlyDigitsOrEmpty() }
        )

        NumberField(
            label = "Training (seconds)",
            value = trainingText,
            onValueChange = { trainingText = it.onlyDigitsOrEmpty() }
        )

        NumberField(
            label = "Rest (seconds)",
            value = restText,
            onValueChange = { restText = it.onlyDigitsOrEmpty() }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                // Por ahora: más adelante aquí navegaremos a "modo ejercicio"
                // y arrancaremos la lógica con estos valores.
                // (De momento, con esto ya tienes los valores limpios.)
                println("START -> rounds=$rounds stations=$stations training=$training rest=$rest")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Start", fontSize = 18.sp)
        }

        // Indicador simple para ver que se parsea bien (puedes borrarlo luego)
        Text(
            text = "Current: Rounds=$rounds, Stations=$stations, Training=$training, Rest=$rest",
            style = MaterialTheme.typography.bodySmall
        )
    }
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
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
}

/**
 * Mantiene solo dígitos. Permite vacío para que el usuario pueda borrar y reescribir.
 */
private fun String.onlyDigitsOrEmpty(): String =
    this.filter { it.isDigit() }
