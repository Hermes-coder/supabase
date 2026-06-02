package com.example.appplantas

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage

val PrimaryGreen = Color(0xFF6EE619)
val BackgroundLight = Color(0xFFF7F8F6)
val Sage = Color(0xFF728863)
val Earth = Color(0xFF4A3728)
val DarkText = Color(0xFF182111)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InicioScreen(
    navController: NavController,
    viewModel: PlantasViewModel,
    favoritosManager: FavoritosManager
) {
    var searchQuery by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.cargarPlantas()
    }

    val favoritos = remember { mutableStateOf(favoritosManager.obtenerFavoritos()) }
    LaunchedEffect(favoritos.value) {
        viewModel.actualizarFavoritos(favoritos.value)
    }

    Scaffold(
        containerColor = BackgroundLight,
        bottomBar = { AppBottomNavigation(0, navController) },
        floatingActionButton = { AccessibilityFab() }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text("Hola,", fontSize = 20.sp, color = Sage)
                Text("¿Qué deseas curar hoy?", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.buscarPlantas(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar plantas, síntomas...", color = Sage) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Sage) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedTextColor = DarkText,
                        unfocusedTextColor = DarkText,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = Sage.copy(alpha = 0.3f)
                    ),
                    singleLine = true
                )
            }
            if (searchQuery.isNotEmpty()) {
                items(uiState.plantasFiltradas.size) { index ->
                    val planta = uiState.plantasFiltradas[index]
                    PlantaSearchResultCard(
                        planta = planta,
                        isFavorite = favoritos.value.contains(planta.nombreComun),
                        onFavoriteClick = {
                            if (favoritos.value.contains(planta.nombreComun)) {
                                favoritosManager.removerFavorito(planta.nombreComun ?: "")
                            } else {
                                favoritosManager.agregarFavorito(planta.nombreComun ?: "")
                            }
                            favoritos.value = favoritosManager.obtenerFavoritos()
                        },
                        onClick = {
                            navController.navigate("detalle/${uiState.plantas.indexOf(planta)}")
                        }
                    )
                }
            } else {
                item {
                    Text("Plantas del día", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Earth)
                    Spacer(modifier = Modifier.height(12.dp))
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(uiState.plantasAleatorias.size) { index ->
                            val planta = uiState.plantasAleatorias[index]
                            PlantaDiaCard(
                                planta = planta,
                                onClick = {
                                    navController.navigate("detalle/${uiState.plantas.indexOf(planta)}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlantaDiaCard(planta: Planta, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.width(200.dp).clickable(onClick = onClick)
    ) {
        Column {
            AsyncImage(
                model = planta.imagenUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(120.dp).background(PrimaryGreen.copy(alpha = 0.1f))
            )
            Text(
                text = planta.nombreComun ?: "Planta",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PlantaSearchResultCard(
    planta: Planta,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.LocalFlorist,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(planta.nombreComun ?: "Planta", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(planta.nombreCientifico ?: "", color = Sage, fontSize = 14.sp)
                Text(planta.familia ?: "", color = Sage, fontSize = 12.sp)
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = if (isFavorite) Color.Red else Sage
                )
            }
        }
    }
}

@Composable
fun CategoriaItem(icon: ImageVector, title: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(PrimaryGreen.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Earth, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, fontSize = 14.sp, color = DarkText)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HierbasMedicinalesScreen(
    navController: NavController,
    viewModel: PlantasViewModel,
    favoritosManager: FavoritosManager
) {
    var searchQuery by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoritos = remember { mutableStateOf(favoritosManager.obtenerFavoritos()) }

    LaunchedEffect(Unit) {
        viewModel.cargarPlantas()
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Surface(color = BackgroundLight) {
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = Sage)
                        }
                        Text("Plantas", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            viewModel.buscarPlantas(it)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Buscar...", color = Sage) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Sage) },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = DarkText,
                            unfocusedTextColor = DarkText,
                            focusedBorderColor = PrimaryGreen,
                            unfocusedBorderColor = Sage.copy(alpha = 0.3f)
                        )
                    )
                }
            }
        },
        bottomBar = { AppBottomNavigation(1, navController) }
    ) { padding ->
        val displayPlantas = if (searchQuery.isEmpty()) uiState.plantas else uiState.plantasFiltradas
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(displayPlantas.size) { index ->
                val planta = displayPlantas[index]
                val globalIndex = uiState.plantas.indexOf(planta)
                PlantaListCard(
                    planta = planta,
                    isFavorite = favoritos.value.contains(planta.nombreComun),
                    onFavoriteClick = {
                        if (favoritos.value.contains(planta.nombreComun)) {
                            favoritosManager.removerFavorito(planta.nombreComun ?: "")
                        } else {
                            favoritosManager.agregarFavorito(planta.nombreComun ?: "")
                        }
                        favoritos.value = favoritosManager.obtenerFavoritos()
                    },
                    onClick = { navController.navigate("detalle/$globalIndex") }
                )
            }
        }
    }
}

