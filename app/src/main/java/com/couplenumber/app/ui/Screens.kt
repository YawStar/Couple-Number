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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.couplenumber.app.R
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.couplenumber.app.BuildConfig
import com.couplenumber.app.DeepLink
import com.couplenumber.app.model.Gender
import com.couplenumber.app.model.GameMode
import com.couplenumber.app.model.TensRules
import com.couplenumber.app.model.GameRules
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room
import com.couplenumber.app.model.RoomCodes
import kotlin.math.roundToInt

// =============================================================== HOME

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(state: UiState, vm: GameViewModel, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding() // leave room for the keyboard so the focused field scrolls into view
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // ---- Top bar: profile (picture + name) on the left, settings on the right
        var showProfile by rememberSaveable { mutableStateOf(!state.profileDone) }
        var showSettings by rememberSaveable { mutableStateOf(false) }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.clickable { showProfile = true },
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AvatarImage(state.avatarInput, 40.dp)
                    Text(
                        state.nameInput.ifBlank { s.nameLabel },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                    GenderMark(Gender.fromCode(state.genderInput), Modifier.padding(start = 2.dp))
                }
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .size(52.dp)
                    .clickable { showSettings = true },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        painter = painterResource(R.drawable.ic_settings),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
        if (showProfile) {
            ProfileDialog(
                state = state,
                vm = vm,
                onDone = {
                    vm.onProfileDone()
                    showProfile = false
                },
            )
        }
        if (showSettings) {
            SettingsDialog(state = state, vm = vm, onDone = { showSettings = false })
        }

        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("💕", fontSize = 48.sp)
            Text(
                s.appTitle,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                s.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        // ---- Create room
        SectionCard(title = s.createRoomTitle) {
            Text(s.modeTitle, style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameMode.entries.forEach { m ->
                    FilterChip(
                        selected = state.gameMode == m,
                        onClick = { vm.onGameModeChange(m) },
                        label = {
                            Text(
                                when (m) {
                                    GameMode.GUESS -> s.modeGuess
                                    GameMode.TILES -> s.modeTiles
                                    GameMode.MATCH -> s.modeMatch
                                    GameMode.TENS -> s.modeTens
                                }
                            )
                        },
                    )
                }
            }
            if (state.gameMode == GameMode.TILES) {
                Text(s.tileCountQuestion, style = MaterialTheme.typography.bodyMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameRules.TILE_COUNT_OPTIONS.forEach { n ->
                        FilterChip(
                            selected = state.tileCount == n,
                            onClick = { vm.onTileCountChange(n) },
                            label = { Text("$n") },
                        )
                    }
                }
                Text(
                    s.tilesRule,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (state.gameMode == GameMode.MATCH || state.gameMode == GameMode.TENS) {
                Text(
                    if (state.gameMode == GameMode.MATCH) s.matchRule else s.tensRule,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
            Text(
                s.digitsQuestion(GameRules.MIN_DIGITS, GameRules.MAX_DIGITS),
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
            }
            Text(s.timePerTurn, style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameRules.TIME_LIMIT_OPTIONS.filter { it != 0 || state.gameMode != GameMode.TENS }.forEach { sec ->
                    FilterChip(
                        selected = (if (state.gameMode == GameMode.TENS && state.timeLimitInput == 0) TensRules.MIN_TIME_SEC else state.timeLimitInput) == sec,
                        onClick = { vm.onTimeLimitChange(sec) },
                        label = { Text(if (sec == 0) s.noLimit else s.secondsShort(sec)) },
                    )
                }
            }
            Text(
                s.timeoutHint,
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
            ) { Text(s.createRoomButton) }
        }

        // ---- Join room
        SectionCard(title = s.joinRoomTitle) {
            if (state.fromInvite && state.codeInput.length == RoomCodes.LENGTH) {
                Text(
                    s.inviteReceived,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            OutlinedTextField(
                value = state.codeInput,
                onValueChange = vm::onCodeChange,
                label = { Text(s.roomCodeLabel) },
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
            ) { Text(s.joinButton) }
        }

        Text(
            "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        if (state.busy) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("  ${s.connecting}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Picture + name + gender. Pressing "Done" remembers the profile; it can be reopened from the top bar. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileDialog(state: UiState, vm: GameViewModel, onDone: () -> Unit) {
    val s = LocalStrings.current
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val nameOk = state.nameInput.isNotBlank()
    AlertDialog(
        onDismissRequest = { if (nameOk) onDone() },
        title = { Text(s.profileTitle) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(modifier = Modifier.clickable { showPicker = true }) {
                    AvatarImage(state.avatarInput, 96.dp)
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFD6336C),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(30.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("✎", color = Color.White, fontSize = 16.sp)
                        }
                    }
                }
                Text(
                    s.tapPictureHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = state.nameInput,
                    onValueChange = vm::onNameChange,
                    label = { Text(s.nameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("May", "DDMin").forEach { n ->
                        FilterChip(
                            selected = state.nameInput == n,
                            onClick = { vm.onNameChange(n) },
                            label = { Text(n) },
                        )
                    }
                }
                Text(s.genderTitle, style = MaterialTheme.typography.bodyMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(
                        Gender.MALE to s.genderMale,
                        Gender.FEMALE to s.genderFemale,
                        Gender.OTHER to s.genderOther,
                    ).forEach { (g, label) ->
                        FilterChip(
                            selected = state.genderInput == g.code,
                            onClick = { vm.onGenderChange(g.code) },
                            leadingIcon = {
                                androidx.compose.material3.Icon(
                                    painter = painterResource(genderIconRes(g)),
                                    contentDescription = null,
                                    tint = genderColor(g),
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDone, enabled = nameOk) { Text(s.doneButton) }
        },
    )
    if (showPicker) {
        AvatarPickerDialog(
            selected = state.avatarInput,
            onSelect = vm::onAvatarChange,
            onDismiss = { showPicker = false },
        )
    }
}

/** Language, sound and vibration. */
@Composable
private fun SettingsDialog(state: UiState, vm: GameViewModel, onDone: () -> Unit) {
    val s = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(s.settingsTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(s.languageLabel, style = MaterialTheme.typography.bodyMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Lang.entries.forEach { l ->
                        FilterChip(
                            selected = state.lang == l,
                            onClick = { vm.onLanguageChange(l) },
                            label = { Text(l.label) },
                        )
                    }
                }
                SettingRow(s.soundLabel, state.soundOn, vm::onSoundToggle)
                SettingRow(s.vibrationLabel, state.vibrationOn, vm::onVibrationToggle)
                Text(
                    s.soundHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = { TextButton(onClick = onDone) { Text(s.doneButton) } },
    )
}

@Composable
private fun SettingRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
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
    val s = LocalStrings.current
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text(s.connectingRoom, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = vm::leaveRoom) { Text(s.cancel) }
    }
}

// ================================================================== LOBBY

@Composable
fun LobbyScreen(room: Room, role: Role, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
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
                s.roomReady,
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
                        s.roomCodeCaps,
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
                        when (room.mode) {
                            GameMode.TILES -> s.modeTiles
                            GameMode.MATCH -> s.modeMatch
                            GameMode.TENS -> s.modeTens
                            else -> s.digitNumbers(room.digits)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Button(
                colors = brandButtonColors(),
                onClick = { shareInvite(context, room.code, room.hostName, s) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) { Text(s.sendInviteLink) }
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(room.code))
                    copied = true
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(if (copied) s.codeCopied else s.copyRoomCode) }

            Spacer(Modifier.height(8.dp))
            CircularProgressIndicator()
            Text(
                s.waitingPartnerJoin,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        } else {
            AvatarImage(room.hostAvatar, 88.dp)
            CircularProgressIndicator()
            Text(s.joiningRoom(room.hostName), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

private fun shareInvite(context: Context, code: String, hostName: String, s: Strings) {
    val text = s.shareText(hostName, code, DeepLink.build(code))
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, s.shareChooserTitle))
}

// ================================================================== SETUP

@Composable
fun SetupScreen(state: UiState, room: Room, role: Role, vm: GameViewModel, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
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
                s.chooseSecret,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                s.pickDigits(room.digits, "0".repeat(room.digits), partner),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            DigitBoxes(state.input, room.digits)
            OutlinedButton(
                onClick = vm::onRandomNumber,
                enabled = !state.busy,
                modifier = Modifier.padding(top = 12.dp),
            ) { Text("🎲  ${s.randomNumber}") }
            Spacer(Modifier.weight(1f))
            NumPad(
                keysEnabled = !state.busy,
                canSubmit = !state.busy && GameRules.isValidNumber(state.input, room.digits),
                submitLabel = s.setButton,
                onDigit = vm::onDigit,
                onBackspace = vm::onBackspace,
                onSubmit = vm::submitSecret,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        } else {
            Spacer(Modifier.weight(1f))
            Text(s.numberLocked, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(12.dp))
            DigitBoxes(mySecret, room.digits, masked = !reveal, showCursor = false)
            TextButton(onClick = { reveal = !reveal }) { Text(if (reveal) s.hide else s.showMyNumber) }
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
            Spacer(Modifier.height(12.dp))
            Text(
                s.waitingPartnerNumber(partner),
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
    val s = LocalStrings.current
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
                s.myNumber + ": " + if (reveal) mine else "•".repeat(room.digits),
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = FontFamily.Monospace,
            )
            TextButton(
                onClick = { reveal = !reveal },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp),
            ) { Text(if (reveal) s.hide else s.show) }
        }

        GuessList(room, role, Modifier.weight(1f))

        Spacer(Modifier.height(8.dp))
        DigitBoxes(state.input, room.digits)
        Spacer(Modifier.height(10.dp))
        NumPad(
            keysEnabled = !state.busy,
            canSubmit = myTurn && !state.busy && GameRules.isValidNumber(state.input, room.digits),
            submitLabel = s.guessButton,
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
fun TurnBanner(room: Room, myTurn: Boolean, partner: String, vm: GameViewModel) {
    val s = LocalStrings.current
    val limitMs = room.timeLimitSec * 1000L
    var remainingMs by remember { mutableLongStateOf(limitMs) }

    LaunchedEffect(room.turn, room.turnStartedAt, room.timeLimitSec) {
        if (limitMs <= 0L || room.turnStartedAt <= 0L) {
            remainingMs = limitMs
            return@LaunchedEffect
        }
        var warned = false
        while (true) {
            remainingMs = (limitMs - (vm.serverNow() - room.turnStartedAt)).coerceIn(0L, limitMs)
            if (myTurn && !warned && remainingMs in 1..5_000L) {
                warned = true
                vm.onTimeWarning()
            }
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
                    text = if (myTurn) s.yourTurn else s.partnerTurn(partner),
                    modifier = Modifier.align(Alignment.Center),
                    fontWeight = FontWeight.SemiBold,
                    color = foreground,
                )
                if (limitMs > 0L) {
                    Text(
                        text = s.secondsShort(((remainingMs + 999) / 1000).toInt()),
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
    val s = LocalStrings.current
    val winner = room.winner
    val iWon = winner == role
    val winnerName = winner?.let { room.nameOf(it) } ?: s.nobody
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
            if (iWon) s.youWin else s.partnerWins(winnerName),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            s.crackedIn(tries),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            s.scoreLine(room.winsOf(role), room.winsOf(role.other), room.nameOf(role.other)),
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
                            s.numberOf(room.nameOf(r), r == role),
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

// ================================================================= SHARED

/** True while the partner's phone seems to be offline (provided by AppRoot). */
val LocalPartnerOffline = staticCompositionLocalOf { false }

@Composable
fun PlayersHeader(room: Room, me: Role, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        for (r in listOf(me, me.other)) {
            PlayerChip(
                name = room.nameOf(r),
                avatar = room.avatarOf(r),
                gender = room.genderOf(r),
                wins = room.winsOf(r),
                isYou = r == me,
                active = room.turn == r,
                offline = r != me && LocalPartnerOffline.current,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PlayerChip(
    name: String,
    avatar: Int,
    gender: Gender,
    wins: Int,
    isYou: Boolean,
    active: Boolean,
    offline: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val s = LocalStrings.current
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
            Box(contentAlignment = Alignment.BottomEnd) {
                AvatarImage(avatar, 42.dp, Modifier.alpha(if (offline) 0.4f else 1f))
                if (offline) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD43B)),
                        contentAlignment = Alignment.Center,
                    ) { Text("🕒", fontSize = 13.sp) }
                }
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    GenderMark(gender, Modifier.padding(start = 4.dp))
                }
                Text(
                    if (offline) s.partnerOffline
                    else (if (isYou) s.youLabel else s.partnerLabel) + "  🏆 $wins",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
