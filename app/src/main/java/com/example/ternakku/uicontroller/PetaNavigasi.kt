package com.example.ternakku.uicontroller

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.view.HalamanDetail
import com.example.ternakku.view.HalamanEdit
import com.example.ternakku.view.HalamanEntry
import com.example.ternakku.view.HalamanHome
import com.example.ternakku.view.HalamanLogin
import com.example.ternakku.view.HalamanRegister
import com.example.ternakku.viewmodel.PenyediaanViewModel
import com.example.ternakku.viewmodel.SessionViewModel

private val halamanPublik = setOf(DestinasiLogin.route, DestinasiRegister.route)

@Composable
fun PetaNavigasi(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = viewModel(factory = PenyediaanViewModel.Factory)
) {
    val isLoggedIn by sessionViewModel.isLoggedIn.collectAsStateWithLifecycle()

    val loggedIn = isLoggedIn
    if (loggedIn == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val startDestination = remember { if (loggedIn) DestinasiHome.route else DestinasiLogin.route }

    LaunchedEffect(loggedIn) {
        val current = navController.currentDestination?.route
        if (loggedIn && current != null && current in halamanPublik) {
            navController.navigate(DestinasiHome.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        } else if (!loggedIn && current != null && current !in halamanPublik) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onNavigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                sessionViewModel = sessionViewModel,
                onAddClick = { navController.navigate(DestinasiEntry.route) },
                onItemClick = { id -> navController.navigate("${DestinasiDetail.route}/$id") },
                onEditClick = { id -> navController.navigate("${DestinasiEdit.route}/$id") }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanDetail(
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate("${DestinasiEdit.route}/$id") }
            )
        }

        composable(DestinasiEntry.route) {
            HalamanEntry(navigateBack = { navController.popBackStack() })
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanEdit(navigateBack = { navController.popBackStack() })
        }
    }
}