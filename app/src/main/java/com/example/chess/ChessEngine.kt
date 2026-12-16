package com.example.chess

import kotlin.math.abs

object ChessEngine {
    const val STANDARD_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"

    fun initialBoard(): ChessBoardState = fromFen(STANDARD_FEN)

    fun fromFen(fen: String): ChessBoardState {
        val parts = fen.trim().split(Regex("\\s+"))
        require(parts.size >= 4) { "Invalid FEN: $fen" }

        val board = MutableList<ChessPiece?>(64) { null }
        val ranks = parts[0].split('/')
        require(ranks.size == 8) { "Invalid FEN board ranks: $fen" }

        for (fenRankIdx in 0..7) {
            val rank = 7 - fenRankIdx
            var file = 0
            for (ch in ranks[fenRankIdx]) {
                if (ch.isDigit()) {
                    file += ch - '0'
                } else {
                    val color = if (ch.isUpperCase()) PieceColor.WHITE else PieceColor.BLACK
                    val type = when (ch.lowercaseChar()) {
                        'p' -> PieceType.PAWN
                        'n' -> PieceType.KNIGHT
                        'b' -> PieceType.BISHOP
                        'r' -> PieceType.ROOK
                        'q' -> PieceType.QUEEN
                        'k' -> PieceType.KING
                        else -> throw IllegalArgumentException("Unknown FEN piece '$ch' in $fen")
                    }
                    require(file in 0..7) { "FEN file overflow in $fen" }
                    board[rank * 8 + file] = ChessPiece(color, type)
                    file++
                }
            }
            require(file == 8) { "FEN rank width != 8 in $fen" }
        }

        val turn = when (parts[1]) {
            "w" -> PieceColor.WHITE
            "b" -> PieceColor.BLACK
            else -> throw IllegalArgumentException("Invalid FEN turn: ${parts[1]}")
        }

        val castlingStr = parts[2]
        val castling = CastlingRights(
            whiteKingSide = 'K' in castlingStr,
            whiteQueenSide = 'Q' in castlingStr,
            blackKingSide = 'k' in castlingStr,
            blackQueenSide = 'q' in castlingStr
        )

        val ep = if (parts[3] == "-") null else Square.fromAlgebraic(parts[3])
        val halfMove = parts.getOrNull(4)?.toIntOrNull() ?: 0
        val fullMove = parts.getOrNull(5)?.toIntOrNull() ?: 1

        val initial = ChessBoardState(
            board = board,
            turn = turn,
            castling = castling,
            enPassantTarget = ep,
            halfMoveClock = halfMove,
            fullMoveNumber = fullMove
        )
        return initial.copy(positionHistory = listOf(initial.repetitionKey()))
    }

    fun toFen(state: ChessBoardState): String {
        return "${state.repetitionKey()} ${state.halfMoveClock} ${state.fullMoveNumber}"
    }

    fun findKing(board: List<ChessPiece?>, color: PieceColor): Square? {
        for (i in 0 until 64) {
            val p = board[i]
            if (p != null && p.color == color && p.type == PieceType.KING) {
                return Square.fromIndex(i)
            }
        }
        return null
    }

