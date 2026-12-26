package com.couplenumber.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room
import com.couplenumber.app.model.TensRules

private fun tensColor(ch: Char): Color = when (ch) {
    '1' -> Color(0xFFD4A017)
    '2' -> Color(0xFF6C757D)
    '3' -> Color(0xFFE8590C)
    '4' -> Color(0xFFE03131)
    '5' -> Color(0xFFAE3EC9)
    '6' -> Color(0xFF1C7ED6)
    '7' -> Color(0xFF0CA678)
    '8' -> Color(0xFF37B24D)
    '9' -> Color(0xFF7048E8)
    else -> Color(0xFF2B2833)
}

private val GAP = 3.dp

/** Playing screen of the "Tens" mode. */
@Composable
fun TensScreen(state: UiState, room: Room, role: Role, vm: GameViewModel, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val myTurn = room.turn == role

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        PlayersHeader(room, role)
        Spacer(Modifier.height(8.dp))
        TurnBanner(room = room, myTurn = myTurn, partner = room.nameOf(role.other), vm = vm)
        Spacer(Modifier.height(6.dp))
        ScoreLine(room, role)
        if (myTurn) {
            Text(
                s.tensHint,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(8.dp))
        TensBoard(
            room = room,
            role = role,
            enabled = myTurn && !state.busy,
            hint = if (myTurn && state.hintBoard == room.board) state.hintRect else null,
            onPlay = vm::onTensPlay,
            modifier = Modifier.weight(1f),
        )
        Button(
            colors = brandButtonColors(),
            onClick = vm::onTensHint,
            enabled = myTurn && !state.busy && room.hintsOf(role) > 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
        ) { Text(s.tensHintButton(room.hintsOf(role))) }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TensBoard(
    room: Room,
    role: Role,
    enabled: Boolean,
    hint: TensRules.Rect?,
    onPlay: (TensRules.Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cols = TensRules.COLS
    val rows = TensRules.ROWS
    val density = LocalDensity.current
    val last = remember(room.lastMove) { TensRules.Rect.decode(room.lastMove)?.normalized() }
    val lastColor = if (room.lastBy == role) MyTileColor else PartnerTileColor

    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Fit both the width and the height so all rows are visible on small phones.
        val byWidth: Dp = (maxWidth - GAP * (cols - 1)) / cols
        val byHeight: Dp = (maxHeight - 40.dp - GAP * (rows - 1)) / rows
        val cell: Dp = minOf(byWidth, byHeight)
        val step = cell + GAP
        val stepPx = with(density) { step.toPx() }
        var start by remember { mutableStateOf<Pair<Int, Int>?>(null) }
        var end by remember { mutableStateOf<Pair<Int, Int>?>(null) }

        fun cellAt(p: Offset): Pair<Int, Int> =
            (p.y / stepPx).toInt().coerceIn(0, rows - 1) to (p.x / stepPx).toInt().coerceIn(0, cols - 1)

        val rect = start?.let { s0 -> end?.let { e0 -> TensRules.Rect(s0.first, s0.second, e0.first, e0.second).normalized() } }
        val sum = rect?.let { TensRules.sum(room.board, it) }

        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(step * cols - GAP, step * rows - GAP)
                    .pointerInput(enabled, room.board) {
                        if (!enabled) return@pointerInput
                        detectDragGestures(
                            onDragStart = { p -> cellAt(p).let { start = it; end = it } },
                            onDrag = { change, _ ->
                                change.consume()
                                end = cellAt(change.position)
                            },
                            onDragEnd = {
                                val a = start
                                val b = end
                                start = null
                                end = null
                                if (a != null && b != null) {
                                    onPlay(TensRules.Rect(a.first, a.second, b.first, b.second).normalized())
                                }
                            },
                            onDragCancel = { start = null; end = null },
                        )
                    },
            ) {
                for (r in 0 until rows) for (c in 0 until cols) {
                    val ch = room.board.getOrNull(r * cols + c) ?: TensRules.EMPTY
                    val empty = ch == TensRules.EMPTY
                    val inLast = last != null && r in last.r1..last.r2 && c in last.c1..last.c2
                    Box(
                        modifier = Modifier
                            .offset(step * c, step * r)
                            .size(cell)
                            .background(tensColor(ch), RoundedCornerShape(6.dp))
                            .then(
                                if (empty && inLast) Modifier.border(2.dp, lastColor, RoundedCornerShape(6.dp))
                                else Modifier
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!empty) {
                            Text(
                                ch.toString(),
                                fontSize = (cell.value * 0.5f).sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                }
                if (hint != null && rect == null) {
                    val h = hint.normalized()
                    Box(
                        modifier = Modifier
                            .offset(step * h.c1, step * h.r1)
                            .size(step * (h.c2 - h.c1 + 1) - GAP, step * (h.r2 - h.r1 + 1) - GAP)
                            .border(3.dp, Color(0xFF74C0FC), RoundedCornerShape(6.dp)),
                    )
                }
                if (rect != null) {
                    val good = sum == TensRules.TARGET
                    Box(
                        modifier = Modifier
                            .offset(step * rect.c1, step * rect.r1)
                            .size(step * (rect.c2 - rect.c1 + 1) - GAP, step * (rect.r2 - rect.r1 + 1) - GAP)
                            .background(
                                (if (good) Color(0xFF51CF66) else Color(0xFFFFD43B)).copy(alpha = 0.35f),
                                RoundedCornerShape(6.dp),
                            )
                            .border(
                                3.dp,
                                if (good) Color(0xFF51CF66) else Color(0xFFFFD43B),
                                RoundedCornerShape(6.dp),
                            ),
                    )
                }
            }
            Text(
                if (sum != null) "= $sum" else " ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (sum == TensRules.TARGET) Color(0xFF51CF66) else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            )
        }
    }
}
