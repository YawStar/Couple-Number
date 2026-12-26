# 💕 Couple Number

LDR (Long Distance Relationship) couple တွေအတွက် online ကနေ အတူတူ ဆော့နိုင်တဲ့ **နံပါတ်မှန်းဂိမ်း** (Android / Kotlin / Jetpack Compose)။

## ကစားနည်း

1. တစ်ယောက်က **Room ဖန်တီး** ပြီး နံပါတ်အရေအတွက် (၃ ကနေ ၁၀ လုံး) ကို ရွေးမယ်။
2. **Invite link** (သို့) Room code ကို တစ်ယောက်ကို ပို့မယ်။ ဒုတိယလူ join လိုက်ရင် ဂိမ်းစမယ်။
3. နှစ်ယောက်စလုံးက ကိုယ်ပိုင် **လျှို့ဝှက်နံပါတ်** (ဥပမာ `123`, `000`) ကို သတ်မှတ်မယ်။
4. တစ်ယောက်တလှည့်စီ တစ်ဖက်လူရဲ့ နံပါတ်ကို မှန်းမယ်။
   - **နံပါတ်လည်းတူ၊ နေရာ (position) လည်းတူ** တဲ့ digit အရေအတွက်ကို `N correct` လို့ ပြမယ်။
   - ဥပမာ - လျှို့ဝှက်နံပါတ် `123`၊ မှန်းတာ `133` → `2 correct`။ 
5. Digit အကုန် မှန်သွားတဲ့သူ **အနိုင်**။ ပြီးရင် Play again နဲ့ ပြန်ကစားလို့ရတယ် (နောက်တစ်ပွဲမှာ အမှန်းစတဲ့သူ လှည့်ပြောင်းမယ်)။

## Setup (တစ်ခါပဲ လုပ်ရမယ်)

### 1) Project ဖွင့်ပါ
Android Studio → **Open** → `CoupleNumber` folder ကို ရွေးပါ → Gradle Sync ပြီးအောင် စောင့်ပါ
(ပထမဆုံးအကြိမ် Gradle နဲ့ library တွေ download လုပ်လို့ အချိန်ကြာနိုင်တယ်၊ internet လိုတယ်)။

### 2) Firebase (အခမဲ့) ထည့်ပါ — online ဆော့ဖို့ လိုအပ်တယ်
1. <https://console.firebase.google.com> → **Add project** (Google Analytics မလိုပါ)။
2. **Build → Realtime Database → Create Database**
   - Location: **Singapore (asia-southeast1)** ကို ရွေးပါ (မလေးရှား/မြန်မာနဲ့ နီးလို့ မြန်တယ်)။
   - **Start in locked mode** ကို ရွေးပါ။
3. **Rules** tab ထဲမှာ ရှိပြီးသားကို ဖျက်ပြီး ဒီ project ထဲက **`database.rules.json`** ရဲ့ content ကို paste လုပ်ပြီး **Publish** နှိပ်ပါ။
4. Project overview မှာ **Android icon** နှိပ်ပြီး app ထည့်ပါ။ **Package name = `com.yawstar.couplenumber`** (အတိအကျ)။
5. **`google-services.json`** ကို download လုပ်ပြီး **`CoupleNumber/app/`** folder ထဲ ထည့်ပါ။
   (Database ကို အရင်ဖန်တီးပြီးမှ download လုပ်ရင် database URL ပါလာမယ်။ ပါမလာရင် Project settings ကနေ ပြန် download လုပ်ပါ။)
6. Android Studio မှာ **File → Sync Project with Gradle Files** ပြန်လုပ်ပါ။

### 3) Run / APK ထုတ်ပါ
- ကိုယ့်ဖုန်းမှာ: Developer options → USB debugging ဖွင့်ပြီး ချိတ်ကာ ▶ Run နှိပ်ပါ။
- ချစ်သူဆီပို့ဖို့: **Build → Build Bundle(s) / APK(s) → Build APK(s)** → `app/build/outputs/apk/debug/app-debug.apk` ကို Telegram/Viber ကနေပို့ပါ။ သူ့ဖုန်းမှာ "Install unknown apps" ခွင့်ပြုပေးရမယ်။

## Invite link အကြောင်း

Link ပုံစံ: `couplenumber://join/ABC123`

- Link ကို နှိပ်ရင် App ပွင့်ပြီး Room code ကို အလိုလို ဖြည့်ပေးမယ်။
- Messenger အချို့ (Telegram, Viber...) က `couplenumber://` link ကို နှိပ်လို့မရတဲ့ အခါ ရှိနိုင်တယ်။ အဲဒီအခါ **Room code (၆လုံး)** ကို App ထဲ ရိုက်ထည့်ပါ။ Link တစ်ခုလုံး Copy/Paste လုပ်လည်း ရတယ်။
- နှိပ်လို့ရတဲ့ `https://` link လိုချင်ရင် Firebase Hosting + Android App Links ထပ်ထည့်ရမယ် (နောက်မှ တိုးချဲ့လို့ရတယ်)။

## Project ဖွဲ့စည်းပုံ

