# አዲሱ Al-Madih Android app (በ LastWave መሠረት)

ይህ **ዕቅድ ብቻ** ነው። ምንም app code አልተቀየረም። ምንም ነገር ይፋ አልሆነም።

## 1. በአጭሩ

- LastWave-Native ን ሙሉ code ወስደን ወደ Al-Madih እንቀይረዋለን (Kotlin + Compose፣ GPL-3.0)።
- **አዲስ ውሳኔ፦** የ app audio ከ **YouTube** ይመጣል (lyrics ጨምሮ)። R2 audio ለ **Bot** ነው። ዝርዝሩ ክፍል 12።
- **አዲስ ይፋ repo** እንከፍታለን። `khovo/al-madih` ግን **private ይቆያል** (ምክንያቱ ክፍል 8)።
- የድሮው Flutter code አይጠፋም።

**ማወቅ ያለብዎት፦** LastWave በጣም ትልቅ ነው (ወደ 280 ሺህ መስመር፣ test ጨምሮ)። የአሁኑ app ወደ 10 ሺህ ገደማ ነው። ኋላ ስህተት መፈለግ ይከብዳል።

## 2. የሚቀር እና የሚወጣ

**የሚቀር**
- ንድፉ፦ theme፣ liquid glass፣ እንቅስቃሴዎች
- ሙሉ player፣ mini player፣ queue፣ sleep timer
- YouTube ምንጭ (ፍለጋ፣ ማጫወት) እና lyrics ክፍሉ
- በስልክ ማውረድ (download)፣ playlist፣ ታሪክ፣ widget
- የድምፅ ማስተካከያ (በኋላ ሊቀነስ ይችላል)

**የሚወጣ**
- YouTube መለያ መግቢያ እና sync፣ video
- Spotify፣ JioSaavn፣ Last.fm/scrobbling፣ Discord presence
- ዘፈን ማወቂያ (recognition)፣ addon/plugin፣ skin ኮድ
- podcast፣ jam፣ casting፣ wrapped (በኋላ ከፈለግን)
- `wear` (ሰዓት)፣ `tv`፣ USB audio driver

**የግድ የሚወጣ (አደጋ አለው)**
- የእነሱ **Sentry** አድራሻ፦ code ውስጥ ተጽፏል። ካልወጣ የተጠቃሚዎቻችን ስህተት መረጃ ወደ እነሱ ይሄዳል።
- የእነሱ **update መፈለጊያ**፦ ከእነሱ GitHub ነው የሚፈልገው። ካልወጣ የእነሱን APK ሊያቀርብ ይችላል።
- የእነሱ ስም፣ icon፣ ምስሎች፣ የድጋፍ/ማህበራዊ ማገናኛዎች፣ ሌሎች ቁልፎች

## 3. ከኛ server ጋር ግንኙነት

አዲሱ app ያለውን `app-api` (Supabase) ይጠቀማል። አዲስ server አያስፈልግም።

- ዝርዝር፣ ፍለጋ፣ category፣ ተወዳጅ፣ ታሪክ፣ PDF፦ አሁን ያሉት መንገዶች
- መግቢያ፦ "Login with Telegram" (አሁን እንዳለው)
- Audio፦ ከ **YouTube** (የተፈቀዱ channel ዝርዝር ከ Supabase፤ ክፍል 12)
- ቁልፍ ወይም token **app ውስጥ አይገባም**

**መስተካከል ያለባቸው**
- የቪዲዮ ዝርዝር ሠንጠረዥ እና ለ admin channel መጨመሪያ ያስፈልጋል።
- ተወዳጅ እና ታሪክ አሁን ከ R2 track ጋር የተያያዙ ናቸው፤ YouTube ቪዲዮ እንዲይዙ መስተካከል አለባቸው። **የድሮ ተወዳጆች በራሳቸው ወደ YouTube አይዛወሩም።**
- **PDF መጽሐፍት** LastWave ውስጥ የሉም፤ አዲስ ገጽ እንጽፋለን።
- አማርኛ ቋንቋ መጨመር አለበት።

