package hr.ferit.emanuelflorijan.emiapp.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import hr.ferit.emanuelflorijan.emiapp.data.StuckProblem
import hr.ferit.emanuelflorijan.emiapp.ui.theme.DarkCardBackground
import hr.ferit.emanuelflorijan.emiapp.ui.theme.DenimBlue

@Composable
fun HelpScreen(navController: NavController) {
    val problems = listOf(
        StuckProblem(
            "Prokrastiniram",
            "3-2-1 Metoda & Razbijanje zadatka",
            "Metoda: Odbrojavaj 3, 2, 1 i kreni bez razmišljanja.\n\nRješenja:\n- Ubij distrakcije (mobitel u drugu sobu).\n- Razbij zadatak na smiješno male dijelove.\n- Isključi razmišljanje i samo počni mehanički.\n\nZašto? Mozak se boji velikih zadataka (strah od neuspjeha), ali akcija stvara motivaciju, ne obrnuto."
        ),
        StuckProblem(
            "Umoran sam",
            "Hladna voda & Power nap",
            "Rješenja:\n- Umij se ledenom vodom (šokira živčani sustav).\n- Power nap: točno 10-20 min (ne duže da ne uđeš u duboki san).\n- Prošetaj ili lagana tjelovježba za protok krvi.\n\nZnanost: Umor je često signal dosade ili stagnacije, a ne fizičke iscrpljenosti."
        ),
        StuckProblem(
            "Pod stresom sam",
            "Physiological sigh (Fiziološki uzdah)",
            "Rješenja:\n- Pazi na disanje.\n- Tehnika: Dvostruki udah kroz nos (dugi pa kratki) i spori izdah kroz usta. Ponovi 1-3 min.\n\nZnanost: Ovo direktno smiruje amigdalu i aktivira parasimpatički sustav brže od bilo čega drugog."
        ),
        StuckProblem(
            "Ne mogu se fokusirati",
            "Mikro meditacija",
            "Rješenja:\n- Zatvori oči na 3-5 minuta.\n- Fokusiraj se samo na dodir zraka u nosnicama.\n\nZašto? Fokus je poput mišića, meditacija ga resetira kad je 'pregrijan'."
        ),
        StuckProblem(
            "Digitalni zamor",
            "Sensory Reset",
            "Rješenja:\n- 2-5 minuta potpune tišine.\n- Gledaj u daljinu (kroz prozor) da opustiš cilijarne mišiće oka.\n- Bez ekrana!"
        ),
        StuckProblem(
            "Priming pažnje",
            "Jasna namjera",
            "Rješenja:\n- Reci u sebi: 'Sljedećih 25 min radim samo X i ništa drugo'.\n- Ovo postavlja mentalnu granicu i smanjuje 'decision fatigue'."
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }
            Text(
                text = "Što te muči?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(problems) { problem ->
                ExpandableProblemCard(problem)
            }
        }
    }
}

@Composable
fun ExpandableProblemCard(problem: StuckProblem) {
    var expanded by remember { mutableStateOf(false) }


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = if (expanded) DenimBlue else DarkCardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = problem.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RJEŠENJE: ${problem.solution}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color(0xFF81D4FA),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = problem.details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}