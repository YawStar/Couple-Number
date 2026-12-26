# 💕 Couple Number

LDR (Long Distance Relationship) ချစ်သူနှစ်ယောက် အဝေးကနေ online အတူတူ ကစားလို့ရတဲ့ **ဂဏန်းဂိမ်းစုံ** (Android / Kotlin / Jetpack Compose / Firebase Realtime Database)။

- Package name: `com.yawstar.couplenumber`
- ဗားရှင်း: `versionName` + `versionCode` ကို `app/build.gradle.kts` မှာ ကြည့်ပါ။ Home screen အောက်ဆုံးမှာလည်း `v0.1.5 (12)` ပုံစံနဲ့ ပြပါတယ်။

---

## ဂိမ်း ၄ မျိုး

Room ဆောက်တဲ့အခါ ကစားနည်း (Game Mode) ကို ရွေးပါတယ်။ နှစ်ယောက်စလုံး တစ်လှည့်စီ ကစားတာပါ။ အလှည့်တစ်ခုချင်းစီမှာ အချိန်ကန့်သတ်ချက် (၁၅ / ၃၀ / ၄၅ / ၆၀ စက္ကန့် ဒါမှမဟုတ် မကန့်သတ်) ထားလို့ရပါတယ်။ အချိန်ကုန်ရင် အလှည့်ကျော်ပါတယ်။

### 1) Guess Numbers (ဂဏန်းမှန်းဂိမ်း)
1. တစ်ယောက်က Room ဖန်တီးပြီး ဂဏန်းအလုံးရေ (၃ ကနေ ၁၀ လုံး) ရွေးပါတယ်။
2. နှစ်ယောက်စလုံး ကိုယ်ပိုင် **လျှို့ဝှက်နံပါတ်** သတ်မှတ်ပါတယ်။ ကိုယ်တိုင်မရိုက်ချင်ရင် 🎲 ခလုတ်နဲ့ ကျပန်းထုတ်လို့ရပါတယ်။
3. တစ်လှည့်စီ တစ်ဖက်လူရဲ့ နံပါတ်ကို မှန်းပါတယ်။ **ဂဏန်းလည်းတူ၊ နေရာလည်းတူ** တာ အရေအတွက်ကို `N correct` လို့ ပြပါတယ်။ (ဥပမာ လျှို့ဝှက် `123`၊ မှန်း `133` → `2 correct`)
4. ဂဏန်းအားလုံး မှန်သွားသူ အနိုင်ရပါတယ်။

### 2) Lucky Tiles (ကံကောင်းတဲ့ အကွက်များ)
- ဖုံးထားတဲ့ အကွက်တွေ (`0-9` ဂဏန်း) ကို တစ်လှည့်စီ ရွေးပါတယ်။ ရွေးတဲ့ အကွက်ပေါ်က ဂဏန်းကို ကိုယ့်ရမှတ်ထဲ ပေါင်းထည့်ပါတယ်။
- အကွက်ကုန်တဲ့အခါ ရမှတ်ပေါင်း အများဆုံးသူ အနိုင်ရပါတယ်။
- ကိုယ့်အကွက်က ပန်းရောင်၊ Partner ရွေးတာက teal အရောင်နဲ့ ကွဲပြားပါတယ်။

