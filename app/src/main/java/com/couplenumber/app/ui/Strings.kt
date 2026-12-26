package com.couplenumber.app.ui

import androidx.compose.runtime.staticCompositionLocalOf

/** Languages the app can show. [label] is always written in its own language. */
enum class Lang(val code: String, val label: String) {
    EN("en", "English"),
    MY("my", "မြန်မာ");

    companion object {
        fun fromCode(code: String?): Lang = entries.firstOrNull { it.code == code } ?: EN
    }
}

/** Every piece of text the player can see. One implementation per language. */
interface Strings {
    // ---- Home
    val appTitle: String
    val tagline: String
    val profileTitle: String
    val nameLabel: String
    val tapPictureHint: String
    val createRoomTitle: String
    fun digitsQuestion(min: Int, max: Int): String
    val timePerTurn: String
    val noLimit: String
    fun secondsShort(n: Int): String
    val timeoutHint: String
    val createRoomButton: String
    val joinRoomTitle: String
    val inviteReceived: String
    val roomCodeLabel: String
    val joinButton: String
    val connecting: String
    val connectingRoom: String
    val cancel: String
    val settingsTitle: String
    val soundLabel: String
    val vibrationLabel: String
    val soundHint: String
    val randomNumber: String
    val partnerOffline: String

    // ---- Lobby / invite
    val roomReady: String
    val roomCodeCaps: String
    fun digitNumbers(n: Int): String
    val sendInviteLink: String
    val copyRoomCode: String
    val codeCopied: String
    val waitingPartnerJoin: String
    fun joiningRoom(host: String): String
    fun shareText(host: String, code: String, link: String): String
    val shareChooserTitle: String

    // ---- Setup
    val chooseSecret: String
    fun pickDigits(n: Int, example: String, partner: String): String
    val setButton: String
    val numberLocked: String
    val hide: String
    val show: String
    val showMyNumber: String
    fun waitingPartnerNumber(partner: String): String

    // ---- Game
    val myNumber: String
    val guessButton: String
    val yourTurn: String
    fun partnerTurn(name: String): String
    val noGuessesYet: String
    val youShort: String
    fun correctCount(n: Int): String
    val youLabel: String
    val partnerLabel: String

    // ---- Result
    val nobody: String
    val youWin: String
    fun partnerWins(name: String): String
    fun crackedIn(tries: Int): String
    fun scoreLine(mine: Int, theirs: Int, partner: String): String
    fun numberOf(name: String, isYou: Boolean): String
    fun partnerLeftNotice(name: String): String
    val playAgain: String
    val leaveRoom: String

    // ---- Room chrome
    val offlineBanner: String
    fun roomTitle(code: String, digits: Int, timeSec: Int): String
    val leave: String
    val leaveDialogTitle: String
    val leaveDialogText: String
    val stay: String
    fun partnerLeftTitle(name: String): String
    val partnerLeftText: String
    val backToStart: String

    // ---- Chat
    fun chatWith(name: String): String
    val close: String
    val sayHi: String
    val messageHint: String
    val holdToTalk: String
    val modeTens: String
    val tensRule: String
    fun roomTitleTens(code: String, timeSec: Int): String
    val tensHint: String
    fun tensHintButton(left: Int): String
    val tensNoHints: String
    val genderTitle: String
    val genderMale: String
    val genderFemale: String
    val genderOther: String
    val doneButton: String
    val languageLabel: String
    val modeMatch: String
    val matchRule: String
    fun roomTitleMatch(code: String, timeSec: Int): String
    val matchNoMoves: String
    fun matchAdd(left: Int): String
    fun msgGuestOutdated(name: String): String
    val errUpdateRequired: String
    val errPartnerOutdated: String
    val modeTitle: String
    val modeGuess: String
    val modeTiles: String
    val tileCountQuestion: String
    val tilesRule: String
    fun roomTitleTiles(code: String, tiles: Int, timeSec: Int): String
    fun tilesScoreLine(mine: Int, partner: String, theirs: Int): String
    val tilesDraw: String
    val tilesPick: String
    fun notifYourTurn(partner: String): String
    fun notifJoined(partner: String): String
    val notifStart: String
    fun keepAliveText(code: String): String
    val notifWin: String
    val notifLose: String
    fun notifMessage(partner: String): String
    fun notifVoice(partner: String): String
    val recordingNow: String
    val micDenied: String
    val voiceTooShort: String
    val voiceFailed: String
    val send: String

