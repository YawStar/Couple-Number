package com.couplenumber.app.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room

/** Quick reactions shown in the emoji strip and in the chat panel. */
val QUICK_EMOJIS = listOf("❤️", "😘", "😂", "😮", "😭", "👏", "🔥", "🥳", "🤔", "😴")

/** A reaction to float across the screen. [tick] changes for every new reaction. */
data class Reaction(val emoji: String, val tick: Int)

/** Horizontal row of tappable emojis. */
@Composable
fun EmojiRow(onPick: (String) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QUICK_EMOJIS.forEach { e ->
            Text(
                text = e,
                fontSize = 28.sp,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onPick(e) }
                    .padding(8.dp),
            )
        }
    }
}

/** Full-size chat screen laid over the game (keeps the top bar visible). */
@Composable
fun ChatPanel(
    room: Room,
    me: Role,
    onSendText: (String) -> Unit,
    onSendEmoji: (String) -> Unit,
    onClose: () -> Unit,
    recording: Boolean,
    playingId: String?,
    onRecordStart: () -> Unit,
    onRecordStop: (send: Boolean) -> Unit,
    onMicDenied: () -> Unit,
    onPlay: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var hasMic by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        hasMic = ok
        if (!ok) onMicDenied()
    }
    var text by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()
    val partner = room.nameOf(me.other)
    val s = LocalStrings.current

    LaunchedEffect(room.chat.size) {
        if (room.chat.isNotEmpty()) listState.animateScrollToItem(room.chat.lastIndex)
    }

    fun send() {
        val t = text.trim()
        if (t.isEmpty()) return
        onSendText(t)
        text = ""
    }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    s.chatWith(partner),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                TextButton(onClick = onClose) { Text(s.close) }
            }

            if (room.chat.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        s.sayHi,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(room.chat, key = { it.id }) { m ->
                        val mine = m.by == me
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            if (!mine) {
                                AvatarImage(room.avatarOf(m.by), 28.dp)
                                Spacer(Modifier.width(6.dp))
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (mine) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                if (m.voiceMs > 0) {
                                    val playing = playingId == m.id
                                    val secs = (m.voiceMs + 500) / 1000
                                    Text(
                                        text = (if (playing) "⏹  " else "▶  ") + "🎤 0:%02d".format(secs),
                                        fontSize = 16.sp,
                                        color = if (mine) MaterialTheme.colorScheme.onPrimaryContainer
                                        else MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier
                                            .clickable { onPlay(m.id) }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    )
                                } else Text(
                                    text = m.text,
                                    fontSize = if (m.isEmoji) 32.sp else 16.sp,
                                    color = if (mine) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = if (m.isEmoji) 2.dp else 8.dp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            EmojiRow(onPick = onSendEmoji, modifier = Modifier.fillMaxWidth())

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (recording) androidx.compose.ui.graphics.Color(0xFFD6336C)
                else MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .pointerInput(hasMic) {
                        detectTapGestures(onPress = {
                            if (!hasMic) {
                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            } else {
                                onRecordStart()
                                val released = tryAwaitRelease()
                                onRecordStop(released)
                            }
                        })
                    },
            ) {
                Text(
                    text = if (recording) s.recordingNow else s.holdToTalk,
                    color = if (recording) androidx.compose.ui.graphics.Color.White
                    else MaterialTheme.colorScheme.onSecondaryContainer,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(200) },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    placeholder = { Text(s.messageHint) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { send() }),
                )
                Button(
                    onClick = ::send,
                    enabled = text.isNotBlank(),
                    colors = brandButtonColors(),
                ) { Text(s.send) }
            }
        }
    }
}

/** A big emoji that floats up and fades out whenever a new reaction arrives. */
@Composable
fun FloatingReaction(reaction: Reaction?, modifier: Modifier = Modifier) {
    if (reaction == null) return
    val progress = remember(reaction.tick) { Animatable(0f) }
    LaunchedEffect(reaction.tick) {
        progress.animateTo(1f, tween(durationMillis = 2000, easing = LinearEasing))
    }
    if (progress.value < 1f) {
        Text(
            text = reaction.emoji,
            fontSize = 72.sp,
            modifier = modifier.graphicsLayer {
                translationY = -progress.value * 420f
                alpha = 1f - progress.value
                scaleX = 1f + progress.value * 0.5f
                scaleY = 1f + progress.value * 0.5f
            },
        )
    }
}