### 3) Number Match (ဂဏန်းတွဲဖယ်)
- ဘုတ်ပေါ်က **တူတဲ့ ဂဏန်းနှစ်လုံး** ဒါမှမဟုတ် **ပေါင်းရင် ၁၀ ဖြစ်တဲ့ နှစ်လုံး** ကို တစ်လှည့်စီ ဖယ်ပါတယ်။
- တွဲလို့ရတဲ့ နေရာ: ဘေးချင်းကပ်၊ အပေါ်အောက်၊ ထောင့်ဖြတ်၊ တန်းအဆုံးနဲ့ နောက်တန်းအစ၊ ဘုတ်ရဲ့ ပထမဆုံးနဲ့ နောက်ဆုံးဂဏန်း။ ကြားထဲမှာ ကွက်လပ် (`x`) ပဲရှိရမယ်၊ တခြားဂဏန်း ခံနေလို့ မရပါဘူး။
- ဘုတ်က ၇ တန်း (ပထမ ၆၂ လုံး) ပါပြီး တွဲစရာမကျန်ရင် `+` ခလုတ်နဲ့ ကျန်တဲ့ဂဏန်းတွေကို ထပ်ဖြည့်လို့ရတယ် (၃ ခါ)။ `+` နှိပ်တာက အလှည့်မစားပါဘူး။
- **အမှတ်**: တစ်တွဲဖယ်ရင် ဂဏန်းနှစ်လုံးပေါင်းလဒ် (9+9 = 18) ရပြီး၊ တန်းတစ်ခုလုံးကို ရှင်းနိုင်ရင် **+၂၀** အပိုရပါတယ်။
- ဘုတ်ကို ရှင်းနိုင်တဲ့အထိ (ဒါမှမဟုတ် တွဲစရာ၊ `+` မကျန်တော့တဲ့အထိ) ကစားပြီး ရမှတ်များသူ အနိုင်ရပါတယ်။

### 4) Tens (ပေါင်း ၁၀ ကွက်ဖယ်)
- ဘုတ်က **၈ တန်း × ၈ ကော်လံ** (၁ ကနေ ၉ ဂဏန်း ၆၄ လုံး)။
- အလှည့်ရောက်ရင် ဂဏန်းတွေပေါ်မှာ **ကွက်ထောင့်မှန် ဆွဲ**ပါ။ အထဲက ဂဏန်းတွေ ပေါင်းရင် **အတိအကျ ၁၀** ဖြစ်ရင် ဖယ်ပေးပါတယ်။ ဖယ်ပြီးသား အလွတ်ကွက်တွေကို ကွက်ထဲ ထည့်ဆွဲလို့ရတယ် (၀ အဖြစ်တွက်)။ ဆွဲနေတုန်း အောက်မှာ `= 7` လို ပေါင်းလဒ်ပေါ်ပြီး ၁၀ ဖြစ်ရင် အစိမ်းရောင်ပြောင်းပါတယ်။
- **အမှတ်ပေးပုံ**: အလှည့်အချိန် ကျန်တဲ့ **စက္ကန့်ရေအတိုင်း** အမှတ်ရပါတယ် (၃၀ စက္ကန့်ထဲက ၂၅ စက္ကန့်ကျန်တုန်း ဖယ်ရင် ၂၅ မှတ်၊ အနည်းဆုံး ၁ မှတ်)။ ဒါကြောင့် မြန်မြန်လုပ်ပါ။ Tens မှာ အချိန်ကန့်သတ်ချက်ကို အမြဲသုံးပြီး "မကန့်သတ်" ကို ဖျောက်ထားပါတယ် (မရွေးရင် အနည်းဆုံး ၃၀ စက္ကန့်)။
- **💡 Hint**: ပေါင်း ၁၀ ဖြစ်တဲ့ ကွက်တစ်ခုကို အပြာဘောင်နဲ့ ပြပေးပါတယ်။ တစ်ယောက်ကို တစ်ပွဲ ၁၀ ခါ၊ ကိုယ့်ဖုန်းမှာပဲ မြင်ရပါတယ်။ Hint နှိပ်တာက အချိန်ကို မရပ်ပါဘူး။ အရေအတွက်ပြင်ချင်ရင် `TensRules.kt` ထဲက `HINTS` ကို ပြင်ပါ။
- ၁၀ ဖြစ်တဲ့ ကွက်မကျန်တော့ရင် ဂိမ်းပြီးပြီး အမှတ်ပေါင်းများသူ နိုင်ပါတယ်။

ပွဲပြီးရင် **Play Again** နဲ့ ပြန်ကစားလို့ရပါတယ် (နောက်တစ်ပွဲမှာ စတင်သူ လှည့်ပြောင်းမယ်)။ Room ထဲမှာ နိုင်ပွဲအရေအတွက် (scoreboard) ကို မှတ်ထားပါတယ်။

