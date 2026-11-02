package com.example.detalle_sant.util

/**
 * Utility for formatting and normalizing note/comment text for PDF generation.
 * Reconnects words split by hyphens and joins artificial or soft line wraps,
 * allowing paragraphs and descriptions to flow naturally across the full width
 * of the PDF document while strictly preserving intentional bullets, numbered items,
 * headers, costs, totals, and blank lines.
 */
object PdfNoteFormatter {

    private val bulletPattern = Regex("^\\s*(\\d+[\\.\\-\\)]|[\\-\\*•–—])\\s*.*")
    private val keywordHeaderPattern = Regex("^(?i)\\s*(total|costo|precio|subtotal|nota|comentario|observaci[oó]n|fecha|atenci[oó]n)\\s*[:\\-].*")
    private val totalLinePattern = Regex("^(?i)\\s*total\\b.*")
    private val amountOnlyPattern = Regex("^\\s*(\\d+([\\.,]\\d+)?\\s*(bs|bs\\.|bob|\\$|usd)?)\\s*$", RegexOption.IGNORE_CASE)
    private val hyphenatedEndPattern = Regex(".*[a-zA-ZáéíóúÁÉÍÓÚñÑ]\\-$")

    /**
     * Normalizes a multiline note by reconnecting words split by hyphens and
     * joining artificial/soft line wraps that belong to the same sentence or paragraph,
     * while preserving structural items like bullets, numbered lists, keywords, and blank lines.
     */
    fun normalizeNote(rawText: String): String {
        if (rawText.isBlank()) return ""
        val normalizedEndings = rawText.replace("\r\n", "\n").replace("\r", "\n")
        val lines = normalizedEndings.split("\n")

        val resultLines = mutableListOf<String>()
        var currentAccumulator = StringBuilder()

        for (rawLine in lines) {
            val trimmedLine = rawLine.trim()

            if (trimmedLine.isEmpty()) {
                if (currentAccumulator.isNotEmpty()) {
                    resultLines.add(currentAccumulator.toString().trim())
                    currentAccumulator = StringBuilder()
                }
                resultLines.add("")
                continue
            }

            if (currentAccumulator.isEmpty()) {
                currentAccumulator.append(trimmedLine)
                continue
            }

            val currentStr = currentAccumulator.toString().trimEnd()

            // Check if current line ends with a hyphenated word (e.g. "revisi-")
            if (hyphenatedEndPattern.matches(currentStr) && trimmedLine.firstOrNull()?.isLetter() == true) {
                // Reconnect hyphenated word: remove hyphen and append directly
                currentAccumulator.setLength(currentAccumulator.length - 1)
                currentAccumulator.append(trimmedLine)
                continue
            }

            // Check if upcoming line is a distinct structural item that must NOT be joined
            val isNextAnItem = isStructuralItemStart(trimmedLine)
            val isCurrentHeaderOrPunctuation = isHeaderOrTerminal(currentStr)

            if (isNextAnItem || isCurrentHeaderOrPunctuation) {
                resultLines.add(currentStr)
                currentAccumulator = StringBuilder(trimmedLine)
            } else {
                // Continuation of the same sentence/paragraph
                currentAccumulator.append(" ").append(trimmedLine)
            }
        }

        if (currentAccumulator.isNotEmpty()) {
            resultLines.add(currentAccumulator.toString().trim())
        }

        return resultLines.joinToString("\n")
    }

    private fun isStructuralItemStart(line: String): Boolean {
        if (bulletPattern.matches(line)) return true
        if (keywordHeaderPattern.matches(line)) return true
        if (totalLinePattern.matches(line)) return true
        if (amountOnlyPattern.matches(line)) return true
        return false
    }

    private fun isHeaderOrTerminal(line: String): Boolean {
        if (line.endsWith(":")) return true
        // If line is a bullet header like "1. Fecha 09/10/26", don't join following text into the same line
        if (bulletPattern.matches(line)) return true
        if (keywordHeaderPattern.matches(line)) return true
        return false
    }
}
