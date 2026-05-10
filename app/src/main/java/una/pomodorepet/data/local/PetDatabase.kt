package una.pomodorepet.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import una.pomodorepet.data.local.dao.PetDao
import una.pomodorepet.data.local.entity.PetProgressEntity

@Database(entities = [PetProgressEntity::class], version = 1, exportSchema = false)
abstract class PetDatabase : RoomDatabase() {
    abstract fun petDao(): PetDao
}