package com.example.detalle_sant.util

/**
 * Representa el estado de texto y posición del cursor dentro del editor de notas.
 * Se mantiene desacoplado de Jetpack Compose para permitir pruebas unitarias puras en JVM.
 */
data class NoteEditorState(
    val text: String,
    val cursorPosition: Int = text.length
)

/**
 * Motor de formato para el modo de lista numerada autoincrementable en notas (1), 2), 3)...).
 *
 * Reglas principales:
 * - Al activar la lista, inserta automáticamente el prefijo numérico inicial (o continúa si está justo debajo de un ítem).
 * - Mientras esté activa, presionar Enter incrementa automáticamente la numeración.
 * - Al desactivar la lista, limpia cualquier prefijo vacío pendiente y permite continuar escribiendo texto normal sin numeración.
 */
object NoteListFormatter {

    private val numberedLineRegex = Regex("^(\\s*)(\\d+)\\)\\s*(.*)$")
    private val emptyNumberedLineRegex = Regex("^\\s*\\d+\\)\\s*$")

    /**
     * Activa el modo de lista numerada ajustando el texto y la posición del cursor.
     */
    fun enableNumberedList(state: NoteEditorState): NoteEditorState {
        val text = state.text
        val cursor = state.cursorPosition.coerceIn(0, text.length)

        if (text.isEmpty()) {
            val prefix = "1) "
            return NoteEditorState(text = prefix, cursorPosition = prefix.length)
        }

        val lineStart = findLineStart(text, cursor)
        val lineEnd = findLineEnd(text, cursor)
        val currentLine = text.substring(lineStart, lineEnd)

        // Si la línea actual ya es un elemento numerado, mantenerlo intacto
        val existingMatch = numberedLineRegex.matchEntire(currentLine)
        if (existingMatch != null) {
            val prefixLength = currentLine.indexOf(')') + 1
            val minCursorAfterPrefix = (lineStart + prefixLength + 1).coerceAtMost(lineEnd)
            val targetCursor = if (cursor < minCursorAfterPrefix) minCursorAfterPrefix else cursor
            return NoteEditorState(text = text, cursorPosition = targetCursor)
        }

        // Si la línea actual está vacía o solo tiene espacios
        if (currentLine.isBlank()) {
            val (indent, nextNumber) = resolveNextNumberFromPreviousLine(text, lineStart)
            val prefix = "$indent$nextNumber) "
            val newText = text.substring(0, lineStart) + prefix + text.substring(lineEnd)
            return NoteEditorState(text = newText, cursorPosition = lineStart + prefix.length)
        }

        // Si la línea actual ya contiene texto normal, iniciar la nueva lista en la línea siguiente
        val insertion = "\n1) "
        val newText = text.substring(0, cursor) + insertion + text.substring(cursor)
        return NoteEditorState(text = newText, cursorPosition = cursor + insertion.length)
    }

    /**
     * Desactiva el modo de lista numerada dejando el editor listo para texto normal sin numeración.
     */
    fun disableNumberedList(state: NoteEditorState): NoteEditorState {
        val text = state.text
        val cursor = state.cursorPosition.coerceIn(0, text.length)

        if (text.isEmpty()) {
            return NoteEditorState(text = "", cursorPosition = 0)
        }

        val lineStart = findLineStart(text, cursor)
        val lineEnd = findLineEnd(text, cursor)
        val currentLine = text.substring(lineStart, lineEnd)

        // Caso 1: La línea actual es un prefijo numérico vacío (ej. "4) "), eliminarlo para escribir normal
        if (emptyNumberedLineRegex.matches(currentLine)) {
            val newText = text.substring(0, lineStart) + text.substring(lineEnd)
            return NoteEditorState(text = newText, cursorPosition = lineStart)
        }

        // Caso 2: El cursor está al final de un elemento numerado con contenido (ej. "3) Gabinete")
        // Insertar un salto de línea limpio para continuar escribiendo la nota normal debajo
        if (numberedLineRegex.matches(currentLine) && cursor == text.length) {
            val newText = "$text\n"
            return NoteEditorState(text = newText, cursorPosition = newText.length)
        }

        return NoteEditorState(text = text, cursorPosition = cursor)
    }

    /**
     * Procesa un cambio de texto mientras el usuario escribe en el campo de notas.
     * Si el modo lista está activo y se insertó un salto de línea (Enter), añade automáticamente
     * el siguiente número en la nueva línea.
     */
    fun onTextChanged(
        previous: NoteEditorState,
        current: NoteEditorState,
        isListModeEnabled: Boolean
    ): NoteEditorState {
        if (!isListModeEnabled) return current

        val cursor = current.cursorPosition.coerceIn(0, current.text.length)
        val prevNewlines = previous.text.count { it == '\n' }
        val currNewlines = current.text.count { it == '\n' }

        // Solo actuar cuando se inserta exactamente un salto de línea justo antes del cursor
        // (soporta Enter normal y autocompletado + Enter de teclados Android como Gboard)
        if (currNewlines != prevNewlines + 1 || cursor <= 0 || current.text[cursor - 1] != '\n') {
            return current
        }

        val prevLineEnd = cursor - 1
        val prevLineStart = findLineStart(current.text, prevLineEnd)
        val prevLine = current.text.substring(prevLineStart, prevLineEnd)

        val match = numberedLineRegex.matchEntire(prevLine)
        val prefix = if (match != null) {
            val indent = match.groupValues[1]
            val number = match.groupValues[2].toIntOrNull() ?: 0
            "$indent${number + 1}) "
        } else {
            "1) "
        }

        val afterCursor = current.text.substring(cursor)
        val cleanedAfterCursor = if (afterCursor.startsWith(" ")) afterCursor.removePrefix(" ") else afterCursor
        val newText = current.text.substring(0, cursor) + prefix + cleanedAfterCursor
        return NoteEditorState(
            text = newText,
            cursorPosition = cursor + prefix.length
        )
    }

    private fun resolveNextNumberFromPreviousLine(text: String, currentLineStart: Int): Pair<String, Int> {
        if (currentLineStart <= 0) return "" to 1
        val prevLineEnd = currentLineStart - 1
        val prevLineStart = findLineStart(text, prevLineEnd)
        val prevLine = text.substring(prevLineStart, prevLineEnd)
        val match = numberedLineRegex.matchEntire(prevLine)
        return if (match != null) {
            val indent = match.groupValues[1]
            val prevNumber = match.groupValues[2].toIntOrNull() ?: 0
            indent to (prevNumber + 1)
        } else {
            "" to 1
        }
    }

    private fun findLineStart(text: String, position: Int): Int {
        if (position <= 0) return 0
        val idx = text.lastIndexOf('\n', startIndex = (position - 1).coerceAtLeast(0))
        return if (idx == -1) 0 else idx + 1
    }

    private fun findLineEnd(text: String, position: Int): Int {
        if (position >= text.length) return text.length
        val idx = text.indexOf('\n', startIndex = position)
        return if (idx == -1) text.length else idx
    }
}
