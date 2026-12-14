package com.digitalshield.app.analysis

import org.junit.Assert.assertEquals
import org.junit.Test

class LanguageDetectorTest {

    @Test
    fun detectsArabicScript() {
        assertEquals(Language.ARABIC, LanguageDetector.detect("أرسل لي صورتك"))
    }

    @Test
    fun detectsLatinDarija() {
        assertEquals(Language.DARIJA_LATIN, LanguageDetector.detect("Matgol l walidik w khalli hadchi binatna"))
    }

    @Test
    fun detectsFrench() {
        assertEquals(Language.FRENCH, LanguageDetector.detect("Je vais te tuer demain à la sortie"))
    }

    @Test
    fun detectsEnglish() {
        assertEquals(Language.ENGLISH, LanguageDetector.detect("Nobody likes you and you should stay home"))
    }

    @Test
    fun emptyTextIsUnknown() {
        assertEquals(Language.UNKNOWN, LanguageDetector.detect(""))
    }
}