```
app/src/main/java/com/couplenumber/app/
├── MainActivity.kt          Activity + invite-link (deep link) handling
├── model/Models.kt          Room, Guess, GameRules (အမှန်ရေတွက်နည်း), RoomCodes
├── data/GameRepository.kt   Firebase Realtime Database logic (create/join/guess/rematch)
├── data/SessionStore.kt     နာမည်နဲ့ လက်ရှိ room ကို မှတ်ထားတယ် (app ပိတ်ပြီးပြန်ဖွင့်ရင် ဆက်ကစားလို့ရ)
└── ui/                      Compose screens + GameViewModel + Theme
app/src/test/.../GameRulesTest.kt   Unit tests (အမှန်ရေတွက်တဲ့ rule)
database.rules.json          Firebase security rules
```

## မှတ်ချက်

- Room ကို code ကိုသိမှ ဝင်လို့ရတယ်။ ဒါပေမယ့် လျှို့ဝှက်နံပါတ်တွေကို Firebase database ထဲမှာ သိမ်းထားတာမို့ (couple game အတွက် လုံလောက်ပေမယ့်) technical ကျကျ database ကိုဖတ်ရင် မြင်နိုင်တယ်။
- Room အဟောင်းတွေ database ထဲ ကျန်နေနိုင်တယ် — Firebase console ကနေ အချိန်မရွေး ဖျက်လို့ရတယ်။
- UI စာသားတွေက English ဖြစ်ပါတယ်။

## ဘာသာစကား (English / မြန်မာ)

- Home screen ရဲ့ အပေါ်ညာထောင့်က **English / မြန်မာ** ခလုတ်နဲ့ ပြောင်းနိုင်ပါတယ်။ ရွေးထားတာကို ဖုန်းထဲမှာ မှတ်ထားပါတယ်။ ပထမဆုံးအကြိမ်မှာ ဖုန်းရဲ့ ဘာသာစကား မြန်မာဆိုရင် မြန်မာလို ပြပါတယ်။
- ဘာသာစကားက ကိုယ့်ဖုန်းမှာပဲ သက်ရောက်ပါတယ် (နှစ်ယောက်စလုံး တူစရာမလိုပါဘူး)။
- စာသားအားလုံးကို `app/src/main/java/com/couplenumber/app/ui/Strings.kt` မှာ စုထားပါတယ်။ ဘာသာပြန်ပြင်ချင်ရင် အဲဒီ file ထဲက `BurmeseStrings` ကို ပြင်ပါ။

### မြန်မာစာ မှန်မှန်မပေါ်ရင် (Zawgyi ဖုန်းအဟောင်း)

App ထဲကို Unicode မြန်မာ font ထည့်ထားရင် ဖုန်းရဲ့ font ကို မမှီခိုတော့ပါဘူး။
1. <https://fonts.google.com/noto/specimen/Noto+Sans+Myanmar> မှာ **Noto Sans Myanmar** ကို download လုပ်ပါ။
2. `.ttf` file တစ်ခုကို `noto_sans_myanmar.ttf` လို့ နာမည်ပေးပြီး `app/src/main/res/font/` folder (မရှိရင် ဖန်တီးပါ) ထဲ ထည့်ပါ။
3. Rebuild လုပ်ပါ။ Font ရှိရင် အလိုအလျောက် သုံးပါတယ်၊ မရှိရင်လည်း app က ပုံမှန်အတိုင်း အလုပ်လုပ်ပါတယ်။

## https invite link (Telegram / Viber မှာ နှိပ်လို့ရတဲ့ link)

`couplenumber://` link ကို chat app တချို့က နှိပ်လို့မရပါဘူး။ `https://` link ကတော့ ဘယ် app မှာမဆို နှိပ်လို့ရပါတယ်။ ဒါကို Firebase Hosting (အခမဲ့) နဲ့ လုပ်ပါတယ်။
Link ပုံစံ: `https://<project-id>.web.app/join/ABC234`
- ချစ်သူဖုန်းမှာ app ရှိရင် link နှိပ်တာနဲ့ app ပွင့်ပြီး room code ထည့်ပေးမယ်။
- app မရှိသေးရင်/မပွင့်ရင် room code ပြတဲ့ page ပေါ်ပြီး **Open Couple Number** ခလုတ်နဲ့ **Copy room code** ခလုတ်ပါမယ်။

### တစ်ခါပဲ လုပ်ရမယ့် အဆင့်တွေ
1. **Node.js (LTS)** ကို <https://nodejs.org> မှာ install လုပ်ပါ။
2. Windows **Command Prompt** ကို ဖွင့်ပြီး project folder (`CoupleNumber`) ထဲ `cd` လုပ်ပါ။ ပြီးရင် ဒီ command တွေကို တစ်ကြောင်းချင်း run ပါ။
   ```
   npm install -g firebase-tools
   firebase login
   firebase use --add
   ```
   (`firebase use --add` မှာ ကိုယ့် Firebase project ကို ရွေးပြီး alias အဖြစ် `default` လို့ ရိုက်ပါ။)
