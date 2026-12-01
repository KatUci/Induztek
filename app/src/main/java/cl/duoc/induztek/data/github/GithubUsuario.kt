package cl.duoc.induztek.data.github

import com.google.gson.annotations.SerializedName

// Datos públicos de un usuario, tal como los entrega la API de GitHub en JSON
data class GithubUsuario(
    val login: String,
    val name: String? = null,
    @SerializedName("avatar_url") val avatarUrl: String,
    @SerializedName("public_repos") val repositorios: Int,
    val followers: Int,
    val bio: String? = null
)
