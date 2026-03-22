package hr.ferit.emanuelflorijan.emiapp.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import hr.ferit.emanuelflorijan.emiapp.data.DataRepository
import hr.ferit.emanuelflorijan.emiapp.data.Rarity
import hr.ferit.emanuelflorijan.emiapp.data.TodoItem
import hr.ferit.emanuelflorijan.emiapp.ui.theme.AccentColor
import hr.ferit.emanuelflorijan.emiapp.ui.theme.CheckGreen
import hr.ferit.emanuelflorijan.emiapp.ui.theme.DarkBackground
import hr.ferit.emanuelflorijan.emiapp.ui.theme.DarkSurface
import hr.ferit.emanuelflorijan.emiapp.ui.theme.InputFieldColor
import hr.ferit.emanuelflorijan.emiapp.ui.theme.TextPrimaryDark
import hr.ferit.emanuelflorijan.emiapp.ui.theme.TextSecondaryDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

fun rarityColor(rarity: Rarity) = when (rarity) {
    Rarity.COMMON -> Color(0xFFBDBDBD)
    Rarity.RARE -> Color(0xFF64B5F6)
    Rarity.EPIC -> Color(0xFFBA68C8)
    Rarity.LEGENDARY -> Color(0xFFFFD54F)
}

private data class ConfettiPiece(
    val xFraction: Float,
    val size: Float,
    val color: Color,
    val startOffset: Float,
    val sway: Float,
    val rotation: Float
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ToDoScreen(navController: NavController, repository: DataRepository) {
    val dailyRepo =
        remember { hr.ferit.emanuelflorijan.emiapp.data.DailyChallengesRepository(navController.context) }
    val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

    var todoList by remember { mutableStateOf(repository.getTodos()) }
    var newTodoText by remember { mutableStateOf("") }

    var showTips by remember { mutableStateOf(false) }
    var editingTaskId by remember { mutableStateOf<Any?>(null) }
    var editingTaskText by remember { mutableStateOf("") }

    var remainingRandomAwards by remember { mutableIntStateOf(dailyRepo.getRandomAwardRemainingToday()) }
    var showRandomAwardDialog by remember { mutableStateOf(false) }
    var showAwardProbabilitiesDialog by remember { mutableStateOf(false) }
    var lastRandomAward by remember {
        mutableStateOf<hr.ferit.emanuelflorijan.emiapp.data.EarnedAward?>(null)
    }

    val keyboardController = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val tipsScrollState = rememberScrollState()
    var showConfetti by remember { mutableStateOf(false) }

    LaunchedEffect(showConfetti) {
        if (showConfetti) {
            delay(1800)
            showConfetti = false
        }
    }

    var draggingItemIndex by remember { mutableStateOf<Int?>(null) }
    var draggingItemOffset by remember { mutableFloatStateOf(0f) }

    fun updateTodos(newList: List<TodoItem>) {
        todoList = newList
        repository.saveTodos(newList)
    }

    fun moveItem(fromIndex: Int, toIndex: Int) {
        if (toIndex in todoList.indices && fromIndex in todoList.indices) {
            val mutableList = todoList.toMutableList()
            Collections.swap(mutableList, fromIndex, toIndex)
            updateTodos(mutableList)
        }
    }

    val tipsText = """
        1️⃣ Rastavi zadatak na smiješno male korake
        Primjer: ne “Uči mreže”, nego “Otvori PDF”, “Pročitaj 1 stranicu”.
        Zašto:
        Mozak oslobađa dopamin pri percipiranom napretku, ne samo pri završetku (Progress Principle – Amabile, 2011). 
        Mali koraci = više “dopamine hits”.

        2️⃣ Nagradi akciju, ne rezultat
        Primjer: nakon 10 min rada, ne tek nakon 2 sata.
        Zašto:
        Dopamin se oslobađa za ponašanje koje vodi nagradi, ne za samu nagradu (Schultz, 1997). To gradi naviku.

        3️⃣ Piši zadatke kao akcije, ne kao kategorije
        ❌ “Programiranje”
        ✅ “Napiši funkciju za login”
        Zašto:
        Mozak reagira na jasne motorne naredbe, ne apstraktne koncepte.

        4️⃣ Učini početak trivijalnim (pravilo 2 minute)
        Primjer: “Radi samo 2 minute”.
        Zašto:
        Smanjuje aktivacijski energetski prag (activation energy). Jednom kad počneš, dopamin raste → momentum efekt.

        5️⃣ Koristi jasan kraj zadatka
        Primjer: “Pročitana stranica 1–5 i podvučeno” ili "točno 25min"
        Zašto:
        Mozak treba jasan završetak za zatvaranje dopaminske petlje.

        6️⃣ Drži listu kratkom (max 3–7 zadataka)
        Zašto:
        Previše izbora smanjuje dopamin i povećava paralizu (choice overload – Hick’s law)

        7️⃣ Počni odmah bez razmišljanja (5-second rule)
        Zašto:
        Razmišljanje aktivira limbic system (strah, otpor). Akcija aktivira dopaminski sustav.

        Savršeni zadatak izgleda ovako:
        • Otvori PDF
        • Pročitaj 1 stranicu
        • Podvuci 3 rečenice
        • Stavi checkmark -> Nagradi se
        → 4 dopaminska ciklusa umjesto 1
    """.trimIndent()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Nazad",
                            tint = AccentColor
                        )
                    }
                    Text(
                        text = "To Do",
                        style = MaterialTheme.typography.titleLarge,
                        color = AccentColor
                    )
                }
            }

            if (showRandomAwardDialog) {
                AlertDialog(
                    onDismissRequest = { showRandomAwardDialog = false },
                    confirmButton = {
                        TextButton(onClick = { showRandomAwardDialog = false }) {
                            Text("OK")
                        }
                    },
                    title = { Text("Nova Nagrada!") },
                    text = {
                        val award = lastRandomAward
                        if (award == null) {
                            Text("Nema nagrade za ovaj dan")
                        } else {
                            Row {
                                Text(
                                    text = "${award.rarity}: ",
                                    color = rarityColor(award.rarity)
                                )
                                Text(text = award.text)
                            }
                        }
                    },
                    containerColor = DarkSurface,
                    titleContentColor = TextPrimaryDark,
                    textContentColor = TextSecondaryDark
                )
            }

            if (showAwardProbabilitiesDialog) {
                AlertDialog(
                    onDismissRequest = { showAwardProbabilitiesDialog = false },
                    confirmButton = {
                        TextButton(onClick = { showAwardProbabilitiesDialog = false }) {
                            Text("OK")
                        }
                    },
                    title = { Text("Vjerojatnosti za nagrade") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("COMMON: ", color = rarityColor(Rarity.COMMON))
                                Text("50%")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("RARE: ", color = rarityColor(Rarity.RARE))
                                Text("25%")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("EPIC: ", color = rarityColor(Rarity.EPIC))
                                Text("20%")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("LEGENDARY: ", color = rarityColor(Rarity.LEGENDARY))
                                Text("5%")
                            }
                        }
                    },
                    containerColor = DarkSurface,
                    titleContentColor = TextPrimaryDark,
                    textContentColor = TextSecondaryDark
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = date,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimaryDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { showTips = !showTips },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkSurface,
                    contentColor = AccentColor
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (showTips) "Sakrij savjete i trikove" else "Prikaži savjete i trikove")
            }

            AnimatedVisibility(visible = showTips) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    elevation = CardDefaults.cardElevation(4.dp),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .verticalScroll(tipsScrollState)
                        ) {
                            Text(
                                text = tipsText,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondaryDark
                            )
                        }

                        ScrollHintOverlay(
                            visible = tipsScrollState.maxValue > 0 && tipsScrollState.value < 24,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "To-Do Lista",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimaryDark
            )

            Text(
                text = "(Dvaput klikni za uređivanje, dugo pritisni za pomicanje)",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondaryDark
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = newTodoText,
                onValueChange = { newTodoText = it },
                label = { Text("Novi zadatak", color = TextSecondaryDark) },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimaryDark,
                    unfocusedTextColor = TextPrimaryDark,
                    focusedBorderColor = AccentColor,
                    unfocusedBorderColor = TextSecondaryDark,
                    cursorColor = AccentColor,
                    focusedContainerColor = InputFieldColor,
                    unfocusedContainerColor = InputFieldColor
                ),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (newTodoText.isNotBlank()) {
                            updateTodos(todoList + TodoItem(text = newTodoText))
                            newTodoText = ""
                            keyboardController?.hide()
                        }
                    }
                ),
                trailingIcon = {
                    IconButton(
                        onClick = {
                            if (newTodoText.isNotBlank()) {
                                updateTodos(todoList + TodoItem(text = newTodoText))
                                newTodoText = ""
                                keyboardController?.hide()
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Dodaj", tint = AccentColor)
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(Unit) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { offset ->
                                listState.layoutInfo.visibleItemsInfo
                                    .firstOrNull { offset.y.toInt() in it.offset..(it.offset + it.size) }
                                    ?.let {
                                        draggingItemIndex = it.index
                                        draggingItemOffset = 0f
                                    }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                draggingItemOffset += dragAmount.y

                                val currentIndex =
                                    draggingItemIndex ?: return@detectDragGesturesAfterLongPress
                                val currentItemInfo = listState.layoutInfo.visibleItemsInfo
                                    .find { it.index == currentIndex }
                                    ?: return@detectDragGesturesAfterLongPress

                                val nextIndex = currentIndex + 1
                                val prevIndex = currentIndex - 1

                                val nextItemInfo =
                                    listState.layoutInfo.visibleItemsInfo.find { it.index == nextIndex }
                                val prevItemInfo =
                                    listState.layoutInfo.visibleItemsInfo.find { it.index == prevIndex }

                                if (draggingItemOffset > 0 && nextItemInfo != null) {
                                    val threshold = currentItemInfo.size * 0.5f
                                    if (draggingItemOffset > threshold) {
                                        moveItem(currentIndex, nextIndex)
                                        draggingItemIndex = nextIndex
                                        draggingItemOffset -= nextItemInfo.size
                                    }
                                } else if (draggingItemOffset < 0 && prevItemInfo != null) {
                                    val threshold = -currentItemInfo.size * 0.5f
                                    if (draggingItemOffset < threshold) {
                                        moveItem(currentIndex, prevIndex)
                                        draggingItemIndex = prevIndex
                                        draggingItemOffset += prevItemInfo.size
                                    }
                                }

                                val scrollEdge = 100f
                                if (change.position.y < scrollEdge) {
                                    scope.launch { listState.scrollBy(-15f) }
                                } else if (change.position.y > size.height - scrollEdge) {
                                    scope.launch { listState.scrollBy(15f) }
                                }
                            },
                            onDragEnd = {
                                draggingItemIndex = null
                                draggingItemOffset = 0f
                            },
                            onDragCancel = {
                                draggingItemIndex = null
                                draggingItemOffset = 0f
                            }
                        )
                    }
            ) {
                itemsIndexed(items = todoList, key = { _, item -> item.id }) { index, item ->
                    val isDragging = index == draggingItemIndex
                    val elevation = if (isDragging) 8.dp else 0.dp
                    val scale by animateFloatAsState(
                        targetValue = if (isDragging) 1.05f else 1f,
                        label = "scale"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) draggingItemOffset else 0f
                                scaleX = scale
                                scaleY = scale
                            }
                            .shadow(elevation, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (item.isDone && editingTaskId != item.id) {
                                    Color(0xFF252525)
                                } else {
                                    DarkSurface
                                }
                            )
                            .combinedClickable(
                                onClick = {
                                    if (editingTaskId != item.id) {
                                        updateTodos(
                                            todoList.map {
                                                if (it.id == item.id) {
                                                    val newlyDone = !it.isDone
                                                    if (newlyDone) dailyRepo.incrementStreak()
                                                    it.copy(isDone = newlyDone)
                                                } else {
                                                    it
                                                }
                                            }
                                        )
                                    }
                                },
                                onDoubleClick = {
                                    editingTaskId = item.id
                                    editingTaskText = item.text
                                }
                            )
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (editingTaskId == item.id) {
                            OutlinedTextField(
                                value = editingTaskText,
                                onValueChange = { editingTaskText = it },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimaryDark,
                                    unfocusedTextColor = TextPrimaryDark,
                                    focusedBorderColor = AccentColor,
                                    unfocusedBorderColor = TextSecondaryDark,
                                    focusedContainerColor = InputFieldColor,
                                    unfocusedContainerColor = InputFieldColor
                                ),
                                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (editingTaskText.isNotBlank()) {
                                            updateTodos(
                                                todoList.map {
                                                    if (it.id == item.id) {
                                                        it.copy(text = editingTaskText)
                                                    } else {
                                                        it
                                                    }
                                                }
                                            )
                                        }
                                        editingTaskId = null
                                    }
                                )
                            )

                            IconButton(
                                onClick = {
                                    if (editingTaskText.isNotBlank()) {
                                        updateTodos(
                                            todoList.map {
                                                if (it.id == item.id) {
                                                    it.copy(text = editingTaskText)
                                                } else {
                                                    it
                                                }
                                            }
                                        )
                                    }
                                    editingTaskId = null
                                }
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Spremi izmjene",
                                    tint = CheckGreen
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (item.isDone) {
                                    Icons.Default.Check
                                } else {
                                    Icons.Default.CheckBoxOutlineBlank
                                },
                                contentDescription = null,
                                tint = if (item.isDone) CheckGreen else AccentColor
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyLarge,
                                textDecoration = if (item.isDone) {
                                    androidx.compose.ui.text.style.TextDecoration.LineThrough
                                } else {
                                    null
                                },
                                color = if (item.isDone) Color.Gray else TextPrimaryDark,
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = {
                                    updateTodos(todoList.filter { it.id != item.id })
                                }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Obriši",
                                    tint = Color.Gray
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val award = dailyRepo.rollRandomAwardFromButton()
                    if (award != null) {
                        lastRandomAward = award
                        remainingRandomAwards = dailyRepo.getRandomAwardRemainingToday()
                        showRandomAwardDialog = true
                        showConfetti = true
                    } else {
                        remainingRandomAwards = 0
                    }
                },
                enabled = remainingRandomAwards > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkSurface,
                    contentColor = AccentColor,
                    disabledContainerColor = DarkSurface,
                    disabledContentColor = TextSecondaryDark
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Random nagrada (${remainingRandomAwards}/3)")
            }

            TextButton(
                onClick = { showAwardProbabilitiesDialog = true },
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.textButtonColors(contentColor = AccentColor)
            ) {
                Icon(Icons.Default.Info, contentDescription = "Vidi šanse")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Vidi šanse")
            }
        }

        AnimatedVisibility(
            visible = showConfetti,
            modifier = Modifier
                .fillMaxSize()
                .zIndex(5f)
        ) {
            RewardConfettiOverlay()
        }
    }
}

