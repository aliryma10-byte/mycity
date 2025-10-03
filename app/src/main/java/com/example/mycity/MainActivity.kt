package com.example.mycity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// ------------------- Data -------------------

data class Place(
    val id: Int,
    val name: String,
    val category: String,
    val description: String,
    val imageRes: Int? = null,
    val rating: Float = 0f
)

object PlacesRepository {
    private val places = listOf(
        Place(1, "Эйфелева башня", "Достопримечательности", "Символ Парижа и Франции.", R.drawable.eiffel),
        Place(2, "Лувр", "Достопримечательности", "Крупнейший художественный музей в мире.", R.drawable.louvre),
        Place(3, "Парк Монсо", "Парки", "Тихий парк с аллеями и скульптурами.", R.drawable.park),
        Place(4, "Luxembourg Gardens", "Парки", "Исторический парк в центре Парижа.", R.drawable.garden),
        Place(5, "Bistrot Paul Bert", "Рестораны", "Традиционный французский ресторан.", R.drawable.restaurant)
    )

    fun getCategories(): List<String> = listOf("Достопримечательности", "Парки", "Рестораны")

    fun getPlacesByCategory(category: String): List<Place> =
        places.filter { it.category == category }

    fun getPlaceById(id: Int): Place? = places.find { it.id == id }
}

// ------------------- ViewModel -------------------

class PlacesViewModel : ViewModel() {
    private val _places = MutableStateFlow<List<Place>>(emptyList())
    val places: StateFlow<List<Place>> = _places

    fun loadPlaces(category: String) {
        _places.value = PlacesRepository.getPlacesByCategory(category)
    }
}

// ------------------- UI -------------------

@Composable
fun CategoriesScreen(navController: NavController) {
    val categories = PlacesRepository.getCategories()

    LazyColumn {
        items(categories) { category ->
            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .clickable { navController.navigate("places/$category") }
            ) {
                Text(category, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
fun PlacesScreen(category: String, navController: NavController, viewModel: PlacesViewModel = viewModel()) {
    val places by viewModel.places.collectAsState()

    LaunchedEffect(category) {
        viewModel.loadPlaces(category)
    }

    LazyColumn {
        items(places) { place ->
            Card(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxWidth()
                    .clickable { navController.navigate("details/${place.id}") }
            ) {
                Column(Modifier.padding(16.dp)) {
                    place.imageRes?.let {
                        Image(
                            painter = painterResource(id = it),
                            contentDescription = place.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(place.name, style = MaterialTheme.typography.titleMedium)
                    Text(place.description, maxLines = 2)
                }
            }
        }
    }
}

@Composable
fun PlaceDetailsScreen(placeId: Int) {
    val place = PlacesRepository.getPlaceById(placeId)
    place?.let {
        Column(Modifier.padding(16.dp)) {
            it.imageRes?.let { img ->
                Image(
                    painter = painterResource(id = img),
                    contentDescription = it.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(it.name, style = MaterialTheme.typography.headlineMedium)
            Text(it.description, Modifier.padding(top = 8.dp))
        }
    } ?: Text("Место не найдено", Modifier.padding(16.dp))
}

// ------------------- Navigation -------------------

@Composable
fun AppNavigation() {
    val navController: NavHostController = rememberNavController()

    NavHost(navController, startDestination = "categories") {
        composable("categories") { CategoriesScreen(navController) }
        composable("places/{category}") { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            PlacesScreen(category, navController)
        }
        composable("details/{placeId}") { backStackEntry ->
            val placeId = backStackEntry.arguments?.getString("placeId")?.toIntOrNull() ?: -1
            PlaceDetailsScreen(placeId)
        }
    }
}

// ------------------- Main -------------------

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}