---

## တခြား Feature များ

| Feature | အကျဉ်း |
|---|---|
| **Profile** | ဘယ်ဘက်အပေါ်ထောင့်က ပုံ/နာမည်ကို နှိပ်ပြီး ပုံ၊ နာမည်၊ ကျား/မ/အခြား (Material icon) ရွေးပါတယ်။ ပထမဆုံးဖွင့်ရင် အလိုလိုပေါ်ပြီး **Done** နှိပ်ရင် မှတ်ထားပါတယ်။ |
| **Settings ⚙** | ညာဘက်အပေါ်ထောင့်။ ဘာသာစကား (English / မြန်မာ)၊ အသံ၊ တုန်ခါမှု။ |
| **Chat** 💬 | စာပို့၊ emoji reaction (😊) ပို့လို့ရတယ်။ မဖတ်ရသေးတဲ့ စာအရေအတွက်ပြတယ်။ |
| **Voice message** 🎤 | ဖိထားပြီး ပြောကာ လွှတ်ရင် ပို့တယ် (အများဆုံး ၂၀ စက္ကန့်)။ နှိပ်ပြီး ပြန်ကြားရတယ်။ အသံကို ဖိသိပ်ပြီး Firebase ထဲ `voices/{code}` မှာ ယာယီသိမ်းတာ၊ Room ဖျက်ရင်လည်း ပျက်ပါတယ်။ |
| **Partner offline** 🕒 | Partner လိုင်းပြတ်ရင် (၂၅ စက္ကန့်လောက်ကြာရင်) သူ့ပုံ ဖျော့ပြီး 🕒 ပေါ်တယ်။ |
| **အသံ / တုန်ခါမှု** | အလှည့်ရောက်၊ အချိန်နီးပြီ၊ နိုင်/ရှုံးတဲ့အခါ cue တွေပေးတယ်။ Settings ထဲက ပိတ်လို့ရတယ်။ |
| **Notification** | App ကို Home နဲ့ထွက်ထားလို့၊ ပိတ်ထားလို့ပါ အလှည့်ရောက်၊ Partner ဝင်လာ၊ စာအသစ်၊ ပွဲပြီး သတိပေးတယ်။ (အောက်က "App ပိတ်ထားရင်လည်း Notification" ကြည့်ပါ) |
| **🎲 Random number** | လျှို့ဝှက်နံပါတ်ကို ကျပန်းထုတ်ပေးတယ်။ |
| **Screen မပိတ်ခြင်း** | Room ထဲမှာ ရှိနေစဉ် ဖန်သားပြင် အလိုလို မပိတ်ပါဘူး။ |
| **ဗားရှင်းစစ်ခြင်း** | Room ဆောက်သူနဲ့ ဝင်သူ app ဗားရှင်း (`versionCode`) မတူရင် Update လုပ်ဖို့ ပြောပြီး ဝင်ခွင့်မပေးပါဘူး (နှစ်ဖက်စလုံးက စစ်တယ်)။ |
| **Invite link** | `https://…web.app/join/ABC123` link ကို နှိပ်ရင် app ပွင့်ပြီး code အလိုလိုဖြည့်တယ်။ (အောက်က အခန်း ကြည့်ပါ) |

---

## Setup (တစ်ခါပဲ လုပ်ရမယ်)

### 1) Project ဖွင့်ပါ
Android Studio → **Open** → `CoupleNumber` folder ကို ရွေးပါ → Gradle Sync ပြီးအောင် စောင့်ပါ (ပထမဆုံးအကြိမ် internet လိုပြီး အချိန်ကြာနိုင်တယ်)။

### 2) Firebase (အခမဲ့ Spark plan) ထည့်ပါ
1. <https://console.firebase.google.com> → **Add project** (Google Analytics မလိုပါ)။
2. **Build → Realtime Database → Create Database**
   - Location: **Singapore (asia-southeast1)** (မလေးရှား/မြန်မာနဲ့ နီးလို့ မြန်တယ်)။
   - **Start in locked mode** ရွေးပါ။
