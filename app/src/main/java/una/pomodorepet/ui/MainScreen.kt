package una.pomodorepet.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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

        Text(
            text = formattedTime,
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold
        )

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