## 4. GPL-3.0 ግዴታዎች

(የሕግ ምክር አይደለም።)

- APK የሚያገኝ ሁሉ ሙሉ source code ማግኘት አለበት።
- አዲሱ app ም **GPL-3.0** ይሆናል።
- የእነሱን copyright ማስታወሻ እና `LICENSE` ፋይል አናጠፋም።
- "ከ LastWave-Native የተወሰደና የተቀየረ" ብለን ከቀኑ ጋር እንጽፋለን።
- **የራሳችን ስም፣ icon እና applicationId** እንጠቀማለን።
- ሌሎች የሚጠቀምባቸው library ዎች license ከ GPL ጋር መስማማቱን እናጣራለን።
- ሌሎችም የኛን code ወስደው መጠቀም ይችላሉ።

## 5. የድሮ ተጠቃሚዎች ማዘመን ይችላሉ?

**አዎ**፣ እነዚህ ሦስቱ ከተሟሉ፦

1. **applicationId ያው** `com.almadih.al_madih` ይሆናል።
2. **Signing key ያው** (አሁን በ GitHub secret `KEYSTORE_BASE64` ያለው)።
3. **versionCode ከድሮው ይበልጣል።** አሁን APK ዎቹ ወደ 1001–4001 ናቸው፤ አዲሱን ከ 10000 እንጀምራለን።

**Keystore፦** በእርስዎ ተቀምጧል (base64 keystore፣ ሁለቱ password እና alias)። ✅

በአዲሱ repo ሲፈጠር **እርስዎ** GitHub → Settings → Secrets and variables → Actions ውስጥ በእነዚህ ስሞች ያስገቧቸዋል (በ chat አይላኩ)፦
- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

ቁልፉ ከጠፋ ማንም ማዘመን አይችልም፤ ቅጂውን በደህና ያስቀምጡ።

**ካዘመኑ በኋላ**
- ተወዳጆች server ላይ ይቀራሉ፤ ግን R2 audio ስለሆኑ በአዲሱ app ላይታዩ ይችላሉ (ክፍል 3)።
- እንደገና Telegram መግባት ያስፈልጋል።
- በስልክ የወረዱ audio/PDF እንደገና መውረድ አለባቸው።
- በስልክ ብቻ የነበረ የፍለጋ እና የማዳመጥ ታሪክ ይጠፋል።
- **Android 7.0 እና በላይ** ይደገፋል፤ **Android 6 ብቻ** ይቀራል (የአሁኑ app Android 6+ ነው)። LastWave ለ Android 7–9 በ `-PminSdk=24` የተለየ "legacy" APK ይገነባል፤ እኛም እንደዚያ እንገነባለን። በአሮጌ ስልክ ላይ ሁሉም ነገር መሥራቱን በሙከራ እናረጋግጣለን።

## 6. አሁን app ያላቸው ሰዎች ምን ይሆናሉ?

የራሳቸው app ስልካቸው ላይ ስለሆነ code ማፍረስ አያጠፋውም። ግን ሁለት ዓይነት APK አለ፦

- **ከ `main` የተገነባ (የድሮ)፦** አሁንም ወደ Vercel/MongoDB ይሄዳል። አዳዲስ audio አያይም፤ ቦቱ ወደ Supabase ስለዞረ Telegram መግባትም መሥራት አይችልም።
- **ከ Claude branch የተገነባ (12-29)፦** ወደ Supabase ይሄዳል። ይሠራል። ለእነዚህ በ admin "min version" ቅንብር "አዘምኑ" ማሳየት ይቻላል።

**ምክር፦** አዲሱ እስኪደርስ ሞካሪዎቹ የአዲሱን (Supabase) APK ይጫኑ። አዲሱ እስኪዘጋጅ Vercel እና MongoDB ን አይዝጉ።

## 7. ምዕራፎች

እያንዳንዱ ምዕራፍ ሲያልቅ በስልክዎ ይሞክራሉ።

