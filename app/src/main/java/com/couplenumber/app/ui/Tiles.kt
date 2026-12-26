package com.couplenumber.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room

internal val MyTileColor = Color(0xFFD6336C)
internal val PartnerTileColor = Color(0xFF0E9F8E) // teal
private val HiddenTileColor = Color(0xFF3A3548) // dark grey (not yet picked)
private val HiddenMarkColor = Color(0xFFB9B2CC)

/** Playing screen of the "Lucky Tiles" mode. */
@Composable
fun TilesScreen(state: UiState, room: Room, role: Role, vm: GameViewModel, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val myTurn = room.turn == role
    val partner = room.nameOf(role.other)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        PlayersHeader(room, role)
        Spacer(Modifier.height(8.dp))
        TurnBanner(room = room, myTurn = myTurn, partner = partner, vm = vm)
        Spacer(Modifier.height(6.dp))
        ScoreLine(room, role)
        if (myTurn) {
            Text(
                s.tilesPick,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(8.dp))
        TileGrid(
            room = room,
            role = role,
            enabled = myTurn && !state.busy,
            onPick = vm::pickTile,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 12.dp),
        )
    }
}

@Composable
internal fun ScoreLine(room: Room, role: Role) {
    val s = LocalStrings.current
    Text(
        s.tilesScoreLine(room.scoreOf(role), room.nameOf(role.other), room.scoreOf(role.other)),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun TileGrid(
    room: Room,
    role: Role,
    enabled: Boolean,
    onPick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val columns = if (room.tileCount % 5 == 0) 5 else 4
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(room.tiles.toList()) { index, ch ->
            val owner = room.picks[index]
            val color = when (owner) {
                role -> MyTileColor
                null -> HiddenTileColor
                else -> PartnerTileColor
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = color,
                modifier = Modifier
                    .aspectRatio(1f)
                    .then(if (owner == null && enabled) Modifier.clickable { onPick(index) } else Modifier),
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (owner == null) "?" else ch.toString(),
                        fontSize = if (owner == null) 26.sp else 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (owner == null) HiddenMarkColor else Color.White,
                    )
                }
            }
        }
    }
}

/** Result screen of the "Lucky Tiles" mode. */
@Composable
fun TilesFinishedScreen(room: Room, role: Role, vm: GameViewModel, busy: Boolean, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val winner = room.winner
    val partnerGone = room.partnerLeft(role)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(8.dp))
        AvatarImage(winner?.let { room.avatarOf(it) } ?: room.avatarOf(role), 80.dp)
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
        Spacer(Modifier.height(10.dp))
        TileGrid(room = room, role = role, enabled = false, onPick = {}, modifier = Modifier.weight(1f))
        Spacer(Modifier.height(10.dp))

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
                .padding(bottom = 12.dp),
        ) { Text(s.leaveRoom) }
    }
}
