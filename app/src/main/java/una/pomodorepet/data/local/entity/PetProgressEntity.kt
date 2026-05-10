package una.pomodorepet.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pet_progress")
data class PetProgressEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val coins: Int = 0,
    val sessionsCompleted: Int = 0,
    val petState: String = "HAPPY"
)