3. **Rules** tab မှာ ရှိပြီးသားကို ဖျက်ပြီး **`database.rules.json`** ရဲ့ content ကို paste လုပ်ကာ **Publish** နှိပ်ပါ။ (ဒီ rules ထဲမှာ `rooms` နဲ့ `voices` နှစ်ခုလုံး ပါတယ်၊ `voices` မပါရင် အသံမပို့နိုင်ပါဘူး။)
4. Project overview မှာ **Android icon** နှိပ်ပြီး app ထည့်ပါ။ **Package name = `com.yawstar.couplenumber`** (အတိအကျ)။
5. **`google-services.json`** ကို download လုပ်ပြီး **`CoupleNumber/app/`** ထဲ ထည့်ပါ။ (Database ကို အရင်ဖန်တီးပြီးမှ download လုပ်ရင် database URL ပါလာတယ်။)
6. **File → Sync Project with Gradle Files** ပြန်လုပ်ပါ။

### 3) Run / APK ထုတ်ပါ
- ကိုယ့်ဖုန်းမှာ: Developer options → USB debugging ဖွင့်ပြီး ချိတ်ကာ ▶ Run နှိပ်ပါ။
- ချစ်သူဆီပို့ဖို့: **Build → Build Bundle(s) / APK(s) → Build APK(s)** → `app/build/outputs/apk/debug/app-debug.apk` ကို Telegram/Viber ကနေပို့ပါ။ သူ့ဖုန်းမှာ "Install unknown apps" ခွင့်ပြုပေးရမယ်။
- **နှစ်ယောက်စလုံးရဲ့ ဖုန်းမှာ ဗားရှင်းတူရမယ်။** Update အသစ်ထွက်တိုင်း နှစ်ယောက်စလုံး Update လုပ်ပါ။

---

## ဗားရှင်းပေးပုံ

`app/build.gradle.kts` ထဲမှာ ပြင်ပါတယ်။
- `versionName` = လူမြင်ဖို့ နာမည် (`0.မိုင်နာ.ပက်ချ်` ပုံစံ၊ ဥပမာ `0.1.5`)။ Game Mode အသစ်ဆိုရင် မိုင်နာတိုး၊ bug ပြင်ရင် ပက်ချ်တိုး။
- `versionCode` = Update တစ်ခါထုတ်တိုင်း **၁ တိုး**ရတဲ့ ကိန်းပြည့် (လျှော့လို့မရ)။ Room ဝင်တဲ့အခါ ဗားရှင်းတူမတူ စစ်တာကိုလည်း ဒီနံပါတ်နဲ့ စစ်ပါတယ်။

---

## App ပိတ်ထားရင်လည်း Notification (Foreground Service)

Room ထဲရှိနေစဉ် app က "Room ABC123 ချိတ်ဆက်ထားသည်" ဆိုတဲ့ တိတ်ဆိတ်တဲ့ notification တစ်ခု ပြပါတယ်။ ဒါက process မသေအောင် ကာကွယ်ပေးတာမို့ Home နဲ့ထွက်လည်း၊ Back နှိပ်ပြီးပိတ်လည်း၊ Recents ကပယ်လည်း Partner ရဲ့ အလှည့်/စာတွေကို ဆက်လက် သတိပေးနိုင်ပါတယ်။ Room ကနေ Leave လုပ်ရင် ပျောက်ပါတယ်။ Firebase Blaze plan၊ Cloud Functions မလိုပါဘူး။

**Xiaomi/MIUI ဖုန်းတွေမှာ** background app တွေကို အပြင်းအထန်သတ်လို့ Settings → Apps → Couple Number မှာ
1. **Autostart** ဖွင့်ပါ။
2. **Battery saver** ကို **No restrictions** ပေးပါ။
3. Recents မှာ app ကတ်ကို ကြာကြာဖိပြီး **Lock** 🔒 လုပ်ပါ။

