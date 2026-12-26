package com.couplenumber.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room

/** Row of boxes showing the digits typed so far (the next empty box is highlighted). */
@Composable
fun DigitBoxes(
    value: String,
    length: Int,
    modifier: Modifier = Modifier,
    masked: Boolean = false,
    showCursor: Boolean = true,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val gap = 6.dp
        val box = minOf(48.dp, (maxWidth - gap * (length - 1)) / length)
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            for (i in 0 until length) {
                val ch = value.getOrNull(i)
                val isCursor = showCursor && i == value.length
                val borderColor =
                    if (isCursor) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                Surface(
                    modifier = Modifier.size(box, box * 1.25f),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(if (isCursor) 2.dp else 1.dp, borderColor),
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = when {
                                ch == null -> ""
                                masked -> "•"
                                else -> ch.toString()
                            },
                            fontSize = (box.value * 0.6f).sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

/** On-screen 0-9 keypad: backspace on the left, submit button on the right. */
@Composable
fun NumPad(
    keysEnabled: Boolean,
    canSubmit: Boolean,
    submitLabel: String,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { c ->
                    KeyButton(c.toString(), Modifier.weight(1f), keysEnabled) { onDigit(c) }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KeyButton("⌫", Modifier.weight(1f), keysEnabled, onBackspace)
            KeyButton("0", Modifier.weight(1f), keysEnabled) { onDigit('0') }
            Button(
                onClick = onSubmit,
                colors = brandButtonColors(),
                enabled = canSubmit,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(submitLabel, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun KeyButton(label: String, modifier: Modifier, enabled: Boolean, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(label, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Chat-style history of every guess in the round. My guesses on the right, partner's on the left. */
@Composable
fun GuessList(room: Room, me: Role, modifier: Modifier = Modifier) {
    val s = LocalStrings.current
    val listState = rememberLazyListState()
    LaunchedEffect(room.guesses.size) {
        if (room.guesses.isNotEmpty()) listState.animateScrollToItem(room.guesses.lastIndex)
    }

    if (room.guesses.isEmpty()) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                s.noGuessesYet,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(room.guesses, key = { it.id }) { g ->
            val mine = g.by == me
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (mine) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                        AvatarImage(room.avatarOf(g.by), 22.dp)
                        Text(
                            text = if (mine) s.youShort else room.nameOf(g.by),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (mine) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        }
                        Text(
                            text = g.guess,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 22.sp,
                            letterSpacing = 3.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mine) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = s.correctCount(g.correct),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (mine) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }
    }
}

/** Solid pink button with white text - readable in both light and dark mode. */
@Composable
fun brandButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
    containerColor = Color(0xFFD6336C),
    contentColor = Color.White,
    disabledContainerColor = Color(0xFFD6336C).copy(alpha = 0.35f),
    disabledContentColor = Color.White.copy(alpha = 0.75f),
)

/** A round profile picture. [index] is the avatar number (0..19). */
@Composable
fun AvatarImage(index: Int, size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Avatars.resId(index)),
        contentDescription = null,
        modifier = modifier
            .size(size)
            .clip(CircleShape),
    )
}

/** Pop-up grid of all avatars. Tapping one selects it straight away. */
@Composable
fun AvatarPickerDialog(selected: Int, onSelect: (Int) -> Unit, onDismiss: () -> Unit) {
    val s = LocalStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(s.choosePicture) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Avatars.ids.indices.chunked(4).forEach { rowIndexes ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowIndexes.forEach { index ->
                            val isSelected = index == selected
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 3.dp else 0.dp,
                                        color = if (isSelected) Color(0xFFD6336C) else Color.Transparent,
                                        shape = CircleShape,
                                    )
                                    .clickable { onSelect(index) }
                                    .padding(if (isSelected) 3.dp else 0.dp),
                            ) {
                                Image(
                                    painter = painterResource(Avatars.resId(index)),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(s.done) } },
    )
}

/** Icon for a gender (Material Symbols style). */
fun genderIconRes(gender: com.couplenumber.app.model.Gender): Int = when (gender) {
    com.couplenumber.app.model.Gender.MALE -> com.couplenumber.app.R.drawable.ic_gender_male
    com.couplenumber.app.model.Gender.FEMALE -> com.couplenumber.app.R.drawable.ic_gender_female
    else -> com.couplenumber.app.R.drawable.ic_gender_other
}

fun genderColor(gender: com.couplenumber.app.model.Gender): Color = when (gender) {
    com.couplenumber.app.model.Gender.MALE -> Color(0xFF4DABF7)
    com.couplenumber.app.model.Gender.FEMALE -> Color(0xFFFF6B9D)
    else -> Color(0xFFB197FC)
}

/** Small coloured gender icon (nothing when no gender is chosen). */
@Composable
fun GenderMark(
    gender: com.couplenumber.app.model.Gender,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 20.dp,
) {
    if (gender == com.couplenumber.app.model.Gender.NONE) return
    androidx.compose.material3.Icon(
        painter = androidx.compose.ui.res.painterResource(genderIconRes(gender)),
        contentDescription = null,
        tint = genderColor(gender),
        modifier = modifier.size(size),
    )
}
