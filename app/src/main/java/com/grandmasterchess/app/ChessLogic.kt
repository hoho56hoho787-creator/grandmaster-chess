package com.grandmasterchess.app

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType {
    PAWN,
    KNIGHT,
    BISHOP,
    ROOK,
    QUEEN,
    KING
}

data class BoardPiece(
    val color: PieceColor,
    val type: PieceType
)

data class MoveRecord(
    val moveNumber: Int,
    val side: PieceColor,
    val san: String,
    val uci: String,
    val captured: BoardPiece? = null
)

data class ChessGameState(
    val board: Map<String, BoardPiece>,
    val turn: PieceColor,
    val selectedSquare: String? = null,
    val lastMoveUci: String? = null,
    val moveHistory: List<MoveRecord> = emptyList(),
    val uciHistory: List<String> = emptyList(),
    val fullMoveNumber: Int = 1,
    val isCheck: Boolean = false,
    val isGameOver: Boolean = false,
    val gameResultText: String? = null,
    val isEngineThinking: Boolean = false
) {
    fun toFen(): String {
        val ranksBuilder = StringBuilder()
        for (rank in 8 downTo 1) {
            var emptyCount = 0
            for (fileChar in 'a'..'h') {
                val sq = "$fileChar$rank"
                val piece = board[sq]
                if (piece == null) {
                    emptyCount++
                } else {
                    if (emptyCount > 0) {
                        ranksBuilder.append(emptyCount)
                        emptyCount = 0
                    }
                    val ch = when (piece.type) {
                        PieceType.PAWN -> 'p'
                        PieceType.KNIGHT -> 'n'
                        PieceType.BISHOP -> 'b'
                        PieceType.ROOK -> 'r'
                        PieceType.QUEEN -> 'q'
                        PieceType.KING -> 'k'
                    }
                    ranksBuilder.append(if (piece.color == PieceColor.WHITE) ch.uppercaseChar() else ch)
                }
            }
            if (emptyCount > 0) ranksBuilder.append(emptyCount)
            if (rank > 1) ranksBuilder.append('/')
        }

        val activeColor = if (turn == PieceColor.WHITE) "w" else "b"
        return "${ranksBuilder} $activeColor - - 0 ${fullMoveNumber.coerceAtLeast(1)}"
    }
}

object ChessBoardEngine {
    private val files = ('a'..'h').toList()
    private val ranks = (1..8).toList()

    fun allSquares(): List<String> {
        val list = ArrayList<String>(64)
        for (r in ranks) {
            for (f in files) {
                list.add("$f$r")
            }
        }
        return list
    }

    fun initialState(): ChessGameState {
        return fromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
    }

    fun fromFen(fen: String): ChessGameState {
        val board = LinkedHashMap<String, BoardPiece>()
        val parts = fen.trim().split(Regex("\\s+"))
        val placement = parts.getOrNull(0) ?: ""
        val turnToken = parts.getOrNull(1) ?: "w"
        val moveNum = parts.getOrNull(5)?.toIntOrNull()?.coerceAtLeast(1) ?: 1

        val rankRows = placement.split("/")
        for (idx in rankRows.indices) {
            val rank = 8 - idx
            if (rank !in 1..8) continue
            var fileIdx = 0
            for (ch in rankRows[idx]) {
                if (fileIdx >= 8) break
                if (ch.isDigit()) {
                    fileIdx += ch.digitToInt()
                } else {
                    val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
                    val type = when (ch.lowercaseChar()) {
                        'p' -> PieceType.PAWN
                        'n' -> PieceType.KNIGHT
                        'b' -> PieceType.BISHOP
                        'r' -> PieceType.ROOK
                        'q' -> PieceType.QUEEN
                        'k' -> PieceType.KING
                        else -> null
                    }
                    if (type != null) {
                        val sq = "${files[fileIdx]}$rank"
                        board[sq] = BoardPiece(color, type)
                    }
                    fileIdx++
                }
            }
        }

        val turn = if (turnToken.lowercase() == "b") PieceColor.BLACK else PieceColor.WHITE
        val inCheck = isKingInCheck(board, turn)
        val hasAnyMove = hasAnyLegalMove(board, turn)
        val gameOver = !hasAnyMove
        val resultText = when {
            !hasAnyMove && inCheck -> if (turn == PieceColor.WHITE) "كش مات • فوز الأسود" else "كش مات • فوز الأبيض"
            !hasAnyMove && !inCheck -> "تعادل بالخنق (Stalemate)"
            else -> null
        }

        return ChessGameState(
            board = board,
            turn = turn,
            fullMoveNumber = moveNum,
            isCheck = inCheck,
            isGameOver = gameOver,
            gameResultText = resultText
        )
    }

