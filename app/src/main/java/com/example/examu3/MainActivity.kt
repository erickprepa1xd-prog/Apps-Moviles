package com.example.examu3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.*
import coil.compose.AsyncImage
import kotlinx.coroutines.delay

// --- 1. ENTRY POINT (Activity y Inicialización del ViewModel) ---

class MainActivity : ComponentActivity() {

    // Inicializamos el Repositorio y el ViewModel usando el ServiceLocator y la Factory
    private val viewModel: CharacterViewModel by viewModels {
        CharacterViewModelFactory(ServiceLocator.provideRepository(this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            // Usamos tu tema base
            com.example.examu3.ui.theme.ExamU3Theme {
                RickAndMortyApp(viewModel = viewModel)
            }
        }
    }
}

// --- RUTAS DE NAVEGACIÓN ---
sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Search : Screen("search")
    data class Detail(val id: Int) : Screen("detail/{id}") {
        fun createRoute(id: Int) = "detail/$id"
    }
    object Favorites : Screen("favorites")
}

// --- 2. CONTENEDOR PRINCIPAL DE LA APP ---

@Composable
fun RickAndMortyApp(viewModel: CharacterViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        // 1. Loading inicial
        composable(Screen.Splash.route) {
            SplashScreen(navController)
        }

        // 2. Buscador y Lista Principal
        composable(Screen.Search.route) {
            SearchScreen(viewModel, navController)
        }

        // 3. ViewDetails
        composable(
            Screen.Detail.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            DetailScreen(viewModel, id)
        }

        // 4. Favoritos
        composable(Screen.Favorites.route) {
            FavoritesScreen(viewModel, navController)
        }
    }
}


// --- 3. IMPLEMENTACIÓN DE PANTALLAS ---

// 1. Loading inicial
@Composable
fun SplashScreen(navController: NavController) {
    LaunchedEffect(Unit) {
        // Simular carga de 2 segundos
        delay(2000)
        // Navegar a la pantalla principal (Buscador)
        navController.popBackStack()
        navController.navigate(Screen.Search.route)
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center) {
            Text("Rick and Morty App Loading...", style = MaterialTheme.typography.headlineMedium)
            // Aquí iría una imagen o animación de carga
        }
    }
}

// 2. Buscador
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(viewModel: CharacterViewModel, navController: NavController) {
    var searchText by remember { mutableStateOf("") }
    val characters by viewModel.characters.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Personajes Rick and Morty") },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Favorites.route) }) {
                        Icon(Icons.Filled.Favorite, contentDescription = "Favoritos")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues).padding(16.dp)) {

            // Campo de Búsqueda
            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                    // Dispara la búsqueda con el nuevo texto (podríamos añadir un debounce para optimizar)
                    viewModel.searchCharacters(it)
                },
                label = { Text("Buscar por nombre") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            // Manejo de Estados
            when (uiState) {
                is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Text("Error: ${(uiState as UiState.Error).message}", color = MaterialTheme.colorScheme.error)
                UiState.Success -> {
                    if (characters.isEmpty() && searchText.isNotEmpty()) {
                        Text("No se encontraron personajes para: $searchText")
                    } else {
                        CharacterList(characters = characters, navController = navController, viewModel = viewModel)
                    }
                }
            }
        }
    }
}

// Sub-componente de la lista de personajes
@Composable
fun CharacterList(characters: List<Character>, navController: NavController, viewModel: CharacterViewModel) {
    LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
        items(characters) { character ->
            CharacterItem(
                character = character,
                onClick = { navController.navigate(Screen.Detail.createRoute(character.id)) },
                viewModel = viewModel
            )
        }
    }
}

// Item en la lista (Buscador/Favoritos)
@Composable
fun CharacterItem(character: Character, onClick: () -> Unit, viewModel: CharacterViewModel? = null) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier
                    .size(60.dp)
                    .clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(character.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${character.species} - ${character.status}", style = MaterialTheme.typography.bodySmall)
            }

            // Icono de favoritos si el ViewModel está disponible
            viewModel?.let { vm ->
                val isFavoriteFlow = vm.checkIsFavorite(character.id)
                val isFavorite by isFavoriteFlow.collectAsState(initial = false)

                IconButton(
                    onClick = { vm.toggleFavorite(character, isFavorite) }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Toggle Favorite",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}


// 3. ViewDetails
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(viewModel: CharacterViewModel, characterId: Int) {
    // Busca el personaje en la lista cargada o intenta cargarlo si no está
    val character = viewModel.characters.collectAsState().value.find { it.id == characterId }

    // Asumimos que si el personaje es nulo, deberíamos manejar la carga/error (Simplificación)
    if (character == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Cargando detalles...") // En un proyecto real, se haría una llamada API específica
        }
        return
    }

    val isFavoriteFlow = viewModel.checkIsFavorite(characterId)
    val isFavorite by isFavoriteFlow.collectAsState(initial = false)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(character.name) },
                actions = {
                    IconButton(
                        onClick = { viewModel.toggleFavorite(character, isFavorite) }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Toggle Favorite",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier
                    .size(200.dp)
                    .clip(MaterialTheme.shapes.large),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(16.dp))
            Text("Estado: ${character.status}", style = MaterialTheme.typography.titleLarge)
            Text("Especie: ${character.species}", style = MaterialTheme.typography.bodyLarge)
            Text("Origen: ${character.origin.name}", style = MaterialTheme.typography.bodyMedium)
            Text("Ubicación: ${character.location.name}", style = MaterialTheme.typography.bodyMedium)

            // Opcional: Mostrar la lista de episodios (Simplificado)
            Spacer(Modifier.height(16.dp))
            Text("Aparece en ${character.episode.size} episodios", style = MaterialTheme.typography.titleMedium)
        }
    }
}


// 4. Favoritos (Funcionalidad de Room Offline)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(viewModel: CharacterViewModel, navController: NavController) {
    // 💡 Importante: El Flow se recolecta aquí, los datos provienen de Room (offline)
    val favorites by viewModel.favorites.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Favoritos (Offline)") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { paddingValues ->

        if (favorites.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("No tienes personajes favoritos guardados.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(paddingValues).fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                items(favorites) { favCharacter ->
                    // Usamos la entidad de Room, pero la convertimos al modelo 'Character' para el componente visual
                    val character = favCharacter.toCharacter()

                    FavoriteItem(
                        character = character,
                        onDelete = { viewModel.toggleFavorite(character, true) }, // TRUE = Es favorito, pide eliminar
                        onClick = { navController.navigate(Screen.Detail.createRoute(character.id)) }
                    )
                }
            }
        }
    }
}

// Item de Favoritos con opción de Eliminar (basura)
@Composable
fun FavoriteItem(character: Character, onDelete: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier.size(60.dp).clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(character.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${character.species} - ${character.status}", style = MaterialTheme.typography.bodySmall)
            }

            // Icono de Basura para Eliminar
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Eliminar de Favoritos",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}