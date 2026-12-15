package com.grandmasterchess.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val engineFile = findStockfishBinary()
        val stockfish = StockfishEngine(engineFile)

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF4CAF50),
                    background = Color(0xFF121212),
                    surface = Color(0xFF1E1E1E)
                )
            ) {
                GrandmasterChessScreen(stockfish = stockfish)
            }
        }
    }

    private fun findStockfishBinary(): File? {
        val nativeDir = applicationInfo.nativeLibraryDir ?: return null
        val candidates = listOf("libstockfish.so", "stockfish")
        for (name in candidates) {
            val f = File(nativeDir, name)
            if (f.exists() && f.canExecute()) return f
        }
        return null
    }
}

@Composable
fun GrandmasterChessScreen(stockfish: StockfishEngine) {
    val scope = rememberCoroutineScope()
    var gameState by remember { mutableStateOf(GameState()) }
    var selectedSquare by remember { mutableStateOf<Square?>(null) }
    var legalMovesForSelected by remember { mutableStateOf<List<Move>>(emptyList()) }
    var statusText by remember { mutableStateOf("دور الأبيض (أنت)") }
    var isThinking by remember { mutableStateOf(false) }
    var vsEngine by remember { mutableStateOf(true) }

    fun triggerEngineIfNeeded(current: GameState) {
        if (!vsEngine || current.turn != PieceColor.BLACK) return
        val moves = ChessLogic.getLegalMoves(current, PieceColor.BLACK)
        if (moves.isEmpty()) {
            statusText = if (ChessLogic.isInCheck(current.board, PieceColor.BLACK)) {
                "كش مات! فاز الأبيض"
            } else {
                "تعادل (Stalemate)"
            }
            return
        }

        isThinking = true
        statusText = "المحرك يفكر..."
        scope.launch {
            val fen = ChessLogic.toFen(current)
            val uciMove = withContext(Dispatchers.IO) {
                if (stockfish.isAvailable()) stockfish.getBestMove(fen, 500) else null
            }
            val chosenMove = uciMove?.let { ChessLogic.parseUciMove(current, it) }
                ?: withContext(Dispatchers.Default) { ChessLogic.chooseFallbackMove(current, depth = 2) }

            if (chosenMove != null) {
                val updated = ChessLogic.makeMove(current, chosenMove)
                gameState = updated
                val whiteLegal = ChessLogic.getLegalMoves(updated, PieceColor.WHITE)
                statusText = when {
                    whiteLegal.isEmpty() && ChessLogic.isInCheck(updated.board, PieceColor.WHITE) -> "كش مات! فاز الأسود"
                    whiteLegal.isEmpty() -> "تعادل (Stalemate)"
                    ChessLogic.isInCheck(updated.board, PieceColor.WHITE) -> "كش على ملكك! دور الأبيض"
                    else -> "دور الأبيض (${chosenMove.toUci()})"
                }
            }
            isThinking = false
        }
    }

    DisposableEffect(Unit) {
        onDispose { stockfish.stop() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Grandmaster Chess",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = statusText,
            fontSize = 15.sp,
            color = Color(0xFF81C784),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Chess Board 8x8
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .border(2.dp, Color(0xFF424242), RoundedCornerShape(4.dp))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (r in 0..7) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (c in 0..7) {
                            val sq = Square(r, c)
                            val piece = gameState.board[r][c]
                            val isLight = (r + c) % 2 == 0
                            val isSelected = selectedSquare == sq
                            val isTarget = legalMovesForSelected.any { it.to == sq }
                            val isLastMove = gameState.lastMove?.let { it.from == sq || it.to == sq } == true

                            val bgColor = when {
                                isSelected -> Color(0xFF66BB6A)
                                isTarget -> Color(0xFF4FC3F7)
                                isLastMove -> Color(0xFF9E9D24).copy(alpha = 0.55f)
                                isLight -> Color(0xFFEEEED2)
                                else -> Color(0xFF769656)
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(bgColor)
                                    .clickable(enabled = !isThinking) {
                                        if (vsEngine && gameState.turn != PieceColor.WHITE) return@clickable

                                        val matchingMove = legalMovesForSelected.firstOrNull { it.to == sq }
                                        if (matchingMove != null) {
                                            val promoMove = if (
                                                gameState.board[matchingMove.from.row][matchingMove.from.col]?.type == PieceType.PAWN &&
                                                (sq.row == 0 || sq.row == 7)
                                            ) {
                                                matchingMove.copy(promotion = PieceType.QUEEN)
                                            } else {
                                                matchingMove
                                            }

                                            val nextState = ChessLogic.makeMove(gameState, promoMove)
                                            gameState = nextState
                                            selectedSquare = null
                                            legalMovesForSelected = emptyList()

                                            val nextLegal = ChessLogic.getLegalMoves(nextState, nextState.turn)
                                            if (nextLegal.isEmpty()) {
                                                statusText = if (ChessLogic.isInCheck(nextState.board, nextState.turn)) {
                                                    "كش مات!"
                                                } else {
                                                    "تعادل!"
                                                }
                                            } else {
                                                triggerEngineIfNeeded(nextState)
                                            }
                                        } else if (piece != null && piece.color == gameState.turn) {
                                            selectedSquare = sq
                                            legalMovesForSelected = ChessLogic.getLegalMovesForSquare(gameState, sq)
                                        } else {
                                            selectedSquare = null
                                            legalMovesForSelected = emptyList()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (piece != null) {
                                    Text(
                                        text = pieceGlyph(piece),
                                        fontSize = 28.sp,
                                        color = if (piece.color == PieceColor.WHITE) Color.White else Color(0xFF1A1A1A)
                                    )
                                } else if (isTarget) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .background(Color(0xFF01579B), RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    gameState = GameState()
                    selectedSquare = null
                    legalMovesForSelected = emptyList()
                    isThinking = false
                    statusText = "دور الأبيض (أنت)"
                }
            ) {
                Text("لعبة جديدة")
            }

            OutlinedButton(
                onClick = {
                    vsEngine = !vsEngine
                    statusText = if (vsEngine) "وضع ضد المحرك مفعل" else "وضع لاعبين محلي"
                }
            ) {
                Text(if (vsEngine) "ضد المحرك" else "لاعبان")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "سجل النقلات (${gameState.moveHistorySan.size}):",
            color = Color.LightGray,
            fontSize = 14.sp,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(4.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            items(gameState.moveHistorySan.chunked(2)) { pair ->
                val moveNum = gameState.moveHistorySan.indexOf(pair.first()) / 2 + 1
                val w = pair.getOrElse(0) { "" }
                val b = pair.getOrElse(1) { "" }
                Text(
                    text = "$moveNum. $w   $b",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

private fun pieceGlyph(piece: Piece): String = when (piece.color) {
    PieceColor.WHITE -> when (piece.type) {
        PieceType.KING -> "♔"
        PieceType.QUEEN -> "♕"
        PieceType.ROOK -> "♖"
        PieceType.BISHOP -> "♗"
        PieceType.KNIGHT -> "♘"
        PieceType.PAWN -> "♙"
    }
    PieceColor.BLACK -> when (piece.type) {
        PieceType.KING -> "♚"
        PieceType.QUEEN -> "♛"
        PieceType.ROOK -> "♜"
        PieceType.BISHOP -> "♝"
        PieceType.KNIGHT -> "♞"
        PieceType.PAWN -> "♟"
    }
}
