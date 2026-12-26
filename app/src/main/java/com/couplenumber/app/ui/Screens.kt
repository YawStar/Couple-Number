package com.couplenumber.app.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.couplenumber.app.DeepLink
import com.couplenumber.app.model.GameRules
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room
import com.couplenumber.app.model.RoomCodes
import kotlin.math.roundToInt

// =============================================================== HOME

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(state: UiState, vm: GameViewModel, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding() // leave room for the keyboard so the focused field scrolls into view
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("💕", fontSize = 48.sp)
            Text(
                "Couple Number",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                "Guess your partner's secret number, wherever you are.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // ---- Profile (picture + name)
        var showPicker by rememberSaveable { mutableStateOf(false) }
        SectionCard(title = "Your profile") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(modifier = Modifier.clickable { showPicker = true }) {
                    AvatarImage(state.avatarInput, 80.dp)
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFD6336C),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("✎", color = Color.White, fontSize = 15.sp)
                        }
                    }
                }
                OutlinedTextField(
                    value = state.nameInput,
                    onValueChange = vm::onNameChange,
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                )
            }
            Text(
                "Tap the picture to change it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (showPicker) {
                AvatarPickerDialog(
                    selected = state.avatarInput,
                    onSelect = vm::onAvatarChange,
                    onDismiss = { showPicker = false },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("May", "DDMin").forEach { n ->
                    FilterChip(
                        selected = state.nameInput == n,
                        onClick = { vm.onNameChange(n) },
                        label = { Text(n) },
                    )
                }
            }
        }

        // ---- Create room
        SectionCard(title = "Create a room") {
            Text(
                "How many digits will you play with? (${GameRules.MIN_DIGITS}–${GameRules.MAX_DIGITS})",
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Slider(
                    value = state.digitCount.toFloat(),
                    onValueChange = { vm.onDigitCountChange(it.roundToInt()) },
                    valueRange = GameRules.MIN_DIGITS.toFloat()..GameRules.MAX_DIGITS.toFloat(),
                    steps = GameRules.MAX_DIGITS - GameRules.MIN_DIGITS - 1,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    "${state.digitCount}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            Text("Time per turn", style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameRules.TIME_LIMIT_OPTIONS.forEach { sec ->
                    FilterChip(
                        selected = state.timeLimitInput == sec,
                        onClick = { vm.onTimeLimitChange(sec) },
                        label = { Text(if (sec == 0) "No limit" else "${sec}s") },
                    )
                }
            }
            Text(
                "If time runs out, the turn is skipped.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                colors = brandButtonColors(),
                onClick = vm::createRoom,
                enabled = !state.busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) { Text("Create room & invite partner") }
        }

        // ---- Join room
        SectionCard(title = "Join a room") {
            if (state.fromInvite && state.codeInput.length == RoomCodes.LENGTH) {
                Text(
                    "Invite link received! Enter your name above and tap Join.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            OutlinedTextField(
                value = state.codeInput,
                onValueChange = vm::onCodeChange,
                label = { Text("Room code (or paste invite link)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 4.sp,
                ),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Done,
                ),
            )
            Button(
                colors = brandButtonColors(),
                onClick = vm::joinRoom,
                enabled = !state.busy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) { Text("Join") }
        }

        if (state.busy) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("  Connecting…", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

// ================================================================ CONNECTING

@Composable
fun ConnectingScreen(vm: GameViewModel, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text("Connecting to the room…", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = vm::leaveRoom) { Text("Cancel") }
    }
}

// ================================================================== LOBBY

@Composable
fun LobbyScreen(room: Room, role: Role, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (role == Role.HOST) {
            Text(
                "Room ready!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "ROOM CODE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        room.code,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 6.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        "${room.digits}-digit numbers",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Button(
                colors = brandButtonColors(),
                onClick = { shareInvite(context, room.code, room.hostName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) { Text("Send invite link") }
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(room.code))
                    copied = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (copied) "Code copied ✓" else "Copy room code") }

            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator()
            Text(
                "Waiting for your partner to join…",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        } else {
            AvatarImage(room.hostAvatar, 88.dp)
            CircularProgressIndicator()
            Text("Joining ${room.hostName}'s room…", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun shareInvite(context: Context, code: String, hostName: String) {
    val text = "💕 $hostName invited you to play Couple Number!\n" +
        "Room code: $code\n" +
        "Open this link to join: ${DeepLink.build(code)}\n" +
        "(If the link doesn't open, open the app and type the room code.)"
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, "Invite your partner"))
}

// ================================================================== SETUP

@Composable
fun SetupScreen(state: UiState, room: Room, role: Role, vm: GameViewModel, modifier: Modifier = Modifier) {
    val mySecret = room.secretOf(role)
    val partner = room.nameOf(role.other)
    var reveal by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PlayersHeader(room, role)
        Spacer(Modifier.height(16.dp))

        if (mySecret == null) {
            Text(
                "Choose your secret number",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Pick ${room.digits} digits (0–9). Digits can repeat, e.g. " +
                    "${"0".repeat(room.digits)}. $partner will try to guess it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            DigitBoxes(state.input, room.digits)
            Spacer(Modifier.weight(1f))
            NumPad(
                keysEnabled = !state.busy,
                canSubmit = !state.busy && GameRules.isValidNumber(state.input, room.digits),
                submitLabel = "Set",
                onDigit = vm::onDigit,
                onBackspace = vm::onBackspace,
                onSubmit = vm::submitSecret,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        } else {
            Spacer(Modifier.weight(1f))
            Text("Your number is locked in 🔒", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            DigitBoxes(mySecret, room.digits, masked = !reveal, showCursor = false)
            TextButton(onClick = { reveal = !reveal }) { Text(if (reveal) "Hide" else "Show my number") }
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(
                "Waiting for $partner to choose their number…",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.weight(1f))
        }
    }
}

// ================================================================== GAME

@Composable
fun GameScreen(state: UiState, room: Room, role: Role, vm: GameViewModel, modifier: Modifier = Modifier) {
    val myTurn = room.turn == role
    val partner = room.nameOf(role.other)
    var reveal by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        PlayersHeader(room, role)
        Spacer(Modifier.height(8.dp))

        TurnBanner(room = room, myTurn = myTurn, partner = partner, vm = vm)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            val mine = room.secretOf(role).orEmpty()
            Text(
                "My number: " + if (reveal) mine else "•".repeat(room.digits),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
            )
            TextButton(
                onClick = { reveal = !reveal },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            ) { Text(if (reveal) "Hide" else "Show") }
        }

        GuessList(room, role, Modifier.weight(1f))

        Spacer(Modifier.height(8.dp))
        DigitBoxes(state.input, room.digits)
        Spacer(Modifier.height(10.dp))
        NumPad(
            keysEnabled = !state.busy,
            canSubmit = myTurn && !state.busy && GameRules.isValidNumber(state.input, room.digits),
            submitLabel = "Guess",
            onDigit = vm::onDigit,
            onBackspace = vm::onBackspace,
            onSubmit = vm::submitGuess,
            modifier = Modifier.padding(bottom = 12.dp),
        )
    }
}

/**
 * Small "Your turn!" card. When the room has a time limit, a bar under the text drains
 * as the turn's time runs out (the bar and seconds turn yellow in the last 5 seconds).
 */
@Composable
private fun TurnBanner(room: Room, myTurn: Boolean, partner: String, vm: GameViewModel) {
    val limitMs = room.timeLimitSec * 1000L
    var remainingMs by remember { mutableLongStateOf(limitMs) }

    LaunchedEffect(room.turn, room.turnStartedAt, room.timeLimitSec) {
        if (limitMs <= 0L || room.turnStartedAt <= 0L) {
            remainingMs = limitMs
            return@LaunchedEffect
        }
        while (true) {
            remainingMs = (limitMs - (vm.serverNow() - room.turnStartedAt)).coerceIn(0L, limitMs)
            if (remainingMs <= 0L) break
            delay(100)
        }
    }

    val fraction = if (limitMs > 0L) remainingMs.toFloat() / limitMs else 1f
    val low = limitMs > 0L && remainingMs <= 5_000L
    val background = if (myTurn) Color(0xFFD6336C) else MaterialTheme.colorScheme.surfaceVariant
    val foreground = if (myTurn) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
    val warning = Color(0xFFFFD43B)

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = background,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (myTurn) "Your turn!" else "$partner's turn",
                    modifier = Modifier.align(Alignment.Center),
                    fontWeight = FontWeight.SemiBold,
                    color = foreground,
                )
                if (limitMs > 0L) {
                    Text(
                        text = "${(remainingMs + 999) / 1000}s",
                        modifier = Modifier.align(Alignment.CenterEnd),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (low) warning else foreground,
                    )
                }
            }
            if (limitMs > 0L) {
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = if (low) warning else if (myTurn) Color.White else Color(0xFFD6336C),
                    trackColor = foreground.copy(alpha = 0.25f),
                )
            }
        }
    }
}

