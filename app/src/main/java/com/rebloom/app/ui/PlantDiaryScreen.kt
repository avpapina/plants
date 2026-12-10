package com.rebloom.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rebloom.app.R
import java.time.LocalDate
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantDiaryScreen(onNotifications: () -> Unit, model: PlantViewModel = viewModel()) {
    val plants by model.plants.collectAsStateWithLifecycle()
    val history by model.history.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(0) }
    var detailsId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editorId by rememberSaveable { mutableStateOf<Long?>(null) }
    val stateHolder = rememberSaveableStateHolder()
    var today by remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            today = LocalDate.now()
            delay(60_000)
        }
    }
    val editing = editorId != null
    val selectedPlant = plants.firstOrNull { it.id == (editorId ?: detailsId) }
    val nestedScreen = editing || detailsId != null
    fun goBack() {
        if (editing) editorId = null else detailsId = null
    }
    BackHandler(enabled = nestedScreen) { goBack() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            editing -> if (editorId == 0L) "Новое растение" else "Редактирование"
                            detailsId != null -> "О растении"
                            tab == 0 -> "Мои растения"
                            tab == 1 -> "Полив"
                            tab == 2 -> "Календарь"
                            else -> "AI-помощник"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                    )
                },
                navigationIcon = { if (nestedScreen) TextButton(onClick = { goBack() }) { Text("Назад") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        bottomBar = {
            if (!nestedScreen)
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        icon = {
                            Icon(
                                painterResource(R.drawable.ic_garden),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                        },
                        label = { Text("Растения") },
                        colors = gardenNavColors(),
                    )
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        icon = { Icon(painterResource(R.drawable.ic_notification), contentDescription = null) },
                        label = { Text("Полив") },
                        colors = gardenNavColors(),
                    )
                    NavigationBarItem(
                        selected = tab == 2,
                        onClick = { tab = 2 },
                        icon = { Icon(painterResource(R.drawable.ic_calendar), contentDescription = null) },
                        label = { Text("Календарь") },
                        colors = gardenNavColors(),
                    )
                    NavigationBarItem(
                        selected = tab == 3,
                        onClick = { tab = 3 },
                        icon = { Icon(painterResource(R.drawable.ic_spark), contentDescription = null) },
                        label = { Text("AI-помощь") },
                        colors = gardenNavColors(),
                    )
                }
        },
        floatingActionButton = {
            if (!nestedScreen && tab == 0)
                ExtendedFloatingActionButton(
                    onClick = { editorId = 0L },
                    text = { Text("Добавить", fontWeight = FontWeight.SemiBold) },
                    containerColor = Forest,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Text("+", style = MaterialTheme.typography.titleLarge) },
                )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                editing -> {
                    if (editorId == 0L || selectedPlant != null) {
                        key(editorId) {
                            PlantEditor(
                                plant = selectedPlant,
                                today = today,
                                onSave = { updated ->
                                    model.save(updated)
                                    editorId = null
                                },
                                onDelete =
                                    selectedPlant?.let { plant ->
                                        {
                                            model.delete(plant)
                                            editorId = null
                                            detailsId = null
                                        }
                                    },
                            )
                        }
                    } else CircularProgressIndicator(Modifier.padding(24.dp))
                }
                detailsId != null -> {
                    if (selectedPlant != null)
                        key(detailsId) {
                            PlantDetailsScreen(
                                selectedPlant,
                                history,
                                today,
                                onWater = { model.water(selectedPlant, today) },
                                onEdit = { editorId = selectedPlant.id },
                            )
                        }
                    else CircularProgressIndicator(Modifier.padding(24.dp))
                }
                tab == 0 ->
                    stateHolder.SaveableStateProvider("plantList") {
                        PlantList(plants, today, onOpen = { detailsId = it.id })
                    }
                tab == 1 ->
                    WateringList(
                        plants,
                        today,
                        onWater = { model.water(it, today) },
                        onNotifications = onNotifications,
                        onOpen = { detailsId = it.id },
                    )
                tab == 2 ->
                    stateHolder.SaveableStateProvider("calendar") {
                        CalendarScreen(plants, history, today, onOpen = { detailsId = it.id })
                    }
                else -> stateHolder.SaveableStateProvider("assistant") { AssistantScreen() }
            }
        }
    }
}

@Composable
private fun gardenNavColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor = Forest,
        selectedTextColor = Forest,
        indicatorColor = Lime,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