    // ---- Avatar picker
    val choosePicture: String
    val done: String

    // ---- Messages / errors
    val msgLeaveFirst: String
    val msgEnterName: String
    val msgEnterCode: String
    val msgRoomGone: String
    fun msgLostAccess(detail: String): String
    fun msgPartnerRanOut(name: String): String
    val msgYourSkipped: String
    val msgNoResponse: String
    val msgSomethingWrong: String
    val msgSendFailed: String
    val errCreateFailed: String
    fun errRoomNotFound(code: String): String
    val errRoomFullOrStarted: String
    val errRoomFull: String
    val errPartnerNoNumber: String

    // ---- Setup-needed screen
    val firebaseTitle: String
    val firebaseBody: String

    companion object {
        fun of(lang: Lang): Strings = if (lang == Lang.MY) BurmeseStrings else EnglishStrings
    }
}

val LocalStrings = staticCompositionLocalOf<Strings> { EnglishStrings }

// =====================================================================  ENGLISH

object EnglishStrings : Strings {
    override val appTitle = "Couple Number"
    override val tagline = "Guess your partner's secret number, wherever you are."
    override val profileTitle = "Your profile"
    override val nameLabel = "Name"
    override val tapPictureHint = "Tap the picture to change it."
    override val createRoomTitle = "Create a room"
    override fun digitsQuestion(min: Int, max: Int) = "How many digits will you play with? ($min–$max)"
    override val timePerTurn = "Time per turn"
    override val noLimit = "No limit"
    override fun secondsShort(n: Int) = "${n}s"
    override val timeoutHint = "If time runs out, the turn is skipped."
    override val createRoomButton = "Create room & invite partner"
    override val joinRoomTitle = "Join a room"
    override val inviteReceived = "Invite link received! Enter your name above and tap Join."
    override val roomCodeLabel = "Room code (or paste invite link)"
    override val joinButton = "Join"
    override val connecting = "Connecting…"
    override val connectingRoom = "Connecting to the room…"
    override val cancel = "Cancel"
    override val settingsTitle = "Settings"
    override val randomNumber = "Random number"
    override val partnerOffline = "Offline - reconnecting…"
    override val soundLabel = "Sound"
    override val vibrationLabel = "Vibration"
    override val soundHint = "Sounds are muted when the phone is on silent or vibrate."

    override val roomReady = "Room ready!"
    override val roomCodeCaps = "ROOM CODE"
    override fun digitNumbers(n: Int) = "$n-digit numbers"
    override val sendInviteLink = "Send invite link"
    override val copyRoomCode = "Copy room code"
    override val codeCopied = "Code copied ✓"
    override val waitingPartnerJoin = "Waiting for your partner to join…"
    override fun joiningRoom(host: String) = "Joining $host's room…"
    override fun shareText(host: String, code: String, link: String) =
        "💕 $host invited you to play Couple Number!\n" +
            "Room code: $code\n" +
            "Open this link to join: $link\n" +
            "(If the link doesn't open, open the app and type the room code.)"
    override val shareChooserTitle = "Invite your partner"

    override val chooseSecret = "Choose your secret number"
    override fun pickDigits(n: Int, example: String, partner: String) =
        "Pick $n digits (0–9). Digits can repeat, e.g. $example. $partner will try to guess it."
    override val setButton = "Set"
    override val numberLocked = "Your number is locked in 🔒"
    override val hide = "Hide"
    override val show = "Show"
    override val showMyNumber = "Show my number"
    override fun waitingPartnerNumber(partner: String) = "Waiting for $partner to choose their number…"