- **0. ዝግጅት (ትንሽ)፦** Flutter code ን `flutter-final` በሚል tag/branch ማስቀመጥ፤ keystore ማረጋገጥ፤ ስም እና icon፤ የተፈቀዱ channel ዝርዝር።
- **1. LastWave ን እንዳለ መገንባት (መካከለኛ)፦** አዲስ repo፣ ስም/icon/ID፣ የእነሱን Sentry እና update ማውጣት፣ APK።
- **2. የተፈቀዱ channel ብቻ (ትልቅ)፦** በ Supabase የቪዲዮ ዝርዝር፣ ፍለጋ፣ Home፤ ሌሎች መግቢያዎችን ሁሉ መዝጋት።
- **3. ትርፍ አገልግሎቶችን ማውጣት/ማሰናከል (ትልቅ)።**
- **4. መግቢያ፣ ተወዳጅ፣ playlist፣ R2 መጠባበቂያ (ትልቅ)።**
- **5. PDF መጽሐፍት (መካከለኛ–ትልቅ)።**
- **6. አማርኛ፣ ሙከራ፣ ማዘመኛ፣ ይፋ ማድረግ (መካከለኛ)።**

ከቀድሞው ዕቅድ **ያንሳል** (ማጫወቻውን መቀየር ስለማያስፈልግ)፣ ግን አሁንም **በጣም ትልቅ** ስራ ነው።

## 8. ከይፋ ማድረግ በፊት፦ የሚስጥር ምርመራ

ሁሉንም 120 commit ታሪክ በ pattern ፈትሻለሁ። ይህ ፍተሻ ሁሉንም ዓይነት ሚስጥር ማግኘቱ ዋስትና የለውም።

**የተገኘ**
- Telegram token፣ database password፣ API ቁልፍ፦ **አላገኘሁም**።
- `al-madih-api/.env.example`፦ የ private key ቅርጽ ብቻ ያለው ምሳሌ (ባዶ ነው)።
- `lib/main.dart`፦ Sentry DSN (ዝቅተኛ አደጋ)።
- `debug.keystore.base64`፣ `.build-outputs/app-debug.apk`፦ የማያስፈልጉ የ template ቅሪቶች (release ቁልፍ አይደሉም)።

**`khovo/al-madih` ን ይፋ ማድረግ የሌለብን ለምንድነው**
- ⚠️ **የ database backup ፋይሎች** በ GitHub Actions artifacts ውስጥ ተቀምጠዋል። Repo ይፋ ከሆነ ማንም GitHub የገባ ሰው **የተጠቃሚዎችን መረጃ ማውረድ ይችላል**።
- Actions log፣ የ commit email አድራሻዎች እና የውስጥ ሰነዶችም ይፋ ይሆናሉ።

ስለዚህ ይፋው **አዲስ ንጹህ repo** ብቻ ይሆናል።

## 9. ጥያቄዎችዎ

**ሀ) ሌላ chat repo እንዲያይ እንዴት ልፍቀድ?**
- GitHub ን በ https://claude.ai/connect-github ያገናኙ።
- Claude Code session ሲጀምሩ `khovo/al-madih` ን ይምረጡ። Session ከተጀመረ በኋላም repo እንዲጨምር መጠየቅ ይቻላል።

**ለ) በየሰከንዱ approve ማለት እንዳይኖር?**
- ከመጻፊያ ሳጥኑ አጠገብ ካለው mode ዝርዝር **Auto** ይምረጡ (ካለ)። ብዙውን ስራ ሳይጠይቅ ይሠራል።
- ሁሉንም ጥያቄ የሚያጠፋ mode በ cloud session የለም።
- የተወሰኑ ትዕዛዞችን ሁልጊዜ ለመፍቀድ በ repo `.claude/settings.json` ውስጥ `permissions.allow` ይጨመራል።
- አደገኛ ነገር (ማጥፋት፣ ገንዘብ) አሁንም ቢጠይቅ ይሻላል።

**ሐ) Open source ማድረግ?** ይቻላል፤ በአዲሱ repo (ምዕራፍ 6)። ይፋ ከማድረጌ በፊት እጠይቃለሁ።

