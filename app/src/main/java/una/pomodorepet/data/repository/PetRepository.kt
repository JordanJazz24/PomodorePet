package una.pomodorepet.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import una.pomodorepet.data.local.dao.PetDao
import una.pomodorepet.data.local.entity.PetProgressEntity
import una.pomodorepet.data.remote.api.PetApi
import una.pomodorepet.data.remote.dto.PetBackupDto
import javax.inject.Inject

class PetRepository @Inject constructor(
    private val petDao: PetDao,
    private val petApi: PetApi
) {
    fun getProgress(): Flow<PetProgressEntity?> {
        return petDao.getProgress()
    }

    suspend fun updateLocalProgress(progress: PetProgressEntity) {
        petDao.insertProgress(progress)
    }

    suspend fun syncWithCloud(): Boolean {
        return try {
            val currentLocal = petDao.getProgress().firstOrNull()
            val progress = currentLocal ?: PetProgressEntity(
                id = 1,
                coins = 0,
                sessionsCompleted = 0,
                petState = "HAPPY"
            )
            val backupDto = PetBackupDto(
                id = "1",
                coins = progress.coins,
                sessionsCompleted = progress.sessionsCompleted,
                petState = progress.petState
            )
            petApi.updateBackup(backupDto)
            true
        } catch (e: Exception) {
            false
        }
    }
}