    override val myNumber = "My number"
    override val guessButton = "Guess"
    override val yourTurn = "Your turn!"
    override fun partnerTurn(name: String) = "$name's turn"
    override val noGuessesYet = "No guesses yet."
    override val youShort = "You"
    override fun correctCount(n: Int) = "$n correct"
    override val youLabel = "You"
    override val partnerLabel = "Partner"

    override val nobody = "Nobody"
    override val youWin = "🎉 You win!"
    override fun partnerWins(name: String) = "$name wins! 💘"
    override fun crackedIn(tries: Int) =
        "Cracked the number in $tries ${if (tries == 1) "guess" else "guesses"}"
    override fun scoreLine(mine: Int, theirs: Int, partner: String) = "Score:  You $mine – $theirs $partner"
    override fun numberOf(name: String, isYou: Boolean) =
        if (isYou) "$name (you)'s number" else "$name's number"
    override fun partnerLeftNotice(name: String) = "$name has left the room."
    override val playAgain = "Play again"
    override val leaveRoom = "Leave room"

    override val offlineBanner = "You're offline – reconnecting…"
    override fun roomTitle(code: String, digits: Int, timeSec: Int) =
        "Room $code · $digits digits" + if (timeSec > 0) " · ${secondsShort(timeSec)}" else ""
    override val leave = "Leave"
    override val leaveDialogTitle = "Leave this room?"
    override val leaveDialogText = "The current game will end for you."
    override val stay = "Stay"
    override fun partnerLeftTitle(name: String) = "$name left the room"
    override val partnerLeftText =
        "The game can't continue. Go back to the start screen to create or join a new room."
    override val backToStart = "Back to start"

    override fun chatWith(name: String) = "Chat with $name"
    override val close = "Close"
    override val sayHi = "Say hi! 💕"
    override val messageHint = "Message"
    override val holdToTalk = "🎤 Hold to talk"
    override val modeTens = "Tens"
    override val tensRule = "Take turns dragging a box over the board. If the numbers inside add up to exactly 10, they are cleared. You score the seconds left on your timer (clear it with 25 s left = 25 points), so be quick! Each player has 10 hints. The game ends when no box adds up to 10 any more. Tens always uses a turn timer (at least 30 s)."
    override fun roomTitleTens(code: String, timeSec: Int) =
        "Room $code · Tens" + if (timeSec > 0) " · ${secondsShort(timeSec)}" else ""
    override val tensHint = "Drag over numbers that add up to 10"
    override fun tensHintButton(left: Int) = "💡 Hint ($left)"
    override val tensNoHints = "No hints left"
    override val genderTitle = "Gender"
    override val genderMale = "Male"
    override val genderFemale = "Female"
    override val genderOther = "Other"
    override val doneButton = "Done"
    override val languageLabel = "Language"
    override val modeMatch = "Number Match"
    override val matchRule = "Take turns removing pairs of numbers that are equal or add up to 10 (next to each other, same column, diagonal, or with only empty cells between). Each pair scores the two numbers added together (9+9 = 18), and emptying a whole row gives +20. Clear the board - the higher score wins!"
    override fun roomTitleMatch(code: String, timeSec: Int) =
        "Room $code · Number Match" + if (timeSec > 0) " · ${secondsShort(timeSec)}" else ""
    override val matchNoMoves = "No moves left! Tap + to add more numbers."
    override fun matchAdd(left: Int) = "+  Add numbers ($left left)"
    override fun msgGuestOutdated(name: String) =
        "$name's app is an older version, so they were removed. Ask them to update, then join again with the same code."
    override val errUpdateRequired = "Your app is out of date. Please update to the newest version, then join again."
    override val errPartnerOutdated = "The room creator's app is an older version. Ask them to update the app, then try again."
    override val modeTitle = "Game mode"
    override val modeGuess = "Guess Numbers"
    override val modeTiles = "Lucky Tiles"
    override val tileCountQuestion = "How many tiles?"
    override val tilesRule = "Take turns picking hidden tiles (0-9). The number on each tile you pick is added to your score. When all tiles are gone, the highest total wins!"
    override fun roomTitleTiles(code: String, tiles: Int, timeSec: Int) =
        "Room $code · $tiles tiles" + if (timeSec > 0) " · ${secondsShort(timeSec)}" else ""
    override fun tilesScoreLine(mine: Int, partner: String, theirs: Int) = "You $mine  ·  $partner $theirs"
    override val tilesDraw = "It's a draw! 🤝"
    override val tilesPick = "Tap a tile to pick it"
    override fun notifYourTurn(partner: String) = "$partner played. It's your turn! 💕"
    override fun notifJoined(partner: String) = "$partner joined the room."
    override val notifStart = "The game has started!"
    override fun keepAliveText(code: String) = "Room $code is connected · alerts are on"
    override val notifWin = "You won! 🎉"
    override val notifLose = "Game over - your partner won."
    override fun notifMessage(partner: String) = "$partner sent you a message."
    override fun notifVoice(partner: String) = "$partner sent you a voice message. 🎤"
    override val recordingNow = "🔴 Recording… release to send"
    override val micDenied = "Microphone permission is needed to send voice messages."
    override val voiceTooShort = "Too short - hold the button while you speak."
    override val voiceFailed = "Couldn't send or play the voice message."
    override val send = "Send"

