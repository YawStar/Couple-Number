package com.couplenumber.app.data

import com.couplenumber.app.BuildConfig
import com.couplenumber.app.model.ChatMessage
import com.couplenumber.app.model.GameMode
import com.couplenumber.app.model.GameRules
import com.couplenumber.app.model.MatchRules
import com.couplenumber.app.model.TensRules
import com.couplenumber.app.model.Guess
import com.couplenumber.app.model.Phase
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room
import com.couplenumber.app.model.RoomCodes
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.ServerValue
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** A problem we want to show to the player in plain words. */
class GameError(val kind: Kind, val detail: String? = null) : Exception(kind.name) {
    enum class Kind { CREATE_FAILED, ROOM_NOT_FOUND, ROOM_FULL_OR_STARTED, ROOM_FULL, PARTNER_NO_NUMBER, SEND_FAILED, UPDATE_REQUIRED, PARTNER_OUTDATED }
}

/**
 * All online logic. The "room" is one node in Firebase Realtime Database:
 *
 * rooms/{code}
 *   digits: 3..10
 *   status: waiting | setup | playing | finished
 *   starter: host | guest         (who guesses first this round)
 *   players/host, players/guest   (names)
 *   avatars/host, avatars/guest   (profile picture index 0..19)
 *   secrets/host, secrets/guest   (each player's secret number)
 *   timeLimit: seconds per turn (0 = none)
 *   turn: host | guest
 *   turnStartedAt: server-clock ms when the turn began
 *   winner: host | guest
 *   wins/host, wins/guest: games won in this room (kept across rematches)
 *   left/host, left/guest: true
 *   guesses/{pushId}: { by, guess, correct }
 *   chat/{pushId}: { by, text, emoji }
 */
class GameRepository {
    private val db = FirebaseDatabase.getInstance()

    @Volatile
    private var serverOffsetMs: Long = 0L

    init {
        // Difference between this phone's clock and the Firebase server clock.
        db.getReference(".info/serverTimeOffset").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                serverOffsetMs = (snapshot.value as? Number)?.toLong() ?: 0L
            }