    fun generateLegalMovesForSquare(state: ChessGameState, square: String): List<String> {
        val piece = state.board[square] ?: return emptyList()
        if (piece.color != state.turn) return emptyList()

        val pseudoMoves = generatePseudoMovesForSquare(state.board, square, piece)
        val legal = ArrayList<String>()

        for (uci in pseudoMoves) {
            val nextBoard = applyMoveToBoard(state.board, uci)
            if (!isKingInCheck(nextBoard, piece.color)) {
                legal.add(uci)
            }
        }
        return legal
    }

    fun applyUciMove(state: ChessGameState, uci: String): ChessGameState? {
        val clean = uci.trim().lowercase()
        if (clean.length < 4) return null

        val fromSq = clean.substring(0, 2)
        val toSq = clean.substring(2, 4)
        val promoChar = if (clean.length >= 5) clean[4] else null

        val piece = state.board[fromSq] ?: return null
        if (piece.color != state.turn) return null

        val legalMoves = generateLegalMovesForSquare(state, fromSq)
        val matchedMove = legalMoves.firstOrNull { candidate ->
            if (promoChar != null) {
                candidate == "$fromSq$toSq$promoChar"
            } else {
                candidate.startsWith("$fromSq$toSq")
            }
        } ?: return null

        val capturedPiece = state.board[toSq]
        val nextBoard = applyMoveToBoard(state.board, matchedMove)
        val movingPieceAfter = nextBoard[toSq] ?: piece
        val nextTurn = state.turn.opposite()
        val nextInCheck = isKingInCheck(nextBoard, nextTurn)
        val nextHasMoves = hasAnyLegalMove(nextBoard, nextTurn)
        val nextGameOver = !nextHasMoves

        val san = buildSan(
            movingPiece = piece,
            finalPiece = movingPieceAfter,
            fromSq = fromSq,
            toSq = toSq,
            captured = capturedPiece,
            uci = matchedMove,
            givesCheck = nextInCheck,
            isMate = !nextHasMoves && nextInCheck
        )

        val moveNum = if (state.turn == PieceColor.WHITE) state.fullMoveNumber else state.fullMoveNumber + 1
        val record = MoveRecord(
            moveNumber = state.fullMoveNumber,
            side = state.turn,
            san = san,
            uci = matchedMove,
            captured = capturedPiece
        )

        val resultText = when {
            !nextHasMoves && nextInCheck -> if (nextTurn == PieceColor.WHITE) "كش مات • فوز الأسود" else "كش مات • فوز الأبيض"
            !nextHasMoves && !nextInCheck -> "تعادل بالخنق (Stalemate)"
            else -> null
        }

        return state.copy(
            board = nextBoard,
            turn = nextTurn,
            selectedSquare = null,
            lastMoveUci = matchedMove,
            moveHistory = state.moveHistory + record,
            uciHistory = state.uciHistory + matchedMove,
            fullMoveNumber = moveNum,
            isCheck = nextInCheck,
            isGameOver = nextGameOver,
            gameResultText = resultText,
            isEngineThinking = false
        )
    }

