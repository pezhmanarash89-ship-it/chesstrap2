package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.ChessBoardState
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.ui.theme.BoardBorderGold
import com.example.ui.theme.BoardCheckRed
import com.example.ui.theme.BoardDarkSquare
import com.example.ui.theme.BoardHighlightGold
import com.example.ui.theme.BoardLegalDot
import com.example.ui.theme.BoardLightSquare
import com.example.ui.theme.BoardSelectedGold
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep

@Composable
fun InteractiveChessboard(
    boardState: ChessBoardState,
    flipped: Boolean,
    interactive: Boolean,
    promoteTitle: String,
    onMoveAttempt: (ChessMove) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSquare by remember(boardState) { mutableStateOf<Square?>(null) }
    var pendingPromotionMoves by remember(boardState) { mutableStateOf<List<ChessMove>?>(null) }

    val legalTargetsForSelected = remember(boardState, selectedSquare) {
        val sel = selectedSquare ?: return@remember emptyList()
        ChessEngine.legalMovesFrom(boardState, sel)
    }

    val checkedKingSquare = remember(boardState) {
        if (ChessEngine.isInCheck(boardState, boardState.turn)) {
            ChessEngine.findKing(boardState.board, boardState.turn)
        } else null
    }

    // Chessboard coordinates are always Left-to-Right regardless of app RTL
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, BoardBorderGold, RoundedCornerShape(10.dp))
                .background(NavyCard)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
            ) {
                for (visualRow in 0 until 8) {
                    val rank = if (flipped) visualRow else 7 - visualRow
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        for (visualCol in 0 until 8) {
                            val file = if (flipped) 7 - visualCol else visualCol
                            val sq = Square(file, rank)
                            val isLightSquare = (file + rank) % 2 == 1
                            val piece = boardState.pieceAt(sq)
                            val isSelected = selectedSquare == sq
                            val isLastMove = boardState.lastMove?.let { it.from == sq || it.to == sq } == true
                            val isLegalTarget = legalTargetsForSelected.any { it.to == sq }
                            val isCheckedKing = checkedKingSquare == sq

                            val baseColor = if (isLightSquare) BoardLightSquare else BoardDarkSquare
                            val coordColor = if (isLightSquare) BoardDarkSquare else BoardLightSquare

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(baseColor)
                                    .then(
                                        if (isLastMove) Modifier.background(BoardHighlightGold)
                                        else Modifier
                                    )
                                    .then(
                                        if (isSelected) Modifier.background(BoardSelectedGold)
                                        else Modifier
                                    )
                                    .then(
                                        if (isCheckedKing) {
                                            Modifier.background(
                                                Brush.radialGradient(
                                                    listOf(BoardCheckRed, Color.Transparent)
                                                )
                                            )
                                        } else Modifier
                                    )
                                    .semantics {
                                        contentDescription = "Square ${sq.toAlgebraic()}"
                                    }
                                    .clickable(enabled = interactive) {
                                        if (selectedSquare == null) {
                                            if (piece != null && piece.color == boardState.turn) {
                                                selectedSquare = sq
                                            }
                                        } else {
                                            val matchingMoves = legalTargetsForSelected.filter { it.to == sq }
                                            when {
                                                matchingMoves.size > 1 -> {
                                                    pendingPromotionMoves = matchingMoves
                                                }
                                                matchingMoves.size == 1 -> {
                                                    selectedSquare = null
                                                    onMoveAttempt(matchingMoves[0])
                                                }
                                                piece != null && piece.color == boardState.turn -> {
                                                    selectedSquare = if (sq == selectedSquare) null else sq
                                                }
                                                else -> {
                                                    selectedSquare = null
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                // Rank coordinate on left-most visual column
                                if (visualCol == 0) {
                                    Text(
                                        text = ('1' + rank).toString(),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = coordColor.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 2.dp, top = 1.dp)
                                    )
                                }

                                // File coordinate on bottom-most visual row
                                if (visualRow == 7) {
                                    Text(
                                        text = ('a' + file).toString(),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = coordColor.copy(alpha = 0.78f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(end = 2.dp, bottom = 1.dp)
                                    )
                                }

                                // Piece
                                if (piece != null) {
                                    ChessPieceGraphic(
                                        piece = piece,
                                        modifier = Modifier
                                            .fillMaxSize(0.86f)
                                    )
                                }

                                // Legal move indicator
                                if (isLegalTarget) {
                                    if (piece != null) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize(0.88f)
                                                .border(3.dp, GoldMetallic, CircleShape)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(BoardLegalDot)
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

    pendingPromotionMoves?.let { options ->
        AlertDialog(
            onDismissRequest = { pendingPromotionMoves = null },
            containerColor = NavyCard,
            title = {
                Text(
                    text = promoteTitle,
                    color = GoldBright,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val promoTypes = listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT)
                    promoTypes.forEach { pType ->
                        val move = options.firstOrNull { it.promotion == pType } ?: return@forEach
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NavyDeep,
                            modifier = Modifier
                                .size(56.dp)
                                .border(1.dp, GoldMetallic, RoundedCornerShape(12.dp))
                                .clickable {
                                    pendingPromotionMoves = null
                                    selectedSquare = null
                                    onMoveAttempt(move)
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ChessPieceGraphic(
                                    piece = ChessPiece(boardState.turn, pType),
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
            },
            confirmButton = {}
        )
    }
}

/**
 * Compact, non-interactive mini chessboard preview used on featured opening cards.
 */
@Composable
fun MiniChessboardPreview(
    boardState: ChessBoardState,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, BoardBorderGold, RoundedCornerShape(8.dp))
        ) {
            for (visualRow in 0 until 8) {
                val rank = 7 - visualRow
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    for (file in 0 until 8) {
                        val sq = Square(file, rank)
                        val isLight = (file + rank) % 2 == 1
                        val isLastMove = boardState.lastMove?.let { it.from == sq || it.to == sq } == true
                        val piece = boardState.pieceAt(sq)
                        val baseColor = if (isLight) BoardLightSquare else BoardDarkSquare
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(baseColor)
                                .then(
                                    if (isLastMove) Modifier.background(BoardHighlightGold)
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != null) {
                                ChessPieceGraphic(
                                    piece = piece,
                                    modifier = Modifier.fillMaxSize(0.86f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