ဖုန်း Restart ချရင်၊ Force stop လုပ်ရင် ပျောက်ပါတယ်၊ app ပြန်ဖွင့်မှ ပြန်စပါမယ်။

---

## Invite link (Firebase Hosting)

`couplenumber://` link ကို chat app တချို့က နှိပ်လို့မရပါဘူး။ `https://` link ကတော့ ဘယ် app မှာမဆို နှိပ်လို့ရပါတယ်။
- ချစ်သူဖုန်းမှာ app ရှိရင် link နှိပ်တာနဲ့ app ပွင့်ပြီး room code ထည့်ပေးမယ်။
- app မရှိသေးရင်/မပွင့်ရင် room code ပြတဲ့ page ပေါ်ပြီး **Open Couple Number** နဲ့ **Copy room code** ခလုတ်ပါမယ်။

### လုပ်ထားပြီးသား အချက်အလက် (ဒီ project)
- Hosting URL: `https://couplenumber-b290e.web.app`
- `gradle.properties` မှာ `inviteHost=couplenumber-b290e.web.app`
- `hosting/.well-known/assetlinks.json` မှာ package `com.yawstar.couplenumber` နဲ့ ဒီကွန်ပျူတာရဲ့ debug key SHA-256 ထည့်ထားပါတယ်။

### အသစ်ကနေ တစ်ခါပဲ လုပ်ရမယ့် အဆင့်တွေ (Firebase project အသစ်/ကွန်ပျူတာအသစ်ဆိုရင်)
1. **Node.js (LTS)** ကို <https://nodejs.org> မှာ install လုပ်ပါ။
2. Terminal (PowerShell) မှာ project folder (`CoupleNumber`) ထဲ `cd` လုပ်ပြီး run ပါ။
   ```
   npm install -g firebase-tools
   firebase login
   firebase use --add
   ```
   (`firebase use --add` မှာ ကိုယ့် Firebase project ကိုရွေးပြီး alias ကို `default` လို့ ရိုက်ပါ။ `firebase login` မှာ မေးတဲ့ Gemini / usage report မေးခွန်းတွေကို **N** ဖြေလို့ရတယ်။)
3. **SHA-256 fingerprint** ယူပါ။
   ```
   keytool -list -v -keystore "$env:USERPROFILE\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
   ```
   `keytool` မတွေ့ရင် `& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -list -v ...` လို့ အပြည့်ရိုက်ပါ။ `SHA256:` နောက်က `AA:BB:CC:...` ကို copy လုပ်ပါ။
4. `hosting/.well-known/assetlinks.json` ထဲက fingerprint ကို အစားထိုးပါ။
5. Website တင်ပါ။
   ```
   firebase deploy --only hosting
   ```
   ပြီးရင် `Hosting URL: https://xxxx.web.app` ပေါ်ပါလိမ့်မယ်။
6. `gradle.properties` ထဲ `inviteHost=xxxx.web.app` လို့ ထည့်ပါ (`https://` မထည့်ပါနဲ့)။ Gradle Sync လုပ်ပြီး app ကို ပြန် build လုပ်ကာ **နှစ်ယောက်စလုံးရဲ့ ဖုန်းမှာ** ပြန် install လုပ်ပါ။

> **အရေးကြီး**: Debug key က ကွန်ပျူတာတစ်လုံးချင်းစီမှာ ကွဲပါတယ်။ ချစ်သူကိုပို့မယ့် APK ကို ကိုယ့်ကွန်ပျူတာတစ်လုံးတည်းမှာ build လုပ်ပြီး **အဲဒီ APK ကိုပဲ** နှစ်ယောက်စလုံး install လုပ်ပါ။ တခြား key နဲ့ build ရင် ၎င်းရဲ့ fingerprint ကိုလည်း `assetlinks.json` ထဲ ကော်မာခံပြီး ထပ်ထည့်ကာ `firebase deploy --only hosting` ပြန်လုပ်ပါ။

