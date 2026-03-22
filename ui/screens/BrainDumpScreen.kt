package hr.ferit.emanuelflorijan.emiapp.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrainDumpScreen(navController: NavController) {
    val context = LocalContext.current
    val sharedPreferences = remember {
        context.getSharedPreferences("brain_dump_prefs", Context.MODE_PRIVATE)
    }

    // Format današnjeg datuma
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayDate = dateFormat.format(Date())

    // Učitavanje spremljenog teksta i datuma
    var text by remember {
        mutableStateOf(sharedPreferences.getString("dump_text", "") ?: "")
    }

    // Logika za brisanje na kraju dana
    LaunchedEffect(Unit) {
        val lastSavedDate = sharedPreferences.getString("last_date", "")
        if (lastSavedDate != todayDate) {
            // Ako je novi dan, brišemo tekst
            text = ""
            sharedPreferences.edit().putString("dump_text", "").putString("last_date", todayDate).apply()
        }
    }

    // Funkcija za spremanje promjena
    fun saveText(newText: String) {
        text = newText
        sharedPreferences.edit()
            .putString("dump_text", newText)
            .putString("last_date", todayDate)
            .apply()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Brain Dump", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E1E1E) // Tamna pozadina kao na slici
                )
            )
        },
        containerColor = Color(0xFF121212) // Tamna pozadina
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Upozorenje na sredini (ili pri vrhu da ne smeta pisanju)
            Text(
                text = "Sve na ovome screenu se briše na kraju dana.",
                color = Color.Gray.copy(alpha = 0.7f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Prostor za pisanje
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1E1E1E), shape = MaterialTheme.shapes.medium)
                    .padding(16.dp)
            ) {
                if (text.isEmpty()) {
                    Text(
                        text = "Ovdje izbacite sve svoje misli...",
                        color = Color.Gray,
                        style = TextStyle(fontSize = 16.sp)
                    )
                }

                BasicTextField(
                    value = text,
                    onValueChange = { saveText(it) },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    ),
                    cursorBrush = SolidColor(Color.White),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}