    override val choosePicture = "Choose your picture"
    override val done = "Done"

    override val msgLeaveFirst = "Leave your current room first to join a new one."
    override val msgEnterName = "Please enter your name first."
    override val msgEnterCode = "Enter the 6-character room code."
    override val msgRoomGone = "This room no longer exists."
    override fun msgLostAccess(detail: String) = "Lost access to the room: $detail"
    override fun msgPartnerRanOut(name: String) = "$name ran out of time. Your turn!"
    override val msgYourSkipped = "Time's up! Your turn was skipped."
    override val msgNoResponse = "No response. Check your internet connection and try again."
    override val msgSomethingWrong = "Something went wrong."
    override val msgSendFailed = "Could not send the message."
    override val errCreateFailed = "Could not create a room. Please try again."
    override fun errRoomNotFound(code: String) = "Room $code was not found. Check the code."
    override val errRoomFullOrStarted = "That room is already full or has started."
    override val errRoomFull = "That room is already full."
    override val errPartnerNoNumber = "Your partner hasn't chosen a number yet."

    override val firebaseTitle = "Firebase is not set up yet"
    override val firebaseBody =
        "Online play needs your own free Firebase project.\n\n" +
            "1. Create a Firebase project and add an Android app with the package name com.yawstar.couplenumber.\n" +
            "2. Download google-services.json and put it in the project's app/ folder.\n" +
            "3. Create a Realtime Database and paste the rules from database.rules.json.\n" +
            "4. Rebuild and run the app again.\n\n" +
            "See README.md for the full steps."
}

// =====================================================================  မြန်မာ

object BurmeseStrings : Strings {
    override val appTitle = "Couple Number"
    override val tagline = "ဘယ်နေရာမှာပဲရှိရှိ ချစ်သူရဲ့ လျှို့ဝှက်နံပါတ်ကို မှန်းကြည့်ပါ။"
    override val profileTitle = "ကိုယ်ရေးအချက်အလက်"
    override val nameLabel = "နာမည်"
    override val tapPictureHint = "ပုံကို နှိပ်ပြီး ပြောင်းနိုင်ပါတယ်။"
    override val createRoomTitle = "အခန်း ဖန်တီးမယ်"
    override fun digitsQuestion(min: Int, max: Int) = "နံပါတ် ဘယ်နှလုံးနဲ့ ကစားမလဲ? ($min–$max)"
    override val timePerTurn = "တစ်လှည့်စီအတွက် အချိန်"
    override val noLimit = "အချိန်မကန့်သတ်"
    override fun secondsShort(n: Int) = "$n စက္ကန့်"
    override val timeoutHint = "အချိန်ကုန်သွားရင် အလှည့်ကို ကျော်သွားပါမယ်။"
    override val createRoomButton = "အခန်းဖန်တီးပြီး ချစ်သူကို ဖိတ်မယ်"
    override val joinRoomTitle = "အခန်းထဲ ဝင်မယ်"
    override val inviteReceived = "ဖိတ်လင့်ခ် ရပါပြီ! အပေါ်မှာ နာမည်ထည့်ပြီး \"ဝင်မယ်\" ကို နှိပ်ပါ။"
    override val roomCodeLabel = "အခန်းကုဒ် (သို့) ဖိတ်လင့်ခ် paste လုပ်ပါ"
    override val joinButton = "ဝင်မယ်"
    override val connecting = "ချိတ်ဆက်နေပါတယ်…"
    override val connectingRoom = "အခန်းနဲ့ ချိတ်ဆက်နေပါတယ်…"
    override val cancel = "မလုပ်တော့ပါ"
    override val settingsTitle = "ဆက်တင်"
    override val randomNumber = "ကျပန်းနံပါတ်"
    override val partnerOffline = "လိုင်းပြတ်နေသည်…"
    override val soundLabel = "အသံ"
    override val vibrationLabel = "တုန်ခါမှု"
    override val soundHint = "ဖုန်းကို silent (သို့) တုန်ခါမုဒ်ထားရင် အသံမမြည်ပါဘူး။"