    private fun applyMoveToBoard(board: Map<String, BoardPiece>, uci: String): Map<String, BoardPiece> {
        val fromSq = uci.substring(0, 2)
        val toSq = uci.substring(2, 4)
        val promoChar = if (uci.length >= 5) uci[4] else null

        val moving = board[fromSq] ?: return board
        val updated = LinkedHashMap(board)
        updated.remove(fromSq)

        val finalPiece = if (moving.type == PieceType.PAWN && promoChar != null) {
            val promoType = when (promoChar) {
                'q' -> PieceType.QUEEN
                'r' -> PieceType.ROOK
                'b' -> PieceType.BISHOP
                'n' -> PieceType.KNIGHT
                else -> PieceType.QUEEN
            }
            BoardPiece(moving.color, promoType)
        } else {
            moving
        }

        updated[toSq] = finalPiece
        return updated
    }

    private fun generatePseudoMovesForSquare(
        board: Map<String, BoardPiece>,
        square: String,
        piece: BoardPiece
    ): List<String> {
        val f = square[0] - 'a'
        val r = square[1] - '1'
        val moves = ArrayList<String>()

        fun sqAt(fileIdx: Int, rankIdx: Int): String? {
            if (fileIdx !in 0..7 || rankIdx !in 0..7) return null
            return "${files[fileIdx]}${rankIdx + 1}"
        }

        fun addSliding(dirs: List<Pair<Int, Int>>) {
            for ((df, dr) in dirs) {
                var nf = f + df
                var nr = r + dr
                while (nf in 0..7 && nr in 0..7) {
                    val targetSq = sqAt(nf, nr) ?: break
                    val occupant = board[targetSq]
                    if (occupant == null) {
                        moves.add("$square$targetSq")
                    } else {
                        if (occupant.color != piece.color) {
                            moves.add("$square$targetSq")
                        }
                        break
                    }
                    nf += df
                    nr += dr
                }
            }
        }

        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (piece.color == PieceColor.WHITE) 1 else -1
                val startRank = if (piece.color == PieceColor.WHITE) 1 else 6
                val promoRank = if (piece.color == PieceColor.WHITE) 7 else 0

                val oneStepRank = r + dir
                val oneSq = sqAt(f, oneStepRank)
                if (oneSq != null && board[oneSq] == null) {
                    if (oneStepRank == promoRank) {
                        for (p in listOf('q', 'r', 'b', 'n')) moves.add("$square$oneSq$p")
                    } else {
                        moves.add("$square$oneSq")
                        val twoStepRank = r + dir * 2
                        val twoSq = sqAt(f, twoStepRank)
                        if (r == startRank && twoSq != null && board[twoSq] == null) {
                            moves.add("$square$twoSq")
                        }
                    }
                }

                for (df in listOf(-1, 1)) {
                    val capFile = f + df
                    val capRank = r + dir
                    val capSq = sqAt(capFile, capRank) ?: continue
                    val target = board[capSq]
                    if (target != null && target.color != piece.color) {
                        if (capRank == promoRank) {
                            for (p in listOf('q', 'r', 'b', 'n')) moves.add("$square$capSq$p")
                        } else {
                            moves.add("$square$capSq")
                        }
                    }
                }
            }

            PieceType.KNIGHT -> {
                val jumps = listOf(
                    -2 to -1, -2 to 1, -1 to -2, -1 to 2,
                    1 to -2, 1 to 2, 2 to -1, 2 to 1
                )
                for ((df, dr) in jumps) {
                    val targetSq = sqAt(f + df, r + dr) ?: continue
                    val occupant = board[targetSq]
                    if (occupant == null || occupant.color != piece.color) {
                        moves.add("$square$targetSq")
                    }
                }
            }

