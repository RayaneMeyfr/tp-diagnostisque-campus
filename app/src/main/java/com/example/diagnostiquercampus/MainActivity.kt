package com.example.diagnostiquercampus

import android.R
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.diagnostiquercampus.data.Event
import com.example.diagnostiquercampus.ui.theme.DiagnostiquerCampusTheme
import com.example.diagnostiquercampus.ui.theme.EventCard
import com.example.diagnostiquercampus.ui.theme.EventCardDetail
import com.example.diagnostiquercampus.ui.theme.TAG
import com.example.diagnostiquercampus.ui.theme.event
import org.w3c.dom.Text


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val listEvent: List<Event> = listOf(
            Event(
                id = 1,
                title = "Concert de rock",
                location = "Paris",
                capacity = 500,
                category = "Musique",
                description = "Une soirée exceptionnelle avec des groupes de rock pour profiter de musique live et d'une ambiance électrique."
            ),
            Event(
                id = 2,
                title = "Festival de jazz",
                location = "Lyon",
                capacity = 1,
                category = "Musique",
                description = "Découvrez des artistes de jazz talentueux lors d'un festival mêlant musique, improvisation et convivialité."
            ),
            Event(
                id = 3,
                title = "Exposition d'art",
                location = "Marseille",
                capacity = 0,
                category = "Culture",
                description = "Explorez une exposition artistique présentant des œuvres contemporaines et des créations originales."
            ),
            Event(
                id = 4,
                title = "Tournoi de football",
                location = "Bordeaux",
                capacity = 1000,
                category = "Sport",
                description = "Assistez à un grand tournoi de football réunissant plusieurs équipes dans une compétition pleine de suspense."
            ),
            Event(
                id = 5,
                title = "Conférence informatique",
                location = "Lille",
                capacity = 300,
                category = "Technologie",
                description = "Participez à une conférence consacrée aux nouvelles technologies, à l'intelligence artificielle et aux innovations numériques."
            )
        )

        val listCategory: List<String> = listOf(
            "Musique",
            "Sport",
            "Technologie",
            "Culture"
        )

        setContent {
            EventListScreen(listEvent,listCategory, onBook = { event.capacity -= 1})
            //EventDetailScreen(listEvent[0], onBook = { event.capacity -= 1})
        }


    }
}

@Composable
fun SearchField(
    state: MutableState<String>,
    modifier: Modifier = Modifier
) {
    TextField(
        value = state.value,
        onValueChange = { state.value = it },
        modifier = modifier,
        label = { Text("Rechercher") }
    )
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(events: List<Event>, listCategory: List<String>, onBook: () -> Unit) {
    val searchState = remember { mutableStateOf("")}
    val listCategorySelected = remember { mutableStateOf(listOf<String>())}
    val favorites = remember {
        mutableStateOf(setOf<Int>())
    }

    val filteredEvents = events.filter {
        it.title.contains(searchState.value, ignoreCase = true) &&
                (
                        listCategorySelected.value.isEmpty() ||
                                listCategorySelected.value.contains(it.category)
                        )
    }

    val onSelectCategory: (String) -> Unit = { category ->
        val isSelected = listCategorySelected.value.contains(category)
        listCategorySelected.value =
            if (isSelected) {
                listCategorySelected.value - category
            } else {
                listCategorySelected.value + category
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Campus") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            SearchField(
                state = searchState,
                modifier = Modifier.fillMaxWidth()
            )

            if(filteredEvents.size > 0){
                Text("Resultat: " + filteredEvents.size)
            }

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(listCategory) { category ->
                    val isSelected = listCategorySelected.value.contains(category)

                    Card {
                        TextButton(onClick =  {onSelectCategory(category)}) {
                            Text(
                                text = if (isSelected) "✓ $category" else category
                            )                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                // Nombre de favoris
                item {
                    Text("Mes favoris : ${favorites.value.size}")
                }

                // Liste des événements
                items(
                    items = filteredEvents,
                    key = { event -> event.id }
                ) { event ->

                    EventCard(
                        event = event,
                        onClick = {
                            Log.d("TESTEVENT", "Ouvrir ${event.id}")
                        },
                        onBook = onBook,
                        isFavorite = event.id in favorites.value,
                        onFavoriteClick = {
                            favorites.value =
                                if (event.id in favorites.value) {
                                    favorites.value - event.id
                                } else {
                                    favorites.value + event.id
                                }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(event: Event, onBook: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Campus") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize()) {

            EventCardDetail(
                event = event,
                onBook = onBook
            )
        }

    }
}





