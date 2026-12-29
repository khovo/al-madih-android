package com.lastwave.app.almadih

import java.util.Locale

/** Amharic or English, following the language chosen in Settings. */
fun tr(am: String, en: String): String = if (Locale.getDefault().language == "en") en else am

// What listeners see never calls this audio a song or music.
private val NOT_SHOWN = Regex(
    "[(\\[{]?\\s*\\b(official\\s+)?(music|songs?)\\b(\\s*(video|vedio|audio|clip)s?\\b)?\\s*[)\\]}]?|ዘፈ[ንኖ]\\S*",
    RegexOption.IGNORE_CASE,
)

fun shownTitle(title: String): String = title.replace(NOT_SHOWN, " ")
    .replace(Regex("\\(\\s*\\)|\\[\\s*]"), " ")
    .replace(Regex("(\\|\\s*){2,}"), "| ")
    .replace(Regex("\\s+"), " ")
    .trim(' ', '|', '/', '-', '–', '—', ':', '.')
    .ifBlank { title }

/** The approved munshids, found by name in a title. */
enum class Artist(private val am: String, private val en: String, pattern: String) {
    MUAZ("ሙዓዝ ሐቢብ", "Muaz Habib", "ሙ[ዓአዐ]ዝ|mu\\W?a[sz]+\\b|muaz"),
    AMIR("አሚር ሁሴን", "Amir Hussen", "[አዐ]ሚር\\s*(ሁሴን|ሁሤን)|amir\\s*huss"),
    SELEHADIN("ሰለሀዲን ሁሴን", "Selehadin Hussen", "[ሰሠሶ][ለላ][ሀሁሃሐ]?ዲን|se?l[ae]h\\W?[ae]?d+[iy]n|salah\\W?ud"),
    TOFIK("ቶፊቅ ዩሱፍ", "Tofik Yusuf", "ቶፊቅ|ተውፊቅ|tow?fi[kq]|tew?fi[kq]"),
    FUAD_MELKA("ፉአድ መልካ", "Fuad Melka", "መልካ(?!ም)|melka(?!m)"),
    HUSNI("ሁስኒ ሱልጣን", "Husni Sultan", "[ሁሑ][ሰስ]ኒ|husn[iy]"),
    AWEL("መሀመድ አወል", "Mohammed Awel", "አወል|awol|awel|awole"),
    SUALIH("ሷሊህ ሙሐመድ", "Sualih Muhammed", "[ሷሶ]ሊ[ህሕ]|sualih|salih\\b"),
    MEHFUZ("መሕፉዝ ዐብዱ", "Mehfuz Abdu", "[መማ][ሐሀህ]ፉዝ|m[ae]h?fuz"),
    ESAM("ኢሳም አህመድ", "Esam Ahmed", "ኢ[ሳሷ]ም|esam|isam"),
    FUAD_SHEMSU("ፉአድ ሸምሱ", "Fuad Shemsu", "ፉ[አዓ]ድ\\s*ሸምሱ|fuad\\s*shemsu"),
    SEID("ሰኢድ ሙዘሚል", "Seid Muzemil", "ሙዘሚል|muzemil"),
    IDRIS("ኢድሪስ ማሕሙድ", "Idris Mahmud", "ኢድሪስ|idris|edris"),
    ANWAR("አንዋር አል ቡርዳ", "Anwar Al Burda", "አንዋር\\s*አል|anwar\\s*al"),
    ABDULKERIM("አብዱከሪም ጀማል", "Abdulkerim Jemal", "አብዱ[ልል]?ከሪም|abdu\\W?l?kerim"),
    MUSEMA("ሙሐመድ ሙሰማ", "Muhammed Musema", "ሙሰማ|musema"),
    ABDURAHMAN("ሸህ አብዱረህማን ጅማ", "Sheh Abdurahman Jimma", "አብዱረህማን.*ጅማ|abdurah?man.*jimma|jimma.*abdurah?man"),
    ZUL_MEJID("ዙል መጂድ", "Zul Mejid", "ዙል\\s*መጂድ|zul\\s*mejid"),
    WARIDA("ዋሪዳ", "Warida", "ዋሪዳ|warida"),
    BILAL("ቢላል ፋሪስ", "Bilal Faris", "ቢላል\\s*ፋሪስ|bilal\\s*faris");

    private val pattern = Regex(pattern, RegexOption.IGNORE_CASE)
    val label: String get() = tr(am, en)

    fun sings(track: MenzumaTrack): Boolean = pattern.containsMatchIn(track.title)
}