    override val roomReady = "အခန်း အဆင်သင့်ပါပြီ!"
    override val roomCodeCaps = "အခန်းကုဒ်"
    override fun digitNumbers(n: Int) = "$n လုံးပါ နံပါတ်"
    override val sendInviteLink = "ဖိတ်လင့်ခ် ပို့မယ်"
    override val copyRoomCode = "ကုဒ် ကူးယူမယ်"
    override val codeCopied = "ကူးယူပြီးပါပြီ ✓"
    override val waitingPartnerJoin = "ချစ်သူ ဝင်လာဖို့ စောင့်နေပါတယ်…"
    override fun joiningRoom(host: String) = "$host ရဲ့ အခန်းထဲ ဝင်နေပါတယ်…"
    override fun shareText(host: String, code: String, link: String) =
        "💕 $host က Couple Number ကစားဖို့ ခေါ်နေပါတယ်!\n" +
            "အခန်းကုဒ်: $code\n" +
            "ဒီလင့်ခ်ကို နှိပ်ပြီး ဝင်ပါ: $link\n" +
            "(လင့်ခ်မပွင့်ရင် app ကိုဖွင့်ပြီး အခန်းကုဒ်ကို ရိုက်ထည့်ပါ။)"
    override val shareChooserTitle = "ချစ်သူကို ဖိတ်ပါ"

    override val chooseSecret = "ကိုယ့်လျှို့ဝှက်နံပါတ်ကို ရွေးပါ"
    override fun pickDigits(n: Int, example: String, partner: String) =
        "$n လုံး (0–9) ရွေးပါ။ ထပ်လို့ရပါတယ် (ဥပမာ $example)။ $partner က မှန်းရပါမယ်။"
    override val setButton = "သတ်မှတ်"
    override val numberLocked = "နံပါတ် သတ်မှတ်ပြီးပါပြီ 🔒"
    override val hide = "ဖျောက်"
    override val show = "ပြ"
    override val showMyNumber = "ကိုယ့်နံပါတ် ကြည့်မယ်"
    override fun waitingPartnerNumber(partner: String) = "$partner က နံပါတ်သတ်မှတ်ဖို့ စောင့်နေပါတယ်…"

    override val myNumber = "ကိုယ့်နံပါတ်"
    override val guessButton = "မှန်း"
    override val yourTurn = "ကိုယ့်အလှည့်!"
    override fun partnerTurn(name: String) = "$name ရဲ့ အလှည့်"
    override val noGuessesYet = "မှန်းထားတာ မရှိသေးပါဘူး။"
    override val youShort = "ကိုယ်"
    override fun correctCount(n: Int) = "$n ခု မှန်တယ်"
    override val youLabel = "ကိုယ်"
    override val partnerLabel = "ချစ်သူ"

