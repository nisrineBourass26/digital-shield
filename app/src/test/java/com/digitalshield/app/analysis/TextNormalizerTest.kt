package com.digitalshield.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {

    @Test
    fun removesAccentsAndPunctuation() {
        assertEquals("ou es tu", TextNormalizer.normalize("Où es-tu ?"))
    }

    @Test
    fun collapsesElongatedLetters() {
        assertEquals("so", TextNormalizer.normalize("Soooo"))
    }

    @Test
    fun unifiesArabicHamzaVariants() {
        assertEquals("\u0627\u0631\u0633\u0644", TextNormalizer.normalize("\u0623\u0631\u0633\u0644"))
    }
}
