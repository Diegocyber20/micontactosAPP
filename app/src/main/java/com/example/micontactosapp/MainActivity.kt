package com.example.micontactosapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.micontactosapp.ui.ContactDetailScreen
import com.example.micontactosapp.ui.ContactListScreen
import com.example.micontactosapp.ui.FavoriteListScreen
import com.example.micontactosapp.ui.theme.MicontactosAPPTheme
import com.example.micontactosapp.viewmodel.ContactViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MicontactosAPPTheme {
                ContactApp()
            }
        }
    }
}

@Composable
fun ContactApp() {
    val navController = rememberNavController()
    val viewModel: ContactViewModel = viewModel()

    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            ContactListScreen(
                viewModel = viewModel,
                onAddContact = { navController.navigate("detail") },
                onEditContact = { id -> navController.navigate("detail/$id") },
                onGoToFavorites = { navController.navigate("favorites") }
            )
        }
        composable("favorites") {
            FavoriteListScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEditContact = { id -> navController.navigate("detail/$id") }
            )
        }
        composable("detail") {
            ContactDetailScreen(
                viewModel = viewModel,
                contactId = null,
                onBack = { navController.popBackStack() }
            )
        }
        composable("detail/{contactId}") { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId")
            ContactDetailScreen(
                viewModel = viewModel,
                contactId = contactId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
