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
4. Project overview မှာ **Android icon** နှိပ်ပြီး app ထည့်ပါ။ **Package name = `com.couplenumber.app`** (အတိအကျ)။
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
