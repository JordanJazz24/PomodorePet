package una.pomodorepet.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import una.pomodorepet.data.repository.PetRepository
import una.pomodorepet.data.local.entity.PetProgressEntity

@HiltViewModel
class PetViewModel @Inject constructor(
    private val repository: PetRepository
) : ViewModel() {

    private val _timerRunning = MutableStateFlow(false)
    val timerRunning = _timerRunning.asStateFlow()

    val petProgress = repository.getProgress()
        .map { it ?: PetProgressEntity(id = 1, coins = 0, sessionsCompleted = 0, petState = "SLEEPING") }
        .combine(timerRunning) { progress, running ->
            val newState = when {
                !running -> "SLEEPING"
                progress.coins >= 50 -> "HAPPY"
                else -> "ANGRY"
            }
            progress.copy(petState = newState)
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            PetProgressEntity(id = 1, coins = 0, sessionsCompleted = 0, petState = "SLEEPING")
        )

    private val _timeLeft = MutableStateFlow(5)
    val timeLeft = _timeLeft.asStateFlow()

    private val _syncMessage = MutableStateFlow("")
    val syncMessage = _syncMessage.asStateFlow()

    private var timerJob: Job? = null

    fun startTimer() {
        timerJob?.cancel()
        _timerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_timerRunning.value && _timeLeft.value > 0) {
                delay(1000L)
                _timeLeft.value -= 1
            }
            if (_timeLeft.value == 0) onPomodoroCompleted()
        }
    }

    fun pauseTimer() {
        _timerRunning.value = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        _timeLeft.value = 5
        // Clear all progress when resetting
        viewModelScope.launch {
            val resetProgress = PetProgressEntity(
                id = 1,
                coins = 0,
                sessionsCompleted = 0,
                petState = "SLEEPING"
            )
            repository.updateLocalProgress(resetProgress)
        }
    }

    private fun onPomodoroCompleted() {
        // Stop timer without clearing all data
        _timerRunning.value = false
        timerJob?.cancel()
        _timeLeft.value = 5
        
        viewModelScope.launch {
            val current = petProgress.value
            val updated = current.copy(
                coins = current.coins + 10,
                sessionsCompleted = current.sessionsCompleted + 1,
                petState = "HAPPY"
            )
            repository.updateLocalProgress(updated)
        }
    }

    fun syncCloud() {
        viewModelScope.launch {
            _syncMessage.value = "Sincronizando..."
            val success = repository.syncWithCloud()
            _syncMessage.value = if (success) "Sincronización exitosa" else "Error al sincronizar"
        }
    }
}