## 10. እርስዎ መወሰን ያለብዎት

1. ~~Keystore~~ አለ (ክፍል 5)።
2. App ስም **Al-Madih** ነው (ተወስኗል)። Icon ተወስኗል (ክፍል 14)። የ repo ስም ይቀራል።
3. Android 6 ስልክ ያላቸው ቢቀሩ ችግር የለም?
4. ከላይ የሚወጡት ዝርዝር ውስጥ ማስቀረት የሚፈልጉት አለ?

## 11. LastWave ሲያዘምን የኛም እንዲዘምን

**ይቻላል፣ ግን በራሱ ሙሉ በሙሉ አይደለም።**

**እንዴት**
- የኛ repo የ LastWave **fork** ይሆናል (እነሱ "upstream")።
- በሳምንት አንዴ አዳዲስ ለውጦችን እናዋህዳለን (merge)።
- የሙከራ APK ይሠራል። እርስዎ ሞክረው ካፀደቁ በኋላ ብቻ ለተጠቃሚ ይወጣል።

**እውነተኛውን code ፈትሼ ያገኘሁት**
- በጣም በፍጥነት ይለወጣል፦ በ December ብቻ ከ1,100 በላይ commit።
- ባለፈው አንድ ወር `MusicPlayer.kt` 95 ጊዜ ተቀይሯል፤ እኛም የምንነካው ፋይል ነው። ስለዚህ **ግጭት (conflict) ብዙ ይሆናል**፤ እያንዳንዱን በእጅ መፍታት ያስፈልጋል።
- YouTube በ code ውስጥ ተጣብቋል፦ 36 ፋይል ቀጥታ ይጠቀመዋል፤ 178 ፋይል `videoId` ይጠቀማል።

**ግጭት ለመቀነስ**
- የኛን code በተለየ ፋይል/folder እንጽፋለን።
- `videoId` የሚለውን ስም አንቀይርም፤ የኛን audio id እናስገባበታለን።
- የሙዚቃ ምንጩን በአንድ ቦታ እንቀይራለን።
- የማንፈልጋቸውን ፋይሎች ከማጥፋት ይልቅ **እናሰናክላለን**።

**"ማሰናከል" የሚያስከፍለው**
- የማንጠቀምበት code እና library (innertubex) APK ውስጥ ሊቀር ይችላል፤ መጠኑን ገና አልለካሁም።
- YouTube ስለሚቀር `po_token.html` (የ YouTube ቁጥጥር ማለፊያ) ይቀራል (አደጋው ክፍል 12)።
- ኮዱ ቢሰናከልም Android manifest ላይ ያሉ service፣ link እና permission ይቀራሉ። እነዚህን ለይተን ማጥፋት አለብን።
- ከተፈቀዱ channel ውጪ ምንም እንደማይጫወት በሙከራ ማረጋገጥ አለብን።

**ደህንነት (አስፈላጊ)**
- የሌላ ሰው አዲስ code ስንወስድ አዲስ መከታተያ፣ አድራሻ ወይም አደገኛ ነገር ሊመጣ ይችላል። ከመውጣቱ በፊት ለውጡ ይመረመራል።
- የሳምንቱ የሙከራ build **እውነተኛውን signing key አያገኝም**፤ የሙከራ key ብቻ።

**License**
- የእነሱ ማስታወሻዎች ይቀራሉ፤ የኛ ለውጥ እና ቀኑ ይጻፋል።
- በየ merge ጊዜ `LICENSE` እና አዳዲስ library ዎች license ይጣራሉ።

**ምክር፦** መጀመሪያ app ውን እናስጨርስ። ከዚያ ሳምንታዊ ማዘመኛ እናስጀምራለን። ግጭቱ ከበዛ የሚያስፈልጉንን ማሻሻያዎች ብቻ መርጠን መውሰድ ይሻላል። **ምንም የጊዜ ሰሌዳ (schedule) ገና አልተዘጋጀም።**

## 12. ከ YouTube ማምጣት