### စစ်ကြည့်ရန်
- Browser မှာ `https://xxxx.web.app/.well-known/assetlinks.json` ဖွင့်ရင် ကိုယ့် package နဲ့ fingerprint ပေါ်ရမယ်။
- Telegram ထဲ `https://xxxx.web.app/join/ABC234` ကို ကိုယ့်ကိုယ်ကို ပို့ပြီး နှိပ်ကြည့်ပါ။
- Link က app အစား browser ကို ပွင့်နေရင်: **Settings → Apps → Couple Number → Open by default (Open supported links)** မှာ ဖွင့်ပေးပါ။ (Xiaomi: Settings → Apps → Manage apps → Couple Number → Open by default)။ Page ပေါ်က **Open Couple Number** ခလုတ်နဲ့လည်း ဖွင့်လို့ရတယ်။
- `inviteHost` မသတ်မှတ်ရသေးရင် app က `couplenumber://join/ABC123` link ကို ပို့ပါတယ်။

### App မရှိသေးသူအတွက် Download link (GitHub) — ရွေးချယ်စရာ
Invite link ကိုနှိပ်တဲ့ page ပေါ်မှာ **Download** ခလုတ် ပေါ်စေချင်ရင်
1. GitHub မှာ repository ဖန်တီးပြီး **Releases → Create a new release** ကိုသွားပါ။
2. **Build → Build APK(s)** က ထွက်လာတဲ့ `app-debug.apk` ကို **`CoupleNumber.apk`** လို့ နာမည်ပြောင်းပြီး release မှာ ပူးတွဲပါ။ Publish လုပ်ပါ။
3. `hosting/join.html` နဲ့ `hosting/index.html` ထဲက `DOWNLOAD_URL` မှာ `YOUR-USER` နဲ့ `YOUR-REPO` ကို ကိုယ့်ဟာနဲ့ အစားထိုးပါ။ ဥပမာ `https://github.com/<user>/<repo>/releases/latest/download/CoupleNumber.apk`
4. `firebase deploy --only hosting` ပြန် run ပါ။

APK အသစ်ထုတ်တိုင်း release အသစ်လုပ်ပြီး ဖိုင်နာမည် `CoupleNumber.apk` ကို အတူတူထားရင် လင့်ခ်ပြောင်းစရာမလိုပါဘူး။ Download လုပ်သူက "Install unknown apps" ခွင့်ပြုပေးရမယ်။

---

## ဘာသာစကား (English / မြန်မာ)

- Settings ⚙ ထဲက ပြောင်းနိုင်ပါတယ်။ ရွေးထားတာကို ဖုန်းထဲမှာ မှတ်ထားပါတယ်။ ပထမဆုံးအကြိမ်မှာ ဖုန်းရဲ့ ဘာသာစကား မြန်မာဆိုရင် မြန်မာလိုပြပါတယ်။
- ဘာသာစကားက ကိုယ့်ဖုန်းမှာပဲ သက်ရောက်ပါတယ် (နှစ်ယောက်စလုံး တူစရာမလိုပါဘူး)။
- စာသားအားလုံးကို `app/src/main/java/com/couplenumber/app/ui/Strings.kt` မှာ စုထားပါတယ်။ ဘာသာပြန်ပြင်ချင်ရင် `BurmeseStrings` ကို ပြင်ပါ။
- မြန်မာစာ မှန်မှန်မပေါ်ရင် (Zawgyi ဖုန်းအဟောင်း): <https://fonts.google.com/noto/specimen/Noto+Sans+Myanmar> က `.ttf` တစ်ခုကို `noto_sans_myanmar.ttf` လို့ နာမည်ပေးပြီး `app/src/main/res/font/` ထဲ ထည့်ကာ Rebuild လုပ်ပါ။

---

## Project ဖွဲ့စည်းပုံ

