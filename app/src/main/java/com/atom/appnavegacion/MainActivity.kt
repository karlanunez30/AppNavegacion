package com.atom.appnavegacion

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(color = MaterialTheme.colorScheme.background) {
                AppNavigation()
            }
        }
    }
}

object Rutas {
    const val A = "pantallaA"
    const val B = "pantallaB"
    const val C = "pantallaC"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Rutas.A
    ) {
        composable(Rutas.A) {
            PantallaA(
                onNombreClick = { nombre ->
                    // Mandamos el nombre a la pantalla B
                    val safe = Uri.encode(nombre)
                    navController.navigate("${Rutas.B}/$safe")
                }
            )
        }

        composable(
            route = "${Rutas.B}/{nombre}",
            arguments = listOf(navArgument("nombre") { type = NavType.StringType })
        ) { backStackEntry ->
            val nombreRecibido = backStackEntry.arguments?.getString("nombre") ?: "Desconocido"
            PantallaB(
                nombre = nombreRecibido,
                onIrC = { navController.navigate(Rutas.C) },
                onAtras = { navController.popBackStack() }
            )
        }

        composable(Rutas.C) {
            PantallaC(
                onRegresarInicioLimpiando = {
                    // Limpia back stack y regresa a A
                    navController.navigate(Rutas.A) {
                        popUpTo(Rutas.A) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onAtras = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun PantallaA(onNombreClick: (String) -> Unit) {
    val nombres = listOf(
        "Adolfo", "Josmar", "Diego", "Wendy", "Ruby", "Georgina"
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pantalla A (Lista)", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text("Toca un nombre para ir a Pantalla B", fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(nombres) { nombre ->
                Text(
                    text = "• $nombre",
                    fontSize = 18.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNombreClick(nombre) }
                        .padding(12.dp)
                )
            }
        }
    }
}

@Composable
fun PantallaB(nombre: String, onIrC: () -> Unit, onAtras: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pantalla B (Detalle)", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Text("Nombre recibido:", fontSize = 14.sp)
        Text(nombre, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))

        Button(onClick = onIrC) {
            Text("Ir a Pantalla C")
        }

        Spacer(Modifier.height(10.dp))

        Button(onClick = onAtras) {
            Text("Atrás")
        }
    }
}

@Composable
fun PantallaC(onRegresarInicioLimpiando: () -> Unit, onAtras: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pantalla C (Confirmación)", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(14.dp))
        Text("✅ Proceso finalizado", fontSize = 18.sp)
        Spacer(Modifier.height(20.dp))

        Button(onClick = onRegresarInicioLimpiando) {
            Text("Regresar al inicio (limpiar back stack)")
        }

        Spacer(Modifier.height(10.dp))

        Button(onClick = onAtras) {
            Text("Atrás")
        }
    }
}