            PieceType.BISHOP -> addSliding(listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1))
            PieceType.ROOK -> addSliding(listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1))
            PieceType.QUEEN -> addSliding(
                listOf(
                    -1 to -1, -1 to 1, 1 to -1, 1 to 1,
                    -1 to 0, 1 to 0, 0 to -1, 0 to 1
                )
            )

            PieceType.KING -> {
                val steps = listOf(
                    -1 to -1, -1 to 0, -1 to 1,
                    0 to -1, 0 to 1,
                    1 to -1, 1 to 0, 1 to 1
                )
                for ((df, dr) in steps) {
                    val targetSq = sqAt(f + df, r + dr) ?: continue
                    val occupant = board[targetSq]
                    if (occupant == null || occupant.color != piece.color) {
                        moves.add("$square$targetSq")
                    }
                }
            }
        }

        return moves
    }

    private fun isKingInCheck(board: Map<String, BoardPiece>, kingColor: PieceColor): Boolean {
        val kingSq = board.entries.firstOrNull {
            it.value.color == kingColor && it.value.type == PieceType.KING
        }?.key ?: return false

        val enemyColor = kingColor.opposite()
        for ((sq, piece) in board) {
            if (piece.color != enemyColor) continue
            if (canPieceAttackSquare(board, sq, piece, kingSq)) {
                return true
            }
        }
        return false
    }

    private fun canPieceAttackSquare(
        board: Map<String, BoardPiece>,
        fromSq: String,
        piece: BoardPiece,
        targetSq: String
    ): Boolean {
        val f1 = fromSq[0] - 'a'
        val r1 = fromSq[1] - '1'
        val f2 = targetSq[0] - 'a'
        val r2 = targetSq[1] - '1'
        val df = f2 - f1
        val dr = r2 - r1

        return when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (piece.color == PieceColor.WHITE) 1 else -1
                dr == dir && (df == 1 || df == -1)
            }
            PieceType.KNIGHT -> {
                val adf = kotlin.math.abs(df)
                val adr = kotlin.math.abs(dr)
                (adf == 2 && adr == 1) || (adf == 1 && adr == 2)
            }
            PieceType.KING -> {
                kotlin.math.abs(df) <= 1 && kotlin.math.abs(dr) <= 1 && (df != 0 || dr != 0)
            }
            PieceType.BISHOP, PieceType.ROOK, PieceType.QUEEN -> {
                val isDiag = kotlin.math.abs(df) == kotlin.math.abs(dr) && df != 0
                val isOrtho = (df == 0 && dr != 0) || (dr == 0 && df != 0)
                val allowed = when (piece.type) {
                    PieceType.BISHOP -> isDiag
                    PieceType.ROOK -> isOrtho
                    PieceType.QUEEN -> isDiag || isOrtho
                    else -> false
                }
                if (!allowed) return false

                val stepF = df.coerceIn(-1, 1)
                val stepR = dr.coerceIn(-1, 1)
                var cf = f1 + stepF
                var cr = r1 + stepR
                while (cf != f2 || cr != r2) {
                    val midSq = "${files[cf]}${cr + 1}"
                    if (board[midSq] != null) return false
                    cf += stepF
                    cr += stepR
                }
                true
            }
        }
    }

    private fun hasAnyLegalMove(board: Map<String, BoardPiece>, turn: PieceColor): Boolean {
        val dummyState = ChessGameState(board = board, turn = turn)
        for ((sq, piece) in board) {
            if (piece.color != turn) continue
            if (generateLegalMovesForSquare(dummyState, sq).isNotEmpty()) {
                return true
            }
        }
        return false
    }

    private fun buildSan(
        movingPiece: BoardPiece,
        finalPiece: BoardPiece,
        fromSq: String,
        toSq: String,
        captured: BoardPiece?,
        uci: String,
        givesCheck: Boolean,
        isMate: Boolean
    ): String {
        val prefix = when (movingPiece.type) {
            PieceType.PAWN -> if (captured != null) "${fromSq[0]}x" else ""
            PieceType.KNIGHT -> if (captured != null) "Nx" else "N"
            PieceType.BISHOP -> if (captured != null) "Bx" else "B"
            PieceType.ROOK -> if (captured != null) "Rx" else "R"
            PieceType.QUEEN -> if (captured != null) "Qx" else "Q"
            PieceType.KING -> if (captured != null) "Kx" else "K"
        }

        val promoSuffix = if (uci.length >= 5) {
            "=${finalPiece.type.name.first()}"
        } else {
            ""
        }

        val checkSuffix = when {
            isMate -> "#"
            givesCheck -> "+"
            else -> ""
        }

        return "$prefix$toSq$promoSuffix$checkSuffix"
    }
}