@Composable
fun PlantaListCard(
    planta: Planta,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.clickable(onClick = onClick)) {
            AsyncImage(
                model = planta.imagenUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(150.dp).background(PrimaryGreen.copy(alpha = 0.1f))
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(planta.nombreComun ?: "Planta", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkText, modifier = Modifier.weight(1f))
                    IconButton(onClick = onFavoriteClick, modifier = Modifier.size(40.dp)) {
                        Icon(
                            if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = null,
                            tint = if (isFavorite) Color.Red else Sage,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(planta.nombreCientifico ?: "", fontSize = 14.sp, color = Sage)
                Spacer(modifier = Modifier.height(8.dp))
                Text(planta.familia ?: "", fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleHierbaScreen(
    navController: NavController,
    viewModel: PlantasViewModel,
    favoritosManager: FavoritosManager,
    plantaIndex: Int
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val planta = if (plantaIndex < uiState.plantas.size) uiState.plantas[plantaIndex] else null
    var isFavorite by remember {
        mutableStateOf(planta?.nombreComun?.let { favoritosManager.esFavorito(it) } == true)
    }

    Scaffold(
        containerColor = BackgroundLight,
        bottomBar = { AppBottomNavigation(1, navController) }
    ) { padding ->
        if (planta != null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                item {
                    Box {
                        AsyncImage(
                            model = planta.imagenUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(250.dp).background(PrimaryGreen.copy(alpha = 0.1f))
                        )
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier.padding(16.dp).background(Color.White.copy(alpha = 0.7f), CircleShape)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = DarkText)
                        }
                    }
                }
                item {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(planta.nombreComun ?: "Planta", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkText)
                                Text(planta.nombreCientifico ?: "", fontSize = 14.sp, color = Sage)
                            }
                            IconButton(onClick = {
                                isFavorite = !isFavorite
                                if (isFavorite) favoritosManager.agregarFavorito(planta.nombreComun ?: "")
                                else favoritosManager.removerFavorito(planta.nombreComun ?: "")
                            }) {
                                Icon(
                                    if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (isFavorite) Color.Red else Sage,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Familia: ${planta.familia ?: "N/A"}", fontSize = 16.sp, color = Sage)
                        Text("Origen: ${planta.origen ?: "N/A"}", fontSize = 16.sp, color = Sage)
                        Text("Hábitat: ${planta.habitat ?: "N/A"}", fontSize = 16.sp, color = Sage)
                        Spacer(modifier = Modifier.height(24.dp))

                        if (!planta.descripcionUso.isNullOrBlank()) {
                            Text("Descripción de Uso", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Earth)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(planta.descripcionUso!!, fontSize = 16.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        if (!planta.manejo.isNullOrBlank()) {
                            Text("Manejo", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Earth)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(planta.manejo!!, fontSize = 16.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        if (!planta.formaDeVida.isNullOrBlank()) {
                            Text("Forma de Vida", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Earth)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(planta.formaDeVida!!, fontSize = 16.sp, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        val categorias = listOfNotNull(
                            planta.categoria1, planta.categoria2, planta.categoria3,
                            planta.categoria4, planta.categoria5, planta.categoria6,
                            planta.categoria7, planta.categoria8, planta.categoria9,
                            planta.categoria10, planta.categoria11
                        ).filter { it.isNotBlank() }

                        if (categorias.isNotEmpty()) {
                            Text("Categorías", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Earth)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categorias.take(3).forEach { categoria ->
                                    FilterChipItem(categoria, true)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisFavoritosScreen(
    navController: NavController,
    viewModel: PlantasViewModel,
    favoritosManager: FavoritosManager
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favoritos = remember { mutableStateOf(favoritosManager.obtenerFavoritos()) }

    LaunchedEffect(Unit) {
        viewModel.cargarPlantas()
    }

    val plantasFavoritas = remember(favoritos.value, uiState.plantas) {
        uiState.plantas.filter { favoritos.value.contains(it.nombreComun) }
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = { Text("Mi Jardín", fontWeight = FontWeight.Bold, color = Earth) },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundLight)
                )
            }
        },
        bottomBar = { AppBottomNavigation(3, navController) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (plantasFavoritas.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.LocalFlorist,
                                contentDescription = null,
                                tint = Sage.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No hay plantas favoritas", fontSize = 18.sp, color = Sage)
                            Text("Agrega plantas a tus favoritos", fontSize = 14.sp, color = Sage.copy(alpha = 0.7f))
                        }
                    }
                }
            } else {
                items(plantasFavoritas.size) { index ->
                    val planta = plantasFavoritas[index]
                    val globalIndex = uiState.plantas.indexOf(planta)
                    PlantaFavoritoCard(
                        planta = planta,
                        onRemoveFavorite = {
                            favoritosManager.removerFavorito(planta.nombreComun ?: "")
                            favoritos.value = favoritosManager.obtenerFavoritos()
                        },
                        onClick = { navController.navigate("detalle/$globalIndex") }
                    )
                }
            }
        }
    }
}

@Composable
fun PlantaFavoritoCard(
    planta: Planta,
    onRemoveFavorite: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clickable(onClick = onClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(PrimaryGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.LocalFlorist,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(planta.nombreComun ?: "Planta", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(planta.nombreCientifico ?: "", color = Sage, fontSize = 14.sp)
            }
            IconButton(onClick = onRemoveFavorite) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.Red)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConsejosSaludScreen(navController: NavController) {
    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Consejos de Salud", color = Earth, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BackgroundLight)
            )
        },
        bottomBar = { AppBottomNavigation(2, navController) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Text("Consejos para su Bienestar", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Earth)
                Text("Aprenda a almacenar sus hierbas de forma segura.", fontSize = 16.sp, color = Color.DarkGray)
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Inventory2, contentDescription = null, tint = PrimaryGreen)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Cómo almacenar", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("1. Guarde en lugar fresco y oscuro.\n2. Frascos de vidrio.\n3. Etiquete con fecha.", lineHeight = 24.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiPerfilScreen(navController: NavController) {
    Scaffold(containerColor = BackgroundLight, bottomBar = { AppBottomNavigation(4, navController) }) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item { Spacer(modifier = Modifier.height(24.dp)) }
            item {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(PrimaryGreen.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(60.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Usuario Herbal", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Text("Amante de la naturaleza", fontSize = 16.sp, color = Sage)
                Spacer(modifier = Modifier.height(32.dp))
            }
            item {
                PerfilOptionItem(Icons.Default.Settings, "Configuración")
                PerfilOptionItem(Icons.Default.Notifications, "Notificaciones")
                PerfilOptionItem(Icons.Default.Accessibility, "Accesibilidad")
                PerfilOptionItem(Icons.Default.Help, "Ayuda y Soporte")
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEAEA), contentColor = Color.Red),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Cerrar Sesión", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    }
}

@Composable
fun PerfilOptionItem(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Earth)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, fontSize = 18.sp, color = DarkText, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Sage)
    }
}

@Composable
fun AppBottomNavigation(selectedIndex: Int, navController: NavController) {
    val context = LocalContext.current
    NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
        val items = listOf(
            Triple("Inicio", Icons.Default.Home, "inicio"),
            Triple("Buscar", Icons.Default.Search, "hierbas"),
            Triple("Consejos", Icons.Default.Lightbulb, "consejos"),
            Triple("Jardín", Icons.Default.LocalFlorist, "jardin"),
            Triple("Perfil", Icons.Default.Person, "perfil"),
            Triple("Videos", Icons.Default.PlayCircle, "videos")
        )
        items.forEachIndexed { index, (label, icon, route) ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = {
                    if (selectedIndex != index) {
                        if (route == "videos") {
                            context.startActivity(Intent(context, VideosActivity::class.java))
                        } else {
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal
                    )
                },
                alwaysShowLabel = false,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PrimaryGreen,
                    selectedTextColor = DarkText,
                    unselectedIconColor = Sage,
                    unselectedTextColor = Sage,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}

@Composable
fun FilterChipItem(text: String, isSelected: Boolean) {
    Surface(
        color = if (isSelected) PrimaryGreen else Color.White,
        shape = RoundedCornerShape(50),
        border = if (!isSelected) BorderStroke(1.dp, Sage.copy(alpha = 0.3f)) else null,
        modifier = Modifier.clickable { }
    ) {
        Text(
            text = text,
            color = if (isSelected) DarkText else Sage,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
        )
    }
}

@Composable
fun AccessibilityFab() {
    Surface(
        shape = CircleShape,
        color = Sage,
        border = BorderStroke(4.dp, Color.White),
        modifier = Modifier.size(64.dp),
        shadowElevation = 8.dp,
        onClick = { }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Default.FormatSize, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
    }
}