    override val nobody = "ဘယ်သူမှ"
    override val youWin = "🎉 နိုင်ပါပြီ!"
    override fun partnerWins(name: String) = "$name နိုင်ပါတယ်! 💘"
    override fun crackedIn(tries: Int) = "$tries ကြိမ်မှန်းပြီး မှန်သွားပါတယ်"
    override fun scoreLine(mine: Int, theirs: Int, partner: String) = "ရမှတ်:  ကိုယ် $mine – $theirs $partner"
    override fun numberOf(name: String, isYou: Boolean) =
        if (isYou) "$name (ကိုယ်) ရဲ့ နံပါတ်" else "$name ရဲ့ နံပါတ်"
    override fun partnerLeftNotice(name: String) = "$name က အခန်းကနေ ထွက်သွားပါပြီ။"
    override val playAgain = "ထပ်ကစားမယ်"
    override val leaveRoom = "အခန်းက ထွက်မယ်"

    override val offlineBanner = "အင်တာနက်ပြတ်နေပါတယ် – ပြန်ချိတ်နေပါတယ်…"
    override fun roomTitle(code: String, digits: Int, timeSec: Int) =
        "အခန်း $code · $digits လုံး" + if (timeSec > 0) " · ${secondsShort(timeSec)}" else ""
    override val leave = "ထွက်မယ်"
    override val leaveDialogTitle = "ဒီအခန်းက ထွက်မလား?"
    override val leaveDialogText = "လက်ရှိကစားနေတဲ့ ဂိမ်း ပြီးဆုံးသွားပါမယ်။"
    override val stay = "ဆက်နေမယ်"
    override fun partnerLeftTitle(name: String) = "$name က အခန်းကနေ ထွက်သွားပါပြီ"
    override val partnerLeftText =
        "ဂိမ်းဆက်မကစားနိုင်တော့ပါဘူး။ အစပြန်သွားပြီး အခန်းအသစ် ဖန်တီးပါ (သို့) ဝင်ပါ။"
    override val backToStart = "အစသို့ ပြန်သွားမယ်"