**አደጋው (ማወቅ ያለብዎት)**
- LastWave የሚጠቀመው መንገድ የ YouTube ደንብን የሚጥስ ነው።
- በማንኛውም ቀን ሊበላሽ ይችላል፤ እስኪስተካከል app ውስጥ audio አይጫወትም።
- Google Play ላይ መውጣት አይችልም (እኛም GitHub ላይ ብቻ እንለቃለን)።
- የ audio ባለቤቶችን ፈቃድ መጠየቅ ያስፈልጋል።

**የተፈቀዱ channel ብቻ ማሳየት ይቻላል?**
- ይቻላል፤ ግን LastWave ውስጥ ይህ **የለም**፤ እኛ እንሠራዋለን።
- የ track መረጃው ውስጥ channel መለያ የለም፤ ስለዚህ የ YouTube ፍለጋን ማጣራት አስተማማኝ አይደለም።
- **የተሻለው፦** የተፈቀዱ channel/playlist ቪዲዮዎችን በ Supabase እንመዘግባለን። App የሚፈልገው **ከኛ ዝርዝር ብቻ** ነው፤ ማጫወቱ በ LastWave ማጫወቻ።
- ዝርዝሩን ለመሙላት የ YouTube Data API key ያስፈልጋል (server ውስጥ ብቻ፤ በ chat አይላክም)።
- መዘጋት ያለባቸው፦ Home feed፣ ፍለጋ፣ "ተመሳሳይ ዘፈን" autoplay፣ radio/mix፣ የ artist ገጾች፣ YouTube link መክፈት፣ playlist import።
- Download ለ YouTube audio እንዲዘጋ እመክራለሁ።

**Lyrics**
- LastWave ብዙ የ lyrics ምንጭ አለው።
- አንዱን (lrclib) "መንዙማ"፣ "ነሺዳ"፣ "menzuma"፣ "neshida amharic" ብዬ ፈለግሁ፦ **0 ውጤት**።
- ሌሎቹን አልሞከርኩም። YouTube caption ካለው ሊታይ ይችላል፤ በአማርኛ መንዙማ ላይ ግን አላረጋገጥኩም።
- **የአማርኛ መንዙማ lyrics ይኖራል ብለን አንቁጠር።** ኋላ ከታመነ ምንጭ እኛ ማስገባት እንችላለን።

**R2 audio**
- በውሳኔዎ ለ Bot ነው።
- **ውሳኔ፦** አዲሱ Al-Madih app ተገንብቶ እስኪሞከር ድረስ R2 audio ይቀመጣል።

**የተፈቀዱ channel (16፣ እርስዎ ያረጋገጡት)**

1. Al Faruk Multimedia Production: https://www.youtube.com/@alfarukmultimediaproduction
2. AL Faruq Tube: https://www.youtube.com/@ALFaruqTube
3. iNaya Records: https://www.youtube.com/@iNayaRecords
4. Warida Islamic Art Group: https://www.youtube.com/@WaridaIslamicArtGroup
5. Minber Records: https://www.youtube.com/@MinberRecords
6. Ethio Neshida & Menzuma: https://www.youtube.com/@EthioNeshidaMenzuma
7. Zaeferan Records: https://www.youtube.com/@zaeferarecords
8. Dana Production: https://www.youtube.com/@danatv6506
9. Aymen Records: https://www.youtube.com/@AymenRecords
10. Miskul meded: https://www.youtube.com/@miskul_meded
11. Muaz Habib: https://www.youtube.com/@MuazHabibofficial
12. AMIR HUSSEN - official: https://www.youtube.com/@AMIRHUSSENofficial
13. Tofik Yusuf: https://www.youtube.com/@TofikYusuf
14. Selehadin Hussen - official: https://www.youtube.com/@SelehadinHussenofficial
15. Fuad Melka official: https://www.youtube.com/@fuadmelkaofficial721
16. Husni Sultan official: https://www.youtube.com/@husnisultan

