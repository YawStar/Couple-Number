package com.couplenumber.app.model

import java.security.SecureRandom

/** Which side of the room a player is on. The room creator is always HOST. */
enum class Role(val key: String) {
    HOST("host"),
    GUEST("guest");

    val other: Role get() = if (this == HOST) GUEST else HOST

    companion object {
        fun fromKey(key: String?): Role? = entries.firstOrNull { it.key == key }
    }
}

/** Profile gender, shown as a small sign next to the name. NONE = not chosen. */
enum class Gender(val code: Int, val symbol: String) {
    NONE(0, ""),
    MALE(1, "♂"),
    FEMALE(2, "♀"),
    OTHER(3, "⚧");

    companion object {
        fun fromCode(code: Int?): Gender = entries.firstOrNull { it.code == code } ?: NONE
    }
}

/** The two ways to play. Names shown to players come from Strings. */
enum class GameMode(val key: String) {
    GUESS("guess"),   // guess the partner's secret number
    TILES("tiles"),   // pick hidden tiles, highest total wins
    MATCH("match"),   // clear pairs from a shared number board, most points wins
    TENS("tens");     // drag rectangles that add up to 10 on a shared board   // pick hidden tiles, highest total wins

    companion object {
        fun fromKey(key: String?): GameMode = entries.firstOrNull { it.key == key } ?: GUESS
    }
}

enum class Phase(val key: String) {
    WAITING("waiting"),   // host created the room, waiting for partner
    SETUP("setup"),       // both joined, each chooses a secret number
    PLAYING("playing"),   // taking turns guessing
    FINISHED("finished"); // someone guessed all digits

    companion object {
        fun fromKey(key: String?): Phase = entries.firstOrNull { it.key == key } ?: WAITING
    }
}

/** One guess. [correct] = number of digits that are right AND in the right position. */
data class Guess(
    val id: String,
    val by: Role,
    val guess: String,
    val correct: Int,
)

/** One chat line. [isEmoji] = a quick reaction (shown big and floated on screen). */
data class ChatMessage(
    val id: String,
    val by: Role,
    val text: String,
    val isEmoji: Boolean,
    /** Length of a voice message in ms (0 = not a voice message). */
    val voiceMs: Int = 0,
)

