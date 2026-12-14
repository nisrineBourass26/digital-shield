package com.digitalshield.app.analysis

/** Lightweight heuristic language guess. Good enough to label results; the rules work in every language anyway. */
object LanguageDetector {
    private val darijaWords = setOf(
        "wach", "dyal", "dyalek", "dyalk", "kifach", "bzaf", "walidik", "waldik", "ghadi", "gadi",
        "mzyan", "machi", "daba", "hadchi", "binatna", "khalli", "khelli", "matgol", "sifti",
        "katskon", "kolchi", "khouya", "sahbi"
    )
    private val frenchWords = setOf(
        "je", "tu", "te", "ton", "ta", "tes", "est", "les", "des", "pas", "ne", "vais", "suis", "ecole",
        "personne", "avec", "pour", "dans", "nous", "vous", "mais", "une", "salut", "merci", "demain",
        "soir", "notre", "envoie", "moi", "sur"
    )
    private val englishWords = setOf(
        "the", "you", "your", "i", "will", "is", "are", "to", "don", "nobody", "school", "it", "we",
        "and", "my", "of", "this", "that", "what", "tomorrow", "me", "send", "hey", "with"
    )
    private val arabiziToken = Regex("[a-z]*[3579][a-z]+")
    private val ordinal = Regex("\\d+(st|nd|rd|th)")

    fun detect(text: String): Language {
        val arabicCount = text.count { it in '\u0600'..'\u06FF' }
        val latinCount = text.count { it in 'a'..'z' || it in 'A'..'Z' }
        if (arabicCount > 0 && arabicCount >= latinCount) return Language.ARABIC

        val tokens = TextNormalizer.normalize(text).split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return Language.UNKNOWN

        val darijaHit = tokens.any { t ->
            t in darijaWords ||
                (t.length >= 4 && arabiziToken.matches(t) && !ordinal.matches(t))
        }
        if (darijaHit) return Language.DARIJA_LATIN

        val fr = tokens.count { it in frenchWords }
        val en = tokens.count { it in englishWords }
        return when {
            fr == 0 && en == 0 -> Language.UNKNOWN
            fr > en -> Language.FRENCH
            else -> Language.ENGLISH
        }
    }
}
