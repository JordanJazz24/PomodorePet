package una.pomodorepet.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import una.pomodorepet.data.local.entity.PetProgressEntity

@Dao
interface PetDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: PetProgressEntity)

    @Update
    suspend fun updateProgress(progress: PetProgressEntity)

    @Query("SELECT * FROM pet_progress WHERE id = 1")
    fun getProgress(): Flow<PetProgressEntity?>
}