    override fun chatWith(name: String) = "$name နဲ့ စကားပြောမယ်"
    override val close = "ပိတ်မယ်"
    override val sayHi = "နှုတ်ဆက်လိုက်ပါ! 💕"
    override val messageHint = "စာရိုက်ပါ"
    override val holdToTalk = "🎤 ဖိပြီး ပြောပါ"
    override val modeTens = "Tens"
    override val tensRule = "ဘုတ်ပေါ်မှာ ကွက်ထောင့်မှန်ကို ဆွဲပါ။ အထဲက ဂဏန်းတွေ ပေါင်းရင် ၁၀ ဖြစ်ရင် ဖယ်ပေးပါတယ်။ အချိန်ကျန်တဲ့ စက္ကန့်ရေအတိုင်း မှတ်ရပါတယ် (၂၅ စက္ကန့်ကျန်တုန်း ဖယ်ရင် ၂၅ မှတ်)၊ ဒါကြောင့် မြန်မြန်လုပ်ပါ။ တစ်ယောက်ကို Hint ၁၀ ခါ ရပါတယ်။ ၁၀ ဖြစ်တဲ့ ကွက်မကျန်တော့ရင် ဂိမ်းပြီးပါတယ်။ Tens မှာ အချိန်ကန့်သတ်ချက် အမြဲရှိပါတယ် (အနည်းဆုံး ၃၀ စက္ကန့်)။"
    override fun roomTitleTens(code: String, timeSec: Int) =
        "အခန်း $code · Tens" + if (timeSec > 0) " · ${secondsShort(timeSec)}" else ""
    override val tensHint = "ပေါင်းရင် ၁၀ ဖြစ်တဲ့ ဂဏန်းတွေပေါ် ဆွဲပါ"
    override fun tensHintButton(left: Int) = "💡 အကူ ($left)"
    override val tensNoHints = "အကူ မကျန်တော့ပါ"
    override val genderTitle = "ကျား/မ"
    override val genderMale = "ကျား"
    override val genderFemale = "မ"
    override val genderOther = "အခြား"
    override val doneButton = "ပြီးပြီ"
    override val languageLabel = "ဘာသာစကား"
    override val modeMatch = "Number Match"
    override val matchRule = "တူတဲ့ ဂဏန်း ဒါမှမဟုတ် ပေါင်းရင် ၁၀ ဖြစ်တဲ့ ဂဏန်းနှစ်လုံးကို တစ်လှည့်စီ ဖယ်ပါ (ဘေးချင်းကပ်၊ အပေါ်အောက်၊ ထောင့်ဖြတ်၊ ကြားထဲမှာ ကွက်လပ်ပဲရှိရင်လည်း ရ)။ တစ်တွဲရဲ့ မှတ်က ဂဏန်းနှစ်လုံး ပေါင်းလဒ် (9+9 = 18)၊ တန်းတစ်ခုလုံး ရှင်းနိုင်ရင် +၂၀ ရပါတယ်။ ဘုတ်ကို ရှင်းနိုင်တဲ့အထိ ကစားပြီး ရမှတ်များသူ နိုင်ပါတယ်!"
    override fun roomTitleMatch(code: String, timeSec: Int) =
        "အခန်း $code · Number Match" + if (timeSec > 0) " · ${secondsShort(timeSec)}" else ""
    override val matchNoMoves = "တွဲစရာ မကျန်တော့ပါ! + ကိုနှိပ်ပြီး ဂဏန်းတွေ ထပ်ဖြည့်ပါ။"
    override fun matchAdd(left: Int) = "+  ဂဏန်းထပ်ဖြည့် (ကျန် $left)"
    override fun msgGuestOutdated(name: String) =
        "$name ရဲ့ app က version အဟောင်းမို့ ပြန်ထုတ်လိုက်ပါတယ်။ Update လုပ်ခိုင်းပြီး ကုဒ်အတူတူနဲ့ ပြန်ဝင်ခိုင်းပါ။"
    override val errUpdateRequired = "သင့် app က version အဟောင်းဖြစ်နေပါတယ်။ နောက်ဆုံး version သို့ Update လုပ်ပြီးမှ ပြန်ဝင်ပါ။"
    override val errPartnerOutdated = "အခန်းဖွင့်ထားသူရဲ့ app က version အဟောင်းဖြစ်နေပါတယ်။ သူ့ကို Update လုပ်ခိုင်းပြီးမှ ပြန်ကြိုးစားပါ။"
    override val modeTitle = "ဂိမ်း မုဒ်"
    override val modeGuess = "Guess Numbers"
    override val modeTiles = "Lucky Tiles"
    override val tileCountQuestion = "အကွက် ဘယ်နှစ်ကွက်လဲ?"
    override val tilesRule = "အကွက်ဖုံးထားတာတွေကို တစ်လှည့်စီ ရွေးပါ (0-9)။ ရွေးတဲ့ အကွက်ပေါ်က နံပါတ်ကို ကိုယ့်ရမှတ်ထဲ ပေါင်းထည့်မယ်။ အကွက်ကုန်ရင် ပေါင်းလဒ် အများဆုံးသူ နိုင်ပါတယ်!"
    override fun roomTitleTiles(code: String, tiles: Int, timeSec: Int) =
        "အခန်း $code · $tiles ကွက်" + if (timeSec > 0) " · ${secondsShort(timeSec)}" else ""
    override fun tilesScoreLine(mine: Int, partner: String, theirs: Int) = "သင် $mine  ·  $partner $theirs"
    override val tilesDraw = "ရှုံးနိုင်မရှိ၊ ပွဲညီပါတယ်! 🤝"
    override val tilesPick = "အကွက်တစ်ခုကို နှိပ်ပြီး ရွေးပါ"
    override fun notifYourTurn(partner: String) = "$partner ကစားပြီးပြီ၊ သင့်အလှည့်ပါ! 💕"
    override fun notifJoined(partner: String) = "$partner room ထဲ ဝင်လာပါပြီ။"
    override val notifStart = "ဂိမ်း စပါပြီ!"
    override fun keepAliveText(code: String) = "အခန်း $code ချိတ်ဆက်ထားသည် · သတိပေးချက် ဖွင့်ထားသည်"
    override val notifWin = "နိုင်ပါပြီ! 🎉"
    override val notifLose = "ဂိမ်းပြီးပါပြီ၊ Partner နိုင်သွားတယ်။"
    override fun notifMessage(partner: String) = "$partner က စာပို့ထားတယ်။"
    override fun notifVoice(partner: String) = "$partner က အသံမက်ဆေ့ချ် ပို့ထားတယ်။ 🎤"
    override val recordingNow = "🔴 အသံသွင်းနေသည်… လွှတ်လိုက်ရင် ပို့မယ်"
    override val micDenied = "အသံပို့ဖို့ မိုက်ခရိုဖုန်း ခွင့်ပြုချက် လိုပါတယ်။"
    override val voiceTooShort = "တိုလွန်းတယ်၊ ပြောနေတုန်း ခလုတ်ကို ဖိထားပါ။"
    override val voiceFailed = "အသံမက်ဆေ့ချ် ပို့/ဖွင့်လို့ မရပါ။"
    override val send = "ပို့မယ်"

