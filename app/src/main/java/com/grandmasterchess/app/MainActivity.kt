package com.grandmasterchess.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val BgDark = Color(0xFF141310)
private val SurfaceCard = Color(0xFF201F1B)
private val SurfaceElevated = Color(0xFF2B2924)
private val ChessGreenAccent = Color(0xFF81B64C)
private val ChessGreenDark = Color(0xFF5D8A33)
private val BoardLight = Color(0xFFEBECD0)
private val BoardDark = Color(0xFF779556)
private val BoardHighlightMove = Color(0xFFF6F669).copy(alpha = 0.58f)
private val BoardHighlightSelect = Color(0xFFBACA2B).copy(alpha = 0.80f)
private val BoardCheckGlow = Color(0xFFE04848).copy(alpha = 0.68f)
private val TextPrimary = Color(0xFFF6F5F1)
private val TextSecondary = Color(0xFFB5B2A8)
private val BorderSubtle = Color(0xFF3A3831)

enum class AppTab(val labelAr: String) {
    PLAY("الرقعة"),
    ACADEMY("الأكاديمية"),
    RULES("القوانين"),
    GLOSSARY("التعاريف")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val stockfish = StockfishEngine(applicationContext)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                GrandmasterChessApp(stockfish = stockfish)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrandmasterChessApp(stockfish: StockfishEngine) {
    val scope = rememberCoroutineScope()

    var currentTab by remember { mutableStateOf(AppTab.PLAY) }
    var gameState by remember { mutableStateOf(ChessBoardEngine.initialState()) }
    var legalTargets by remember { mutableStateOf<List<String>>(emptyList()) }
    var playerColor by remember { mutableStateOf(PieceColor.WHITE) }
    var flipBoard by remember { mutableStateOf(false) }
    var engineDepth by remember { mutableIntStateOf(12) }
    var showHintBanner by remember { mutableStateOf(false) }
    var hintMoveUci by remember { mutableStateOf<String?>(null) }
    var engineStatus by remember { mutableStateOf("جاري تهيئة Stockfish...") }

    var selectedCategory by remember { mutableStateOf<AcademyCategory?>(null) }
    var selectedDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var activeLesson by remember { mutableStateOf<ChessLesson?>(null) }
    var activeStepIndex by remember { mutableIntStateOf(-1) }
    var expandedRuleCode by remember { mutableStateOf<String?>(ChessCompleteRulesData.allRules.firstOrNull()?.code) }

    LaunchedEffect(Unit) {
        val ready = stockfish.initialize()
        engineStatus = if (ready) "Stockfish جاهز • دقة عالية" else "وضع المحاكاة المحلي نشط"
    }

    suspend fun requestEngineMoveIfNeeded(currentState: ChessGameState) {
        if (currentState.isGameOver) return
        val isEngineTurn = currentState.turn != playerColor && activeLesson == null
        if (!isEngineTurn) return

        gameState = currentState.copy(isEngineThinking = true)
        val bestMove = stockfish.getBestMove(
            fen = currentState.toFen(),
            uciMoves = currentState.uciHistory,
            depth = engineDepth
        )
        val updated = bestMove?.let { ChessBoardEngine.applyUciMove(currentState, it) }
            ?: run {
                val anyMove = ChessBoardEngine.allSquares()
                    .flatMap { sq -> ChessBoardEngine.generateLegalMovesForSquare(currentState, sq) }
                    .firstOrNull()
                anyMove?.let { ChessBoardEngine.applyUciMove(currentState, it) }
            }

        gameState = (updated ?: currentState).copy(isEngineThinking = false)
        hintMoveUci = null
        showHintBanner = false
    }

    fun startNewGame() {
        activeLesson = null
        activeStepIndex = -1
        legalTargets = emptyList()
        hintMoveUci = null
        showHintBanner = false
        val fresh = ChessBoardEngine.initialState()
        gameState = fresh
        if (playerColor == PieceColor.BLACK) {
            scope.launch { requestEngineMoveIfNeeded(fresh) }
        }
    }

    fun undoLastMove() {
        if (activeLesson != null || gameState.isEngineThinking || gameState.uciHistory.isEmpty()) return
        val targetCount = if (gameState.turn == playerColor && gameState.uciHistory.size >= 2) {
            gameState.uciHistory.size - 2
        } else {
            gameState.uciHistory.size - 1
        }.coerceAtLeast(0)

        var rebuilt = ChessBoardEngine.initialState()
        for (i in 0 until targetCount) {
            val applied = ChessBoardEngine.applyUciMove(rebuilt, gameState.uciHistory[i])
            if (applied != null) rebuilt = applied
        }
        gameState = rebuilt.copy(selectedSquare = null)
        legalTargets = emptyList()
        hintMoveUci = null
        showHintBanner = false
    }

    fun onSquareClicked(square: String) {
        if (gameState.isGameOver || gameState.isEngineThinking) return
        if (activeLesson == null && gameState.turn != playerColor) return

        val currentSelected = gameState.selectedSquare
        if (currentSelected != null) {
            val matchingMove = legalTargets.firstOrNull { it.startsWith("$currentSelected$square") }
            if (matchingMove != null) {
                val moved = ChessBoardEngine.applyUciMove(gameState, matchingMove)
                if (moved != null) {
                    gameState = moved
                    legalTargets = emptyList()
                    if (activeLesson == null && moved.turn != playerColor) {
                        scope.launch { requestEngineMoveIfNeeded(moved) }
                    }
                    return
                }
            }
        }

        val piece = gameState.board[square]
        if (piece != null && piece.color == gameState.turn) {
            val moves = ChessBoardEngine.generateLegalMovesForSquare(gameState, square)
            gameState = gameState.copy(selectedSquare = square)
            legalTargets = moves.map { it.substring(2, 4) }.distinct()
        } else {
            gameState = gameState.copy(selectedSquare = null)
            legalTargets = emptyList()
        }
    }

    fun loadLessonOnBoard(lesson: ChessLesson, stepIdx: Int) {
        activeLesson = lesson
        activeStepIndex = stepIdx
        var state = ChessBoardEngine.fromFen(lesson.fenStart)
        if (stepIdx >= 0 && stepIdx < lesson.steps.size) {
            for (i in 0..stepIdx) {
                val applied = ChessBoardEngine.applyUciMove(state, lesson.steps[i].uci)
                if (applied != null) state = applied
            }
        }
        gameState = state.copy(selectedSquare = null)
        legalTargets = emptyList()
        currentTab = AppTab.PLAY
    }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = ChessGreenAccent,
            background = BgDark,
            surface = SurfaceCard,
            onBackground = TextPrimary,
            onSurface = TextPrimary
        )
    ) {
        Scaffold(
            containerColor = BgDark,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceCard,
                        titleContentColor = TextPrimary
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(
                                        Brush.linearGradient(listOf(ChessGreenAccent, ChessGreenDark))
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("♔", fontSize = 20.sp, color = Color.White)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Grandmaster Chess",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = engineStatus,
                                    fontSize = 11.sp,
                                    color = ChessGreenAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        if (activeLesson == null && gameState.uciHistory.isNotEmpty()) {
                            Surface(
                                onClick = { undoLastMove() },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceElevated,
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Undo,
                                    contentDescription = "تراجع",
                                    tint = TextPrimary,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(18.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = { flipBoard = !flipBoard },
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = "قلب الرقعة",
                                tint = TextPrimary,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(18.dp)
                            )
                        }
                        Surface(
                            onClick = { startNewGame() },
                            shape = RoundedCornerShape(10.dp),
                            color = ChessGreenAccent,
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "دور جديد",
                                    tint = BgDark,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "جديد",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BgDark
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = SurfaceCard,
                    tonalElevation = 0.dp
                ) {
                    val items = listOf(
                        AppTab.PLAY to Icons.Rounded.SmartToy,
                        AppTab.ACADEMY to Icons.Rounded.School,
                        AppTab.RULES to Icons.Rounded.Gavel,
                        AppTab.GLOSSARY to Icons.Rounded.HistoryEdu
                    )
                    items.forEach { (tab, icon) ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.labelAr,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = tab.labelAr,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ChessGreenAccent,
                                selectedTextColor = ChessGreenAccent,
                                indicatorColor = ChessGreenAccent.copy(alpha = 0.16f),
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) togetherWith
                        fadeOut(animationSpec = tween(160, easing = FastOutSlowInEasing))
                },
                label = "tab_transition"
            ) { tab ->
                when (tab) {
                    AppTab.PLAY -> PlayScreen(
                        padding = innerPadding,
                        gameState = gameState,
                        legalTargets = legalTargets,
                        playerColor = playerColor,
                        flipBoard = flipBoard,
                        engineDepth = engineDepth,
                        activeLesson = activeLesson,
                        activeStepIndex = activeStepIndex,
                        showHintBanner = showHintBanner,
                        hintMoveUci = hintMoveUci,
                        onSelectPlayerColor = { color ->
                            playerColor = color
                            startNewGame()
                        },
                        onDepthChange = { engineDepth = it },
                        onSquareClick = ::onSquareClicked,
                        onRequestHint = {
                            scope.launch {
                                showHintBanner = true
                                hintMoveUci = stockfish.getBestMove(
                                    fen = gameState.toFen(),
                                    uciMoves = gameState.uciHistory,
                                    depth = engineDepth
                                )
                            }
                        },
                        onStepLesson = { delta ->
                            val lesson = activeLesson ?: return@PlayScreen
                            val nextIdx = (activeStepIndex + delta).coerceIn(-1, lesson.steps.lastIndex)
                            loadLessonOnBoard(lesson, nextIdx)
                        },
                        onExitLessonMode = {
                            activeLesson = null
                            activeStepIndex = -1
                            startNewGame()
                        }
                    )

                    AppTab.ACADEMY -> AcademyScreen(
                        padding = innerPadding,
                        selectedCategory = selectedCategory,
                        selectedDifficulty = selectedDifficulty,
                        searchQuery = searchQuery,
                        onSelectCategory = { selectedCategory = it },
                        onSelectDifficulty = { selectedDifficulty = it },
                        onSearchChange = { searchQuery = it },
                        onOpenLessonOnBoard = { lesson -> loadLessonOnBoard(lesson, 0) }
                    )

                    AppTab.RULES -> RulesScreen(
                        padding = innerPadding,
                        expandedCode = expandedRuleCode,
                        onToggleCode = { code ->
                            expandedRuleCode = if (expandedRuleCode == code) null else code
                        }
                    )

                    AppTab.GLOSSARY -> GlossaryScreen(padding = innerPadding)
                }
            }
        }
    }
}