            override fun onCancelled(error: DatabaseError) = Unit
        })
    }

    /** Best estimate of the server clock in ms. Both phones use it, so timers agree. */
    fun serverNow(): Long = System.currentTimeMillis() + serverOffsetMs

    private fun roomRef(code: String): DatabaseReference = db.reference.child("rooms").child(code)

    // ---------------------------------------------------------------- observe

    /** Emits the room every time it changes. Emits null if the room doesn't exist (anymore). */
    fun observeRoom(code: String): Flow<Room?> = callbackFlow {
        val ref = roomRef(code)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.toRoom(code))
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    /** true while this phone is connected to the Firebase server. */
    fun observeConnected(): Flow<Boolean> = callbackFlow {
        val ref = db.getReference(".info/connected")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.value == true)
            }

            override fun onCancelled(error: DatabaseError) = Unit
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    // ------------------------------------------------------------ room set-up

    /** Creates a room and returns its 6-character code. */
    suspend fun createRoom(
        hostName: String,
        hostAvatar: Int,
        digits: Int,
        timeLimitSec: Int,
        mode: GameMode = GameMode.GUESS,
        tileCount: Int = GameRules.DEFAULT_TILE_COUNT,
        hostGender: Int = 0,
    ): String {
        require(digits in GameRules.MIN_DIGITS..GameRules.MAX_DIGITS)
        repeat(5) {
            val code = RoomCodes.generate()
            val ref = roomRef(code)
            if (!ref.get().await().exists()) {
                val data = hashMapOf<String, Any?>(
                        "digits" to digits,
                        "mode" to mode.key,
                        "appVersion" to BuildConfig.VERSION_CODE,
                        "timeLimit" to timeLimitSec,
                        "status" to Phase.WAITING.key,
                        "starter" to Role.HOST.key,
                        "players" to mapOf(Role.HOST.key to hostName),
                        "avatars" to mapOf(Role.HOST.key to hostAvatar),
                        "genders" to mapOf(Role.HOST.key to hostGender),
                        "createdAt" to ServerValue.TIMESTAMP,
                )
                if (mode == GameMode.TILES) data["tiles"] = GameRules.randomTiles(tileCount)
                if (mode == GameMode.TENS) {
                    data["timeLimit"] = if (timeLimitSec > 0) timeLimitSec else TensRules.MIN_TIME_SEC
                    data["hints"] = mapOf(Role.HOST.key to TensRules.HINTS, Role.GUEST.key to TensRules.HINTS)
                    data["board"] = TensRules.initialBoard()
                    data["scores"] = mapOf(Role.HOST.key to 0, Role.GUEST.key to 0)
                    data["moves"] = 0
                }
                if (mode == GameMode.MATCH) {
                    data["board"] = MatchRules.initialBoard()
                    data["addsLeft"] = MatchRules.ADDS
                    data["scores"] = mapOf(Role.HOST.key to 0, Role.GUEST.key to 0)
                    data["moves"] = 0
                }
                ref.setValue(data).await()
                return code
            }
        }
        throw GameError(GameError.Kind.CREATE_FAILED)
    }

    /**
     * Joins as the guest. Throws [GameError] if the room doesn't exist or is taken.
     *
     * Taking the seat and everything that goes with it (name, picture, version, starting the game)
     * is ONE transaction, so a dropped connection can never leave the room half-joined and
     * "full". If the answer got lost and the join is retried, the same phone ([deviceId]) is
     * recognised and simply let back in.
     */
    suspend fun joinRoom(
        code: String,
        guestName: String,
        guestAvatar: Int,
        guestGender: Int = 0,
        deviceId: String = "",
    ) {
        val ref = roomRef(code)
        val snapshot = ref.get().await()
        if (!snapshot.exists()) throw GameError(GameError.Kind.ROOM_NOT_FOUND, code)
        // Both phones must run the same app version.
        val hostVersion = (snapshot.child("appVersion").value as? Number)?.toInt() ?: 0
        if (hostVersion > BuildConfig.VERSION_CODE) throw GameError(GameError.Kind.UPDATE_REQUIRED)
        if (hostVersion < BuildConfig.VERSION_CODE) throw GameError(GameError.Kind.PARTNER_OUTDATED)

        val now = serverNow()
        var failure: GameError.Kind? = null
        val committed = suspendCancellableCoroutine<Boolean> { cont ->
            ref.runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    // No cached copy yet: commit nothing, Firebase then retries with the server's data.
                    if (currentData.value == null) return Transaction.success(currentData)
                    val status = Phase.fromKey(currentData.child("status").value as? String)
                    val guestTaken = currentData.child("players").child(Role.GUEST.key).value != null
                    if (guestTaken) {
                        val mine = deviceId.isNotEmpty() &&
                            currentData.child("guestId").value == deviceId &&
                            currentData.child("left").child(Role.GUEST.key).value != true
                        if (mine) return Transaction.success(currentData) // an earlier try of mine got through
                        failure = GameError.Kind.ROOM_FULL
                        return Transaction.abort()
                    }
                    if (status != Phase.WAITING) {
                        failure = GameError.Kind.ROOM_FULL_OR_STARTED
                        return Transaction.abort()
                    }
                    currentData.child("players").child(Role.GUEST.key).value = guestName
                    currentData.child("avatars").child(Role.GUEST.key).value = guestAvatar
                    currentData.child("genders").child(Role.GUEST.key).value = guestGender
                    currentData.child("guestVersion").value = BuildConfig.VERSION_CODE
                    currentData.child("guestId").value = deviceId
                    if (GameMode.fromKey(currentData.child("mode").value as? String) != GameMode.GUESS) {
                        // These games have no secret numbers to set up: start right away.
                        val starter = Role.fromKey(currentData.child("starter").value as? String) ?: Role.HOST
                        currentData.child("status").value = Phase.PLAYING.key
                        currentData.child("turn").value = starter.key
                        currentData.child("turnStartedAt").value = now
                    } else {
                        currentData.child("status").value = Phase.SETUP.key
                    }
                    return Transaction.success(currentData)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?,
                ) {
                    if (!cont.isActive) return
                    if (error != null) cont.resumeWithException(error.toException())
                    else cont.resume(committed)
                }
            })
        }
        if (!committed) throw GameError(failure ?: GameError.Kind.ROOM_FULL)
    }

    // ---------------------------------------------------------------- playing

    /**
     * Saves my secret number. If the partner already chose theirs, the game starts.
     */
    suspend fun submitSecret(
        code: String,
        role: Role,
        secret: String,
        partnerHasSecret: Boolean,
        starter: Role,
    ) {
        val updates = hashMapOf<String, Any?>("secrets/${role.key}" to secret)
        if (partnerHasSecret) {
            updates["status"] = Phase.PLAYING.key
            updates["turn"] = starter.key
            updates["turnStartedAt"] = serverNow()
        }
        roomRef(code).updateChildren(updates).await()
    }

    /** Safety net if both players saved their secret at the exact same moment. */
    suspend fun startPlaying(code: String, starter: Role) {
        roomRef(code).updateChildren(
            mapOf(
                "status" to Phase.PLAYING.key,
                "turn" to starter.key,
                "turnStartedAt" to serverNow(),
            )
        ).await()
    }

    /**
     * Applies a move's [updates] ONLY if the room is still exactly as this phone saw it: playing,
     * still [role]'s turn, and the turn timer hasn't restarted since (every move restarts it).
     * It is a transaction, so when the phone was offline and the move reaches the server late,
     * it is re-checked against the server's current data and dropped if the partner (or the
     * timer) already moved on. This stops an old queued move from overwriting a newer game state.
     * Returns false when the move was dropped.
     */
    private suspend fun guardedMove(room: Room, role: Role, updates: Map<String, Any?>): Boolean =
        suspendCancellableCoroutine { cont ->
            roomRef(room.code).runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    // No cached copy yet: commit nothing, Firebase then retries with the server's data.
                    if (currentData.value == null) return Transaction.success(currentData)
                    val status = currentData.child("status").value as? String
                    val turn = currentData.child("turn").value as? String
                    val started = (currentData.child("turnStartedAt").value as? Number)?.toLong()
                    if (status != Phase.PLAYING.key ||
                        turn != role.key ||
                        started != room.turnStartedAt
                    ) {
                        return Transaction.abort()
                    }
                    for ((path, value) in updates) currentData.child(path).value = value
                    return Transaction.success(currentData)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?,
                ) {
                    if (!cont.isActive) return
                    if (error != null) cont.resumeWithException(error.toException())
                    else cont.resume(committed)
                }
            })
        }

    /**
     * Checks [guess] against the partner's secret, stores the result, and passes the turn.
     * If every digit is right, the guesser wins.
     */
    suspend fun submitGuess(room: Room, role: Role, guess: String) {
        val secret = room.secretOf(role.other)
            ?: throw GameError(GameError.Kind.PARTNER_NO_NUMBER)
        val correct = GameRules.countCorrect(secret, guess)
        val ref = roomRef(room.code)
        val key = ref.child("guesses").push().key ?: throw GameError(GameError.Kind.SEND_FAILED)

        val updates = hashMapOf<String, Any?>(
            "guesses/$key" to mapOf(
                "by" to role.key,
                "guess" to guess,
                "correct" to correct,
            )
        )
        if (correct == room.digits) {
            updates["status"] = Phase.FINISHED.key
            updates["winner"] = role.key
            updates["wins/${role.key}"] = room.winsOf(role) + 1
            updates["turn"] = null
        } else {
            updates["turn"] = role.other.key
            updates["turnStartedAt"] = serverNow()
        }
        guardedMove(room, role, updates)
    }

    /**
     * Sends a guest with a different app version out of the room. The room stays open
     * (same code) so they can join again after updating.
     */
    suspend fun rejectGuest(code: String) {
        roomRef(code).updateChildren(
            hashMapOf<String, Any?>(
                "players/guest" to null,
                "avatars/guest" to null,
                "genders/guest" to null,
                "guestVersion" to null,
                "guestId" to null,
                "presence/guest" to null,
                "presence/guestSeen" to null,
                "status" to Phase.WAITING.key,
                "secrets" to null,
                "guesses" to null,
                "picks" to null,
                "winner" to null,
                "turn" to null,
                "turnStartedAt" to null,
            )
        ).await()
    }

    /** Tile game: takes tile [index]. When the last tile is gone the higher total wins. */
    suspend fun pickTile(room: Room, role: Role, index: Int) {
        if (index !in 0 until room.tileCount || room.picks.containsKey(index)) return
        val after = room.copy(picks = room.picks + (index to role))
        val updates = hashMapOf<String, Any?>("picks/$index" to role.key)
        if (after.picks.size >= after.tileCount) {
            val mine = after.scoreOf(role)
            val theirs = after.scoreOf(role.other)
            val winner = when {
                mine > theirs -> role
                theirs > mine -> role.other
                else -> null
            }
            updates["status"] = Phase.FINISHED.key
            updates["turn"] = null
            updates["winner"] = winner?.key
            if (winner != null) updates["wins/${winner.key}"] = room.winsOf(winner) + 1
        } else {
            updates["turn"] = role.other.key
            updates["turnStartedAt"] = serverNow()
        }
        guardedMove(room, role, updates)
    }

    /** Number Match: removes the pair [i] and [j]; the turn passes (or the game ends). */
    suspend fun matchRemove(room: Room, role: Role, i: Int, j: Int) {
        if (!MatchRules.canMatch(room.board, i, j)) return
        val board = MatchRules.remove(room.board, i, j)
        val mine = room.scoreOf(role) + MatchRules.pairPoints(room.board, i, j)
        val updates = hashMapOf<String, Any?>(
            "board" to board,
            "scores/${role.key}" to mine,
            "moves" to room.moves + 1,
            "last" to "$i,$j",
            "lastBy" to role.key,
        )
        val over = MatchRules.isCleared(board) || (!MatchRules.hasMove(board) && room.addsLeft == 0)
        if (over) finishByScore(updates, room, mine, room.scoreOf(role.other), role)
        else {
            updates["turn"] = role.other.key
            updates["turnStartedAt"] = serverNow()
        }
        guardedMove(room, role, updates)
    }

    /** Number Match "+": only when no pair is left. Same player keeps the turn. */
    suspend fun matchAdd(room: Room, role: Role) {
        if (room.addsLeft <= 0 || MatchRules.hasMove(room.board)) return
        val board = MatchRules.addNumbers(room.board)
        val left = room.addsLeft - 1
        val updates = hashMapOf<String, Any?>(
            "board" to board,
            "addsLeft" to left,
            "moves" to room.moves + 1,
            "last" to null,
            "lastBy" to role.key,
            "turnStartedAt" to serverNow(),
        )
        if (!MatchRules.hasMove(board) && left == 0) {
            finishByScore(updates, room, room.scoreOf(role), room.scoreOf(role.other), role)
        }
        guardedMove(room, role, updates)
    }

    private fun finishByScore(
        updates: HashMap<String, Any?>,
        room: Room,
        mine: Int,
        theirs: Int,
        me: Role,
    ) {
        val winner = when {
            mine > theirs -> me
            theirs > mine -> me.other
            else -> null
        }
        updates["status"] = Phase.FINISHED.key
        updates["turn"] = null
        updates["winner"] = winner?.key
        if (winner != null) updates["wins/${winner.key}"] = room.winsOf(winner) + 1
    }

    /** Tens: clears the rectangle [rect] if its numbers add up to 10. */
    suspend fun tensPlay(room: Room, role: Role, rect: TensRules.Rect) {
        val q = rect.normalized()
        if (!TensRules.isValid(room.board, q)) return
        val limitMs = room.timeLimitSec * 1000L
        val left = if (limitMs > 0 && room.turnStartedAt > 0) limitMs - (serverNow() - room.turnStartedAt) else limitMs
        val gained = TensRules.points(left, room.timeLimitSec)
        val board = TensRules.remove(room.board, q)
        val mine = room.scoreOf(role) + gained
        val updates = hashMapOf<String, Any?>(
            "board" to board,
            "scores/${role.key}" to mine,
            "moves" to room.moves + 1,
            "last" to q.encode(),
            "lastBy" to role.key,
        )
        if (!TensRules.hasMove(board)) finishByScore(updates, room, mine, room.scoreOf(role.other), role)
        else {
            updates["turn"] = role.other.key
            updates["turnStartedAt"] = serverNow()
        }
        guardedMove(room, role, updates)
    }

    /** Tens: uses one of the player's hints. */
    suspend fun tensUseHint(room: Room, role: Role) {
        roomRef(room.code).child("hints").child(role.key).setValue(maxOf(room.hintsOf(role) - 1, 0)).await()
    }

    suspend fun rematchTens(code: String, newStarter: Role) {
        roomRef(code).updateChildren(
            hashMapOf<String, Any?>(
                "hints" to mapOf(Role.HOST.key to TensRules.HINTS, Role.GUEST.key to TensRules.HINTS),
                "board" to TensRules.initialBoard(),
                "scores" to mapOf(Role.HOST.key to 0, Role.GUEST.key to 0),
                "moves" to 0,
                "last" to null,
                "lastBy" to null,
                "status" to Phase.PLAYING.key,
                "starter" to newStarter.key,
                "winner" to null,
                "turn" to newStarter.key,
                "turnStartedAt" to serverNow(),
            )
        ).await()
    }

    suspend fun rematchMatch(code: String, newStarter: Role) {
        roomRef(code).updateChildren(
            hashMapOf<String, Any?>(
                "board" to MatchRules.initialBoard(),
                "addsLeft" to MatchRules.ADDS,
                "scores" to mapOf(Role.HOST.key to 0, Role.GUEST.key to 0),
                "moves" to 0,
                "last" to null,
                "lastBy" to null,
                "status" to Phase.PLAYING.key,
                "starter" to newStarter.key,
                "winner" to null,
                "turn" to newStarter.key,
                "turnStartedAt" to serverNow(),
            )
        ).await()
    }

    /** New tile round: fresh shuffled tiles, other player starts. */
    suspend fun rematchTiles(code: String, newStarter: Role, tileCount: Int) {
        roomRef(code).updateChildren(
            hashMapOf<String, Any?>(
                "tiles" to GameRules.randomTiles(tileCount),
                "picks" to null,
                "status" to Phase.PLAYING.key,
                "starter" to newStarter.key,
                "winner" to null,
                "turn" to newStarter.key,
                "turnStartedAt" to serverNow(),
            )
        ).await()
    }

    /** Starts a new round in the same room; the other player guesses first. */
    suspend fun rematch(code: String, newStarter: Role) {
        roomRef(code).updateChildren(
            hashMapOf<String, Any?>(
                "status" to Phase.SETUP.key,
                "starter" to newStarter.key,
                "secrets" to null,
                "guesses" to null,
                "winner" to null,
                "turn" to null,
                "turnStartedAt" to null,
            )
        ).await()
    }

    /**
     * Passes the turn because time ran out. It only applies if it is STILL [expectedTurn]'s
     * turn and the timer hasn't been restarted since, so it is safe for both phones to try.
     */
    suspend fun skipTurn(code: String, expectedTurn: Role, expectedStartedAt: Long) {
        val newStart = serverNow()
        suspendCancellableCoroutine<Unit> { cont ->
            roomRef(code).runTransaction(object : Transaction.Handler {
                override fun doTransaction(currentData: MutableData): Transaction.Result {
                    val status = currentData.child("status").value as? String
                    val turn = currentData.child("turn").value as? String
                    val started = (currentData.child("turnStartedAt").value as? Number)?.toLong()
                    if (status != Phase.PLAYING.key ||
                        turn != expectedTurn.key ||
                        started != expectedStartedAt
                    ) {
                        return Transaction.abort()
                    }
                    currentData.child("turn").value = expectedTurn.other.key
                    currentData.child("turnStartedAt").value = newStart
                    return Transaction.success(currentData)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?,
                ) {
                    if (!cont.isActive) return
                    if (error != null) cont.resumeWithException(error.toException())
                    else cont.resume(Unit)
                }
            })
        }
    }

    // ------------------------------------------------------------------- chat

    /** Sends a voice message. The audio lives outside the room node so room updates stay small. */
    suspend fun sendVoice(code: String, role: Role, audio: ByteArray, durationMs: Int): String {
        val id = roomRef(code).child("chat").push().key ?: throw GameError(GameError.Kind.SEND_FAILED)
        val b64 = android.util.Base64.encodeToString(audio, android.util.Base64.NO_WRAP)
        db.reference.updateChildren(
            mapOf(
                "voices/$code/$id" to b64,
                "rooms/$code/chat/$id" to mapOf(
                    "by" to role.key,
                    "text" to "\uD83C\uDFA4",
                    "emoji" to false,
                    "voiceMs" to durationMs,
                ),
            )
        ).await()
        return id
    }

    suspend fun fetchVoice(code: String, id: String): ByteArray? {
        val b64 = db.reference.child("voices").child(code).child(id).get().await().value as? String
            ?: return null
        return android.util.Base64.decode(b64, android.util.Base64.NO_WRAP)
    }

    suspend fun sendChat(code: String, role: Role, text: String, isEmoji: Boolean) {
        roomRef(code).child("chat").push().setValue(
            mapOf(
                "by" to role.key,
                "text" to text,
                "emoji" to isEmoji,
            )
        ).await()
    }

    // ---------------------------------------------------------------- presence

    /**
     * Marks this phone online while connected. The server flips it to false by itself
     * when the connection drops. Runs until cancelled (then the server-side hook is removed).
     */
    fun trackPresence(code: String, role: Role): Flow<Unit> = callbackFlow {
        val mine = roomRef(code).child("presence").child(role.key)
        val connRef = db.getReference(".info/connected")
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.getValue(Boolean::class.java) == true) {
                    mine.onDisconnect().setValue(false)
                    mine.setValue(true)
                }
            }

            override fun onCancelled(error: DatabaseError) = Unit
        }
        connRef.addValueEventListener(listener)
        awaitClose {
            connRef.removeEventListener(listener)
            mine.onDisconnect().cancel()
        }
    }

    /** Heartbeat: lets the partner notice quickly if this phone silently loses connection. */
    suspend fun heartbeat(code: String, role: Role) {
        roomRef(code).child("presence").child(role.key + "Seen").setValue(ServerValue.TIMESTAMP)
    }

    // ---------------------------------------------------------------- leaving

    suspend fun markLeft(code: String, role: Role) {
        roomRef(code).child("left").child(role.key).setValue(true).await()
    }

    suspend fun deleteRoom(code: String) {
        runCatching { db.reference.child("voices").child(code).removeValue().await() }
        roomRef(code).removeValue().await()
    }
}

