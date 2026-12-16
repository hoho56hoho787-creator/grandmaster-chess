package com.grandmasterchess.app

import kotlin.math.abs

enum class PieceColor {
    WHITE, BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val symbol: String) {
    KING("K"),
    QUEEN("Q"),
    ROOK("R"),
    BISHOP("B"),
    KNIGHT("N"),
    PAWN("")
}

data class Piece(
    val color: PieceColor,
    val type: PieceType,
    val hasMoved: Boolean = false
)

data class Square(val row: Int, val col: Int) {
    fun toAlgebraic(): String {
        val file = ('a' + col)
        val rank = (8 - row)
        return "$file$rank"
    }

    fun toUci(): String = toAlgebraic()

    companion object {
        fun fromAlgebraic(notation: String): Square? {
            if (notation.length < 2) return null
            val col = notation[0].lowercaseChar() - 'a'
            val rank = notation[1].digitToIntOrNull() ?: return null
            val row = 8 - rank
            if (row !in 0..7 || col !in 0..7) return null
            return Square(row, col)
        }
    }
}

data class Move(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null,
    val isCastleKingside: Boolean = false,
    val isCastleQueenside: Boolean = false,
    val isEnPassant: Boolean = false
) {
    fun toUci(): String {
        val promo = when (promotion) {
            PieceType.QUEEN -> "q"
            PieceType.ROOK -> "r"
            PieceType.BISHOP -> "b"
            PieceType.KNIGHT -> "n"
            else -> ""
        }
        return "${from.toUci()}${to.toUci()}$promo"
    }
}

data class GameState(
    val board: Array<Array<Piece?>> = initialBoard(),
    val turn: PieceColor = PieceColor.WHITE,
    val enPassantTarget: Square? = null,
    val halfMoveClock: Int = 0,
    val fullMoveNumber: Int = 1,
    val moveHistorySan: List<String> = emptyList(),
    val lastMove: Move? = null
) {
    fun cloneBoard(): Array<Array<Piece?>> = Array(8) { r -> board[r].copyOf() }

    fun copyState(
        board: Array<Array<Piece?>> = this.cloneBoard(),
        turn: PieceColor = this.turn,
        enPassantTarget: Square? = this.enPassantTarget,
        halfMoveClock: Int = this.halfMoveClock,
        fullMoveNumber: Int = this.fullMoveNumber,
        moveHistorySan: List<String> = this.moveHistorySan,
        lastMove: Move? = this.lastMove
    ): GameState = GameState(
        board = board,
        turn = turn,
        enPassantTarget = enPassantTarget,
        halfMoveClock = halfMoveClock,
        fullMoveNumber = fullMoveNumber,
        moveHistorySan = moveHistorySan,
        lastMove = lastMove
    )

    companion object {
        fun initialBoard(): Array<Array<Piece?>> {
            val grid = Array(8) { arrayOfNulls<Piece>(8) }
            val backRank = listOf(
                PieceType.ROOK,
                PieceType.KNIGHT,
                PieceType.BISHOP,
                PieceType.QUEEN,
                PieceType.KING,
                PieceType.BISHOP,
                PieceType.KNIGHT,
                PieceType.ROOK
            )
            for (c in 0..7) {
                grid[0][c] = Piece(PieceColor.BLACK, backRank[c])
                grid[1][c] = Piece(PieceColor.BLACK, PieceType.PAWN)
                grid[6][c] = Piece(PieceColor.WHITE, PieceType.PAWN)
                grid[7][c] = Piece(PieceColor.WHITE, backRank[c])
            }
            return grid
        }
    }
}

object ChessLogic {
    private val pieceValues = mapOf(
        PieceType.PAWN to 100,
        PieceType.KNIGHT to 320,
        PieceType.BISHOP to 330,
        PieceType.ROOK to 500,
        PieceType.QUEEN to 900,
        PieceType.KING to 20000
    )

