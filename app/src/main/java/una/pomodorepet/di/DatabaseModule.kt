package una.pomodorepet.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import una.pomodorepet.data.local.PetDatabase
import una.pomodorepet.data.local.dao.PetDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PetDatabase {
        return Room.databaseBuilder(
            context,
            PetDatabase::class.java,
            "pet_database"
        ).build()
    }

    @Provides
    @Singleton
    fun providePetDao(database: PetDatabase): PetDao {
        return database.petDao()
    }
}