// ---------------------------------------------------------------- parsing

private fun DataSnapshot.toRoom(code: String): Room? {
    if (!exists()) return null
    val digits = (child("digits").value as? Number)?.toInt() ?: return null

    val guesses = child("guesses").children.mapNotNull { g ->
        val by = Role.fromKey(g.child("by").value as? String) ?: return@mapNotNull null
        val id = g.key ?: return@mapNotNull null
        Guess(
            id = id,
            by = by,
            guess = g.child("guess").value as? String ?: "",
            correct = (g.child("correct").value as? Number)?.toInt() ?: 0,
        )
    }

    val chat = child("chat").children.mapNotNull { m ->
        val by = Role.fromKey(m.child("by").value as? String) ?: return@mapNotNull null
        val id = m.key ?: return@mapNotNull null
        ChatMessage(
            id = id,
            by = by,
            text = m.child("text").value as? String ?: "",
            isEmoji = m.child("emoji").value == true,
            voiceMs = (m.child("voiceMs").value as? Number)?.toInt() ?: 0,
        )
    }.takeLast(100)

    return Room(
        code = code,
        digits = digits,
        phase = Phase.fromKey(child("status").value as? String),
        hostName = child("players").child("host").value as? String ?: "Host",
        guestName = child("players").child("guest").value as? String,
        hostAvatar = (child("avatars").child("host").value as? Number)?.toInt() ?: 0,
        guestAvatar = (child("avatars").child("guest").value as? Number)?.toInt() ?: 0,
        hostGender = (child("genders").child("host").value as? Number)?.toInt() ?: 0,
        guestGender = (child("genders").child("guest").value as? Number)?.toInt() ?: 0,
        hostSecret = child("secrets").child("host").value as? String,
        guestSecret = child("secrets").child("guest").value as? String,
        turn = Role.fromKey(child("turn").value as? String),
        winner = Role.fromKey(child("winner").value as? String),
        starter = Role.fromKey(child("starter").value as? String) ?: Role.HOST,
        timeLimitSec = (child("timeLimit").value as? Number)?.toInt() ?: 0,
        turnStartedAt = (child("turnStartedAt").value as? Number)?.toLong() ?: 0L,
        hostWins = (child("wins").child("host").value as? Number)?.toInt() ?: 0,
        guestWins = (child("wins").child("guest").value as? Number)?.toInt() ?: 0,
        hostLeft = child("left").child("host").value == true,
        guestLeft = child("left").child("guest").value == true,
        guesses = guesses,
        chat = chat,
        hostOnline = child("presence").child("host").value != false,
        guestOnline = child("presence").child("guest").value != false,
        hostSeen = (child("presence").child("hostSeen").value as? Number)?.toLong() ?: 0L,
        guestSeen = (child("presence").child("guestSeen").value as? Number)?.toLong() ?: 0L,
        hostHints = (child("hints").child("host").value as? Number)?.toInt() ?: 0,
        guestHints = (child("hints").child("guest").value as? Number)?.toInt() ?: 0,
        guestVersion = (child("guestVersion").value as? Number)?.toInt() ?: 0,
        mode = GameMode.fromKey(child("mode").value as? String),
        tiles = child("tiles").value as? String ?: "",
        board = child("board").value as? String ?: "",
        addsLeft = (child("addsLeft").value as? Number)?.toInt() ?: 0,
        scoreHost = (child("scores").child("host").value as? Number)?.toInt() ?: 0,
        scoreGuest = (child("scores").child("guest").value as? Number)?.toInt() ?: 0,
        moves = (child("moves").value as? Number)?.toInt() ?: 0,
        lastMove = child("last").value as? String ?: "",
        lastBy = Role.fromKey(child("lastBy").value as? String),
        picks = child("picks").children.mapNotNull { p ->
            val i = p.key?.toIntOrNull() ?: return@mapNotNull null
            val r = Role.fromKey(p.value as? String) ?: return@mapNotNull null
            i to r
        }.toMap(),
    )
}