    fun isSquareAttacked(
        board: List<ChessPiece?>,
        target: Square,
        byColor: PieceColor
    ): Boolean {
        // Pawn attacks
        val pawnDir = if (byColor == PieceColor.WHITE) -1 else 1
        val pawnRank = target.rank + pawnDir
        if (pawnRank in 0..7) {
            for (df in intArrayOf(-1, 1)) {
                val pf = target.file + df
                if (pf in 0..7) {
                    val p = board[pawnRank * 8 + pf]
                    if (p != null && p.color == byColor && p.type == PieceType.PAWN) return true
                }
            }
        }

        // Knight attacks
        val knightOffsets = arrayOf(
            intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
            intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
        )
        for (off in knightOffsets) {
            val f = target.file + off[0]
            val r = target.rank + off[1]
            if (f in 0..7 && r in 0..7) {
                val p = board[r * 8 + f]
                if (p != null && p.color == byColor && p.type == PieceType.KNIGHT) return true
            }
        }

        // King attacks
        for (df in -1..1) {
            for (dr in -1..1) {
                if (df == 0 && dr == 0) continue
                val f = target.file + df
                val r = target.rank + dr
                if (f in 0..7 && r in 0..7) {
                    val p = board[r * 8 + f]
                    if (p != null && p.color == byColor && p.type == PieceType.KING) return true
                }
            }
        }

        // Orthogonal rays (Rook / Queen)
        val orthoDirs = arrayOf(
            intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1)
        )
        for (dir in orthoDirs) {
            var f = target.file + dir[0]
            var r = target.rank + dir[1]
            while (f in 0..7 && r in 0..7) {
                val p = board[r * 8 + f]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.ROOK || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                f += dir[0]
                r += dir[1]
            }
        }