**ምርመራ (2026-12-29)**
- 16ቱም link እውነተኛ channel ይከፍታሉ፤ ስማቸውም ይዛመዳል።
- ያየሁት የቅርብ ጊዜ የቪዲዮ ርዕሶችን ብቻ ነው፤ አላዳመጥኩም።
- ⚠️ **Minber Records (5)፦** የቅርብ ቪዲዮዎቹ የ TV ፕሮግራሞች ናቸው (ዶኩሜንታሪ፣ ምግብ ዝግጅት)። "ነሺዳ" የሚል playlist አለው።
- ⚠️ **Dana Production (8)፦** አብዛኛው ዶኩሜንታሪ እና ውይይት ነው። ነሺዳ መሆኑ ከስሙ የሚታየው playlist "guzo Medrek 1 Nesheda" ነው።
- Al Faruk (1) ትርኢት እና ሐዲስ playlist ዎችም አሉት፤ የመንዙማ playlist ዎችም አሉት።
- ብዙዎቹ "ኸሚስ ምሽት ይጠብቁን" የሚሉ ማስታወቂያ ቪዲዮዎች አሏቸው፤ እነዚህ መጣራት አለባቸው።

**ውሳኔ (እርስዎ)፦** ከ Minber Records፣ Dana Production እና Al Faruk **የመንዙማ/ነሺዳ playlist ብቻ**፤ ሌሎቹ 13 ሙሉ channel።

**የሚወሰዱ playlist**

*Minber Records*
- ነሺዳ: https://www.youtube.com/playlist?list=PLio9U8zO_VeM2gal89XnHruxSl6R06OTd

*Dana Production*
- guzo Medrek 1 Nesheda: https://www.youtube.com/playlist?list=PLrVprD_j_WdsZJOAfnm5T9ndC7yliqxkF

*Al Faruk (25)*
- ፉአድ መሀመድ: https://www.youtube.com/playlist?list=PLfa3qAfSJSuc0TwMRn4DRomg1ZTtIhRgB
- ፉአድ መሀመድ (2): https://www.youtube.com/playlist?list=PLfa3qAfSJSueuoKRmxGlhNolGD413n54M
- ሷሊሕ ሙሀመድ: https://www.youtube.com/playlist?list=PLfa3qAfSJSue6KjXUmdKjHIoKW97BbNHk
- ኢሳም አህመድ: https://www.youtube.com/playlist?list=PLfa3qAfSJSudcnvwGsC9aj-hyGy5uxrBx
- አንዋር አልቡርዳ: https://www.youtube.com/playlist?list=PLfa3qAfSJSucdwhUhst7ApS2CYPSKkdZ5
- ሰለሀዲን ሁሴን: https://www.youtube.com/playlist?list=PLfa3qAfSJSuf0QkZTTMQ2M9Y_gm6mFrYd
- መሀመድ አወል ሳላህ: https://www.youtube.com/playlist?list=PLfa3qAfSJSuf3fpYfqxIs3QCA8-dsIBa0
- አሚር ሁሴን: https://www.youtube.com/playlist?list=PLfa3qAfSJSudNcQwxZwa0XZY3WaC-XzmH
- ሸይኽ በድሩዲን: https://www.youtube.com/playlist?list=PLfa3qAfSJSuegH1rs1PbxNdd-SYnQ0tsJ
- መሀመድ ሰኢድ: https://www.youtube.com/playlist?list=PLfa3qAfSJSueY8msNQT0KnN_fJwjv87JN
- ሙሀመድ ሙሰማ: https://www.youtube.com/playlist?list=PLfa3qAfSJSudUuDjKk2tx-Nrxvk_ruWb6
- መጅትይ የሐድራ ጀመአ: https://www.youtube.com/playlist?list=PLfa3qAfSJSucUZ6-hd_ZFU2sRZ7iYhImf
- አብዱከሪም ጀማል (የሰርግ ነሺዳ): https://www.youtube.com/playlist?list=PLfa3qAfSJSufPsIV0jSBFq9DiC2waOk01
- ሚፍታህ ሁሴን: https://www.youtube.com/playlist?list=PLfa3qAfSJSud3zDPayZFsf2Tn-x8ZSTrF
- የድሮ መንዙማዎች: https://www.youtube.com/playlist?list=PLfa3qAfSJSuc9RaoknlIZii6p658f_6m0
- ሙሐመዱል አሚን: https://www.youtube.com/playlist?list=PLfa3qAfSJSuc9WroQtmCVeaPpfypC4XNm
- ቢላል ፋሪስ: https://www.youtube.com/playlist?list=PLfa3qAfSJSue0i_856GXG2qgm7wEjedGG
- ማሕፉዝ ዐብዱ: https://www.youtube.com/playlist?list=PLfa3qAfSJSuf2Qs7JRNXT05EYGsMJClX9
- አብዱልሃሚድ አክመል: https://www.youtube.com/playlist?list=PLfa3qAfSJSue14-8t52sIdZwOnalcvk9B
- ኡመር ግላኝ: https://www.youtube.com/playlist?list=PLfa3qAfSJSuebYj2KVBOTy3KMVO49fitc
- ሙዓዝ ሐቢብ: https://www.youtube.com/playlist?list=PLfa3qAfSJSueoh4MyKZsfaSJEg42yrj8w
- ፉአድ ሸምሱ: https://www.youtube.com/playlist?list=PLfa3qAfSJSueNS6-0WEOZp9Rfzni0P8F_
- ሰኢድ ሼኽ ሙዘሚል: https://www.youtube.com/playlist?list=PLfa3qAfSJSudhat0xOBzvCYJp9rNOx5p2
- ኢድሪስ ማሕሙድ: https://www.youtube.com/playlist?list=PLfa3qAfSJSufegmdeWVF98fHBw-9GLraE
- መውሊድ መንዙማዎች: https://www.youtube.com/playlist?list=PLfa3qAfSJSue40d2qYlN2kxnS6xeBYcmX