    fun isInside(row: Int, col: Int): Boolean = row in 0..7 && col in 0..7

    fun findKing(board: Array<Array<Piece?>>, color: PieceColor): Square? {
        for (r in 0..7) {
            for (c in 0..7) {
                val p = board[r][c]
                if (p != null && p.color == color && p.type == PieceType.KING) {
                    return Square(r, c)
                }
            }
        }
        return null
    }

    fun isSquareAttacked(board: Array<Array<Piece?>>, target: Square, byColor: PieceColor): Boolean {
        val pawnDir = if (byColor == PieceColor.WHITE) 1 else -1
        val pawnRow = target.row + pawnDir
        for (dc in listOf(-1, 1)) {
            val pc = target.col + dc
            if (isInside(pawnRow, pc)) {
                val piece = board[pawnRow][pc]
                if (piece != null && piece.color == byColor && piece.type == PieceType.PAWN) {
                    return true
                }
            }
        }

        val knightOffsets = listOf(
            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
            1 to -2, 1 to 2, 2 to -1, 2 to 1
        )
        for ((dr, dc) in knightOffsets) {
            val r = target.row + dr
            val c = target.col + dc
            if (isInside(r, c)) {
                val piece = board[r][c]
                if (piece != null && piece.color == byColor && piece.type == PieceType.KNIGHT) {
                    return true
                }
            }
        }

        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val r = target.row + dr
                val c = target.col + dc
                if (isInside(r, c)) {
                    val piece = board[r][c]
                    if (piece != null && piece.color == byColor && piece.type == PieceType.KING) {
                        return true
                    }
                }
            }
        }

        val orthoDirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in orthoDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (isInside(r, c)) {
                val piece = board[r][c]
                if (piece != null) {
                    if (piece.color == byColor && (piece.type == PieceType.ROOK || piece.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        val diagDirs = listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1)
        for ((dr, dc) in diagDirs) {
            var r = target.row + dr
            var c = target.col + dc
            while (isInside(r, c)) {
                val piece = board[r][c]
                if (piece != null) {
                    if (piece.color == byColor && (piece.type == PieceType.BISHOP || piece.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                r += dr
                c += dc
            }
        }

        return false
    }

    fun isInCheck(board: Array<Array<Piece?>>, color: PieceColor): Boolean {
        val kingSquare = findKing(board, color) ?: return false
        return isSquareAttacked(board, kingSquare, color.opposite())
    }

    private fun addSlidingMoves(
        board: Array<Array<Piece?>>,
        from: Square,
        color: PieceColor,
        directions: List<Pair<Int, Int>>,
        moves: MutableList<Move>
    ) {
        for ((dr, dc) in directions) {
            var r = from.row + dr
            var c = from.col + dc
            while (isInside(r, c)) {
                val target = board[r][c]
                val to = Square(r, c)
                if (target == null) {
                    moves.add(Move(from, to))
                } else {
                    if (target.color != color) {
                        moves.add(Move(from, to))
                    }
                    break
                }
                r += dr
                c += dc
            }
        }
    }

    private fun generatePseudoLegalMoves(state: GameState, color: PieceColor): List<Move> {
        val moves = mutableListOf<Move>()
        val board = state.board

        for (r in 0..7) {
            for (c in 0..7) {
                val piece = board[r][c] ?: continue
                if (piece.color != color) continue
                val from = Square(r, c)

                when (piece.type) {
                    PieceType.PAWN -> {
                        val dir = if (color == PieceColor.WHITE) -1 else 1
                        val startRow = if (color == PieceColor.WHITE) 6 else 1
                        val promoRow = if (color == PieceColor.WHITE) 0 else 7
                        val oneStepRow = r + dir

                        if (isInside(oneStepRow, c) && board[oneStepRow][c] == null) {
                            if (oneStepRow == promoRow) {
                                for (promo in listOf(
                                    PieceType.QUEEN,
                                    PieceType.ROOK,
                                    PieceType.BISHOP,
                                    PieceType.KNIGHT
                                )) {
                                    moves.add(Move(from, Square(oneStepRow, c), promotion = promo))
                                }
                            } else {
                                moves.add(Move(from, Square(oneStepRow, c)))
                            }

                            val twoStepRow = r + 2 * dir
                            if (r == startRow && isInside(twoStepRow, c) && board[twoStepRow][c] == null) {
                                moves.add(Move(from, Square(twoStepRow, c)))
                            }
                        }

                        for (dc in listOf(-1, 1)) {
                            val nc = c + dc
                            if (!isInside(oneStepRow, nc)) continue
                            val targetPiece = board[oneStepRow][nc]
                            if (targetPiece != null && targetPiece.color != color) {
                                if (oneStepRow == promoRow) {
                                    for (promo in listOf(
                                        PieceType.QUEEN,
                                        PieceType.ROOK,
                                        PieceType.BISHOP,
                                        PieceType.KNIGHT
                                    )) {
                                        moves.add(Move(from, Square(oneStepRow, nc), promotion = promo))
                                    }
                                } else {
                                    moves.add(Move(from, Square(oneStepRow, nc)))
                                }
                            } else if (state.enPassantTarget == Square(oneStepRow, nc)) {
                                moves.add(Move(from, Square(oneStepRow, nc), isEnPassant = true))
                            }
                        }
                    }

                    PieceType.KNIGHT -> {
                        val offsets = listOf(
                            -2 to -1, -2 to 1, -1 to -2, -1 to 2,
                            1 to -2, 1 to 2, 2 to -1, 2 to 1
                        )
                        for ((dr, dc) in offsets) {
                            val nr = r + dr
                            val nc = c + dc
                            if (isInside(nr, nc)) {
                                val target = board[nr][nc]
                                if (target == null || target.color != color) {
                                    moves.add(Move(from, Square(nr, nc)))
                                }
                            }
                        }
                    }

                    PieceType.BISHOP -> {
                        addSlidingMoves(
                            board,
                            from,
                            color,
                            listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1),
                            moves
                        )
                    }

                    PieceType.ROOK -> {
                        addSlidingMoves(
                            board,
                            from,
                            color,
                            listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1),
                            moves
                        )
                    }

                    PieceType.QUEEN -> {
                        addSlidingMoves(
                            board,
                            from,
                            color,
                            listOf(
                                -1 to 0, 1 to 0, 0 to -1, 0 to 1,
                                -1 to -1, -1 to 1, 1 to -1, 1 to 1
                            ),
                            moves
                        )
                    }

                    PieceType.KING -> {
                        for (dr in -1..1) {
                            for (dc in -1..1) {
                                if (dr == 0 && dc == 0) continue
                                val nr = r + dr
                                val nc = c + dc
                                if (isInside(nr, nc)) {
                                    val target = board[nr][nc]
                                    if (target == null || target.color != color) {
                                        moves.add(Move(from, Square(nr, nc)))
                                    }
                                }
                            }
                        }

                        val homeRow = if (color == PieceColor.WHITE) 7 else 0
                        if (r == homeRow && c == 4 && !piece.hasMoved && !isInCheck(board, color)) {
                            val kingSideRook = board[homeRow][7]
                            if (
                                kingSideRook != null &&
                                kingSideRook.color == color &&
                                kingSideRook.type == PieceType.ROOK &&
                                !kingSideRook.hasMoved &&
                                board[homeRow][5] == null &&
                                board[homeRow][6] == null &&
                                !isSquareAttacked(board, Square(homeRow, 5), color.opposite()) &&
                                !isSquareAttacked(board, Square(homeRow, 6), color.opposite())
                            ) {
                                moves.add(
                                    Move(
                                        from = from,
                                        to = Square(homeRow, 6),
                                        isCastleKingside = true
                                    )
                                )
                            }

                            val queenSideRook = board[homeRow][0]
                            if (
                                queenSideRook != null &&
                                queenSideRook.color == color &&
                                queenSideRook.type == PieceType.ROOK &&
                                !queenSideRook.hasMoved &&
                                board[homeRow][1] == null &&
                                board[homeRow][2] == null &&
                                board[homeRow][3] == null &&
                                !isSquareAttacked(board, Square(homeRow, 3), color.opposite()) &&
                                !isSquareAttacked(board, Square(homeRow, 2), color.opposite())
                            ) {
                                moves.add(
                                    Move(
                                        from = from,
                                        to = Square(homeRow, 2),
                                        isCastleQueenside = true
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        return moves
    }

    private fun applyMoveToBoard(board: Array<Array<Piece?>>, move: Move): Array<Array<Piece?>> {
        val nextBoard = Array(8) { r -> board[r].copyOf() }
        val movingPiece = nextBoard[move.from.row][move.from.col] ?: return nextBoard

        nextBoard[move.from.row][move.from.col] = null

        if (move.isEnPassant) {
            val capturedRow = move.from.row
            nextBoard[capturedRow][move.to.col] = null
        }

        if (move.isCastleKingside) {
            val row = move.from.row
            val rook = nextBoard[row][7]
            nextBoard[row][7] = null
            nextBoard[row][5] = rook?.copy(hasMoved = true)
        } else if (move.isCastleQueenside) {
            val row = move.from.row
            val rook = nextBoard[row][0]
            nextBoard[row][0] = null
            nextBoard[row][3] = rook?.copy(hasMoved = true)
        }

        val finalType = move.promotion ?: movingPiece.type
        nextBoard[move.to.row][move.to.col] = movingPiece.copy(
            type = finalType,
            hasMoved = true
        )

        return nextBoard
    }

    fun getLegalMoves(state: GameState, color: PieceColor = state.turn): List<Move> {
        val pseudoMoves = generatePseudoLegalMoves(state, color)
        return pseudoMoves.filter { move ->
            val nextBoard = applyMoveToBoard(state.board, move)
            !isInCheck(nextBoard, color)
        }
    }

    fun getLegalMovesForSquare(state: GameState, square: Square): List<Move> {
        return getLegalMoves(state, state.turn).filter { it.from == square }
    }

    fun makeMove(state: GameState, move: Move): GameState {
        val movingPiece = state.board[move.from.row][move.from.col] ?: return state
        val capturedPiece = if (move.isEnPassant) {
            state.board[move.from.row][move.to.col]
        } else {
            state.board[move.to.row][move.to.col]
        }

        val nextBoard = applyMoveToBoard(state.board, move)
        val nextTurn = state.turn.opposite()

        val nextEnPassant = if (
            movingPiece.type == PieceType.PAWN &&
            abs(move.to.row - move.from.row) == 2
        ) {
            val midRow = (move.from.row + move.to.row) / 2
            Square(midRow, move.from.col)
        } else {
            null
        }

        val resetHalfMove = movingPiece.type == PieceType.PAWN || capturedPiece != null
        val nextHalfMoveClock = if (resetHalfMove) 0 else state.halfMoveClock + 1
        val nextFullMoveNumber = if (state.turn == PieceColor.BLACK) {
            state.fullMoveNumber + 1
        } else {
            state.fullMoveNumber
        }

        val san = "${movingPiece.type.symbol}${move.to.toAlgebraic()}${
            move.promotion?.symbol?.let { "=$it" } ?: ""
        }"

        return state.copyState(
            board = nextBoard,
            turn = nextTurn,
            enPassantTarget = nextEnPassant,
            halfMoveClock = nextHalfMoveClock,
            fullMoveNumber = nextFullMoveNumber,
            moveHistorySan = state.moveHistorySan + san,
            lastMove = move
        )
    }

    fun toFen(state: GameState): String {
        val rows = (0..7).map { r ->
            val sb = StringBuilder()
            var emptyCount = 0
            for (c in 0..7) {
                val piece = state.board[r][c]
                if (piece == null) {
                    emptyCount++
                } else {
                    if (emptyCount > 0) {
                        sb.append(emptyCount)
                        emptyCount = 0
                    }
                    val ch = when (piece.type) {
                        PieceType.KING -> 'k'
                        PieceType.QUEEN -> 'q'
                        PieceType.ROOK -> 'r'
                        PieceType.BISHOP -> 'b'
                        PieceType.KNIGHT -> 'n'
                        PieceType.PAWN -> 'p'
                    }
                    sb.append(if (piece.color == PieceColor.WHITE) ch.uppercaseChar() else ch)
                }
            }
            if (emptyCount > 0) sb.append(emptyCount)
            sb.toString()
        }

        val activeColor = if (state.turn == PieceColor.WHITE) "w" else "b"

        val castling = buildString {
            val wKing = state.board[7][4]
            if (wKing?.type == PieceType.KING && wKing.color == PieceColor.WHITE && !wKing.hasMoved) {
                val wRookK = state.board[7][7]
                if (wRookK?.type == PieceType.ROOK && wRookK.color == PieceColor.WHITE && !wRookK.hasMoved) {
                    append('K')
                }
                val wRookQ = state.board[7][0]
                if (wRookQ?.type == PieceType.ROOK && wRookQ.color == PieceColor.WHITE && !wRookQ.hasMoved) {
                    append('Q')
                }
            }
            val bKing = state.board[0][4]
            if (bKing?.type == PieceType.KING && bKing.color == PieceColor.BLACK && !bKing.hasMoved) {
                val bRookK = state.board[0][7]
                if (bRookK?.type == PieceType.ROOK && bRookK.color == PieceColor.BLACK && !bRookK.hasMoved) {
                    append('k')
                }
                val bRookQ = state.board[0][0]
                if (bRookQ?.type == PieceType.ROOK && bRookQ.color == PieceColor.BLACK && !bRookQ.hasMoved) {
                    append('q')
                }
            }
            if (isEmpty()) append('-')
        }

        val epSquare = state.enPassantTarget?.toAlgebraic() ?: "-"
        return "${rows.joinToString("/")} $activeColor $castling $epSquare ${state.halfMoveClock} ${state.fullMoveNumber}"
    }

    fun parseUciMove(state: GameState, uci: String): Move? {
        val cleaned = uci.trim().lowercase()
        if (cleaned.length < 4) return null

        val from = Square.fromAlgebraic(cleaned.substring(0, 2)) ?: return null
        val to = Square.fromAlgebraic(cleaned.substring(2, 4)) ?: return null
        val promoChar = if (cleaned.length >= 5) cleaned[4] else null
        val desiredPromo = when (promoChar) {
            'q' -> PieceType.QUEEN
            'r' -> PieceType.ROOK
            'b' -> PieceType.BISHOP
            'n' -> PieceType.KNIGHT
            else -> null
        }

        val legalMoves = getLegalMoves(state, state.turn)
        return legalMoves.firstOrNull { move ->
            move.from == from &&
                move.to == to &&
                (desiredPromo == null || move.promotion == desiredPromo)
        }
    }

    fun chooseFallbackMove(state: GameState, color: PieceColor = state.turn): Move? {
        val legalMoves = getLegalMoves(state, color)
        if (legalMoves.isEmpty()) return null

        return legalMoves.maxByOrNull { move ->
            var score = 0
            val target = state.board[move.to.row][move.to.col]
            if (target != null) {
                score += (pieceValues[target.type] ?: 0) * 10
            }
            if (move.promotion != null) {
                score += (pieceValues[move.promotion] ?: 0) * 8
            }
            if (move.isCastleKingside || move.isCastleQueenside) {
                score += 60
            }
            val nextBoard = applyMoveToBoard(state.board, move)
            if (isInCheck(nextBoard, color.opposite())) {
                score += 50
            }
            score
        }
    }
}
