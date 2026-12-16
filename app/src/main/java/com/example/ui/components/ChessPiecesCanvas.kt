package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.chess.ChessPiece
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.ui.theme.DeepRed
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface

/**
 * Crisp custom vector-style Canvas renderer for Staunton chess pieces.
 * Ensures zero missing Unicode glyphs across Android API levels.
 */
@Composable
fun ChessPieceGraphic(
    piece: ChessPiece,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val fillColor = if (piece.color == PieceColor.WHITE) Color(0xFFFFFDF6) else Color(0xFF38322C)
        val strokeColor = if (piece.color == PieceColor.WHITE) Color(0xFF2B2723) else Color(0xFF171412)
        val accentColor = if (piece.color == PieceColor.WHITE) Color(0xFF5A5248) else Color(0xFFD6CEC0)
        drawChessPiece(piece.type, fillColor, strokeColor, accentColor)
    }
}

private fun DrawScope.drawChessPiece(
    type: PieceType,
    fill: Color,
    stroke: Color,
    accent: Color
) {
    val w = size.width
    val h = size.height
    val strokeW = (w * 0.045f).coerceAtLeast(1.5f)
    val outline = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

    // Pedestal base helper
    fun drawBase(yTop: Float = 0.78f, yBot: Float = 0.89f, halfWidth: Float = 0.30f) {
        val basePath = Path().apply {
            moveTo(w * (0.5f - halfWidth), h * yBot)
            lineTo(w * (0.5f + halfWidth), h * yBot)
            lineTo(w * (0.5f + halfWidth * 0.86f), h * yTop)
            lineTo(w * (0.5f - halfWidth * 0.86f), h * yTop)
            close()
        }
        drawPath(basePath, fill, style = Fill)
        drawPath(basePath, stroke, style = outline)
    }

    when (type) {
        PieceType.PAWN -> {
            drawBase(0.76f, 0.88f, 0.27f)
            val body = Path().apply {
                moveTo(w * 0.34f, h * 0.76f)
                quadraticTo(w * 0.42f, h * 0.56f, w * 0.42f, h * 0.46f)
                lineTo(w * 0.58f, h * 0.46f)
                quadraticTo(w * 0.58f, h * 0.56f, w * 0.66f, h * 0.76f)
                close()
            }
            drawPath(body, fill, style = Fill)
            drawPath(body, stroke, style = outline)
            // Collar
            drawRoundRect(
                color = accent,
                topLeft = Offset(w * 0.35f, h * 0.43f),
                size = Size(w * 0.30f, h * 0.06f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            // Head
            drawCircle(fill, radius = w * 0.145f, center = Offset(w * 0.5f, h * 0.30f))
            drawCircle(stroke, radius = w * 0.145f, center = Offset(w * 0.5f, h * 0.30f), style = outline)
        }

        PieceType.ROOK -> {
            drawBase(0.77f, 0.89f, 0.30f)
            val tower = Path().apply {
                moveTo(w * 0.31f, h * 0.77f)
                lineTo(w * 0.34f, h * 0.36f)
                lineTo(w * 0.66f, h * 0.36f)
                lineTo(w * 0.69f, h * 0.77f)
                close()
            }
            drawPath(tower, fill, style = Fill)
            drawPath(tower, stroke, style = outline)
            // Battlements
            val crown = Path().apply {
                moveTo(w * 0.28f, h * 0.36f)
                lineTo(w * 0.28f, h * 0.19f)
                lineTo(w * 0.37f, h * 0.19f)
                lineTo(w * 0.37f, h * 0.26f)
                lineTo(w * 0.45f, h * 0.26f)
                lineTo(w * 0.45f, h * 0.19f)
                lineTo(w * 0.55f, h * 0.19f)
                lineTo(w * 0.55f, h * 0.26f)
                lineTo(w * 0.63f, h * 0.26f)
                lineTo(w * 0.63f, h * 0.19f)
                lineTo(w * 0.72f, h * 0.19f)
                lineTo(w * 0.72f, h * 0.36f)
                close()
            }
            drawPath(crown, fill, style = Fill)
            drawPath(crown, stroke, style = outline)
            drawLine(accent, Offset(w * 0.33f, h * 0.39f), Offset(w * 0.67f, h * 0.39f), strokeWidth = strokeW * 0.8f)
        }

        PieceType.KNIGHT -> {
            drawBase(0.78f, 0.89f, 0.30f)
            val horse = Path().apply {
                moveTo(w * 0.29f, h * 0.78f)
                cubicTo(w * 0.32f, h * 0.56f, w * 0.44f, h * 0.48f, w * 0.41f, h * 0.42f)
                lineTo(w * 0.26f, h * 0.48f)
                lineTo(w * 0.22f, h * 0.38f)
                lineTo(w * 0.37f, h * 0.23f)
                lineTo(w * 0.41f, h * 0.13f)
                lineTo(w * 0.49f, h * 0.20f)
                cubicTo(w * 0.72f, h * 0.22f, w * 0.76f, h * 0.48f, w * 0.70f, h * 0.78f)
                close()
            }
            drawPath(horse, fill, style = Fill)
            drawPath(horse, stroke, style = outline)
            // Eye & Mane detail
            drawCircle(accent, radius = w * 0.032f, center = Offset(w * 0.38f, h * 0.31f))
            drawLine(accent, Offset(w * 0.54f, h * 0.26f), Offset(w * 0.62f, h * 0.56f), strokeWidth = strokeW * 0.75f, cap = StrokeCap.Round)
        }

        PieceType.BISHOP -> {
            drawBase(0.78f, 0.89f, 0.29f)
            val mitre = Path().apply {
                moveTo(w * 0.33f, h * 0.78f)
                cubicTo(w * 0.32f, h * 0.52f, w * 0.34f, h * 0.30f, w * 0.50f, h * 0.18f)
                cubicTo(w * 0.66f, h * 0.30f, w * 0.68f, h * 0.52f, w * 0.67f, h * 0.78f)
                close()
            }
            drawPath(mitre, fill, style = Fill)
            drawPath(mitre, stroke, style = outline)
            // Finial
            drawCircle(accent, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.14f))
            drawCircle(stroke, radius = w * 0.055f, center = Offset(w * 0.50f, h * 0.14f), style = Stroke(strokeW * 0.6f))
            // Diagonal slash on mitre
            drawLine(accent, Offset(w * 0.43f, h * 0.46f), Offset(w * 0.57f, h * 0.32f), strokeWidth = strokeW * 0.85f, cap = StrokeCap.Round)
            drawLine(accent, Offset(w * 0.36f, h * 0.67f), Offset(w * 0.64f, h * 0.67f), strokeWidth = strokeW * 0.8f, cap = StrokeCap.Round)
        }

        PieceType.QUEEN -> {
            drawBase(0.79f, 0.89f, 0.32f)
            val dress = Path().apply {
                moveTo(w * 0.28f, h * 0.79f)
                lineTo(w * 0.18f, h * 0.31f)
                lineTo(w * 0.35f, h * 0.49f)
                lineTo(w * 0.42f, h * 0.23f)
                lineTo(w * 0.50f, h * 0.45f)
                lineTo(w * 0.58f, h * 0.23f)
                lineTo(w * 0.65f, h * 0.49f)
                lineTo(w * 0.82f, h * 0.31f)
                lineTo(w * 0.72f, h * 0.79f)
                close()
            }
            drawPath(dress, fill, style = Fill)
            drawPath(dress, stroke, style = outline)
            val points = listOf(
                Offset(w * 0.18f, h * 0.27f),
                Offset(w * 0.42f, h * 0.19f),
                Offset(w * 0.58f, h * 0.19f),
                Offset(w * 0.82f, h * 0.27f)
            )
            points.forEach { pt ->
                drawCircle(accent, radius = w * 0.042f, center = pt)
                drawCircle(stroke, radius = w * 0.042f, center = pt, style = Stroke(strokeW * 0.5f))
            }
            drawCircle(accent, radius = w * 0.052f, center = Offset(w * 0.50f, h * 0.14f))
        }

        PieceType.KING -> {
            drawBase(0.79f, 0.89f, 0.32f)
            val crown = Path().apply {
                moveTo(w * 0.27f, h * 0.79f)
                cubicTo(w * 0.17f, h * 0.48f, w * 0.26f, h * 0.33f, w * 0.50f, h * 0.33f)
                cubicTo(w * 0.74f, h * 0.33f, w * 0.83f, h * 0.48f, w * 0.73f, h * 0.79f)
                close()
            }
            drawPath(crown, fill, style = Fill)
            drawPath(crown, stroke, style = outline)
            // Cross on top
            drawLine(accent, Offset(w * 0.50f, h * 0.10f), Offset(w * 0.50f, h * 0.32f), strokeWidth = strokeW * 1.15f, cap = StrokeCap.Round)
            drawLine(accent, Offset(w * 0.40f, h * 0.18f), Offset(w * 0.60f, h * 0.18f), strokeWidth = strokeW * 1.15f, cap = StrokeCap.Round)
            drawLine(accent, Offset(w * 0.32f, h * 0.67f), Offset(w * 0.68f, h * 0.67f), strokeWidth = strokeW * 0.85f, cap = StrokeCap.Round)
        }
    }
}

/**
 * Custom representative chess illustration for each of the 8 opening categories.
 */
@Composable
fun CategoryChessIllustration(
    categoryId: String,
    modifier: Modifier = Modifier
) {
    val pieceType = when (categoryId) {
        "open_games" -> PieceType.KNIGHT
        "semi_open" -> PieceType.BISHOP
        "closed_games" -> PieceType.QUEEN
        "semi_closed" -> PieceType.ROOK
        "indian_defenses" -> PieceType.BISHOP
        "flank_openings" -> PieceType.PAWN
        "gambits" -> PieceType.KING
        else -> PieceType.QUEEN
    }
    val isDarkAccent = categoryId in setOf("semi_open", "semi_closed", "indian_defenses", "special_openings")
    val tint = if (categoryId == "gambits") DeepRed else GoldMetallic

    Canvas(modifier = modifier.size(54.dp)) {
        val w = size.width
        val h = size.height
        // Mini 2x2 green & cream chessboard backdrop
        val sq = w * 0.44f
        val left = (w - sq * 2f) / 2f
        val top = (h - sq * 2f) / 2f
        drawRoundRect(
            color = tint.copy(alpha = 0.25f),
            topLeft = Offset(left - 3f, top - 3f),
            size = Size(sq * 2f + 6f, sq * 2f + 6f),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRect(Color(0xFF769656).copy(alpha = 0.55f), Offset(left, top), Size(sq, sq))
        drawRect(Color(0xFFEEEED2).copy(alpha = 0.25f), Offset(left + sq, top), Size(sq, sq))
        drawRect(Color(0xFFEEEED2).copy(alpha = 0.25f), Offset(left, top + sq), Size(sq, sq))
        drawRect(Color(0xFF769656).copy(alpha = 0.55f), Offset(left + sq, top + sq), Size(sq, sq))

        val fill = if (isDarkAccent) Color(0xFF38322C) else Color(0xFFFFFDF6)
        val stroke = if (isDarkAccent) Color(0xFFD6CEC0) else Color(0xFF2B2723)
        drawChessPiece(pieceType, fill, stroke, tint)
    }
}
