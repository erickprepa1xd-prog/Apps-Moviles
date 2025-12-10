package com.example.examu3

import android.content.Context
import androidx.room.*
import com.google.gson.GsonBuilder
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// --- 1. RETROFIT API SERVICE (Interface para la API) ---

interface ApiService {
    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int = 1, // Paginación inicial
        @Query("name") name: String? // Parámetro de búsqueda
    ): Response<CharacterResponse>

    @GET("character/{id}")
    suspend fun getCharacterDetails(@Path("id") characterId: Int): Response<Character>
}


// --- 2. ROOM DAO (Data Access Object) ---

@Dao
interface FavoriteDao {
    // Inserta un favorito. Si ya existe (por ID), lo reemplaza (útil para actualizar o garantizar unicidad)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(character: FavoriteCharacter)

    // Elimina un favorito
    @Delete
    suspend fun deleteFavorite(character: FavoriteCharacter)

    // Obtiene TODOS los favoritos. Devuelve Flow para observar cambios en tiempo real
    @Query("SELECT * FROM favorite_characters ORDER BY addedTime DESC")
    fun getAllFavorites(): Flow<List<FavoriteCharacter>>

    // Verifica si un personaje es favorito
    @Query("SELECT EXISTS(SELECT 1 FROM favorite_characters WHERE id = :characterId LIMIT 1)")
    suspend fun isCharacterFavorite(characterId: Int): Boolean
}


// --- 3. ROOM DATABASE ---

@Database(entities = [FavoriteCharacter::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}


// --- 4. REPOSITORY (La única clase que el ViewModel usa) ---

class CharacterRepository(private val apiService: ApiService, private val dao: FavoriteDao) {

    // API: Obtener personajes
    suspend fun fetchCharacters(name: String?) = apiService.getCharacters(name = name)

    // DB: Obtener todos los favoritos (para la pantalla de Favoritos)
    fun getFavoriteCharacters(): Flow<List<FavoriteCharacter>> = dao.getAllFavorites()

    // DB: Agregar/Actualizar favorito
    suspend fun addFavorite(character: FavoriteCharacter) = dao.insertFavorite(character)

    // DB: Eliminar favorito
    suspend fun removeFavorite(character: FavoriteCharacter) = dao.deleteFavorite(character)

    // DB: Verificar favorito
    suspend fun isFavorite(id: Int): Boolean = dao.isCharacterFavorite(id)
}


// --- 5. SERVICE LOCATOR (Singleton de Configuración) ---

/**
 * Gestiona la instanciación de todas las dependencias (Retrofit, Room, Repository)
 * de forma centralizada sin usar inyección compleja de dependencias (como Hilt).
 */
object ServiceLocator {

    private const val BASE_URL = "https://rickandmortyapi.com/api/"

    // Configuración de Retrofit
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY // Útil para debug
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(GsonBuilder().create()))
        .build()

    // Servicio API
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    // Instancia perezosa de la base de datos
    private lateinit var database: AppDatabase

    // Inicialización de la base de datos (debe ser llamada en Application o MainActivity)
    fun provideDatabase(context: Context) {
        if (!::database.isInitialized) {
            database = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "rick_and_morty_db"
            ).build()
        }
    }

    // Proveedor del Repositorio (usa los componentes ya creados)
    fun provideRepository(context: Context): CharacterRepository {
        provideDatabase(context) // Asegura que la DB esté lista
        return CharacterRepository(apiService, database.favoriteDao())
    }
}