package com.example.chess

enum class PieceColor {
    WHITE,
    BLACK;

    fun opposite(): PieceColor = if (this == WHITE) BLACK else WHITE
}

enum class PieceType(val fenChar: Char, val sanLetter: String, val value: Int) {
    PAWN('p', "", 1),
    KNIGHT('n', "N", 3),
    BISHOP('b', "B", 3),
    ROOK('r', "R", 5),
    QUEEN('q', "Q", 9),
    KING('k', "K", 0);

    fun toFenChar(color: PieceColor): Char =
        if (color == PieceColor.WHITE) fenChar.uppercaseChar() else fenChar
}

data class ChessPiece(
    val color: PieceColor,
    val type: PieceType
)

data class Square(val file: Int, val rank: Int) {
    init {
        require(file in 0..7 && rank in 0..7) { "Invalid square ($file, $rank)" }
    }

    val index: Int get() = rank * 8 + file

    fun toAlgebraic(): String = "${'a' + file}${'1' + rank}"

    companion object {
        fun fromIndex(index: Int): Square = Square(index % 8, index / 8)

        fun fromAlgebraic(notation: String): Square {
            require(notation.length == 2) { "Invalid algebraic square: $notation" }
            val file = notation[0] - 'a'
            val rank = notation[1] - '1'
            return Square(file, rank)
        }
    }
}

data class CastlingRights(
    val whiteKingSide: Boolean = true,
    val whiteQueenSide: Boolean = true,
    val blackKingSide: Boolean = true,
    val blackQueenSide: Boolean = true
) {
    fun toFenPart(): String {
        val sb = StringBuilder()
        if (whiteKingSide) sb.append('K')
        if (whiteQueenSide) sb.append('Q')
        if (blackKingSide) sb.append('k')
        if (blackQueenSide) sb.append('q')
        return if (sb.isEmpty()) "-" else sb.toString()
    }
}

data class ChessMove(
    val from: Square,
    val to: Square,
    val promotion: PieceType? = null
)

enum class GameStatus {
    ONGOING,
    CHECK,
    CHECKMATE,
    STALEMATE,
    DRAW_FIFTY_MOVE,
    DRAW_INSUFFICIENT_MATERIAL,
    DRAW_THREEFOLD
}

data class ChessBoardState(
    val board: List<ChessPiece?>,
    val turn: PieceColor,
    val castling: CastlingRights,
    val enPassantTarget: Square?,
    val halfMoveClock: Int,
    val fullMoveNumber: Int,
    val positionHistory: List<String> = emptyList(),
    val lastMove: ChessMove? = null
) {
    fun pieceAt(square: Square): ChessPiece? = board[square.index]
    fun pieceAt(file: Int, rank: Int): ChessPiece? =
        if (file in 0..7 && rank in 0..7) board[rank * 8 + file] else null

    fun repetitionKey(): String {
        val sb = StringBuilder()
        for (rank in 7 downTo 0) {
            var empty = 0
            for (file in 0..7) {
                val p = pieceAt(file, rank)
                if (p == null) {
                    empty++
                } else {
                    if (empty > 0) {
                        sb.append(empty)
                        empty = 0
                    }
                    sb.append(p.type.toFenChar(p.color))
                }
            }
            if (empty > 0) sb.append(empty)
            if (rank > 0) sb.append('/')
        }
        sb.append(' ').append(if (turn == PieceColor.WHITE) 'w' else 'b')
        sb.append(' ').append(castling.toFenPart())
        sb.append(' ').append(enPassantTarget?.toAlgebraic() ?: "-")
        return sb.toString()
    }
}

data class PlayedMoveResult(
    val move: ChessMove,
    val san: String,
    val stateAfter: ChessBoardState,
    val statusAfter: GameStatus
)