3. **App ရဲ့ SHA-256 fingerprint** ကို ယူပါ။ Command Prompt မှာ
   ```
   keytool -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
   ```
   `keytool` မတွေ့ဘူးဆိုရင် `"C:\Program Files\Android\Android Studio\jbr\bin\keytool"` လို့ အပြည့်အစုံ ရိုက်ပါ။ ထွက်လာတဲ့ `SHA256:` နောက်က `AA:BB:CC:...` စာကြောင်းကို copy လုပ်ပါ။
4. `hosting/.well-known/assetlinks.json` ကို ဖွင့်ပြီး `REPLACE_WITH_YOUR_SHA256_FINGERPRINT` နေရာမှာ အဲဒီ fingerprint ကို အစားထိုးပါ။
5. Website ကို တင်ပါ။
   ```
   firebase deploy --only hosting
   ```
   ပြီးရင် `Hosting URL: https://xxxx.web.app` လို့ ပေါ်ပါလိမ့်မယ်။ အဲဒီ `xxxx.web.app` ကို မှတ်ထားပါ။
6. `gradle.properties` ထဲက `inviteHost=not-set.invalid` ကို `inviteHost=xxxx.web.app` လို့ ပြောင်းပါ။ Gradle Sync လုပ်ပြီး app ကို ပြန် build လုပ်ကာ **နှစ်ယောက်စလုံးရဲ့ ဖုန်းမှာ** ပြန် install လုပ်ပါ။

> **အရေးကြီး**: Debug key က ကွန်ပျူတာတစ်လုံးချင်းစီမှာ ကွဲပါတယ်။ ချစ်သူကို ပို့မယ့် APK ကို ကိုယ့်ကွန်ပျူတာမှာပဲ build လုပ်ပြီး **အဲဒီ APK ကိုပဲ** နှစ်ယောက်စလုံး install လုပ်ပါ။ တခြား key နဲ့ build လုပ်ရင် ၎င်းရဲ့ fingerprint ကိုလည်း `assetlinks.json` ထဲ ကော်မာခံပြီး ထပ်ထည့်ပြီး `firebase deploy --only hosting` ပြန်လုပ်ပါ။

### စစ်ကြည့်ရန်
- Browser မှာ `https://xxxx.web.app/.well-known/assetlinks.json` ကိုဖွင့်ရင် ကိုယ့် fingerprint ပေါ်ရမယ်။
- Telegram ထဲ `https://xxxx.web.app/join/ABC234` ကို ကိုယ့်ကိုယ်ကိုယ် ပို့ပြီး နှိပ်ကြည့်ပါ။
- Link က app အစား browser ကို ပွင့်နေရင်: **Settings → Apps → Couple Number → Open by default (Open supported links)** မှာ ဖွင့်ပေးပါ။ (Xiaomi: Settings → Apps → Manage apps → Couple Number → Open by default)။ ဒီအခါမှာလည်း page ပေါ်က **Open Couple Number** ခလုတ်နဲ့ app ကို ဖွင့်လို့ရပါတယ်။
- `inviteHost` မသတ်မှတ်သေးရင် app က အရင်ကအတိုင်း `couplenumber://` link ကို ပို့ပါမယ်။

### Download link for people without the app (GitHub)

App မရှိသေးတဲ့သူက invite link ကို နှိပ်ရင် page ပေါ်မှာ **Download** ခလုတ် ပေါ်စေချင်ရင် -
1. GitHub မှာ repository တစ်ခုဖန်တီးပြီး **Releases → Create a new release** ကိုသွားပါ။
2. Android Studio ရဲ့ **Build → Build APK(s)** ကနေ ထွက်လာတဲ့ `app/build/outputs/apk/debug/app-debug.apk` ကို **`CoupleNumber.apk`** လို့ နာမည်ပြောင်းပြီး release မှာ ပူးတွဲပါ။ Publish လုပ်ပါ။
3. `hosting/join.html` နဲ့ `hosting/index.html` ထဲက `DOWNLOAD_URL` မှာ `YOUR-USER` နဲ့ `YOUR-REPO` နေရာကို ကိုယ့် GitHub username နဲ့ repository နာမည်ထည့်ပါ။
   ဥပမာ `https://github.com/ddmin/couple-number/releases/latest/download/CoupleNumber.apk`
4. `firebase deploy --only hosting` ပြန် run ပါ။
- APK အသစ်ထုတ်တိုင်း release အသစ်လုပ်ပြီး ဖိုင်နာမည် `CoupleNumber.apk` ကို အတူတူထားရင် လင့်ခ်ပြောင်းစရာမလိုပါဘူး။
- APK ကို **အမြဲ ကိုယ့်ကွန်ပျူတာတစ်လုံးတည်းကနေ** build လုပ်ပါ (signing key တူမှ update အပေါ်ထပ် install လို့ရပြီး https link လည်း ဆက်အလုပ်လုပ်ပါမယ်)။
- Download လုပ်တဲ့သူက "Install unknown apps" ကို ခွင့်ပြုပေးရပါမယ်။
