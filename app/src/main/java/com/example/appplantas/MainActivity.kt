package com.example.appplantas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.appplantas.ui.theme.AppPlantasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppPlantasTheme {
                val navController = rememberNavController()
                val plantasViewModel: PlantasViewModel = viewModel()
                val favoritosManager = FavoritosManager(this)
                
                NavHost(navController = navController, startDestination = "inicio") {
                    composable("inicio") { InicioScreen(navController, plantasViewModel, favoritosManager) }
                    composable("hierbas") { HierbasMedicinalesScreen(navController, plantasViewModel, favoritosManager) }
                    composable("consejos") { ConsejosSaludScreen(navController) }
                    composable("jardin") { MisFavoritosScreen(navController, plantasViewModel, favoritosManager) }
                    composable("perfil") { MiPerfilScreen(navController) }
                    composable("detalle/{plantaIndex}") { backStackEntry ->
                        val index = backStackEntry.arguments?.getString("plantaIndex")?.toIntOrNull() ?: 0
                        DetalleHierbaScreen(navController, plantasViewModel, favoritosManager, index)
                    }
                }
            }
        }
    }
}
