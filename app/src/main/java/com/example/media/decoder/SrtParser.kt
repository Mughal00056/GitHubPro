package com.example.media.decoder

import com.example.data.models.SubtitleCue
import java.util.Locale

object SrtParser {
    private val timeLineRegex = Regex("""(\d{2}:\d{2}:\d{2}[,\.]\d{3})\s*-->\s*(\d{2}:\d{2}:\d{2}[,\.]\d{3})""")

    fun parse(raw: String): List<SubtitleCue> {
        val blocks = raw.replace("\r\n", "\n").trim().split(Regex("\n\\s*\n"))
        val result = mutableListOf<SubtitleCue>()
        blocks.forEachIndexed { idx, block ->
            val lines = block.lines().map { it.trim() }.filter { it.isNotEmpty() }
            if (lines.isEmpty()) return@forEachIndexed
            val matchIndex = lines.indexOfFirst { timeLineRegex.containsMatchIn(it) }
            if (matchIndex < 0) return@forEachIndexed
            val m = timeLineRegex.find(lines[matchIndex]) ?: return@forEachIndexed
            val indexNum = lines.getOrNull(matchIndex - 1)?.toIntOrNull() ?: (idx + 1)
            val startMs = parseTimestamp(m.groupValues[1])
            val endMs = parseTimestamp(m.groupValues[2])
            val text = lines.drop(matchIndex + 1).joinToString("\n")
            if (text.isNotBlank()) {
                result.add(SubtitleCue(index = indexNum, startMs = startMs, endMs = endMs, text = text))
            }
        }
        return result
    }

    fun serialize(cues: List<SubtitleCue>): String {
        return cues.mapIndexed { i, cue ->
            val num = if (cue.index > 0) cue.index else (i + 1)
            "$num\n${formatTimestamp(cue.startMs)} --> ${formatTimestamp(cue.endMs)}\n${cue.text}"
        }.joinToString("\n\n")
    }

    private fun parseTimestamp(ts: String): Long {
        val clean = ts.replace(',', '.')
        val parts = clean.split(":", ".")
        if (parts.size != 4) return 0L
        val h = parts[0].toLongOrNull() ?: 0L
        val m = parts[1].toLongOrNull() ?: 0L
        val s = parts[2].toLongOrNull() ?: 0L
        val ms = parts[3].toLongOrNull() ?: 0L
        return ((h * 3600L + m * 60L + s) * 1000L) + ms
    }

    private fun formatTimestamp(ms: Long): String {
        val clamped = ms.coerceAtLeast(0L)
        val totalSec = clamped / 1000L
        val h = totalSec / 3600L
        val m = (totalSec % 3600L) / 60L
        val s = totalSec % 60L
        val milli = clamped % 1000L
        return String.format(Locale.US, "%02d:%02d:%02d,%03d", h, m, s, milli)
    }
}
