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
            val col = notation[0] - 'a'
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
    fun cloneBoard(): Array<Array<Piece?>> =
        Array(8) { r -> board[r].copyOf() }

    companion object {
        fun initialBoard(): Array<Array<Piece?>> {
            val grid = Array(8) { arrayOfNulls<Piece>(8) }
            val backRank = listOf(
                PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
                PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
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
                                for (promo in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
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
                                    for (promo in listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)) {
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
                        addSlidingMoves(board, from, color, listOf(-1 to -1, -1 to 1, 1 to -1, 1 to 1), moves)
                    }

                    PieceType.ROOK -> {
                        addSlidingMoves(board, from, color, listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1), moves)
                    }

                    PieceType.QUEEN -> {
                        addSlidingMoves(
                            board,
                            from,
                            color,
                            listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1, -1 to -1, -1 to 1, 1 to -1, 1 to 1),
                            moves
                        )
                    }

                    PieceType.KING -> {
                        for (dr
