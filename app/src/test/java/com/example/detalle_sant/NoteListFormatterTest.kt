package com.example.detalle_sant

import com.example.detalle_sant.util.NoteEditorState
import com.example.detalle_sant.util.NoteListFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class NoteListFormatterTest {

    @Test
    fun testCompleteUserFlowActivateListThenDeactivateAndContinueNormalText() {
        // 1. Campo vacío -> Activar lista
        var state = NoteListFormatter.enableNumberedList(NoteEditorState(""))
        assertEquals("1) ", state.text)
        assertEquals(3, state.cursorPosition)

        // 2. Escribir "Foco" y presionar Enter
        val typedFoco = NoteEditorState("1) Foco", 7)
        val pressedEnter1 = NoteEditorState("1) Foco\n", 8)
        state = NoteListFormatter.onTextChanged(typedFoco, pressedEnter1, isListModeEnabled = true)
        assertEquals("1) Foco\n2) ", state.text)
        assertEquals(11, state.cursorPosition)

        // 3. Escribir "Cinta" y presionar Enter
        val typedCinta = NoteEditorState("1) Foco\n2) Cinta", 16)
        val pressedEnter2 = NoteEditorState("1) Foco\n2) Cinta\n", 17)
        state = NoteListFormatter.onTextChanged(typedCinta, pressedEnter2, isListModeEnabled = true)
        assertEquals("1) Foco\n2) Cinta\n3) ", state.text)
        assertEquals(20, state.cursorPosition)

        // 4. Escribir "Gabinete" y desactivar lista
        val typedGabinete = NoteEditorState("1) Foco\n2) Cinta\n3) Gabinete", 28)
        state = NoteListFormatter.disableNumberedList(typedGabinete)
        assertEquals("1) Foco\n2) Cinta\n3) Gabinete\n", state.text)
        assertEquals(29, state.cursorPosition)

        // 5. Escribir texto normal y presionar Enter con la lista desactivada
        val normalText = NoteEditorState("1) Foco\n2) Cinta\n3) Gabinete\nSigue escribiendo la nota")
        val normalEnter = NoteEditorState("1) Foco\n2) Cinta\n3) Gabinete\nSigue escribiendo la nota\n")
        state = NoteListFormatter.onTextChanged(normalText, normalEnter, isListModeEnabled = false)
        assertEquals("1) Foco\n2) Cinta\n3) Gabinete\nSigue escribiendo la nota\n", state.text)
    }

    @Test
    fun testDisableRemovesPendingEmptyNumberedPrefix() {
        // Usuario presionó Enter después de "3) Gabinete" generando "4) ", luego desactiva lista
        val pendingState = NoteEditorState("1) Foco\n2) Cinta\n3) Gabinete\n4) ")
        val disabled = NoteListFormatter.disableNumberedList(pendingState)

        assertEquals("1) Foco\n2) Cinta\n3) Gabinete\n", disabled.text)
        assertEquals(disabled.text.length, disabled.cursorPosition)
    }

    @Test
    fun testActivateThenImmediatelyDisableOnEmptyFieldRestoresEmptyText() {
        val enabled = NoteListFormatter.enableNumberedList(NoteEditorState(""))
        assertEquals("1) ", enabled.text)

        val disabled = NoteListFormatter.disableNumberedList(enabled)
        assertEquals("", disabled.text)
        assertEquals(0, disabled.cursorPosition)
    }

    @Test
    fun testActivateAfterExistingNormalTextStartsNewNumberedListOnNextLine() {
        val existing = NoteEditorState("Materiales utilizados:")
        val enabled = NoteListFormatter.enableNumberedList(existing)

        assertEquals("Materiales utilizados:\n1) ", enabled.text)
        assertEquals(enabled.text.length, enabled.cursorPosition)
    }

    @Test
    fun testReactivateAfterNormalTextStartsFreshListAtOne() {
        val existing = NoteEditorState("1) Foco\n2) Cinta\nSigue escribiendo la nota")
        val enabled = NoteListFormatter.enableNumberedList(existing)

        assertEquals("1) Foco\n2) Cinta\nSigue escribiendo la nota\n1) ", enabled.text)
        assertEquals(enabled.text.length, enabled.cursorPosition)
    }

    @Test
    fun testReactivateOnEmptyLineRightBelowNumberedItemContinuesSequence() {
        val existing = NoteEditorState("1) Foco\n2) Cinta\n")
        val enabled = NoteListFormatter.enableNumberedList(existing)

        assertEquals("1) Foco\n2) Cinta\n3) ", enabled.text)
        assertEquals(enabled.text.length, enabled.cursorPosition)
    }

    @Test
    fun testImeAutocorrectWithEnterInSingleEditStillAutoIncrements() {
        // Simula Gboard corrigiendo "Foc" -> "Foco" y agregando "\n" en un solo callback
        val prev = NoteEditorState("1) Foc", 6)
        val curr = NoteEditorState("1) Foco\n", 8)
        val result = NoteListFormatter.onTextChanged(prev, curr, isListModeEnabled = true)

        assertEquals("1) Foco\n2) ", result.text)
        assertEquals(11, result.cursorPosition)
    }

    @Test
    fun testBackspaceDoesNotReinsertNumberPrefix() {
        val prev = NoteEditorState("1) Foco\n2) ", 11)
        val curr = NoteEditorState("1) Foco\n2)", 10)
        val result = NoteListFormatter.onTextChanged(prev, curr, isListModeEnabled = true)

        assertEquals("1) Foco\n2)", result.text)
        assertEquals(10, result.cursorPosition)
    }

    @Test
    fun testMultiLinePasteIsNotCorruptedWhenListModeIsActive() {
        val prev = NoteEditorState("1) Foco", 7)
        val pasted = NoteEditorState("1) Foco\nLinea A\nLinea B\nLinea C")
        val result = NoteListFormatter.onTextChanged(prev, pasted, isListModeEnabled = true)

        assertEquals(pasted.text, result.text)
    }
}