@Composable
private fun ScrollHintOverlay(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val hintOffset by rememberInfiniteTransition(label = "scrollHint")
        .animateFloat(
            initialValue = 0f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "scrollHintOffset"
        )

    AnimatedVisibility(
        visible = visible,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            DarkSurface.copy(alpha = 0.82f),
                            DarkSurface
                        )
                    )
                )
                .padding(top = 28.dp, bottom = 10.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .graphicsLayer { translationY = hintOffset }
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = AccentColor
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Skrolaj za više",
                    color = AccentColor,
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@Composable
private fun RewardConfettiOverlay() {
    val colors = listOf(
        Color(0xFFFFD54F),
        Color(0xFFBA68C8),
        Color(0xFF64B5F6),
        Color(0xFF81C784),
        Color(0xFFFF8A65)
    )

    val pieces = remember {
        List(56) {
            ConfettiPiece(
                xFraction = Random.nextFloat(),
                size = Random.nextInt(8, 16).toFloat(),
                color = colors.random(),
                startOffset = Random.nextFloat(),
                sway = Random.nextFloat() * 120f - 60f,
                rotation = Random.nextFloat() * 360f
            )
        }
    }

    val progress by rememberInfiniteTransition(label = "confettiTransition")
        .animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "confettiProgress"
        )

    Canvas(modifier = Modifier.fillMaxSize()) {
        pieces.forEach { piece ->
            val p = (progress + piece.startOffset) % 1f
            val x = (size.width * piece.xFraction) + piece.sway * (p - 0.5f) * 2f
            val y = (size.height + 180f) * p - 120f

            val alpha = when {
                p < 0.1f -> p / 0.1f
                p > 0.85f -> (1f - p) / 0.15f
                else -> 1f
            }.coerceIn(0f, 1f)

            rotate(
                degrees = piece.rotation + p * 540f,
                pivot = Offset(x + piece.size / 2f, y + piece.size)
            ) {
                drawRoundRect(
                    color = piece.color,
                    topLeft = Offset(x, y),
                    size = Size(piece.size, piece.size * 1.6f),
                    cornerRadius = CornerRadius(4f, 4f),
                    alpha = alpha
                )
            }
        }
    }
}