    override val choosePicture = "ပုံရွေးပါ"
    override val done = "ပြီးပြီ"

    override val msgLeaveFirst = "အခန်းအသစ်ထဲ ဝင်ဖို့ လက်ရှိအခန်းကနေ အရင်ထွက်ပါ။"
    override val msgEnterName = "နာမည်ကို အရင်ထည့်ပါ။"
    override val msgEnterCode = "အခန်းကုဒ် ၆ လုံး ထည့်ပါ။"
    override val msgRoomGone = "ဒီအခန်း မရှိတော့ပါဘူး။"
    override fun msgLostAccess(detail: String) = "အခန်းကို ဆက်ချိတ်လို့မရတော့ပါဘူး: $detail"
    override fun msgPartnerRanOut(name: String) = "$name အချိန်ကုန်သွားပါပြီ။ ကိုယ့်အလှည့်!"
    override val msgYourSkipped = "အချိန်ကုန်ပါပြီ! ကိုယ့်အလှည့် ကျော်သွားပါတယ်။"
    override val msgNoResponse = "တုံ့ပြန်မှုမရှိပါဘူး။ အင်တာနက်ကို စစ်ပြီး ထပ်ကြိုးစားပါ။"
    override val msgSomethingWrong = "တစ်ခုခု မှားသွားပါတယ်။"
    override val msgSendFailed = "စာမပို့နိုင်ပါဘူး။"
    override val errCreateFailed = "အခန်း မဖန်တီးနိုင်ပါဘူး။ ထပ်ကြိုးစားပါ။"
    override fun errRoomNotFound(code: String) = "အခန်း $code ကို မတွေ့ပါဘူး။ ကုဒ်ကို စစ်ပါ။"
    override val errRoomFullOrStarted = "ဒီအခန်း ပြည့်သွားပြီ (သို့) ဂိမ်းစပြီးသွားပါပြီ။"
    override val errRoomFull = "ဒီအခန်း ပြည့်သွားပါပြီ။"
    override val errPartnerNoNumber = "ချစ်သူက နံပါတ် မသတ်မှတ်ရသေးပါဘူး။"

    override val firebaseTitle = "Firebase မသတ်မှတ်ရသေးပါဘူး"
    override val firebaseBody =
        "အွန်လိုင်းကစားဖို့ ကိုယ်ပိုင် Firebase project (အခမဲ့) လိုပါတယ်။\n\n" +
            "1. Firebase project ဖန်တီးပြီး package name com.yawstar.couplenumber နဲ့ Android app ထည့်ပါ။\n" +
            "2. google-services.json ကို download လုပ်ပြီး project ရဲ့ app/ folder ထဲ ထည့်ပါ။\n" +
            "3. Realtime Database ဖန်တီးပြီး database.rules.json ထဲက rules ကို paste လုပ်ပါ။\n" +
            "4. App ကို ပြန် build လုပ်ပြီး run ပါ။\n\n" +
            "အသေးစိတ်ကို README.md မှာ ကြည့်ပါ။"
}
