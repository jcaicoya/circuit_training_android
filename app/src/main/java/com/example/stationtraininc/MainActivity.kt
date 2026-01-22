package com.example.stationtraininc

import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNav()
                }
            }
        }
    }
}

private object Routes {
    const val SETUP = "setup"
    const val WORKOUT = "workout"
}

@Composable
private fun AppNav() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.SETUP
    ) {
        composable(Routes.SETUP) {
            SetupScreen(
                onStart = { rounds, stations, trainingSec, restSec ->
                    navController.navigate(
                        "${Routes.WORKOUT}?rounds=$rounds&stations=$stations&training=$trainingSec&rest=$restSec"
                    )
                }
            )
        }

        composable(
            route = "${Routes.WORKOUT}?rounds={rounds}&stations={stations}&training={training}&rest={rest}",
            arguments = listOf(
                navArgument("rounds") { type = NavType.IntType },
                navArgument("stations") { type = NavType.IntType },
                navArgument("training") { type = NavType.IntType },
                navArgument("rest") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val rounds = backStackEntry.arguments?.getInt("rounds") ?: 3
            val stations = backStackEntry.arguments?.getInt("stations") ?: 6
            val training = backStackEntry.arguments?.getInt("training") ?: 30
            val rest = backStackEntry.arguments?.getInt("rest") ?: 18

            WorkoutScreen(
                totalRounds = rounds,
                totalStations = stations,
                trainingSeconds = training,
                restSeconds = rest,
                onStop = { navController.popBackStack() } // vuelve al setup
            )
        }
    }
}

@Composable
private fun SetupScreen(
    onStart: (rounds: Int, stations: Int, trainingSec: Int, restSec: Int) -> Unit
) {
    var roundsText by remember { mutableStateOf("3") }
    var stationsText by remember { mutableStateOf("6") }
    var trainingText by remember { mutableStateOf("30") }
    var restText by remember { mutableStateOf("18") }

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

        NumberField("Rounds", roundsText) { roundsText = it.onlyDigitsOrEmpty() }
        NumberField("Stations", stationsText) { stationsText = it.onlyDigitsOrEmpty() }
        NumberField("Training (seconds)", trainingText) { trainingText = it.onlyDigitsOrEmpty() }
        NumberField("Rest (seconds)", restText) { restText = it.onlyDigitsOrEmpty() }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = { onStart(rounds, stations, training, rest) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Start", fontSize = 18.sp)
        }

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

private enum class Phase { TRAINING, REST, FINISHED }

@Composable
private fun WorkoutScreen(
    totalRounds: Int,
    totalStations: Int,
    trainingSeconds: Int,
    restSeconds: Int,
    onStop: () -> Unit
) {
    // Mantener pantalla encendida mientras estamos en modo ejercicio
    val activity = LocalContext.current as? ComponentActivity
    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // Generador de tonos (pitidos). Se libera al salir de la pantalla.
    val toneGen = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 100) }
    DisposableEffect(Unit) {
        onDispose { toneGen.release() }
    }

    fun beepShort() {
        toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 120) // corto
    }

    fun beepLong() {
        // largo y de otro tono; si este no te gusta, lo cambiamos
        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 900)
    }

    var phase by remember { mutableStateOf(Phase.TRAINING) }
    var isRunning by remember { mutableStateOf(true) }

    var currentRound by remember { mutableStateOf(1) }
    var currentStation by remember { mutableStateOf(1) }

    var remainingSeconds by remember { mutableStateOf(trainingSeconds) }

    // ✅ Un único bucle de timer (no se reinicia por cambios de estado)
    LaunchedEffect(isRunning) {
        while (isRunning && phase != Phase.FINISHED) {
            delay(1000)

            // Decremento de 1 segundo
            val next = remainingSeconds - 1
            remainingSeconds = next

            // Pitidos al llegar a 3,2,1
            if (remainingSeconds == 3 || remainingSeconds == 2 || remainingSeconds == 1) {
                beepShort()
            }

            // Al llegar a 0: pitido largo y transición de estado
            if (remainingSeconds <= 0) {
                beepLong()

                when (phase) {
                    Phase.TRAINING -> {
                        phase = Phase.REST
                        remainingSeconds = restSeconds
                    }

                    Phase.REST -> {
                        if (currentStation < totalStations) {
                            currentStation += 1
                            phase = Phase.TRAINING
                            remainingSeconds = trainingSeconds
                        } else {
                            if (currentRound < totalRounds) {
                                currentRound += 1
                                currentStation = 1
                                phase = Phase.TRAINING
                                remainingSeconds = trainingSeconds
                            } else {
                                phase = Phase.FINISHED
                                isRunning = false
                            }
                        }
                    }

                    Phase.FINISHED -> Unit
                }
            }
        }
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Round $currentRound/$totalRounds", style = MaterialTheme.typography.bodySmall)
            Text("Station $currentStation/$totalStations", style = MaterialTheme.typography.bodySmall)
        }

        // Center timer
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = when (phase) {
                    Phase.TRAINING -> "Training"
                    Phase.REST -> "Rest"
                    Phase.FINISHED -> "Finished"
                },
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = when (phase) {
                    Phase.FINISHED -> "🎉"
                    else -> remainingSeconds.toString()
                },
                fontSize = 96.sp
            )
        }

        // Bottom controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val pauseEnabled = phase != Phase.FINISHED
            Button(
                onClick = { isRunning = !isRunning },
                enabled = pauseEnabled,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (isRunning) "Pause" else "Resume")
            }

            OutlinedButton(
                onClick = onStop,
                modifier = Modifier.weight(1f)
            ) {
                Text("Stop")
            }
        }
    }

    if (phase == Phase.FINISHED) {
        AlertDialog(
            onDismissRequest = { /* no */ },
            confirmButton = {
                Button(onClick = onStop) { Text("Back to setup") }
            },
            title = { Text("Entrenamiento completado") },
            text = { Text("Has terminado $totalRounds rounds × $totalStations estaciones.") }
        )
    }
}

/**
 * Mantiene solo dígitos. Permite vacío para que el usuario pueda borrar y reescribir.
 */
private fun String.onlyDigitsOrEmpty(): String =
    this.filter { it.isDigit() }
