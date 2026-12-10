package com.example.detalle_sant

import com.example.detalle_sant.util.PdfNoteFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfNoteFormatterTest {

    @Test
    fun testReconnectionOfHyphenatedWords() {
        val input = """
            2.- fecha 22/10/26
            visita técnica revisi-
            on de pantalla
            50 bs.
        """.trimIndent()

        val result = PdfNoteFormatter.normalizeNote(input)

        assertTrue(result.contains("visita técnica revision de pantalla"))
        assertTrue(result.contains("2.- fecha 22/10/26"))
        assertTrue(result.contains("50 bs."))
    }

    @Test
    fun testJoiningOfPrematureLineWraps() {
        val input = """
            1.- fecha 09/10/26
            cambio de cable a la
            pantalla en el área d
            producción.
            150 bs
        """.trimIndent()

        val result = PdfNoteFormatter.normalizeNote(input)

        assertTrue(result.contains("cambio de cable a la pantalla en el área d producción."))
        assertTrue(result.contains("1.- fecha 09/10/26"))
        assertTrue(result.contains("150 bs"))
    }

    @Test
    fun testPreservesBulletItemsAndBlankLines() {
        val input = """
            1. Fecha 09/10/26
            Cambio de cable a la pantalla en el área
            de reproducción.

            Costo: 150 bs

            2.-Fecha 22/10/26
            Visita técnica revisión de pantalla

            Costo: 50 bs.

            TOTAL 400 bs
        """.trimIndent()

        val result = PdfNoteFormatter.normalizeNote(input)

        val lines = result.split("\n")
        assertEquals("1. Fecha 09/10/26", lines[0])
        assertEquals("Cambio de cable a la pantalla en el área de reproducción.", lines[1])
        assertEquals("", lines[2])
        assertEquals("Costo: 150 bs", lines[3])
        assertEquals("", lines[4])
        assertEquals("2.-Fecha 22/10/26", lines[5])
        assertEquals("Visita técnica revisión de pantalla", lines[6])
        assertEquals("", lines[7])
        assertEquals("Costo: 50 bs.", lines[8])
        assertEquals("", lines[9])
        assertEquals("TOTAL 400 bs", lines[10])
    }

    @Test
    fun testPreservesNumberedParenthesisListAndTrailingNote() {
        val input = """
            1) Foco
            2) Cinta
            3) Gabinete
            Sigue escribiendo la nota
        """.trimIndent()

        val result = PdfNoteFormatter.normalizeNote(input)
        val lines = result.split("\n")

        assertEquals(4, lines.size)
        assertEquals("1) Foco", lines[0])
        assertEquals("2) Cinta", lines[1])
        assertEquals("3) Gabinete", lines[2])
        assertEquals("Sigue escribiendo la nota", lines[3])
    }

    @Test
    fun testEmptyAndBlankNotes() {
        assertEquals("", PdfNoteFormatter.normalizeNote(""))
        assertEquals("", PdfNoteFormatter.normalizeNote("   \n\n  "))
    }
}
