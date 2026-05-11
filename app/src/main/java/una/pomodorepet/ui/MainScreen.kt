package una.pomodorepet.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.airbnb.lottie.compose.*
import una.pomodorepet.R
import una.pomodorepet.viewmodel.PetViewModel

@Composable
fun MainScreen(viewModel: PetViewModel = hiltViewModel()) {
    val timeLeft by viewModel.timeLeft.collectAsState()
    val timerRunning by viewModel.timerRunning.collectAsState()
    val petProgress by viewModel.petProgress.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()

    val minutes = timeLeft / 60
    val seconds = timeLeft % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    val animationRes = when (petProgress.petState) {
        "HAPPY" -> R.raw.angry
        "ANGRY" -> R.raw.happy
        else -> R.raw.sleeping
    }
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(animationRes))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Monedas: ${petProgress.coins} | Sesiones: ${petProgress.sessionsCompleted}",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(24.dp))

        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier.size(200.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (!timerRunning) {
            var editingMinutes by remember(timeLeft) { mutableStateOf((timeLeft / 60).toString()) }
            var editingSeconds by remember(timeLeft) { mutableStateOf(String.format("%02d", timeLeft % 60)) }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                    TextField(
                        value = editingMinutes,
                        onValueChange = {
                            if (it.length <= 3 && (it.isEmpty() || it.all { char -> char.isDigit() })) {
                                editingMinutes = it
                                val mins = it.toIntOrNull() ?: 0
                                val secs = editingSeconds.toIntOrNull() ?: 0
                                viewModel.setCustomTime(mins, secs)
                            }
                        },
                        textStyle = TextStyle(
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.End,
                            color = Color.Black
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black
                        ),
                        modifier = Modifier.width(160.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
                Text(
                    text = ":",
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    TextField(
                        value = editingSeconds,
                        onValueChange = {
                            if (it.length <= 2 && (it.isEmpty() || it.all { char -> char.isDigit() })) {
                                editingSeconds = it
                                val mins = editingMinutes.toIntOrNull() ?: 0
                                val secs = it.toIntOrNull() ?: 0
                                if (secs < 60) {
                                    viewModel.setCustomTime(mins, secs)
                                }
                            }
                        },
                        textStyle = TextStyle(
                            fontSize = 64.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Start,
                            color = Color.Black
                        ),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            cursorColor = Color.Black
                        ),
                        modifier = Modifier.width(160.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            }
        } else {
            Text(
                text = formattedTime,
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(
                onClick = { viewModel.startTimer() },
                enabled = !timerRunning
            ) {
                Text("Iniciar")
            }

            Button(
                onClick = { viewModel.pauseTimer() },
                enabled = timerRunning
            ) {
                Text("Pausar")
            }

            Button(onClick = { viewModel.resetTimer() }) {
                Text("Reiniciar")
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedButton(onClick = { viewModel.syncCloud() }) {
            Text("Sincronizar en la Nube")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = syncMessage)
    }
}