package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.HintResult
import com.example.engine.KillerCage
import com.example.engine.SudokuHintEngine
import com.example.localization.formatDigit
import com.example.localization.formatNumber
import com.example.ui.theme.LocalNumberStyle
import com.example.ui.theme.LocalSudokuBoardColors
import com.example.ui.theme.numberFontFamily

@Composable
fun SudokuBoard(
    gridSize: Int,
    boxRows: Int,
    boxCols: Int,
    givens: IntArray,
    currentValues: IntArray,
    solution: IntArray,
    notes: IntArray,
    cages: List<KillerCage>,
    selectedCell: Int,
    highlightErrors: Boolean,
    activeHint: HintResult?,
    interactive: Boolean = true,
    onCellClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val boardColors = LocalSudokuBoardColors.current
    val numberStyle = LocalNumberStyle.current
    val digitFont = numberFontFamily(numberStyle)

    val cellCageMap = remember(cages, gridSize) {
        IntArray(gridSize * gridSize) { -1 }.also { arr ->
            cages.forEachIndexed { idx, cage ->
                cage.cells.forEach { if (it in arr.indices) arr[it] = idx }
            }
        }
    }
    val cageAnchors = remember(cages) {
        cages.associateBy { it.anchorCell }
    }

    val selectedRow = if (selectedCell >= 0) selectedCell / gridSize else -1
    val selectedCol = if (selectedCell >= 0) selectedCell % gridSize else -1
    val selectedBoxR = if (selectedCell >= 0) selectedRow / boxRows else -1
    val selectedBoxC = if (selectedCell >= 0) selectedCol / boxCols else -1
    val selectedValue = if (selectedCell in currentValues.indices) currentValues[selectedCell] else 0

    // Keep mathematical grid coordinates LTR so Killer cage sums stay top-left & rows/cols stay intuitive
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(boardColors.boardSurface)
                .border(2.5.dp, boardColors.gridLineThick, RoundedCornerShape(14.dp))
        ) {
            val boardWidthDp: Dp = maxWidth
            val cellSizeDp = boardWidthDp / gridSize
            val mainFontSizeSp = (cellSizeDp.value * 0.56f).coerceIn(14f, 30f).sp
            val noteFontSizeSp = (cellSizeDp.value * 0.23f).coerceIn(7f, 12f).sp
            val cageSumFontSizeSp = (cellSizeDp.value * 0.24f).coerceIn(7.5f, 12f).sp

            // Cells layer
            Column(modifier = Modifier.fillMaxSize()) {
                for (r in 0 until gridSize) {
                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        for (c in 0 until gridSize) {
                            val idx = r * gridSize + c
                            val value = currentValues.getOrElse(idx) { 0 }
                            val isGiven = givens.getOrElse(idx) { 0 } != 0
                            val noteMask = notes.getOrElse(idx) { 0 }

                            val isSelected = idx == selectedCell
                            val isSameBox = selectedCell >= 0 && (r / boxRows == selectedBoxR) && (c / boxCols == selectedBoxC)
                            val isPeer = selectedCell >= 0 && (r == selectedRow || c == selectedCol || isSameBox)
                            val isSameValue = selectedValue != 0 && value == selectedValue && !isSelected

                            val hasRuleConflict = highlightErrors && value != 0 && (
                                (solution.isNotEmpty() && value != solution[idx]) ||
                                    SudokuHintEngine.hasConflict(currentValues, idx, gridSize, boxRows, boxCols, cages)
                                )

                            val isHintTarget = activeHint?.cellIndex == idx
                            val isHintRelated = activeHint != null &&
                                (idx in activeHint.relatedCells || idx in activeHint.secondaryCells) &&
                                !isHintTarget

                            val cellBg = when {
                                isHintTarget -> boardColors.cellHintTarget
                                hasRuleConflict -> boardColors.cellErrorBg
                                isSelected -> boardColors.cellSelected
                                isHintRelated -> boardColors.cellHintRelated
                                isSameValue -> boardColors.cellSameDigit
                                isPeer -> boardColors.cellPeer
                                else -> Color.Transparent
                            }

                            val textColor = when {
                                hasRuleConflict && !isGiven -> boardColors.cellErrorText
                                isGiven -> boardColors.cellGivenText
                                else -> boardColors.cellPlayerText
                            }

                            val cageAnchor = cageAnchors[idx]

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(cellBg)
                                    .then(
                                        if (interactive) {
                                            Modifier
                                                .testTag("cell_${r}_${c}")
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(bounded = true)
                                                ) { onCellClick(idx) }
                                        } else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                // Killer cage sum badge in top-left of anchor cell
                                if (cageAnchor != null) {
                                    Text(
                                        text = formatNumber(cageAnchor.sum, numberStyle),
                                        fontFamily = digitFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = cageSumFontSizeSp,
                                        lineHeight = cageSumFontSizeSp,
                                        color = boardColors.cageSumText,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(start = 2.5.dp, top = 1.dp)
                                    )
                                }

                                if (value != 0) {
                                    Text(
                                        text = formatDigit(value, numberStyle),
                                        fontFamily = digitFont,
                                        fontWeight = if (isGiven) FontWeight.Bold else FontWeight.SemiBold,
                                        fontSize = mainFontSizeSp,
                                        color = textColor,
                                        textAlign = TextAlign.Center
                                    )
                                } else if (noteMask != 0) {
                                    // Mini pencil notes grid (3x3 for 9x9, 3x2 for 6x6)
                                    val noteCols = 3
                                    val noteRows = if (gridSize == 6) 2 else 3
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(
                                                top = if (cageAnchor != null) 8.dp else 2.dp,
                                                bottom = 2.dp,
                                                start = 2.dp,
                                                end = 2.dp
                                            ),
                                        verticalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        for (nr in 0 until noteRows) {
                                            Row(
                                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                for (nc in 0 until noteCols) {
                                                    val d = nr * noteCols + nc + 1
                                                    val visible = d <= gridSize && (noteMask and (1 shl d)) != 0
                                                    Box(
                                                        modifier = Modifier.weight(1f),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (visible) {
                                                            Text(
                                                                text = formatDigit(d, numberStyle),
                                                                fontFamily = digitFont,
                                                                fontSize = noteFontSizeSp,
                                                                lineHeight = noteFontSizeSp,
                                                                fontWeight = FontWeight.Medium,
                                                                color = boardColors.cellNoteText,
                                                                textAlign = TextAlign.Center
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
                    }
                }
            }

            // Grid lines & Killer dashed cage borders overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellW = size.width / gridSize
                val cellH = size.height / gridSize
                val thinPx = 1.dp.toPx()
                val thickPx = 2.4.dp.toPx()

                // Inner thin lines + box thick lines
                for (i in 1 until gridSize) {
                    val x = i * cellW
                    val isThickV = (i % boxCols == 0)
                    drawLine(
                        color = if (isThickV) boardColors.gridLineThick else boardColors.gridLineThin,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = if (isThickV) thickPx else thinPx
                    )

                    val y = i * cellH
                    val isThickH = (i % boxRows == 0)
                    drawLine(
                        color = if (isThickH) boardColors.gridLineThick else boardColors.gridLineThin,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = if (isThickH) thickPx else thinPx
                    )
                }

                // Killer cage dashed perimeter outlines
                if (cages.isNotEmpty()) {
                    val inset = 3.2.dp.toPx()
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()), 0f)
                    val strokePx = 1.4.dp.toPx()

                    for (r in 0 until gridSize) {
                        for (c in 0 until gridSize) {
                            val idx = r * gridSize + c
                            val cg = cellCageMap[idx]
                            if (cg < 0) continue

                            val left = c * cellW
                            val top = r * cellH
                            val right = left + cellW
                            val bottom = top + cellH

                            val sameTop = r > 0 && cellCageMap[(r - 1) * gridSize + c] == cg
                            val sameBottom = r < gridSize - 1 && cellCageMap[(r + 1) * gridSize + c] == cg
                            val sameLeft = c > 0 && cellCageMap[r * gridSize + (c - 1)] == cg
                            val sameRight = c < gridSize - 1 && cellCageMap[r * gridSize + (c + 1)] == cg

                            val l = if (sameLeft) left else left + inset
                            val rX = if (sameRight) right else right - inset
                            val t = if (sameTop) top else top + inset
                            val b = if (sameBottom) bottom else bottom - inset

                            if (!sameTop) {
                                drawLine(boardColors.cageBorder, Offset(l, t), Offset(rX, t), strokePx, pathEffect = dashEffect)
                            }
                            if (!sameBottom) {
                                drawLine(boardColors.cageBorder, Offset(l, b), Offset(rX, b), strokePx, pathEffect = dashEffect)
                            }
                            if (!sameLeft) {
                                drawLine(boardColors.cageBorder, Offset(l, t), Offset(l, b), strokePx, pathEffect = dashEffect)
                            }
                            if (!sameRight) {
                                drawLine(boardColors.cageBorder, Offset(rX, t), Offset(rX, b), strokePx, pathEffect = dashEffect)
                            }
                        }
                    }
                }
            }
        }
    }
}
