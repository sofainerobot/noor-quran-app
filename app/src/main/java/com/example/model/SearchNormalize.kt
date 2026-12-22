package com.example.model

/**
 * Shared Arabic-aware search normalisation for every in-app search
 * (Names of Allah, prophets, surahs, reciters...): strips tashkeel and
 * tatweel, unifies hamza/ة/ى forms and Latin accents, so typing «القدوس»
 * finds «الْقُدُّوسُ» and partial names match.
 */
object SearchNormalize {

    // Precompiled once: normalize() runs per search item/keystroke.
    private val combiningMarks = Regex("\\p{Mn}+")
    private val nonWord = Regex("[^\\p{L}\\p{N} ]")
    private val whitespace = Regex("\\s+")

    fun normalize(s: String): String {
        val plain = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
            .replace(combiningMarks, "")
        val sb = StringBuilder(plain.length)
        for (ch in plain.lowercase()) {
            when (ch) {
                'أ', 'إ', 'آ' -> sb.append('ا')
                'ة' -> sb.append('ه')
                'ى' -> sb.append('ي')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                in '٠'..'٩' -> sb.append('0' + (ch - '٠'))
                in '۰'..'۹' -> sb.append('0' + (ch - '۰'))
                'ـ' -> {}
                in 'ً'..'ٟ' -> {}
                else -> sb.append(ch)
            }
        }
        return sb.toString().replace(nonWord, " ")
            .replace(whitespace, " ").trim()
    }

    /** Partial match of [query] against any of [fields], with and without
     *  the definite article («قدوس» and «القدوس» both match). */
    fun matches(query: String, vararg fields: String): Boolean =
        matchesNormalized(query, fields.joinToString(" ") { normalize(it) })

    /** Pre-normalised search text for a list item, built once and reused on
     *  every keystroke instead of re-normalising long texts each time. */
    fun indexText(vararg fields: String): String = fields.joinToString(" ") { normalize(it) }

    fun matchesNormalized(query: String, normalizedIndexText: String): Boolean {
        val q = normalize(query)
        if (q.isEmpty()) return true
        if (normalizedIndexText.contains(q)) return true
        // Token-wise: «سورة الكهف» must find الكهف (the word سورة is not
        // part of the indexed name), and every typed word must match,
        // with or without the definite article («كهف» / «الكهف»).
        val tokens = q.split(" ").filter { it.isNotEmpty() && it != "سوره" && it != "surah" }
        if (tokens.isEmpty()) return true
        return tokens.all { token ->
            normalizedIndexText.contains(token) ||
                (token.startsWith("ال") && token.length > 3 &&
                    normalizedIndexText.contains(token.substring(2))) ||
                normalizedIndexText.contains("ال$token")
        }
    }
}
