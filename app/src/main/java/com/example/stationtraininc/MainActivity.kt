package com.example.stationtraininc

import android.os.Bundle
import android.view.WindowManager
import android.widget.NumberPicker
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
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
                onStop = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun SetupScreen(
    onStart: (rounds: Int, stations: Int, trainingSec: Int, restSec: Int) -> Unit
) {
    var rounds by remember { mutableIntStateOf(3) }
    var stations by remember { mutableIntStateOf(6) }
    var training by remember { mutableIntStateOf(30) }
    var rest by remember { mutableIntStateOf(18) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Station Trainer", fontSize = 20.sp)

        // 2 filas x 2 columnas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PickerCardHorizontal(
                modifier = Modifier.weight(1f),
                label = "Rounds",
                value = rounds,
                range = 1..20,
                onValueChange = { rounds = it }
            )
            PickerCardHorizontal(
                modifier = Modifier.weight(1f),
                label = "Stations",
                value = stations,
                range = 1..30,
                onValueChange = { stations = it }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PickerCardHorizontal(
                modifier = Modifier.weight(1f),
                label = "Training",
                value = training,
                range = 1..600,
                onValueChange = { training = it }
            )
            PickerCardHorizontal(
                modifier = Modifier.weight(1f),
                label = "Rest",
                value = rest,
                range = 1..600,
                onValueChange = { rest = it }
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onStart(rounds, stations, training, rest) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Start", fontSize = 18.sp)
        }
    }
}

@Composable
private fun PickerCardHorizontal(
    modifier: Modifier = Modifier,
    label: String,
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit
) {
    Card(
        modifier = modifier
            .height(150.dp), // 👈 más alto para que la rueda se vea “bien”
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Label a la izquierda, con un ancho fijo para que quede alineado y cerca
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.width(92.dp)
            )

            Spacer(modifier = Modifier.width(8.dp)) // 👈 separación pequeña (más “pegado”)

            // La rueda justo a continuación (sin empujarla al extremo derecho)
            NumberPickerWheel(
                value = value,
                range = range,
                onValueChange = onValueChange,
                modifier = Modifier
                    .height(130.dp) // 👈 rueda más alta
                    .width(120.dp)
            )

            // Si sobra espacio en la card, lo absorbemos aquí sin separar label/rueda
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun NumberPickerWheel(
    value: Int,
    range: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            NumberPicker(context).apply {
                minValue = range.first
                maxValue = range.last
                wrapSelectorWheel = false
                descendantFocusability = NumberPicker.FOCUS_BLOCK_DESCENDANTS
                this.value = value
                setOnValueChangedListener { _, _, newVal -> onValueChange(newVal) }
            }
        },
        update = { picker ->
            if (picker.minValue != range.first) picker.minValue = range.first
            if (picker.maxValue != range.last) picker.maxValue = range.last
            if (picker.value != value) picker.value = value
        }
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
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    var phase by remember { mutableStateOf(Phase.TRAINING) }
    var isRunning by remember { mutableStateOf(true) }

    var currentRound by remember { mutableStateOf(1) }
    var currentStation by remember { mutableStateOf(1) }

    var remainingSeconds by remember { mutableStateOf(trainingSeconds) }

    LaunchedEffect(isRunning) {
        while (isRunning && phase != Phase.FINISHED) {
            delay(1000)
            remainingSeconds -= 1

            if (remainingSeconds <= 0) {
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Round $currentRound/$totalRounds", style = MaterialTheme.typography.bodySmall)
            Text("Station $currentStation/$totalStations", style = MaterialTheme.typography.bodySmall)
        }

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
            confirmButton = { Button(onClick = onStop) { Text("Back to setup") } },
            title = { Text("Entrenamiento completado") },
            text = { Text("Has terminado $totalRounds rounds × $totalStations estaciones.") }
        )
    }
}