// ================================================================ FINISHED

@Composable
fun FinishedScreen(room: Room, role: Role, vm: GameViewModel, busy: Boolean, modifier: Modifier = Modifier) {
    val winner = room.winner
    val iWon = winner == role
    val winnerName = winner?.let { room.nameOf(it) } ?: "Nobody"
    val tries = room.guesses.count { it.by == winner }
    val partnerGone = room.partnerLeft(role)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(8.dp))
        AvatarImage(winner?.let { room.avatarOf(it) } ?: 0, 96.dp)
        Spacer(Modifier.height(8.dp))
        Text(
            if (iWon) "🎉 You win!" else "$winnerName wins! 💘",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            "Cracked the number in $tries ${if (tries == 1) "guess" else "guesses"}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Score:  You ${room.winsOf(role)} – ${room.winsOf(role.other)} ${room.nameOf(role.other)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (r in listOf(Role.HOST, Role.GUEST)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${room.nameOf(r)}${if (r == role) " (you)" else ""}'s number",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            room.secretOf(r).orEmpty(),
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GuessList(room, role, Modifier.weight(1f))
        Spacer(Modifier.height(12.dp))

        if (partnerGone) {
            Text(
                "${room.nameOf(role.other)} has left the room.",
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
            ) { Text("Play again") }
        }
        OutlinedButton(
            onClick = vm::leaveRoom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        ) { Text("Leave room") }
    }
}

// ================================================================= SHARED

@Composable
fun PlayersHeader(room: Room, me: Role, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        for (r in listOf(me, me.other)) {
            PlayerChip(
                name = room.nameOf(r),
                avatar = room.avatarOf(r),
                wins = room.winsOf(r),
                isYou = r == me,
                active = room.turn == r,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PlayerChip(
    name: String,
    avatar: Int,
    wins: Int,
    isYou: Boolean,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = if (active) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            AvatarImage(avatar, 42.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    (if (isYou) "You" else "Partner") + "  🏆 $wins",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