        // Diagonal rays (Bishop / Queen)
        val diagDirs = arrayOf(
            intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1)
        )
        for (dir in diagDirs) {
            var f = target.file + dir[0]
            var r = target.rank + dir[1]
            while (f in 0..7 && r in 0..7) {
                val p = board[r * 8 + f]
                if (p != null) {
                    if (p.color == byColor && (p.type == PieceType.BISHOP || p.type == PieceType.QUEEN)) {
                        return true
                    }
                    break
                }
                f += dir[0]
                r += dir[1]
            }
        }

        return false
    }

    fun isInCheck(state: ChessBoardState, color: PieceColor = state.turn): Boolean {
        val kingSq = findKing(state.board, color) ?: return false
        return isSquareAttacked(state.board, kingSq, color.opposite())
    }

    fun legalMoves(state: ChessBoardState): List<ChessMove> {
        val pseudo = mutableListOf<ChessMove>()
        val us = state.turn
        for (idx in 0 until 64) {
            val piece = state.board[idx] ?: continue
            if (piece.color != us) continue
            val from = Square.fromIndex(idx)
            generatePseudoMovesForPiece(state, from, piece, pseudo)
        }
        return pseudo.filter { move ->
            val nextBoard = applyMoveRaw(state, move)
            val kingSq = findKing(nextBoard, us) ?: return@filter false
            !isSquareAttacked(nextBoard, kingSq, us.opposite())
        }
    }

    fun legalMovesFrom(state: ChessBoardState, from: Square): List<ChessMove> {
        val piece = state.pieceAt(from) ?: return emptyList()
        if (piece.color != state.turn) return emptyList()
        val pseudo = mutableListOf<ChessMove>()
        generatePseudoMovesForPiece(state, from, piece, pseudo)
        return pseudo.filter { move ->
            val nextBoard = applyMoveRaw(state, move)
            val kingSq = findKing(nextBoard, state.turn) ?: return@filter false
            !isSquareAttacked(nextBoard, kingSq, state.turn.opposite())
        }
    }

    private fun generatePseudoMovesForPiece(
        state: ChessBoardState,
        from: Square,
        piece: ChessPiece,
        out: MutableList<ChessMove>
    ) {
        val us = piece.color
        when (piece.type) {
            PieceType.PAWN -> {
                val dir = if (us == PieceColor.WHITE) 1 else -1
                val startRank = if (us == PieceColor.WHITE) 1 else 6
                val promoRank = if (us == PieceColor.WHITE) 7 else 0

                val oneRank = from.rank + dir
                if (oneRank in 0..7 && state.pieceAt(from.file, oneRank) == null) {
                    val to = Square(from.file, oneRank)
                    if (oneRank == promoRank) {
                        addPromotions(from, to, out)
                    } else {
                        out.add(ChessMove(from, to))
                        if (from.rank == startRank) {
                            val twoRank = from.rank + 2 * dir
                            if (state.pieceAt(from.file, twoRank) == null) {
                                out.add(ChessMove(from, Square(from.file, twoRank)))
                            }
                        }
                    }
                }

                // Captures & en passant
                for (df in intArrayOf(-1, 1)) {
                    val cf = from.file + df
                    if (cf !in 0..7 || oneRank !in 0..7) continue
                    val targetSq = Square(cf, oneRank)
                    val targetPiece = state.pieceAt(targetSq)
                    if (targetPiece != null && targetPiece.color != us) {
                        if (oneRank == promoRank) {
                            addPromotions(from, targetSq, out)
                        } else {
                            out.add(ChessMove(from, targetSq))
                        }
                    } else if (state.enPassantTarget == targetSq) {
                        out.add(ChessMove(from, targetSq))
                    }
                }
            }

            PieceType.KNIGHT -> {
                val offsets = arrayOf(
                    intArrayOf(-2, -1), intArrayOf(-2, 1), intArrayOf(-1, -2), intArrayOf(-1, 2),
                    intArrayOf(1, -2), intArrayOf(1, 2), intArrayOf(2, -1), intArrayOf(2, 1)
                )
                for (off in offsets) {
                    val f = from.file + off[0]
                    val r = from.rank + off[1]
                    if (f in 0..7 && r in 0..7) {
                        val target = state.pieceAt(f, r)
                        if (target == null || target.color != us) {
                            out.add(ChessMove(from, Square(f, r)))
                        }
                    }
                }
            }

            PieceType.BISHOP -> addSlidingMoves(
                state, from, us,
                arrayOf(intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1)),
                out
            )

            PieceType.ROOK -> addSlidingMoves(
                state, from, us,
                arrayOf(intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1)),
                out
            )

            PieceType.QUEEN -> addSlidingMoves(
                state, from, us,
                arrayOf(
                    intArrayOf(1, 1), intArrayOf(1, -1), intArrayOf(-1, 1), intArrayOf(-1, -1),
                    intArrayOf(1, 0), intArrayOf(-1, 0), intArrayOf(0, 1), intArrayOf(0, -1)
                ),
                out
            )

            PieceType.KING -> {
                for (df in -1..1) {
                    for (dr in -1..1) {
                        if (df == 0 && dr == 0) continue
                        val f = from.file + df
                        val r = from.rank + dr
                        if (f in 0..7 && r in 0..7) {
                            val target = state.pieceAt(f, r)
                            if (target == null || target.color != us) {
                                out.add(ChessMove(from, Square(f, r)))
                            }
                        }
                    }
                }

                // Castling
                val homeRank = if (us == PieceColor.WHITE) 0 else 7
                if (from.file == 4 && from.rank == homeRank && !isInCheck(state, us)) {
                    val canKingSide = if (us == PieceColor.WHITE) state.castling.whiteKingSide else state.castling.blackKingSide
                    if (canKingSide &&
                        state.pieceAt(5, homeRank) == null &&
                        state.pieceAt(6, homeRank) == null
                    ) {
                        val rook = state.pieceAt(7, homeRank)
                        if (rook?.color == us && rook.type == PieceType.ROOK &&
                            !isSquareAttacked(state.board, Square(5, homeRank), us.opposite()) &&
                            !isSquareAttacked(state.board, Square(6, homeRank), us.opposite())
                        ) {
                            out.add(ChessMove(from, Square(6, homeRank)))
                        }
                    }

                    val canQueenSide = if (us == PieceColor.WHITE) state.castling.whiteQueenSide else state.castling.blackQueenSide
                    if (canQueenSide &&
                        state.pieceAt(3, homeRank) == null &&
                        state.pieceAt(2, homeRank) == null &&
                        state.pieceAt(1, homeRank) == null
                    ) {
                        val rook = state.pieceAt(0, homeRank)
                        if (rook?.color == us && rook.type == PieceType.ROOK &&
                            !isSquareAttacked(state.board, Square(3, homeRank), us.opposite()) &&
                            !isSquareAttacked(state.board, Square(2, homeRank), us.opposite())
                        ) {
                            out.add(ChessMove(from, Square(2, homeRank)))
                        }
                    }
                }
            }
        }
    }

    private fun addPromotions(from: Square, to: Square, out: MutableList<ChessMove>) {
        out.add(ChessMove(from, to, PieceType.QUEEN))
        out.add(ChessMove(from, to, PieceType.ROOK))
        out.add(ChessMove(from, to, PieceType.BISHOP))
        out.add(ChessMove(from, to, PieceType.KNIGHT))
    }

    private fun addSlidingMoves(
        state: ChessBoardState,
        from: Square,
        us: PieceColor,
        dirs: Array<IntArray>,
        out: MutableList<ChessMove>
    ) {
        for (dir in dirs) {
            var f = from.file + dir[0]
            var r = from.rank + dir[1]
            while (f in 0..7 && r in 0..7) {
                val target = state.pieceAt(f, r)
                if (target == null) {
                    out.add(ChessMove(from, Square(f, r)))
                } else {
                    if (target.color != us) {
                        out.add(ChessMove(from, Square(f, r)))
                    }
                    break
                }
                f += dir[0]
                r += dir[1]
            }
        }
    }

    private fun applyMoveRaw(state: ChessBoardState, move: ChessMove): List<ChessPiece?> {
        val board = state.board.toMutableList()
        val moving = board[move.from.index] ?: return board
        board[move.from.index] = null

        // En passant capture
        if (moving.type == PieceType.PAWN && move.to == state.enPassantTarget && move.from.file != move.to.file) {
            val capturedPawnRank = if (moving.color == PieceColor.WHITE) move.to.rank - 1 else move.to.rank + 1
            board[capturedPawnRank * 8 + move.to.file] = null
        }

        // Castling rook shift
        if (moving.type == PieceType.KING && abs(move.to.file - move.from.file) == 2) {
            val rank = move.from.rank
            if (move.to.file == 6) {
                board[rank * 8 + 5] = board[rank * 8 + 7]
                board[rank * 8 + 7] = null
            } else if (move.to.file == 2) {
                board[rank * 8 + 3] = board[rank * 8 + 0]
                board[rank * 8 + 0] = null
            }
        }

        val placed = if (move.promotion != null) ChessPiece(moving.color, move.promotion) else moving
        board[move.to.index] = placed
        return board
    }

    fun makeMove(state: ChessBoardState, move: ChessMove): ChessBoardState? {
        val legal = legalMoves(state)
        if (move !in legal) return null

        val moving = state.pieceAt(move.from) ?: return null
        val captured = state.pieceAt(move.to)
        val isEnPassantCapture =
            moving.type == PieceType.PAWN && move.to == state.enPassantTarget && move.from.file != move.to.file

        val nextBoard = applyMoveRaw(state, move)

        val newEp = if (moving.type == PieceType.PAWN && abs(move.to.rank - move.from.rank) == 2) {
            Square(move.from.file, (move.from.rank + move.to.rank) / 2)
        } else null

        var wK = state.castling.whiteKingSide
        var wQ = state.castling.whiteQueenSide
        var bK = state.castling.blackKingSide
        var bQ = state.castling.blackQueenSide

        if (moving.type == PieceType.KING) {
            if (moving.color == PieceColor.WHITE) {
                wK = false; wQ = false
            } else {
                bK = false; bQ = false
            }
        }
        if (moving.type == PieceType.ROOK) {
            if (move.from == Square(0, 0)) wQ = false
            if (move.from == Square(7, 0)) wK = false
            if (move.from == Square(0, 7)) bQ = false
            if (move.from == Square(7, 7)) bK = false
        }
        // If a rook is captured on its corner square
        if (move.to == Square(0, 0)) wQ = false
        if (move.to == Square(7, 0)) wK = false
        if (move.to == Square(0, 7)) bQ = false
        if (move.to == Square(7, 7)) bK = false

        val nextHalfMove =
            if (moving.type == PieceType.PAWN || captured != null || isEnPassantCapture) 0
            else state.halfMoveClock + 1
        val nextFullMove =
            if (state.turn == PieceColor.BLACK) state.fullMoveNumber + 1 else state.fullMoveNumber

        val tempState = ChessBoardState(
            board = nextBoard,
            turn = state.turn.opposite(),
            castling = CastlingRights(wK, wQ, bK, bQ),
            enPassantTarget = newEp,
            halfMoveClock = nextHalfMove,
            fullMoveNumber = nextFullMove,
            lastMove = move
        )
        val key = tempState.repetitionKey()
        return tempState.copy(positionHistory = state.positionHistory + key)
    }

    fun gameStatus(state: ChessBoardState): GameStatus {
        val moves = legalMoves(state)
        val inCheck = isInCheck(state)
        if (moves.isEmpty()) {
            return if (inCheck) GameStatus.CHECKMATE else GameStatus.STALEMATE
        }
        if (state.halfMoveClock >= 100) return GameStatus.DRAW_FIFTY_MOVE
        val currentKey = state.repetitionKey()
        if (state.positionHistory.count { it == currentKey } >= 3) return GameStatus.DRAW_THREEFOLD
        if (isInsufficientMaterial(state.board)) return GameStatus.DRAW_INSUFFICIENT_MATERIAL
        return if (inCheck) GameStatus.CHECK else GameStatus.ONGOING
    }

    private fun isInsufficientMaterial(board: List<ChessPiece?>): Boolean {
        val whitePieces = mutableListOf<Pair<Square, PieceType>>()
        val blackPieces = mutableListOf<Pair<Square, PieceType>>()
        for (i in 0 until 64) {
            val p = board[i] ?: continue
            if (p.type == PieceType.KING) continue
            val sq = Square.fromIndex(i)
            if (p.color == PieceColor.WHITE) whitePieces.add(sq to p.type)
            else blackPieces.add(sq to p.type)
        }
        if (whitePieces.isEmpty() && blackPieces.isEmpty()) return true
        if (whitePieces.size == 1 && blackPieces.isEmpty() &&
            (whitePieces[0].second == PieceType.BISHOP || whitePieces[0].second == PieceType.KNIGHT)
        ) return true
        if (blackPieces.size == 1 && whitePieces.isEmpty() &&
            (blackPieces[0].second == PieceType.BISHOP || blackPieces[0].second == PieceType.KNIGHT)
        ) return true
        if (whitePieces.size == 1 && blackPieces.size == 1 &&
            whitePieces[0].second == PieceType.BISHOP && blackPieces[0].second == PieceType.BISHOP
        ) {
            val wLight = (whitePieces[0].first.file + whitePieces[0].first.rank) % 2
            val bLight = (blackPieces[0].first.file + blackPieces[0].first.rank) % 2
            if (wLight == bLight) return true
        }
        return false
    }

    fun toSan(state: ChessBoardState, move: ChessMove): String {
        val moving = state.pieceAt(move.from) ?: return move.from.toAlgebraic() + move.to.toAlgebraic()
        val nextState = makeMove(state, move) ?: return move.from.toAlgebraic() + move.to.toAlgebraic()
        val nextStatus = gameStatus(nextState)
        val suffix = when (nextStatus) {
            GameStatus.CHECKMATE -> "#"
            GameStatus.CHECK -> "+"
            else -> ""
        }

        if (moving.type == PieceType.KING && abs(move.to.file - move.from.file) == 2) {
            val castle = if (move.to.file == 6) "O-O" else "O-O-O"
            return castle + suffix
        }

        val isCapture = state.pieceAt(move.to) != null ||
            (moving.type == PieceType.PAWN && move.to == state.enPassantTarget && move.from.file != move.to.file)

        val sb = StringBuilder()
        if (moving.type == PieceType.PAWN) {
            if (isCapture) {
                sb.append('a' + move.from.file).append('x')
            }
            sb.append(move.to.toAlgebraic())
            if (move.promotion != null) {
                sb.append('=').append(move.promotion.sanLetter)
            }
        } else {
            sb.append(moving.type.sanLetter)
            val ambiguous = legalMoves(state).filter { other ->
                other.to == move.to &&
                    other.from != move.from &&
                    state.pieceAt(other.from)?.type == moving.type
            }
            if (ambiguous.isNotEmpty()) {
                val sameFile = ambiguous.any { it.from.file == move.from.file }
                val sameRank = ambiguous.any { it.from.rank == move.from.rank }
                if (!sameFile) {
                    sb.append('a' + move.from.file)
                } else if (!sameRank) {
                    sb.append('1' + move.from.rank)
                } else {
                    sb.append(move.from.toAlgebraic())
                }
            }
            if (isCapture) sb.append('x')
            sb.append(move.to.toAlgebraic())
        }
        sb.append(suffix)
        return sb.toString()
    }

    fun parseSan(state: ChessBoardState, rawSan: String): ChessMove? {
        val clean = rawSan.trim()
            .replace("+", "")
            .replace("#", "")
            .replace("!", "")
            .replace("?", "")
            .replace("0-0-0", "O-O-O")
            .replace("0-0", "O-O")

        val legal = legalMoves(state)
        if (clean == "O-O") {
            val rank = if (state.turn == PieceColor.WHITE) 0 else 7
            return legal.firstOrNull {
                state.pieceAt(it.from)?.type == PieceType.KING &&
                    it.from == Square(4, rank) && it.to == Square(6, rank)
            }
        }
        if (clean == "O-O-O") {
            val rank = if (state.turn == PieceColor.WHITE) 0 else 7
            return legal.firstOrNull {
                state.pieceAt(it.from)?.type == PieceType.KING &&
                    it.from == Square(4, rank) && it.to == Square(2, rank)
            }
        }

        // Promotion
        var working = clean
        var promo: PieceType? = null
        val eqIdx = working.indexOf('=')
        if (eqIdx != -1 && eqIdx + 1 < working.length) {
            promo = when (working[eqIdx + 1].uppercaseChar()) {
                'Q' -> PieceType.QUEEN
                'R' -> PieceType.ROOK
                'B' -> PieceType.BISHOP
                'N' -> PieceType.KNIGHT
                else -> null
            }
            working = working.substring(0, eqIdx)
        }

        val pieceType = when (working.firstOrNull()) {
            'N' -> PieceType.KNIGHT
            'B' -> PieceType.BISHOP
            'R' -> PieceType.ROOK
            'Q' -> PieceType.QUEEN
            'K' -> PieceType.KING
            else -> PieceType.PAWN
        }
        if (pieceType != PieceType.PAWN) {
            working = working.drop(1)
        }
        working = working.replace("x", "")
        if (working.length < 2) return null

        val targetStr = working.takeLast(2)
        val targetSquare = runCatching { Square.fromAlgebraic(targetStr) }.getOrNull() ?: return null
        val disambig = working.dropLast(2)

        var reqFile: Int? = null
        var reqRank: Int? = null
        for (ch in disambig) {
            if (ch in 'a'..'h') reqFile = ch - 'a'
            else if (ch in '1'..'8') reqRank = ch - '1'
        }

        return legal.firstOrNull { move ->
            val p = state.pieceAt(move.from)
            p != null &&
                p.type == pieceType &&
                move.to == targetSquare &&
                move.promotion == promo &&
                (reqFile == null || move.from.file == reqFile) &&
                (reqRank == null || move.from.rank == reqRank)
        }
    }

    fun playSanSequence(startingFen: String, sanMoves: List<String>): Result<List<PlayedMoveResult>> {
        return runCatching {
            var current = fromFen(startingFen)
            val results = mutableListOf<PlayedMoveResult>()
            for ((index, rawSan) in sanMoves.withIndex()) {
                val move = parseSan(current, rawSan)
                    ?: throw IllegalArgumentException("Illegal or ambiguous SAN '$rawSan' at ply ${index + 1} (FEN: ${toFen(current)})")
                val canonicalSan = toSan(current, move)
                val next = makeMove(current, move)
                    ?: throw IllegalStateException("Move rejected after parseSan: $rawSan")
                results.add(
                    PlayedMoveResult(
                        move = move,
                        san = canonicalSan,
                        stateAfter = next,
                        statusAfter = gameStatus(next)
                    )
                )
                current = next
            }
            results
        }
    }

    /**
     * Parses human-readable opening notation (e.g. "1.d4 d5 2.c4 c6" or "3...a6 4.Ba4 Nf6")
     * into individual SAN tokens. If an alternative line is separated by '/', uses the first branch.
     */
    fun extractSanTokens(notation: String): List<String> {
        val primaryBranch = notation.substringBefore('/').trim()
        if (primaryBranch.isEmpty()) return emptyList()
        val rawTokens = primaryBranch.split(Regex("\\s+"))
        val sans = mutableListOf<String>()
        val moveNumRegex = Regex("^\\d+\\.{1,3}$")
        val attachedNumRegex = Regex("^\\d+\\.{1,3}(.+)$")
        for (tok in rawTokens) {
            val cleaned = tok.trim()
            if (cleaned.isEmpty() || moveNumRegex.matches(cleaned)) continue
            val match = attachedNumRegex.matchEntire(cleaned)
            val san = match?.groupValues?.get(1) ?: cleaned
            if (san.isNotBlank() && san !in setOf("...", "*", "1-0", "0-1", "1/2-1/2")) {
                sans.add(san)
            }
        }
        return sans
    }

    /**
     * Plays an opening's main line or a variation line starting from the standard position.
     * For variations starting mid-line (e.g. "3...a6 4.Ba4"), automatically prepends the
     * matching prefix from mainMoves.
     */
    fun playOpeningLine(mainMovesNotation: String, variationNotation: String? = null): List<PlayedMoveResult> {
        val mainTokens = extractSanTokens(mainMovesNotation)
        if (variationNotation.isNullOrBlank()) {
            return playSanSequence(STANDARD_FEN, mainTokens).getOrElse { emptyList() }
        }

        val primaryVar = variationNotation.substringBefore('/').trim()
        val varTokens = extractSanTokens(primaryVar)
        if (varTokens.isEmpty()) {
            return playSanSequence(STANDARD_FEN, mainTokens).getOrElse { emptyList() }
        }

        val startMatch = Regex("^(\\d+)(\\.{1,3})").find(primaryVar)
        val combined = if (startMatch != null) {
            val moveNum = startMatch.groupValues[1].toIntOrNull() ?: 1
            val isBlack = startMatch.groupValues[2].length >= 3
            val startPly = ((moveNum - 1) * 2 + if (isBlack) 1 else 0).coerceAtLeast(0)
            if (startPly == 0) {
                varTokens
            } else if (startPly <= mainTokens.size) {
                mainTokens.take(startPly) + varTokens
            } else {
                mainTokens + varTokens
            }
        } else {
            varTokens
        }

        return playSanSequence(STANDARD_FEN, combined).getOrNull()
            ?: playSanSequence(STANDARD_FEN, varTokens).getOrNull()
            ?: playSanSequence(STANDARD_FEN, mainTokens).getOrElse { emptyList() }
    }
}

