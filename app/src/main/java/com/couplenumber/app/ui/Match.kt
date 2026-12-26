package com.couplenumber.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.couplenumber.app.model.MatchRules
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room

/** Number colours: pairs that add up to 10 share a colour (1/9, 2/8, 3/7, 4/6), 5 is red. */
private fun digitColor(ch: Char): Color = when (ch) {
    '1', '9' -> Color(0xFF4263EB)
    '2', '8' -> Color(0xFF2F9E44)
    '3', '7' -> Color(0xFF1098AD)
    '4', '6' -> Color(0xFFF76707)
    '5' -> Color(0xFFE03131)
    else -> Color(0xFF6B6B78)
}

private val EmptyCellColor = Color(0xFF2B2833)

/** Playing screen of the "Number Match" mode. */
@Composable
fun MatchScreen(state: UiState, room: Room, role: Role, vm: GameViewModel, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val myTurn = room.turn == role
    val noMoves = remember(room.board) { !MatchRules.hasMove(room.board) }
    val canAdd = myTurn && noMoves && room.addsLeft > 0 && !state.busy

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
        Spacer(Modifier.height(8.dp))

        MatchBoard(
            room = room,
            role = role,
            selected = if (myTurn) state.selectedCell else null,
            enabled = myTurn && !state.busy,
            onTap = vm::onMatchTap,
            modifier = Modifier.weight(1f),
        )

        if (myTurn && noMoves && room.addsLeft > 0) {
            Text(
                s.matchNoMoves,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
            )
        }
        Button(
            colors = brandButtonColors(),
            onClick = vm::onMatchAdd,
            enabled = canAdd,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp)
                .height(52.dp),
        ) { Text(s.matchAdd(room.addsLeft), fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun MatchBoard(
    room: Room,
    role: Role,
    selected: Int?,
    enabled: Boolean,
    onTap: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val last = remember(room.lastMove) { room.lastMove.split(",").mapNotNull { it.toIntOrNull() } }
    val lastColor = if (room.lastBy == role) MyTileColor else PartnerTileColor

    LazyVerticalGrid(
        columns = GridCells.Fixed(MatchRules.COLS),
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        itemsIndexed(room.board.toList()) { index, ch ->
            val empty = ch == MatchRules.EMPTY
            val border = when {
                index == selected -> BorderStroke(3.dp, Color.White)
                empty && index in last -> BorderStroke(2.dp, lastColor)
                else -> null
            }
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (empty) EmptyCellColor else digitColor(ch),
                border = border,
                modifier = Modifier
                    .aspectRatio(1f)
                    .then(if (!empty && enabled) Modifier.clickable { onTap(index) } else Modifier),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = if (empty) "x" else ch.toString(),
                        fontSize = if (empty) 11.sp else 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (empty) Color(0xFF6B6B78) else Color.White,
                    )
                }
            }
        }
    }
}

/** Result screen of the "Number Match" mode. */
@Composable
fun MatchFinishedScreen(room: Room, role: Role, vm: GameViewModel, busy: Boolean, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val winner = room.winner
    val partnerGone = room.partnerLeft(role)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(16.dp))
        AvatarImage(winner?.let { room.avatarOf(it) } ?: room.avatarOf(role), 96.dp)
        Spacer(Modifier.height(8.dp))
        Text(
            when (winner) {
                null -> s.tilesDraw
                role -> s.youWin
                else -> s.partnerWins(room.nameOf(winner))
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        ScoreLine(room, role)
        Text(
            s.scoreLine(room.winsOf(role), room.winsOf(role.other), room.nameOf(role.other)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.weight(1f))

        if (partnerGone) {
            Text(
                s.partnerLeftNotice(room.nameOf(role.other)),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Button(
                colors = brandButtonColors(),
                onClick = vm::playAgain,
                enabled = !busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) { Text(s.playAgain) }
        }
        OutlinedButton(
            onClick = vm::leaveRoom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp),
        ) { Text(s.leaveRoom) }
    }
}
