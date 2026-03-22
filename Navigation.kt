package hr.ferit.emanuelflorijan.emiapp

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import hr.ferit.emanuelflorijan.emiapp.data.DataRepository
import hr.ferit.emanuelflorijan.emiapp.ui.screens.*

@Composable
fun MainApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val repository = remember { DataRepository(context) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") { HomeScreen(navController, repository) }
            composable("todo") { ToDoScreen(navController, repository) }
            composable("help") { HelpScreen(navController) }
            composable("brainDump") { BrainDumpScreen(navController) }
            composable("dailyChallenges") { DailyChallengesScreen(navController) }
            composable("awardsPool") { AwardsPoolScreen(navController) }
        }
    }
}