```
app/src/main/java/com/couplenumber/app/
├── CoupleApp.kt             ViewModel ကို process တစ်ခုလုံး ပိုင်ဆိုင်ထားတဲ့ Application
├── MainActivity.kt          Activity + invite-link (deep link) handling
├── model/
│   ├── Models.kt            Room, Guess, GameRules, RoomCodes, GameMode, Role, Gender
│   ├── MatchRules.kt        Number Match ရဲ့ စည်းမျဉ်းနဲ့ အမှတ်တွက်နည်း
│   └── TensRules.kt         Tens ရဲ့ စည်းမျဉ်း (၈×၈၊ ပေါင်း ၁၀၊ အချိန်အမှတ်၊ hint)
├── data/
│   ├── GameRepository.kt    Firebase Realtime Database logic (create/join/moves/chat/voice)
│   └── SessionStore.kt      နာမည်၊ profile၊ setting၊ လက်ရှိ room ကို မှတ်ထားတယ်
└── ui/
    ├── AppRoot.kt           Screen ရွေးပေးတဲ့ အဓိက composable
    ├── Screens.kt           Home, Profile/Settings dialog, Players header, Turn banner
    ├── Tiles.kt / Match.kt / Tens.kt   ဂိမ်းတစ်မျိုးချင်းစီရဲ့ screen
    ├── Chat.kt / Voice.kt   Chat၊ emoji reaction၊ voice message
    ├── Notifier.kt / KeepAliveService.kt   Notification နဲ့ background service
    ├── Feedback.kt          အသံ၊ တုန်ခါမှု cue
    ├── GameViewModel.kt     UI state နဲ့ game flow
    ├── Strings.kt           English / မြန်မာ စာသားအားလုံး
    └── Components.kt, Avatars.kt, Theme.kt
app/src/test/.../GameRulesTest.kt, MatchRulesTest.kt   Unit tests
hosting/                     Invite link page (join.html, index.html, .well-known/assetlinks.json)
database.rules.json          Firebase security rules
firebase.json                Firebase Hosting setting
```

Unit test ကို Android Studio မှာ `app/src/test` ကို right-click → **Run Tests** နဲ့ run နိုင်ပါတယ်။

---

## သိထားစရာ / ကန့်သတ်ချက်

- **Database ကာကွယ်မှု နည်းပါတယ်။** Login မရှိလို့ Room code သိသူတိုင်း ဖတ်/ရေးနိုင်ပြီး တစ်ဖက်လူရဲ့ လျှို့ဝှက်နံပါတ်ကိုပါ ကြည့်လို့ရပါတယ်။ ချစ်သူနှစ်ယောက်အတွက်တော့ လုံလောက်ပေမယ့် ပိုလုံခြုံစေချင်ရင် Firebase Anonymous Auth နဲ့ rules တင်းကျပ်ဖို့ လိုပါတယ် (နောက်မှ တိုးချဲ့နိုင်)။
- လိုင်းမကောင်းတဲ့အခါ move တွေကို transaction နဲ့ စစ်ပြီး ရေးပါတယ်။ Partner က ကစားပြီးသွားပြီဆိုရင် အဟောင်း move က ပယ်ခံရပါတယ် (ဘုတ်မပျက်ပါဘူး)။ Join လည်း အစုံလိုက် (atomic) လုပ်လို့ တစ်ဝက်တစ်ပျက် မကျန်တော့ပါဘူး။
- Room အဟောင်းတွေ database ထဲ ကျန်နေနိုင်တယ်။ Firebase console ကနေ အချိန်မရွေး ဖျက်လို့ရတယ်။
- **Push (FCM) မသုံးထားပါဘူး**၊ Foreground Service နည်းသုံးထားပါတယ်။ ဖုန်း Restart/Force stop လုပ်ရင် app ပြန်ဖွင့်မှ notification ပြန်ရပါတယ်။
- Live voice call (WebRTC) မပါသေးပါဘူး။ ပို့ပြီးနားထောင်ရတဲ့ voice message ပဲရှိပါတယ်။
- Play Store မတင်ခင် release signing၊ privacy policy၊ `specialUse` foreground service အတွက် Play Console ကို အကြောင်းပြချက်ရေးတာတွေ လုပ်ရပါမယ်။
