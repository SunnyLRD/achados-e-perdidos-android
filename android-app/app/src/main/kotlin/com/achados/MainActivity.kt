package com.achados

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.achados.ui.AchadosTheme
import com.achados.ui.CadastroScreen
import com.achados.ui.DetalhesScreen
import com.achados.ui.ListaScreen
import com.achados.ui.LoginScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AchadosTheme {
                AchadosApp()
            }
        }
    }
}

@Composable
fun AchadosApp(vm: AchadosViewModel = viewModel()) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = "lista") {
        composable("lista") {
            ListaScreen(
                vm = vm,
                onAbrir = { id -> nav.navigate("detalhes/$id") },
                onCadastrar = {
                    if (vm.usuario.value == null) nav.navigate("login") else nav.navigate("cadastro")
                },
                onEntrar = { nav.navigate("login") },
            )
        }
        composable("login") {
            LoginScreen(vm = vm, onVoltar = { nav.popBackStack() })
        }
        composable("cadastro") {
            CadastroScreen(vm = vm, onVoltar = { nav.popBackStack() })
        }
        composable(
            route = "detalhes/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }),
        ) { entrada ->
            val id = entrada.arguments?.getLong("id") ?: 0L
            DetalhesScreen(vm = vm, id = id, onVoltar = { nav.popBackStack() })
        }
    }
}