**የተውኳቸው (Al Faruk)፦** MERHABEN SHOW፣ ሐዲሶች፣ Ramadan collection፣ "ዛድ 2" (የመድረክ ዝግጅት)፣ "all" (ሌላ ይዘት ተቀላቅሏል)።

**ማወቅ ያለብዎት**
- የተመረጡት በርዕስ እና በመጀመሪያዎቹ ጥቂት ቪዲዮዎች ነው፤ አላዳመጥኩም።
- በ playlist ውስጥም ማስታወቂያ፣ ተውኔት ወይም ንግግር አለ፤ በርዕስ እና በ admin መደበቂያ ማጣራት ያስፈልጋል።
- channel ው አዲስ audio ወደ playlist ካልጨመረ app ውስጥ አይገባም።
- ያየሁት የ playlist ገጹን የመጀመሪያ ክፍል ብቻ ነው።

## 13. ስርጭት

- App የሚለቀቀው **GitHub ላይ ብቻ** ነው (Google Play የለም)።

## 14. Icon እና logo

- **ውሳኔ፦** በ graphics designer የተሠራው የራስዎ logo (ጥቁር አረንጓዴ ዳራ፣ ነጭ ማይክሮፎን በ swoosh ውስጥ፣ ከታች አል-ማዲህ / AL-MADIH)።
- **ፋይል፦** `docs/brand/al-madih-logo.png` (1024×1024)። የአሁኑ Flutter app icon ገና አልተቀየረም።
- ካለ የ designer ምንጭ ፋይል (SVG/AI) ቢኖር የተሻለ ነው።
- **ውሳኔ፦** app icon **ሙሉው logo እንዳለ** (ከ አል-ማዲህ / AL-MADIH ጽሁፍ ጋር) ይሆናል።
- ማስታወሻ፦ Android icon ን በክብ ወይም በሌላ ቅርጽ ይቆርጣል። ጽሁፉ እንዳይቆረጥ ዳራው ላይ ቦታ እንተዋለን፤ በትንሽ icon ላይ ጽሁፉ ትንሽ ይታያል።
- ይፋ repo ውስጥ "ስሙ እና logo በ GPL ፈቃድ ውስጥ አይካተቱም" የሚል ማስታወሻ እንጨምራለን።
