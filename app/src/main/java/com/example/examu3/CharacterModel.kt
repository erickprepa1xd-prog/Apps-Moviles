package com.example.examu3 // ¡IMPORTANTE! Reemplaza con tu paquete correcto

import androidx.room.Entity
import androidx.room.PrimaryKey

// --- 1. MODELOS DE RETROFIT (API) ---

/**
 * Representa la respuesta principal del endpoint /character de la API de Rick and Morty.
 */
data class CharacterResponse(
    // Contiene la lista de personajes.
    val results: List<Character>
)

/**
 * Representa un solo personaje con todos los detalles de la API.
 */
data class Character(
    val id: Int,
    val name: String,
    val status: String, // Alive, Dead, unknown
    val species: String, // Human, Alien, etc.
    val type: String,
    val gender: String,
    val origin: Location,
    val location: Location,
    val image: String, // URL de la imagen
    val episode: List<String>
)

/**
 * Modelo simple para la Ubicación/Origen (anidado en el modelo Character).
 */
data class Location(
    val name: String,
    val url: String
)


// --- 2. ENTIDAD DE ROOM (BASE DE DATOS LOCAL) ---

/**
 * Representa la tabla de la base de datos para guardar personajes favoritos.
 * Usada para la funcionalidad offline.
 */
@Entity(tableName = "favorite_characters")
data class FavoriteCharacter(
    @PrimaryKey
    val id: Int,       // ID del personaje (será la clave primaria)
    val name: String,
    val species: String,
    val status: String,
    val image: String,
    val addedTime: Long = System.currentTimeMillis()
)


// --- 3. FUNCIONES DE MAPEO ---

/**
 * Extensión para convertir un modelo de la API (Character) al modelo de la DB (FavoriteCharacter).
 */
fun Character.toFavoriteEntity(): FavoriteCharacter {
    return FavoriteCharacter(
        id = this.id,
        name = this.name,
        species = this.species,
        status = this.status,
        image = this.image
    )
}

/**
 * Extensión para convertir un modelo de la DB (FavoriteCharacter) de vuelta al modelo de la API (Character).
 * Necesario para usar la misma lógica de UI para favoritos.
 */
fun FavoriteCharacter.toCharacter(): Character {
    return Character(
        id = this.id,
        name = this.name,
        status = this.status,
        species = this.species,
        type = "",
        gender = "",
        origin = Location(name = "Unknown", url = ""),
        location = Location(name = "Unknown", url = ""),
        image = this.image,
        episode = emptyList()
    )
}