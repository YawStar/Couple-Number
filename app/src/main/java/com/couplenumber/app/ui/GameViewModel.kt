package com.couplenumber.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.couplenumber.app.BuildConfig
import com.couplenumber.app.data.GameError
import com.couplenumber.app.data.GameRepository
import com.couplenumber.app.data.SessionStore
import com.couplenumber.app.model.GameMode
import com.couplenumber.app.model.GameRules
import com.couplenumber.app.model.MatchRules
import com.couplenumber.app.model.TensRules
import com.couplenumber.app.model.Phase
import com.couplenumber.app.model.Role
import com.couplenumber.app.model.Room
import com.couplenumber.app.model.RoomCodes
import com.couplenumber.app.model.Session
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

data class UiState(
    // Home screen inputs
    val nameInput: String = "",
    val avatarInput: Int = 0,
    val lang: Lang = Lang.EN,
    val timeLimitInput: Int = 30,
    val genderInput: Int = 0,
    val profileDone: Boolean = true,
    val soundOn: Boolean = true,
    val vibrationOn: Boolean = true,
    val partnerOffline: Boolean = false,
    val recording: Boolean = false,
    val playingId: String? = null,

    // Chat / reactions
    val chatOpen: Boolean = false,
    val emojiBarOpen: Boolean = false,
    val unread: Int = 0,
    val reaction: Reaction? = null,
    val codeInput: String = "",
    val digitCount: Int = 4,
    val gameMode: GameMode = GameMode.GUESS,
    val tileCount: Int = GameRules.DEFAULT_TILE_COUNT,
    val selectedCell: Int? = null,
    /** Tens hint: the rectangle to show and the board it was made for (hidden once the board changes). */
    val hintRect: TensRules.Rect? = null,
    val hintBoard: String = "",
    val fromInvite: Boolean = false,

    // Current game
    val session: Session? = null,
    val room: Room? = null,
    val connected: Boolean = true,

    // Number being typed (secret number or guess)
    val input: String = "",

    // UI helpers
    val busy: Boolean = false,
    val message: String? = null,
)