data class Room(
    val code: String,
    val digits: Int,
    val phase: Phase,
    val hostName: String,
    val guestName: String?,
    val hostAvatar: Int,
    val guestAvatar: Int,
    val hostSecret: String?,
    val guestSecret: String?,
    val turn: Role?,
    val winner: Role?,
    val starter: Role,
    /** Seconds allowed per turn; 0 = no limit. */
    val timeLimitSec: Int,
    /** Server-clock time (ms) when the current turn began. */
    val turnStartedAt: Long,
    /** Games won in this room so far (kept across "Play again"). */
    val hostWins: Int,
    val guestWins: Int,
    val hostLeft: Boolean,
    val guestLeft: Boolean,
    val guesses: List<Guess>,
    val chat: List<ChatMessage>,
    /** Live connection state of each phone (false = lost connection). */
    val hostOnline: Boolean = true,
    val guestOnline: Boolean = true,
    /** Server time (ms) of each phone's last heartbeat; 0 = none yet. */
    val hostSeen: Long = 0L,
    val guestSeen: Long = 0L,
    /** Game mode; for TILES: [tiles] holds one digit (0-9) per tile, [picks] who took which tile. */
    val mode: GameMode = GameMode.GUESS,
    val tiles: String = "",
    val picks: Map<Int, Role> = emptyMap(),
    /** App version (versionCode) of the guest's phone; 0 = very old app that doesn't report it. */
    val guestVersion: Int = 0,
    /** MATCH mode: board string (see MatchRules), "+" uses left, scores, move counter, last move. */
    val board: String = "",
    val addsLeft: Int = 0,
    val scoreHost: Int = 0,
    val scoreGuest: Int = 0,
    val moves: Int = 0,
    val lastMove: String = "",
    val lastBy: Role? = null,
    val hostGender: Int = 0,
    val guestGender: Int = 0,
    /** TENS: hints left for each player. */
    val hostHints: Int = 0,
    val guestHints: Int = 0,
) {
    fun hintsOf(role: Role): Int = if (role == Role.HOST) hostHints else guestHints

    fun genderOf(role: Role): Gender = Gender.fromCode(if (role == Role.HOST) hostGender else guestGender)

    val tileCount: Int get() = tiles.length

    /** Total of the numbers on the tiles this player has taken. */
    fun scoreOf(role: Role): Int =
        if (mode == GameMode.MATCH || mode == GameMode.TENS) (if (role == Role.HOST) scoreHost else scoreGuest)
        else picks.filterValues { it == role }.keys.sumOf { (tiles.getOrNull(it) ?: '0') - '0' }

    /** Guesses + tile picks so far; changes whenever somebody makes a move. */
    val moveCount: Int get() = guesses.size + picks.size + moves

    /**
     * True if the partner's phone seems to have lost its connection: the server flagged it
     * offline, or it stopped sending heartbeats for a while.
     */
    fun partnerOffline(me: Role, serverNow: Long): Boolean {
        val other = me.other
        if (guestName == null || partnerLeft(me)) return false
        val online = if (other == Role.HOST) hostOnline else guestOnline
        val seen = if (other == Role.HOST) hostSeen else guestSeen
        return !online || (seen > 0 && serverNow - seen > OFFLINE_AFTER_MS)
    }


    fun nameOf(role: Role): String =
        if (role == Role.HOST) hostName else (guestName ?: "Partner")

    fun avatarOf(role: Role): Int =
        if (role == Role.HOST) hostAvatar else guestAvatar

    fun winsOf(role: Role): Int =
        if (role == Role.HOST) hostWins else guestWins

    fun secretOf(role: Role): String? =
        if (role == Role.HOST) hostSecret else guestSecret

    /** True if the *other* player has left the room. */
    fun partnerLeft(me: Role): Boolean =
        if (me == Role.HOST) guestLeft else hostLeft
}

/** What the phone remembers so the game can be resumed after the app is closed. */
data class Session(val code: String, val role: Role)

const val OFFLINE_AFTER_MS = 25_000L

object GameRules {
    const val MIN_DIGITS = 3
    const val MAX_DIGITS = 10

    /** Turn time limits the room creator can pick (0 = no limit). */
    val TIME_LIMIT_OPTIONS = listOf(15, 30, 45, 60, 0)
    const val DEFAULT_TIME_LIMIT = 30

    /** Tile counts the host can pick for the tile game (all even, so turns are fair). */
    val TILE_COUNT_OPTIONS = listOf(12, 16, 20, 24, 30)
    const val DEFAULT_TILE_COUNT = 20

    fun randomTiles(count: Int): String =
        (1..count).map { kotlin.random.Random.nextInt(10) }.joinToString("")

    fun isValidNumber(value: String, digits: Int): Boolean =
        value.length == digits && value.all { it in '0'..'9' }

    /**
     * Counts digits that match in BOTH value and position.
     * Example: secret 123, guess 133 -> 2 correct (positions 1 and 3).
     */
    fun countCorrect(secret: String, guess: String): Int =
        secret.indices.count { i -> i < guess.length && secret[i] == guess[i] }
}

object RoomCodes {
    const val LENGTH = 6

    // No I, O, 0, 1 so codes are easy to read out loud / type.
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    private val random = SecureRandom()

    fun generate(): String =
        buildString { repeat(LENGTH) { append(ALPHABET[random.nextInt(ALPHABET.length)]) } }

    /** Cleans typed/pasted text. A whole invite link can be pasted too. */
    fun normalize(raw: String): String =
        raw.substringAfterLast('/')
            .uppercase()
            .filter { it in ALPHABET }
            .take(LENGTH)
}
