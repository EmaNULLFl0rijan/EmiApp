package hr.ferit.emanuelflorijan.emiapp.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import hr.ferit.emanuelflorijan.emiapp.data.DailyChallengesRepository
import hr.ferit.emanuelflorijan.emiapp.data.Rarity
import hr.ferit.emanuelflorijan.emiapp.ui.theme.AccentColor
import hr.ferit.emanuelflorijan.emiapp.ui.theme.InputFieldColor
import hr.ferit.emanuelflorijan.emiapp.ui.theme.TextPrimaryDark
import hr.ferit.emanuelflorijan.emiapp.ui.theme.TextSecondaryDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AwardsPoolScreen(navController: NavController) {
    val context = LocalContext.current
    val repository = remember { DailyChallengesRepository(context) }

    val rarities = remember { listOf(Rarity.COMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    val selectedRarity = rarities[selectedIndex]

    var pool by remember(selectedRarity) { mutableStateOf(repository.getAwardsPool(selectedRarity)) }

    var newAwardText by remember { mutableStateOf("") }

    var showEditDialog by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableIntStateOf(-1) }
    var editingText by remember { mutableStateOf("") }

    fun reloadPool() {
        pool = repository.getAwardsPool(selectedRarity)
    }

    val rarityColor = when (selectedRarity) {
        Rarity.COMMON -> Color(0xFFBDBDBD)
        Rarity.RARE -> Color(0xFF64B5F6)
        Rarity.EPIC -> Color(0xFFBA68C8)
        Rarity.LEGENDARY -> Color(0xFFFFD54F)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Uredi Nagrade", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212))
            )
        },
        containerColor = Color(0xFF121212)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp)
        ) {
            TabRow(
                selectedTabIndex = selectedIndex,
                containerColor = Color(0xFF1E1E1E),
                contentColor = Color.White
            ) {
                rarities.forEachIndexed { index, rarity ->
                    Tab(
                        selected = selectedIndex == index,
                        onClick = {
                            selectedIndex = index
                            pool = repository.getAwardsPool(rarities[index])
                        },
                        text = { Text(rarity.name, fontSize = 8.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Uređuješ: ",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Text(
                    text = selectedRarity.name,
                    color = rarityColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${pool.size} nagrada",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Add new award
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newAwardText,
                    onValueChange = { newAwardText = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Dodaj novu nagradu") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryDark,
                        unfocusedTextColor = TextPrimaryDark,
                        focusedBorderColor = AccentColor,
                        unfocusedBorderColor = TextSecondaryDark,
                        cursorColor = AccentColor,
                        focusedContainerColor = InputFieldColor,
                        unfocusedContainerColor = InputFieldColor
                    )
                )
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        repository.addAwardToPool(selectedRarity, newAwardText)
                        newAwardText = ""
                        reloadPool()
                        Toast.makeText(context, "Uspješno dodano", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Dodaj")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (pool.isEmpty()) {
                Text(
                    text = "Bazen nagrada je prazan. Dodaj barem jednu nagradu koju želiš.",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    itemsIndexed(pool) { index, text ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1E1E1E))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = text,
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    editingIndex = index
                                    editingText = text
                                    showEditDialog = true
                                }
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                            }
                            IconButton(
                                onClick = {
                                    repository.removeAwardFromPool(selectedRarity, index)
                                    reloadPool()
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        repository.updateAwardInPool(selectedRarity, editingIndex, editingText)
                        showEditDialog = false
                        reloadPool()
                        Toast.makeText(context, "Uspješno spremljeno", Toast.LENGTH_SHORT).show()
                    }
                ) { Text("Spremi") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Odustani") }
            },
            title = { Text("Uredi nagradu") },
            text = {
                OutlinedTextField(
                    value = editingText,
                    onValueChange = { editingText = it },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimaryDark,
                    unfocusedTextColor = TextPrimaryDark,
                    focusedBorderColor = AccentColor,
                    unfocusedBorderColor = TextSecondaryDark,
                    cursorColor = AccentColor,
                    focusedContainerColor = InputFieldColor,
                    unfocusedContainerColor = InputFieldColor
                )
                )
            },
            containerColor = Color(0xFF1E1E1E),
            titleContentColor = Color.White,
            textContentColor = Color.White
        )
    }
}