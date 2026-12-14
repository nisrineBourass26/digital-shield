package com.digitalshield.app.analysis

import java.text.Normalizer

/** Makes messy chat text comparable: lowercase, no accents, no punctuation, Arabic letter variants unified. */
object TextNormalizer {
    private val marks = Regex("\\p{M}+")
    private val repeatedLetters = Regex("(\\p{L})\\1{2,}")
    private val notWordChars = Regex("[^\\p{L}\\p{N}\\s]")
    private val spaces = Regex("\\s+")
    private val sentenceEnd = Regex("[.!?\\n\\u061F\\u2026]+")

    fun normalize(input: String): String {
        var s = input.lowercase()
        s = Normalizer.normalize(s, Normalizer.Form.NFD).replace(marks, "")
        s = s.replace('\u0623', '\u0627')
            .replace('\u0625', '\u0627')
            .replace('\u0622', '\u0627')
            .replace('\u0649', '\u064A')
            .replace('\u0629', '\u0647')
            .replace("\u0640", "")
        s = s.replace(repeatedLetters, "\$1")
        s = s.replace(notWordChars, " ")
        return s.replace(spaces, " ").trim()
    }

    /** Splits a conversation into sentences/lines, each one normalized. */
    fun segments(input: String): List<String> =
        input.split(sentenceEnd).map { normalize(it) }.filter { it.isNotEmpty() }
}