@Composable
private fun PlayScreen(
    padding: PaddingValues,
    gameState: ChessGameState,
    legalTargets: List<String>,
    playerColor: PieceColor,
    flipBoard: Boolean,
    engineDepth: Int,
    activeLesson: ChessLesson?,
    activeStepIndex: Int,
    showHintBanner: Boolean,
    hintMoveUci: String?,
    onSelectPlayerColor: (PieceColor) -> Unit,
    onDepthChange: (Int) -> Unit,
    onSquareClick: (String) -> Unit,
    onRequestHint: () -> Unit,
    onStepLesson: (Int) -> Unit,
    onExitLessonMode: () -> Unit
) {
    val capturedByWhite = remember(gameState.moveHistory) {
        gameState.moveHistory.filter { it.side == PieceColor.WHITE && it.captured != null }.mapNotNull { it.captured }
    }
    val capturedByBlack = remember(gameState.moveHistory) {
        gameState.moveHistory.filter { it.side == PieceColor.BLACK && it.captured != null }.mapNotNull { it.captured }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 22.dp)
    ) {
        if (activeLesson != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ChessGreenAccent.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activeLesson.stageLabelAr} • ${activeLesson.nameAr}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ChessGreenAccent
                                )
                                Text(
                                    text = "الخطوة ${activeStepIndex + 1} من ${activeLesson.steps.size}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            OutlinedButton(
                                onClick = onExitLessonMode,
                                border = BorderStroke(1.dp, BorderSubtle),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("لعب حر", fontSize = 12.sp, color = TextPrimary)
                            }
                        }

                        if (activeStepIndex in activeLesson.steps.indices) {
                            val step = activeLesson.steps[activeStepIndex]
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = SurfaceElevated,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${step.moveNumber}. ${step.san} (${step.uci}): ${step.explanationAr}",
                                    fontSize = 13.sp,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onStepLesson(-1) },
                                enabled = activeStepIndex >= 0,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("النقلة السابقة", fontSize = 12.sp)
                            }
                            Button(
                                onClick = { onStepLesson(1) },
                                enabled = activeStepIndex < activeLesson.steps.lastIndex,
                                colors = ButtonDefaults.buttonColors(containerColor = ChessGreenAccent),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("النقلة التالية", fontSize = 12.sp, color = BgDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        item {
            StatusStrip(gameState = gameState)
        }

        item {
            CapturedPiecesStrip(
                titleAr = "مأخوذات الأسود",
                pieces = capturedByBlack
            )
        }

        item {
            ChessBoardCard(
                gameState = gameState,
                legalTargets = legalTargets,
                flipBoard = flipBoard,
                onSquareClick = onSquareClick
            )
        }

        item {
            CapturedPiecesStrip(
                titleAr = "مأخوذات الأبيض",
                pieces = capturedByWhite
            )
        }

        item {
            AnimatedVisibility(
                visible = showHintBanner,
                enter = fadeIn(tween(200)) + expandVertically(tween(220)),
                exit = fadeOut(tween(150)) + shrinkVertically(tween(180))
            ) {
                Surface(
                    color = SurfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ChessGreenAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ChessGreenAccent
                        )
                        Text(
                            text = if (hintMoveUci != null) {
                                "اقتراح Stockfish: $hintMoveUci"
                            } else {
                                "جاري حساب أفضل نقلة..."
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        if (activeLesson == null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "لونك وقوة المحرك (العمق: $engineDepth)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            OutlinedButton(
                                onClick = onRequestHint,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ChessGreenAccent.copy(alpha = 0.6f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = ChessGreenAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("تلميح", fontSize = 12.sp, color = ChessGreenAccent)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = playerColor == PieceColor.WHITE,
                                onClick = { onSelectPlayerColor(PieceColor.WHITE) },
                                label = { Text("العب بالأبيض", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChessGreenAccent,
                                    selectedLabelColor = BgDark
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = playerColor == PieceColor.BLACK,
                                onClick = { onSelectPlayerColor(PieceColor.BLACK) },
                                label = { Text("العب بالأسود", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChessGreenAccent,
                                    selectedLabelColor = BgDark
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Slider(
                            value = engineDepth.toFloat(),
                            onValueChange = { onDepthChange(it.toInt().coerceIn(4, 20)) },
                            valueRange = 4f..20f,
                            colors = SliderDefaults.colors(
                                thumbColor = ChessGreenAccent,
                                activeTrackColor = ChessGreenAccent,
                                inactiveTrackColor = SurfaceElevated
                            )
                        )
                    }
                }
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "سجل النقلات (${gameState.moveHistory.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (gameState.moveHistory.isEmpty()) {
                        Text(
                            text = "لم تُلعب نقلات بعد. اضغط على قطعة لبدء الدور.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(gameState.moveHistory.withIndex().toList()) { (idx, rec) ->
                                Surface(
                                    color = if (idx == gameState.moveHistory.lastIndex) {
                                        ChessGreenAccent.copy(alpha = 0.24f)
                                    } else {
                                        SurfaceElevated
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (idx == gameState.moveHistory.lastIndex) ChessGreenAccent else BorderSubtle
                                    )
                                ) {
                                    Text(
                                        text = "${rec.moveNumber}. ${rec.san}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CapturedPiecesStrip(
    titleAr: String,
    pieces: List<BoardPiece>
) {
    Surface(
        color = SurfaceCard.copy(alpha = 0.78f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, BorderSubtle.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = titleAr,
                fontSize = 11.sp,
                color = TextSecondary
            )
            if (pieces.isEmpty()) {
                Text(
                    text = "لا توجد قطع مأخوذة",
                    fontSize = 11.sp,
                    color = TextSecondary.copy(alpha = 0.7f)
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    pieces.forEach { p ->
                        HighQualityChessPiece(
                            piece = p,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusStrip(gameState: ChessGameState) {
    val turnText = when {
        gameState.gameResultText != null -> gameState.gameResultText
        gameState.isEngineThinking -> "Stockfish يفكّر في النقلة..."
        gameState.turn == PieceColor.WHITE -> if (gameState.isCheck) "دور الأبيض • كش!" else "دور الأبيض"
        else -> if (gameState.isCheck) "دور الأسود • كش!" else "دور الأسود"
    }

    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            if (gameState.isCheck || gameState.isGameOver) ChessGreenAccent else BorderSubtle
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(if (gameState.turn == PieceColor.WHITE) BoardLight else Color(0xFF3E3C37))
                        .border(1.dp, BorderSubtle, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = turnText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Text(
                text = "النقلة #${gameState.fullMoveNumber}",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun ChessBoardCard(
    gameState: ChessGameState,
    legalTargets: List<String>,
    flipBoard: Boolean,
    onSquareClick: (String) -> Unit
) {
    val displayRanks = if (flipBoard) (1..8).toList() else (8 downTo 1).toList()
    val displayFiles = if (flipBoard) ('h' downTo 'a').toList() else ('a'..'h').toList()

    val lastFrom = gameState.lastMoveUci?.takeIf { it.length >= 4 }?.substring(0, 2)
    val lastTo = gameState.lastMoveUci?.takeIf { it.length >= 4 }?.substring(2, 4)

    val checkedKingSquare = if (gameState.isCheck) {
        gameState.board.entries.firstOrNull {
            it.value.color == gameState.turn && it.value.type == PieceType.KING
        }?.key
    } else {
        null
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            displayRanks.forEachIndexed { rIdx, rank ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    displayFiles.forEachIndexed { fIdx, fileChar ->
                        val square = "$fileChar$rank"
                        val fileIndex = fileChar - 'a'
                        val isLightSquare = (fileIndex + rank) % 2 != 0
                        val baseColor = if (isLightSquare) BoardLight else BoardDark
                        val coordColor = if (isLightSquare) BoardDark else BoardLight

                        val isSelected = gameState.selectedSquare == square
                        val isLastMoveSq = square == lastFrom || square == lastTo
                        val isCheckedKing = square == checkedKingSquare
                        val isLegalTarget = legalTargets.contains(square)

                        val animatedBg by animateColorAsState(
                            targetValue = when {
                                isCheckedKing -> BoardCheckGlow
                                isSelected -> BoardHighlightSelect
                                isLastMoveSq -> BoardHighlightMove
                                else -> baseColor
                            },
                            animationSpec = tween(170, easing = FastOutSlowInEasing),
                            label = "sq_bg"
                        )

                        val piece = gameState.board[square]
                        val pieceScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.14f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "piece_scale"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(animatedBg)
                                .clickable { onSquareClick(square) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (fIdx == 0) {
                                Text(
                                    text = rank.toString(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = coordColor,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(start = 2.dp, top = 1.dp)
                                )
                            }
                            if (rIdx == displayRanks.lastIndex) {
                                Text(
                                    text = fileChar.toString(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = coordColor,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = 2.dp, bottom = 0.dp)
                                )
                            }

                            if (isLegalTarget && piece == null) {
                                Box(
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF22211C).copy(alpha = 0.42f))
                                )
                            } else if (isLegalTarget && piece != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize(0.86f)
                                        .border(3.dp, Color(0xFF22211C).copy(alpha = 0.58f), CircleShape)
                                )
                            }

                            if (piece != null) {
                                HighQualityChessPiece(
                                    piece = piece,
                                    modifier = Modifier
                                        .fillMaxSize(0.84f)
                                        .scale(pieceScale)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HighQualityChessPiece(
    piece: BoardPiece,
    modifier: Modifier = Modifier
) {
    val fillColor = if (piece.color == PieceColor.WHITE) Color(0xFFFFFDF7) else Color(0xFF23221F)
    val outlineColor = if (piece.color == PieceColor.WHITE) Color(0xFF1F1E1A) else Color(0xFFF3F1EA)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = (w * 0.055f).coerceAtLeast(1.8f)

        val baseTop = h * 0.78f
        val baseHeight = h * 0.11f
        drawRoundRect(
            color = fillColor,
            topLeft = Offset(w * 0.20f, baseTop),
            size = Size(w * 0.60f, baseHeight),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(w * 0.20f, baseTop),
            size = Size(w * 0.60f, baseHeight),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f),
            style = Stroke(width = strokeWidth)
        )

        when (piece.type) {
            PieceType.PAWN -> {
                drawCircle(
                    color = fillColor,
                    radius = w * 0.16f,
                    center = Offset(w * 0.5f, h * 0.36f)
                )
                drawCircle(
                    color = outlineColor,
                    radius = w * 0.16f,
                    center = Offset(w * 0.5f, h * 0.36f),
                    style = Stroke(width = strokeWidth)
                )
                val body = Path().apply {
                    moveTo(w * 0.32f, baseTop)
                    quadraticTo(w * 0.38f, h * 0.55f, w * 0.5f, h * 0.50f)
                    quadraticTo(w * 0.62f, h * 0.55f, w * 0.68f, baseTop)
                    close()
                }
                drawPath(body, color = fillColor)
                drawPath(body, color = outlineColor, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
            }

            PieceType.ROOK -> {
                val tower = Path().apply {
                    moveTo(w * 0.28f, baseTop)
                    lineTo(w * 0.31f, h * 0.32f)
                    lineTo(w * 0.26f, h * 0.32f)
                    lineTo(w * 0.26f, h * 0.19f)
                    lineTo(w * 0.38f, h * 0.19f)
                    lineTo(w * 0.38f, h * 0.25f)
                    lineTo(w * 0.45f, h * 0.25f)
                    lineTo(w * 0.45f, h * 0.19f)
                    lineTo(w * 0.55f, h * 0.19f)
                    lineTo(w * 0.55f, h * 0.25f)
                    lineTo(w * 0.62f, h * 0.25f)
                    lineTo(w * 0.62f, h * 0.19f)
                    lineTo(w * 0.74f, h * 0.19f)
                    lineTo(w * 0.74f, h * 0.32f)
                    lineTo(w * 0.69f, h * 0.32f)
                    lineTo(w * 0.72f, baseTop)
                    close()
                }
                drawPath(tower, color = fillColor)
                drawPath(tower, color = outlineColor, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
            }

            PieceType.KNIGHT -> {
                val horse = Path().apply {
                    moveTo(w * 0.30f, baseTop)
                    lineTo(w * 0.34f, h * 0.54f)
                    quadraticTo(w * 0.24f, h * 0.50f, w * 0.27f, h * 0.37f)
                    lineTo(w * 0.43f, h * 0.19f)
                    lineTo(w * 0.52f, h * 0.24f)
                    quadraticTo(w * 0.72f, h * 0.30f, w * 0.70f, baseTop)
                    close()
                }
                drawPath(horse, color = fillColor)
                drawPath(horse, color = outlineColor, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
                drawCircle(
                    color = outlineColor,
                    radius = w * 0.042f,
                    center = Offset(w * 0.42f, h * 0.33f)
                )
            }

            PieceType.BISHOP -> {
                val miter = Path().apply {
                    moveTo(w * 0.30f, baseTop)
                    quadraticTo(w * 0.24f, h * 0.48f, w * 0.50f, h * 0.18f)
                    quadraticTo(w * 0.76f, h * 0.48f, w * 0.70f, baseTop)
                    close()
                }
                drawPath(miter, color = fillColor)
                drawPath(miter, color = outlineColor, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
                drawLine(
                    color = outlineColor,
                    start = Offset(w * 0.42f, h * 0.44f),
                    end = Offset(w * 0.58f, h * 0.60f),
                    strokeWidth = strokeWidth * 0.85f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = fillColor,
                    radius = w * 0.06f,
                    center = Offset(w * 0.50f, h * 0.14f)
                )
                drawCircle(
                    color = outlineColor,
                    radius = w * 0.06f,
                    center = Offset(w * 0.50f, h * 0.14f),
                    style = Stroke(width = strokeWidth * 0.85f)
                )
            }

            PieceType.QUEEN -> {
                val crown = Path().apply {
                    moveTo(w * 0.27f, baseTop)
                    lineTo(w * 0.22f, h * 0.28f)
                    lineTo(w * 0.36f, h * 0.44f)
                    lineTo(w * 0.50f, h * 0.20f)
                    lineTo(w * 0.64f, h * 0.44f)
                    lineTo(w * 0.78f, h * 0.28f)
                    lineTo(w * 0.73f, baseTop)
                    close()
                }
                drawPath(crown, color = fillColor)
                drawPath(crown, color = outlineColor, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
                listOf(
                    Offset(w * 0.22f, h * 0.24f),
                    Offset(w * 0.50f, h * 0.15f),
                    Offset(w * 0.78f, h * 0.24f)
                ).forEach { pt ->
                    drawCircle(color = fillColor, radius = w * 0.05f, center = pt)
                    drawCircle(color = outlineColor, radius = w * 0.05f, center = pt, style = Stroke(width = strokeWidth * 0.8f))
                }
            }

            PieceType.KING -> {
                val body = Path().apply {
                    moveTo(w * 0.28f, baseTop)
                    lineTo(w * 0.25f, h * 0.44f)
                    quadraticTo(w * 0.50f, h * 0.34f, w * 0.75f, h * 0.44f)
                    lineTo(w * 0.72f, baseTop)
                    close()
                }
                drawPath(body, color = fillColor)
                drawPath(body, color = outlineColor, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
                drawLine(
                    color = outlineColor,
                    start = Offset(w * 0.50f, h * 0.12f),
                    end = Offset(w * 0.50f, h * 0.34f),
                    strokeWidth = strokeWidth * 1.15f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = outlineColor,
                    start = Offset(w * 0.39f, h * 0.20f),
                    end = Offset(w * 0.61f, h * 0.20f),
                    strokeWidth = strokeWidth * 1.15f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun AcademyScreen(
    padding: PaddingValues,
    selectedCategory: AcademyCategory?,
    selectedDifficulty: DifficultyLevel?,
    searchQuery: String,
    onSelectCategory: (AcademyCategory?) -> Unit,
    onSelectDifficulty: (DifficultyLevel?) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenLessonOnBoard: (ChessLesson) -> Unit
) {
    var expandedLessonId by remember { mutableStateOf<String?>(null) }

    val filteredLessons = remember(selectedCategory, selectedDifficulty, searchQuery) {
        val base = if (selectedCategory != null) {
            ChessAcademyData.lessonsByCategory(selectedCategory)
        } else {
            ChessAcademyData.allLessons
        }
        val byDiff = if (selectedDifficulty != null) {
            base.filter { it.difficulty == selectedDifficulty }
        } else {
            base
        }
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            byDiff
        } else {
            byDiff.filter { lesson ->
                lesson.nameAr.lowercase().contains(q) ||
                    lesson.nameEn.lowercase().contains(q) ||
                    lesson.stageLabelAr.lowercase().contains(q) ||
                    lesson.ecoCode.lowercase().contains(q) ||
                    lesson.summaryAr.lowercase().contains(q) ||
                    lesson.keyIdeasAr.any { it.lowercase().contains(q) }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 22.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("ابحث عن غامبيت، دفاع، فخ، تكتيك، أو مرحلة...", fontSize = 13.sp, color = TextSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ChessGreenAccent) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard,
                    focusedBorderColor = ChessGreenAccent,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onSelectCategory(null) },
                        label = { Text("الكل (${ChessAcademyData.allLessons.size})", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChessGreenAccent,
                            selectedLabelColor = BgDark
                        )
                    )
                }
                items(AcademyCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onSelectCategory(if (selectedCategory == cat) null else cat) },
                        label = { Text(cat.titleAr, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChessGreenAccent,
                            selectedLabelColor = BgDark
                        )
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedDifficulty == null,
                        onClick = { onSelectDifficulty(null) },
                        label = { Text("كل المستويات", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChessGreenAccent,
                            selectedLabelColor = BgDark
                        )
                    )
                }
                items(DifficultyLevel.entries) { diff ->
                    FilterChip(
                        selected = selectedDifficulty == diff,
                        onClick = { onSelectDifficulty(if (selectedDifficulty == diff) null else diff) },
                        label = { Text(diff.labelAr, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChessGreenAccent,
                            selectedLabelColor = BgDark
                        )
                    )
                }
            }
        }

        items(filteredLessons, key = { it.id }) { lesson ->
            val isExpanded = expandedLessonId == lesson.id
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (isExpanded) ChessGreenAccent else BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedLessonId = if (isExpanded) null else lesson.id },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = ChessGreenAccent.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = lesson.stageLabelAr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ChessGreenAccent,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "${lesson.ecoCode} • ${lesson.difficulty.labelAr}",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lesson.nameAr,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Button(
                            onClick = { onOpenLessonOnBoard(lesson) },
                            colors = ButtonDefaults.buttonColors(containerColor = ChessGreenAccent),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "تدريب على الرقعة",
                                tint = BgDark,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("تدريب", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BgDark)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = lesson.summaryAr,
                        fontSize = 13.sp,
                        color = TextSecondary,
                        lineHeight = 19.sp
                    )

                    AnimatedVisibility(
                        visible = isExpanded,
                        enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                    ) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Text(
                                text = "الأفكار الرئيسية:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChessGreenAccent
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            lesson.keyIdeasAr.forEach { idea ->
                                Text(
                                    text = "• $idea",
                                    fontSize = 12.sp,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "تنبيهات وحذر:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE5A93C)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            lesson.watchOutAr.forEach { warn ->
                                Text(
                                    text = "• $warn",
                                    fontSize = 12.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RulesScreen(
    padding: PaddingValues,
    expandedCode: String?,
    onToggleCode: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 22.dp)
    ) {
        items(ChessCompleteRulesData.allRules, key = { it.code }) { section ->
            val expanded = expandedCode == section.code
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (expanded) ChessGreenAccent else BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleCode(section.code) }
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${section.code} • ${section.titleEn}",
                        fontSize = 11.sp,
                        color = ChessGreenAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = section.titleAr,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = section.summaryAr,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    AnimatedVisibility(
                        visible = expanded,
                        enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(180))
                    ) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            section.rulesAr.forEach { rule ->
                                Surface(
                                    color = SurfaceElevated,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "• $rule",
                                        fontSize = 12.sp,
                                        color = TextPrimary,
                                        lineHeight = 19.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlossaryScreen(padding: PaddingValues) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(top = 10.dp, bottom = 22.dp)
    ) {
        items(ChessHistoryAndDefinitions.timelineAndGlossary) { entry ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = entry.termAr,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChessGreenAccent
                    )
                    Text(
                        text = entry.termEn,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = entry.definitionAr,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}
