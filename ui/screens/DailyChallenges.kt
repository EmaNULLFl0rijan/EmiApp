package hr.ferit.emanuelflorijan.emiapp.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import hr.ferit.emanuelflorijan.emiapp.data.DailyChallengesRepository
import hr.ferit.emanuelflorijan.emiapp.data.Rarity
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Edit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyChallengesScreen(navController: NavController) {
    val context = LocalContext.current
    val repository = remember { DailyChallengesRepository(context) }

    var challenges by remember { mutableStateOf(repository.getChallenges()) }
    var awards by remember { mutableStateOf(repository.getEarnedAwards()) }
    var weeklyScore by remember { mutableIntStateOf(repository.getWeeklyScore()) }
    val bestScore = repository.getBestScore()

    val completedCount = challenges.count { it.isDone }
    val progress = if (challenges.isNotEmpty()) completedCount.toFloat() / challenges.size else 0f
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dnevni Izazovi", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate("awardsPool") }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit awards pool", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212))
            )
        },
        containerColor = Color(0xFF121212),
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🏆 PR: $bestScore",
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Tjedni Score: $weeklyScore",
                    color = Color(0xFF81D4FA),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(bottomEnd = 8.dp, bottomStart = 8.dp)),
                color = Color(0xFF81D4FA),
                trackColor = Color.DarkGray
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Današnji izazovi", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)

                        IconButton(
                            onClick = {
                                if (repository.forceReloadChallenges()) {
                                    challenges = repository.getChallenges()
                                }
                            },
                            enabled = completedCount == 0
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Zanovi izazove",
                                tint = if (completedCount == 0) Color.White else Color.DarkGray
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(challenges) { challenge ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                            .clickable {
                                if (!challenge.isDone) {
                                    repository.completeChallenge(challenge.id)
                                    challenges = repository.getChallenges()
                                    awards = repository.getEarnedAwards()
                                    weeklyScore = repository.getWeeklyScore()
                                }
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (challenge.isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (challenge.isDone) Color(0xFF81C784) else Color.Gray,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = challenge.text,
                            color = if (challenge.isDone) Color.Gray else Color.White,
                            textDecoration = if (challenge.isDone) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f),
                            fontSize = 16.sp
                        )
                        Text(
                            text = "+${challenge.points} pts",
                            color = if (challenge.isDone) Color.Gray else Color(0xFFFFD54F),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Tvoje Nagrade", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (awards.isEmpty()) {
                        Text("Dovrši izazove da dobiješ nagrade!", color = Color.Gray, fontSize = 14.sp)
                    }
                }

                items(awards.reversed()) { award ->
                    val rarityColor = when(award.rarity) {
                        Rarity.COMMON -> Color(0xFFBDBDBD)
                        Rarity.RARE -> Color(0xFF64B5F6)
                        Rarity.EPIC -> Color(0xFFBA68C8)
                        Rarity.LEGENDARY -> Color(0xFFFFD54F)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                            .clickable {
                                repository.claimAward(award.id)
                                awards = repository.getEarnedAwards()
                            }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (award.isClaimed) Icons.Default.CheckCircle else Icons.Default.CardGiftcard,
                            contentDescription = null,
                            tint = if (award.isClaimed) Color.DarkGray else rarityColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = award.text,
                            color = if (award.isClaimed) Color.DarkGray else Color.White,
                            textDecoration = if (award.isClaimed) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f),
                            fontSize = 16.sp
                        )
                        Text(
                            text = award.rarity.name,
                            color = if (award.isClaimed) Color.DarkGray else rarityColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}