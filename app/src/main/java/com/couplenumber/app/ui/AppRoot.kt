package com.couplenumber.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.couplenumber.app.model.GameMode
import com.couplenumber.app.model.Phase
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room

@Composable
fun AppRoot(vm: GameViewModel) {
    val state by vm.state.collectAsStateWithLifecycle()
    CoupleNumberTheme(lang = state.lang) {
        CompositionLocalProvider(
            LocalStrings provides Strings.of(state.lang),
            LocalPartnerOffline provides state.partnerOffline,
        ) {
            AppContent(state, vm)
        }
    }
}

@Composable
private fun AppContent(state: UiState, vm: GameViewModel) {
    val s = LocalStrings.current
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            vm.consumeMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .fillMaxSize()
        ) {
            val session = state.session
            val room = state.room
            when {
                session == null -> HomeScreen(state, vm)
                room == null -> ConnectingScreen(vm)
                else -> RoomContent(state, room, session.role, vm)
            }

            Column(Modifier.align(Alignment.TopCenter)) {
                if (state.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (session != null && !state.connected) {
                    Surface(color = MaterialTheme.colorScheme.error, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            s.offlineBanner,
                            color = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.padding(6.dp),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoomContent(state: UiState, room: Room, role: Role, vm: GameViewModel) {
    val s = LocalStrings.current
    var confirmLeave by rememberSaveable { mutableStateOf(false) }

    // Keep the screen awake while in a room so it doesn't lock mid-game.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    Column(Modifier.fillMaxSize()) {
        // Top bar: room code + Leave
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                when (room.mode) {
                    GameMode.TILES -> s.roomTitleTiles(room.code, room.tileCount, room.timeLimitSec)
                    GameMode.MATCH -> s.roomTitleMatch(room.code, room.timeLimitSec)
                    GameMode.TENS -> s.roomTitleTens(room.code, room.timeLimitSec)
                    else -> s.roomTitle(room.code, room.digits, room.timeLimitSec)
                },
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            val compact = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            TextButton(onClick = { vm.onSoundToggle(!state.soundOn) }, contentPadding = compact) {
                Text(if (state.soundOn) "🔔" else "🔕", fontSize = 20.sp)
            }
            if (room.phase != Phase.WAITING) {
                TextButton(onClick = vm::toggleEmojiBar, contentPadding = compact) { Text("😊", fontSize = 20.sp) }
                TextButton(
                    onClick = { if (state.chatOpen) vm.closeChat() else vm.openChat() },
                    contentPadding = compact,
                ) {
                    Text(
                        "💬" + if (state.unread > 0) " ${state.unread}" else "",
                        fontSize = 20.sp,
                        fontWeight = if (state.unread > 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (state.unread > 0) Color(0xFFD6336C) else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            TextButton(onClick = { confirmLeave = true }) { Text(s.leave) }
        }

        if (state.emojiBarOpen && !state.chatOpen) {
            EmojiRow(
                onPick = vm::sendEmoji,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
            )
        }

        Box(Modifier.weight(1f)) {
            when (room.phase) {
                Phase.WAITING -> LobbyScreen(room, role)
                Phase.SETUP -> SetupScreen(state, room, role, vm)
                Phase.PLAYING -> when (room.mode) {
                    GameMode.TILES -> TilesScreen(state, room, role, vm)
                    GameMode.MATCH -> MatchScreen(state, room, role, vm)
                    GameMode.TENS -> TensScreen(state, room, role, vm)
                    else -> GameScreen(state, room, role, vm)
                }
                Phase.FINISHED -> when (room.mode) {
                    GameMode.TILES -> TilesFinishedScreen(room, role, vm, state.busy)
                    GameMode.MATCH, GameMode.TENS -> MatchFinishedScreen(room, role, vm, state.busy)
                    else -> FinishedScreen(room, role, vm, state.busy)
                }
            }

            FloatingReaction(
                reaction = state.reaction,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 180.dp),
            )

            if (state.chatOpen && room.phase != Phase.WAITING) {
                ChatPanel(
                    room = room,
                    me = role,
                    onSendText = vm::sendText,
                    onSendEmoji = vm::sendEmoji,
                    onClose = vm::closeChat,
                    recording = state.recording,
                    playingId = state.playingId,
                    onRecordStart = vm::startRecording,
                    onRecordStop = vm::stopRecording,
                    onMicDenied = vm::micDenied,
                    onPlay = vm::togglePlay,
                )
            }
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            title = { Text(s.leaveDialogTitle) },
            text = { Text(s.leaveDialogText) },
            confirmButton = {
                TextButton(onClick = {
                    confirmLeave = false
                    vm.leaveRoom()
                }) { Text(s.leave, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmLeave = false }) { Text(s.stay) }
            },
        )
    }

    if (room.partnerLeft(role) && room.phase != Phase.FINISHED) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(s.partnerLeftTitle(room.nameOf(role.other))) },
            text = { Text(s.partnerLeftText) },
            confirmButton = {
                TextButton(onClick = vm::leaveRoom) { Text(s.backToStart, fontWeight = FontWeight.Bold) }
            },
        )
    }
}

/** Shown instead of the game when app/google-services.json is missing. */
@Composable
fun FirebaseSetupScreen() {
    val s = LocalStrings.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Text(s.firebaseTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            s.firebaseBody,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
