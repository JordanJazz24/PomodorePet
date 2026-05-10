package una.pomodorepet.data.remote.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import una.pomodorepet.data.remote.dto.PetBackupDto

interface PetApi {
    @GET("users/1")
    suspend fun getBackup(): PetBackupDto

    @PUT("users/1")
    suspend fun updateBackup(@Body backup: PetBackupDto): PetBackupDto
}