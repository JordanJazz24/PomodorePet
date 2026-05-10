package una.pomodorepet.data.remote.dto

import com.google.gson.annotations.SerializedName

data class PetBackupDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("coins")
    val coins: Int,
    @SerializedName("sessionsCompleted")
    val sessionsCompleted: Int,
    @SerializedName("petState")
    val petState: String
)