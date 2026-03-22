package hr.ferit.emanuelflorijan.emiapp.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AddReaction
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import hr.ferit.emanuelflorijan.emiapp.data.DataRepository
import kotlin.random.Random

@Composable
fun HomeScreen(navController: NavController, repository: DataRepository) {
    val context = LocalContext.current
    val prefs = remember {
        context.getSharedPreferences("user_prefs", android.content.Context.MODE_PRIVATE)
    }

    var currentNote by remember { mutableStateOf("") }
    var userName by remember { mutableStateOf(prefs.getString("user_name", "Korisnik") ?: "Korisnik") }
    var showNameDialog by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf("") }

    val dailyRepo = remember {
        hr.ferit.emanuelflorijan.emiapp.data.DailyChallengesRepository(context)
    }
    val streak = dailyRepo.getStreak()

    LaunchedEffect(Unit) {
        currentNote = repository.getCurrentRotatedNote()

        if (userName == "Korisnik") {
            tempName = ""
            showNameDialog = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SpaceBackground()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 26.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Pozdrav,",
                        color = Color.White.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = userName,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.combinedClickable(
                            onClick = {},
                            onDoubleClick = {
                                tempName = if (userName == "Korisnik") "" else userName
                                showNameDialog = true
                            }
                        )
                    )
                }

                Text(
                    text = "$streak day streak",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            NoteOfDayCard(
                noteText = currentNote.ifEmpty { "Učitavanje..." }
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Brzi pristup",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    QuickCard(
                        title = "To Do",
                        icon = Icons.Default.CheckBox,
                        gradient = Brush.verticalGradient(
                            listOf(Color(0xFF263246), Color(0xFF141B26))
                        ),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("todo") }
                    )

                    QuickCard(
                        title = "Pomoć",
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        gradient = Brush.verticalGradient(
                            listOf(Color(0xFF263246), Color(0xFF141B26))
                        ),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("help") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    QuickCard(
                        title = "BrainDump",
                        icon = Icons.Default.AddReaction,
                        gradient = Brush.verticalGradient(
                            listOf(Color(0xFF263246), Color(0xFF141B26))
                        ),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("brainDump") }
                    )

                    QuickCard(
                        title = "Dnevni Izazovi",
                        icon = Icons.Default.Analytics,
                        gradient = Brush.verticalGradient(
                            listOf(Color(0xFFB4442D), Color(0xFF6E2320))
                        ),
                        modifier = Modifier.weight(1f),
                        onClick = { navController.navigate("dailyChallenges") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }

        if (showNameDialog) {
            var showError by remember { mutableStateOf(false) }

            AlertDialog(
                onDismissRequest = {
                    // dialog ostaje otvoren ako se klikne izvan njega
                },
                containerColor = Color.Black,
                titleContentColor = Color.White,
                textContentColor = Color.White,

                title = {
                    Column {
                        Text("Upiši svoje ime")

                        Text(
                            text = "Možeš ga kasnije promijeniti dvoklikom na ime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                    }
                },

                text = {
                    Column {
                        OutlinedTextField(
                            value = tempName,
                            onValueChange = {
                                tempName = it
                                showError = false
                            },
                            singleLine = true,
                            isError = showError,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                errorTextColor = Color.White,

                                focusedBorderColor = Color.White,
                                unfocusedBorderColor = Color.Gray,
                                errorBorderColor = Color.Red,

                                focusedLabelColor = Color.White,
                                unfocusedLabelColor = Color.LightGray,
                                errorLabelColor = Color.Red,

                                cursorColor = Color.White,
                                errorCursorColor = Color.White,

                                focusedContainerColor = Color.Black,
                                unfocusedContainerColor = Color.Black,
                                errorContainerColor = Color.Black
                            )
                        )

                        if (showError) {
                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Ime mora imati barem 3 znaka.",
                                color = Color.Red,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },

                confirmButton = {
                    TextButton(
                        onClick = {
                            val name = tempName.trim()

                            if (name.length < 3) {
                                showError = true
                            } else {
                                userName = name

                                prefs.edit()
                                    .putString("user_name", name)
                                    .apply()

                                showNameDialog = false
                            }
                        }
                    ) {
                        Text("Spremi")
                    }
                },

                dismissButton = {
                    TextButton(
                        onClick = {
                            showNameDialog = false
                        }
                    ) {
                        Text("Odustani")
                    }
                }
            )
        }
    }
}

@Composable
private fun NoteOfDayCard(noteText: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF253451).copy(alpha = 0.78f),
                            Color(0xFF121927).copy(alpha = 0.78f)
                        )
                    )
                )
        ) {
            StarOverlay(alpha = 0.12f)

            Icon(
                imageVector = Icons.Default.FormatQuote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.32f),
                modifier = Modifier
                    .size(86.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = 8.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "BILJEŠKA DANA",
                    color = Color.White.copy(alpha = 0.70f),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    style = MaterialTheme.typography.labelMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = noteText,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun QuickCard(
    title: String,
    icon: ImageVector,
    gradient: Brush,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(110.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(18.dp))
                .background(gradient)
                .padding(14.dp)
        ) {
            StarOverlay(alpha = 0.10f)

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(22.dp)
            )

            Text(
                text = title,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}

@Composable
private fun SpaceBackground() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0B1020), Color(0xFF05070D)),
                    center = Offset.Unspecified,
                    radius = 1200f
                )
            )
    ) {
        StarOverlay(alpha = 0.65f)
    }
}

@Composable
private fun StarOverlay(alpha: Float) {
    val seed = remember { 1337 }
    val stars = remember {
        val rnd = Random(seed)
        List(140) {
            Star(
                x = rnd.nextFloat(),
                y = rnd.nextFloat(),
                r = (0.6f + rnd.nextFloat() * 1.9f),
                a = (0.10f + rnd.nextFloat() * 0.75f)
            )
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        stars.forEach { s ->
            drawCircle(
                color = Color.White.copy(alpha = s.a * alpha),
                radius = s.r,
                center = Offset(size.width * s.x, size.height * s.y)
            )
        }
    }
}

private data class Star(val x: Float, val y: Float, val r: Float, val a: Float)