@OptIn(FlowPreview::class)
class GameViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = GameRepository()
    private val store = SessionStore(app)
    private val feedback = Feedback(app).also {
        it.soundOn = store.soundOn
        it.vibrationOn = store.vibrationOn
    }

    private val notifier = Notifier(app)
    private var inForeground = true
    private val recorder = VoiceRecorder(app)
    private val player = VoicePlayer(app)
    private val voiceCache = HashMap<String, ByteArray>()

    /** Text in the language currently chosen. */
    private val txt: Strings get() = Strings.of(_state.value.lang)

    private val _state = MutableStateFlow(
        UiState(
            nameInput = store.name,
            avatarInput = store.avatar,
            timeLimitInput = store.timeLimit,
            lang = Lang.fromCode(store.language),
            genderInput = store.gender,
            profileDone = store.profileDone,
            soundOn = store.soundOn,
            vibrationOn = store.vibrationOn,
        )
    )
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var observeJob: Job? = null
    private var startingGame = false
    private var rejectingGuest = false
    private var timerJob: Job? = null
    private var chatInitialized = false
    private var seenChatId: String? = null
    private var timerKey: Triple<String, Role?, Long>? = null

    init {
        // Resume the last room if the app was closed in the middle of a game.
        store.loadSession()?.let { startObserving(it) }

        // Only report "offline" if we've been disconnected for a few seconds.
        viewModelScope.launch {
            repo.observeConnected()
                .debounce { connected -> if (connected) 0L else 3_000L }
                .collect { connected -> _state.update { it.copy(connected = connected) } }
        }
    }

    // ------------------------------------------------------------ home inputs

    fun onNameChange(value: String) {
        val name = value.take(16)
        store.name = name
        _state.update { it.copy(nameInput = name) }
    }

    fun onTimeLimitChange(seconds: Int) {
        store.timeLimit = seconds
        _state.update { it.copy(timeLimitInput = seconds) }
    }

    /** Called by the activity when the app goes to / comes back from the background. */
    fun setForeground(foreground: Boolean) {
        inForeground = foreground
        if (foreground) notifier.cancelAll()
    }

    fun onSoundToggle(on: Boolean) {
        store.soundOn = on
        feedback.soundOn = on
        _state.update { it.copy(soundOn = on) }
        if (on) feedback.play(Cue.PREVIEW)
    }

    fun onVibrationToggle(on: Boolean) {
        store.vibrationOn = on
        feedback.vibrationOn = on
        _state.update { it.copy(vibrationOn = on) }
        if (on) feedback.play(Cue.PREVIEW)
    }

    /** Called by the turn banner when 5 seconds are left. */
    fun onTimeWarning() = feedback.play(Cue.TICK)

    override fun onCleared() {
        recorder.cancel()
        player.stop()
        feedback.shutdown()
        super.onCleared()
    }

    /** Server-clock estimate (ms), used by the on-screen countdown. */
    fun serverNow(): Long = repo.serverNow()

    // ------------------------------------------------------------ chat

    fun openChat() = _state.update { it.copy(chatOpen = true, emojiBarOpen = false, unread = 0) }

    fun closeChat() {
        stopPlayback()
        _state.update { it.copy(chatOpen = false) }
    }

    // ------------------------------------------------------------ voice messages

    fun startRecording() {
        if (_state.value.recording) return
        stopPlayback()
        if (recorder.start()) _state.update { it.copy(recording = true) }
        else post(txt.voiceFailed + " [record: ${recorder.lastError}]")
    }

    fun micDenied() = post(txt.micDenied)

    /** Ends the recording; sends it when [send] is true. */
    fun stopRecording(send: Boolean) {
        if (!_state.value.recording) return
        _state.update { it.copy(recording = false) }
        val rec = if (send) recorder.stop() else { recorder.cancel(); return }
        if (rec == null) return post(txt.voiceTooShort)
        val role = _state.value.session?.role ?: return
        val code = _state.value.session?.code ?: return
        viewModelScope.launch {
            try {
                val id = withTimeout(15_000) { repo.sendVoice(code, role, rec.bytes, rec.durationMs) }
                voiceCache[id] = rec.bytes
            } catch (e: CancellationException) {
                // timed out: stays queued until we're back online
            } catch (e: Exception) {
                post(txt.voiceFailed + " [send: ${e.message}]")
            }
        }
    }

    /** Plays (or stops) one voice message. */
    fun togglePlay(id: String) {
        if (_state.value.playingId == id) return stopPlayback()
        val code = _state.value.session?.code ?: return
        stopPlayback()
        _state.update { it.copy(playingId = id) }
        viewModelScope.launch {
            try {
                val bytes = voiceCache[id]
                    ?: withTimeout(15_000) { repo.fetchVoice(code, id) }?.also { voiceCache[id] = it }
                if (bytes == null || _state.value.playingId != id) throw IllegalStateException()
                val ok = player.play(bytes) {
                    _state.update { if (it.playingId == id) it.copy(playingId = null) else it }
                }
                if (!ok) throw IllegalStateException()
            } catch (e: CancellationException) {
                _state.update { if (it.playingId == id) it.copy(playingId = null) else it }
            } catch (e: Exception) {
                _state.update { if (it.playingId == id) it.copy(playingId = null) else it }
                if (_state.value.playingId == null) post(txt.voiceFailed)
            }
        }
    }

    private fun stopPlayback() {
        player.stop()
        _state.update { it.copy(playingId = null) }
    }

    fun toggleEmojiBar() = _state.update { it.copy(emojiBarOpen = !it.emojiBarOpen, chatOpen = false) }

    fun sendText(text: String) = sendChat(text.trim().take(200), isEmoji = false)

    fun sendEmoji(emoji: String) {
        _state.update { it.copy(emojiBarOpen = false) }
        sendChat(emoji, isEmoji = true)
    }

    private fun sendChat(text: String, isEmoji: Boolean) {
        if (text.isEmpty()) return
        val role = _state.value.session?.role ?: return
        val code = _state.value.session?.code ?: return
        viewModelScope.launch {
            try {
                withTimeout(10_000) { repo.sendChat(code, role, text, isEmoji) }
            } catch (e: CancellationException) {
                // timed out: the message stays queued and is sent when we're back online
            } catch (e: Exception) {
                post(txt.msgSendFailed)
            }
        }
    }

    /** Looks for chat lines we haven't seen yet: counts unread text and triggers emoji animations. */
    private fun handleChat(room: Room, session: Session) {
        val msgs = room.chat
        if (!chatInitialized) {
            chatInitialized = true
            seenChatId = msgs.lastOrNull()?.id
            return
        }
        val lastSeen = seenChatId?.let { id -> msgs.indexOfLast { it.id == id } } ?: -1
        val fresh = msgs.drop(lastSeen + 1)
        if (fresh.isEmpty()) return
        seenChatId = msgs.last().id

        val newText = fresh.count { it.by != session.role && !it.isEmoji }
        val emoji = fresh.lastOrNull { it.isEmoji }
        if (!inForeground) {
            fresh.lastOrNull { it.by != session.role && !it.isEmoji }?.let { m ->
                val who = room.nameOf(session.role.other)
                notifier.show(
                    Notifier.ID_CHAT, txt.appTitle,
                    if (m.voiceMs > 0) txt.notifVoice(who) else txt.notifMessage(who),
                )
            }
        }
        if (newText > 0) feedback.play(Cue.MESSAGE)
        else if (fresh.any { it.by != session.role && it.isEmoji }) feedback.play(Cue.REACTION)
        _state.update {
            it.copy(
                unread = if (it.chatOpen) 0 else it.unread + newText,
                reaction = emoji?.let { e -> Reaction(e.text, (it.reaction?.tick ?: 0) + 1) } ?: it.reaction,
            )
        }
    }

    fun onLanguageChange(lang: Lang) {
        store.language = lang.code
        _state.update { it.copy(lang = lang) }
    }

    /** "Done" in the profile dialog: remember the profile so the dialog isn't forced open again. */
    fun onProfileDone() {
        store.profileDone = true
        _state.update { it.copy(profileDone = true) }
    }

    fun onGenderChange(code: Int) {
        store.gender = code
        _state.update { it.copy(genderInput = code) }
    }

    fun onAvatarChange(index: Int) {
        store.avatar = index
        _state.update { it.copy(avatarInput = index) }
    }

    fun onCodeChange(value: String) =
        _state.update { it.copy(codeInput = RoomCodes.normalize(value), fromInvite = false) }

    fun onGameModeChange(mode: GameMode) = _state.update { it.copy(gameMode = mode) }

    fun onTileCountChange(count: Int) = _state.update { it.copy(tileCount = count) }

    fun onDigitCountChange(value: Int) = _state.update {
        it.copy(digitCount = value.coerceIn(GameRules.MIN_DIGITS, GameRules.MAX_DIGITS))
    }

    /** Called when the app is opened from an invite link. */
    fun onInviteLink(code: String) {
        val session = _state.value.session
        if (session != null) {
            if (session.code != code) post(txt.msgLeaveFirst)
            return
        }
        _state.update { it.copy(codeInput = code, fromInvite = true) }
    }

    fun consumeMessage() = _state.update { it.copy(message = null) }

    // ------------------------------------------------------------ create/join

    fun createRoom() {
        val s = _state.value
        val name = s.nameInput.trim()
        if (name.isEmpty()) return post(txt.msgEnterName)
        launchBusy {
            val limit = if (s.gameMode == GameMode.TENS && s.timeLimitInput == 0) TensRules.MIN_TIME_SEC else s.timeLimitInput
            val code = repo.createRoom(name, s.avatarInput, s.digitCount, limit, s.gameMode, s.tileCount, s.genderInput)
            store.name = name
            val session = Session(code, Role.HOST)
            store.saveSession(session)
            startObserving(session)
        }
    }

    fun joinRoom() {
        val s = _state.value
        val name = s.nameInput.trim()
        if (name.isEmpty()) return post(txt.msgEnterName)
        if (s.codeInput.length != RoomCodes.LENGTH) return post(txt.msgEnterCode)
        launchBusy {
            repo.joinRoom(s.codeInput, name, s.avatarInput, s.genderInput, store.deviceId)
            store.name = name
            val session = Session(s.codeInput, Role.GUEST)
            store.saveSession(session)
            startObserving(session)
        }
    }

    // --------------------------------------------------------------- numpad

    fun onDigit(c: Char) {
        _state.update { st ->
            val max = st.room?.digits ?: return@update st
            if (st.input.length < max) st.copy(input = st.input + c) else st
        }
    }

    /** 🎲 Fills the boxes with random digits (repeats allowed). */
    fun onRandomNumber() {
        _state.update { st ->
            val n = st.room?.digits ?: return@update st
            st.copy(input = (1..n).map { kotlin.random.Random.nextInt(10) }.joinToString(""))
        }
        feedback.play(Cue.PREVIEW)
    }

    fun onBackspace() = _state.update { it.copy(input = it.input.dropLast(1)) }

    // ---------------------------------------------------------------- game

    fun submitSecret() {
        val s = _state.value
        val room = s.room ?: return
        val role = s.session?.role ?: return
        if (room.phase != Phase.SETUP || room.secretOf(role) != null) return
        if (!GameRules.isValidNumber(s.input, room.digits)) return

        launchBusy {
            repo.submitSecret(
                code = room.code,
                role = role,
                secret = s.input,
                partnerHasSecret = room.secretOf(role.other) != null,
                starter = room.starter,
            )
            _state.update { it.copy(input = "") }
        }
    }

    fun submitGuess() {
        val s = _state.value
        val room = s.room ?: return
        val role = s.session?.role ?: return
        if (room.phase != Phase.PLAYING || room.turn != role) return
        if (!GameRules.isValidNumber(s.input, room.digits)) return

        launchBusy {
            repo.submitGuess(room, role, s.input)
            _state.update { it.copy(input = "") }
        }
    }

    /** Tile game: take tile [index] (only on your turn). */
    fun pickTile(index: Int) {
        val s = _state.value
        val room = s.room ?: return
        val role = s.session?.role ?: return
        if (room.mode != GameMode.TILES || room.phase != Phase.PLAYING || room.turn != role) return
        if (room.picks.containsKey(index)) return
        launchBusy { repo.pickTile(room, role, index) }
    }

    /** Number Match: tap a number; tapping a second one that pairs with it removes both. */
    fun onMatchTap(index: Int) {
        val s = _state.value
        val room = s.room ?: return
        val role = s.session?.role ?: return
        if (room.mode != GameMode.MATCH || room.phase != Phase.PLAYING || room.turn != role || s.busy) return
        if (room.board.getOrNull(index).let { it == null || it == MatchRules.EMPTY }) {
            _state.update { it.copy(selectedCell = null) }
            return
        }
        val sel = s.selectedCell
        when {
            sel == null -> _state.update { it.copy(selectedCell = index) }
            sel == index -> _state.update { it.copy(selectedCell = null) }
            MatchRules.canMatch(room.board, sel, index) -> {
                _state.update { it.copy(selectedCell = null) }
                launchBusy { repo.matchRemove(room, role, sel, index) }
            }
            else -> _state.update { it.copy(selectedCell = index) }
        }
    }

    /** Tens: shows a rectangle that adds up to 10. Each player has [TensRules.HINTS] per game. */
    fun onTensHint() {
        val s = _state.value
        val room = s.room ?: return
        val role = s.session?.role ?: return
        if (room.mode != GameMode.TENS || room.phase != Phase.PLAYING || room.turn != role || s.busy) return
        if (room.hintsOf(role) <= 0) return post(txt.tensNoHints)
        val rect = TensRules.findMove(room.board) ?: return
        _state.update { it.copy(hintRect = rect, hintBoard = room.board) }
        launchBusy { repo.tensUseHint(room, role) }
    }

    /** Tens: the player released a dragged rectangle. */
    fun onTensPlay(rect: TensRules.Rect) {
        val s = _state.value
        val room = s.room ?: return
        val role = s.session?.role ?: return
        if (room.mode != GameMode.TENS || room.phase != Phase.PLAYING || room.turn != role || s.busy) return
        if (!TensRules.isValid(room.board, rect)) return
        launchBusy { repo.tensPlay(room, role, rect) }
    }

    /** Number Match "+" button. */
    fun onMatchAdd() {
        val s = _state.value
        val room = s.room ?: return
        val role = s.session?.role ?: return
        if (room.mode != GameMode.MATCH || room.phase != Phase.PLAYING || room.turn != role || s.busy) return
        _state.update { it.copy(selectedCell = null) }
        launchBusy { repo.matchAdd(room, role) }
    }

    fun playAgain() {
        val room = _state.value.room ?: return
        if (room.phase != Phase.FINISHED) return
        launchBusy {
            when (room.mode) {
                GameMode.TILES -> repo.rematchTiles(room.code, room.starter.other, room.tileCount)
                GameMode.MATCH -> repo.rematchMatch(room.code, room.starter.other)
                GameMode.TENS -> repo.rematchTens(room.code, room.starter.other)
                else -> repo.rematch(room.code, room.starter.other)
            }
            _state.update { it.copy(input = "") }
        }
    }

    fun leaveRoom() {
        val s = _state.value
        val session = s.session ?: return
        val room = s.room
        closeSession(null)

        viewModelScope.launch {
            try {
                withTimeout(8_000) {
                    val lastOneOut = room == null ||
                        room.partnerLeft(session.role) ||
                        (session.role == Role.HOST && room.phase == Phase.WAITING)
                    if (lastOneOut) repo.deleteRoom(session.code)
                    else repo.markLeft(session.code, session.role)
                }
            } catch (e: CancellationException) {
                // timed out or cancelled: nothing more to do
            } catch (e: Exception) {
                // best effort only
            }
        }
    }

    // -------------------------------------------------------------- internals

    private fun startObserving(session: Session) {
        KeepAliveService.start(getApplication<Application>(), txt.appTitle, txt.keepAliveText(session.code))
        observeJob?.cancel()
        chatInitialized = false
        seenChatId = null
        _state.update {
            it.copy(
                session = session, room = null, input = "",
                chatOpen = false, emojiBarOpen = false, unread = 0, reaction = null,
                partnerOffline = false,
            )
        }

        observeJob = viewModelScope.launch {
            // Let the partner see when this phone is online/offline.
            launch { runCatching { repo.trackPresence(session.code, session.role).collect { } } }
            launch {
                while (true) {
                    runCatching { repo.heartbeat(session.code, session.role) }
                    delay(8_000)
                }
            }
            launch {
                while (true) {
                    delay(2_000)
                    val st = _state.value
                    val offline = st.connected && st.room?.partnerOffline(session.role, repo.serverNow()) == true
                    if (offline != st.partnerOffline) _state.update { it.copy(partnerOffline = offline) }
                }
            }
            try {
                repo.observeRoom(session.code).collect { room ->
                    if (room == null) {
                        closeSession(txt.msgRoomGone)
                    } else {
                        val previous = _state.value.room
                        _state.update { it.copy(room = room) }
                        announceSkippedTurn(previous, room, session)
                        checkGuestVersion(room, session)
                        playRoomCues(previous, room, session.role)
                        notifyRoomChanges(previous, room, session.role)
                        handleChat(room, session)
                        maybeStartGame(room, session)
                        scheduleTurnTimeout(room, session)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                closeSession(txt.msgLostAccess(e.message ?: "?"))
            }
        }
    }

    /** If both players saved a number but the status is still "setup", the host starts the game. */
    private fun maybeStartGame(room: Room, session: Session) {
        if (session.role != Role.HOST || startingGame) return
        if (room.phase != Phase.SETUP || room.hostSecret == null || room.guestSecret == null) return
        startingGame = true
        viewModelScope.launch {
            try {
                repo.startPlaying(room.code, room.starter)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // the next room update will try again
            } finally {
                startingGame = false
            }
        }
    }

    /** The turn changed without a new guess = somebody ran out of time. Tell both players. */
    private fun announceSkippedTurn(previous: Room?, room: Room, session: Session) {
        if (previous == null) return
        if (previous.phase != Phase.PLAYING || room.phase != Phase.PLAYING) return
        if (previous.turn == room.turn || previous.moveCount != room.moveCount) return
        post(
            if (room.turn == session.role) txt.msgPartnerRanOut(room.nameOf(session.role.other))
            else txt.msgYourSkipped
        )
    }

    /** Host only: a guest whose app version differs (e.g. an old app) is sent out of the room. */
    private fun checkGuestVersion(room: Room, session: Session) {
        if (session.role != Role.HOST || rejectingGuest) return
        if (room.guestName == null || room.phase == Phase.WAITING) return
        if (room.guestVersion == BuildConfig.VERSION_CODE) return
        rejectingGuest = true
        post(txt.msgGuestOutdated(room.guestName))
        viewModelScope.launch {
            try {
                repo.rejectGuest(room.code)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // the next room update will try again
            } finally {
                rejectingGuest = false
            }
        }
    }

    /** While the app is in the background, tells the player about things that need them. */
    private fun notifyRoomChanges(previous: Room?, room: Room, me: Role) {
        if (previous == null || inForeground) return
        val t = txt
        val partner = room.nameOf(me.other)
        val body: String? = when {
            previous.phase == Phase.WAITING && room.phase == Phase.SETUP -> t.notifJoined(partner)
            previous.phase == Phase.WAITING && room.phase == Phase.PLAYING ->
                if (room.turn == me) t.notifYourTurn(partner) else t.notifJoined(partner)
            previous.phase == Phase.SETUP && room.phase == Phase.PLAYING ->
                if (room.turn == me) t.notifYourTurn(partner) else t.notifStart
            previous.phase == Phase.PLAYING && room.phase == Phase.FINISHED ->
                when (room.winner) {
                    me -> t.notifWin
                    null -> t.tilesDraw
                    else -> t.notifLose
                }
            previous.phase == Phase.PLAYING && room.phase == Phase.PLAYING -> {
                val myTurnNow = room.turn == me &&
                    (previous.turn != room.turn || room.moveCount != previous.moveCount)
                if (myTurnNow) t.notifYourTurn(partner) else null
            }
            else -> null
        }
        if (body != null) notifier.show(Notifier.ID_GAME, txt.appTitle, body)
    }

    /** Plays a sound/vibration for what just changed in the room. */
    private fun playRoomCues(previous: Room?, room: Room, me: Role) {
        if (previous == null) return
        when {
            previous.phase == Phase.WAITING && (room.phase == Phase.SETUP || room.phase == Phase.PLAYING) ->
                feedback.play(Cue.JOINED)

            previous.phase == Phase.SETUP && room.phase == Phase.PLAYING ->
                feedback.play(if (room.turn == me) Cue.YOUR_TURN else Cue.START)

            previous.phase == Phase.PLAYING && room.phase == Phase.FINISHED ->
                feedback.play(
                    when (room.winner) {
                        me -> Cue.WIN
                        null -> Cue.START // draw
                        else -> Cue.LOSE
                    }
                )

            previous.phase == Phase.PLAYING && room.phase == Phase.PLAYING -> {
                val fresh = room.guesses.drop(previous.guesses.size)
                val freshPicks = room.picks.keys.filter { it !in previous.picks }
                val mine = fresh.lastOrNull { it.by == me }
                val myPick = freshPicks.firstOrNull { room.picks[it] == me }
                val matchMoved = room.moves != previous.moves
                val moved = fresh.isNotEmpty() || freshPicks.isNotEmpty() || matchMoved
                when {
                    matchMoved && room.lastBy == me -> feedback.guessMine(1, 2)
                    mine != null -> feedback.guessMine(mine.correct, room.digits)
                    myPick != null -> feedback.guessMine(room.tiles[myPick] - '0', 9)
                    moved && room.turn == me -> feedback.play(Cue.YOUR_TURN)
                    !moved && previous.turn != room.turn ->
                        feedback.play(if (room.turn == me) Cue.YOUR_TURN else Cue.TIMEOUT)
                }
            }
        }
    }

    /**
     * Sets up one timer per turn. The player whose turn it is skips it at the deadline;
     * the other phone waits 3 more seconds as a backup in case that phone is offline.
     */
    private fun scheduleTurnTimeout(room: Room, session: Session) {
        val turn = room.turn
        val active = room.phase == Phase.PLAYING &&
            room.timeLimitSec > 0 && turn != null && room.turnStartedAt > 0
        val key = if (active) Triple(room.code, turn, room.turnStartedAt) else null
        if (key == timerKey) return
        timerKey = key
        timerJob?.cancel()
        if (key == null || turn == null) return

        timerJob = viewModelScope.launch {
            val grace = if (turn == session.role) 0L else 3_000L
            val wait = room.turnStartedAt + room.timeLimitSec * 1000L + grace - repo.serverNow()
            if (wait > 0) delay(wait)

            val current = _state.value.room ?: return@launch
            if (current.phase != Phase.PLAYING ||
                current.turn != turn ||
                current.turnStartedAt != room.turnStartedAt
            ) return@launch

            try {
                repo.skipTurn(room.code, turn, room.turnStartedAt)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // best effort; the other phone will try as well
            }
        }
    }

    private fun closeSession(message: String?) {
        KeepAliveService.stop(getApplication<Application>())
        notifier.cancelAll()
        recorder.cancel()
        player.stop()
        voiceCache.clear()
        observeJob?.cancel()
        observeJob = null
        timerJob?.cancel()
        timerJob = null
        timerKey = null
        store.clearSession()
        _state.update {
            it.copy(
                session = null, room = null, input = "", codeInput = "", fromInvite = false,
                partnerOffline = false, recording = false, playingId = null,
                chatOpen = false, emojiBarOpen = false, unread = 0, reaction = null,
                message = message ?: it.message,
            )
        }
    }

    private fun post(message: String) = _state.update { it.copy(message = message) }

    private fun launchBusy(block: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true) }
        viewModelScope.launch {
            try {
                withTimeout(15_000) { block() }
            } catch (e: GameError) {
                post(e.localized(txt))
            } catch (e: TimeoutCancellationException) {
                post(txt.msgNoResponse)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                post(e.message ?: txt.msgSomethingWrong)
            } finally {
                _state.update { it.copy(busy = false) }
            }
        }
    }
}

/** Turns a game error into text in the player's language. */
private fun GameError.localized(s: Strings): String = when (kind) {
    GameError.Kind.CREATE_FAILED -> s.errCreateFailed
    GameError.Kind.ROOM_NOT_FOUND -> s.errRoomNotFound(detail.orEmpty())
    GameError.Kind.ROOM_FULL_OR_STARTED -> s.errRoomFullOrStarted
    GameError.Kind.ROOM_FULL -> s.errRoomFull
    GameError.Kind.PARTNER_NO_NUMBER -> s.errPartnerNoNumber
    GameError.Kind.SEND_FAILED -> s.msgSendFailed
    GameError.Kind.UPDATE_REQUIRED -> s.errUpdateRequired
    GameError.Kind.PARTNER_OUTDATED -> s.errPartnerOutdated
}
