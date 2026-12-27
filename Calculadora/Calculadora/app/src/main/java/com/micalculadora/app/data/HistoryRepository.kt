package com.micalculadora.app.data

import android.content.Context
import com.micalculadora.app.domain.AngleMode

/** Un cálculo guardado, en el formato interno de las expresiones. */
data class HistoryEntry(
    val id: Long,
    val expression: String,
    val result: String,
    val angleMode: AngleMode,
)

interface HistoryRepository {
    /** Del más reciente al más antiguo. */
    fun load(): List<HistoryEntry>
    fun save(entries: List<HistoryEntry>)
}

/** Texto plano: un cálculo por línea y los campos separados por tabulador. */
object HistoryCodec {
    fun encode(entries: List<HistoryEntry>): String = entries.joinToString("\n") {
        listOf(it.id, it.angleMode.name, it.expression, it.result).joinToString("\t")
    }

    /** Las líneas dañadas se ignoran en lugar de cerrar la app. */
    fun decode(text: String): List<HistoryEntry> = text.lineSequence().mapNotNull { line ->
        val fields = line.split('\t')
        if (fields.size != 4) return@mapNotNull null
        val id = fields[0].toLongOrNull() ?: return@mapNotNull null
        val mode = AngleMode.entries.firstOrNull { it.name == fields[1] } ?: return@mapNotNull null
        HistoryEntry(id, fields[2], fields[3], mode)
    }.distinctBy { it.id }.toList()
}

class PreferencesHistoryRepository(context: Context) : HistoryRepository {
    private val preferences = context.getSharedPreferences("historial", Context.MODE_PRIVATE)

    override fun load(): List<HistoryEntry> =
        HistoryCodec.decode(preferences.getString(KEY, null).orEmpty())

    override fun save(entries: List<HistoryEntry>) {
        preferences.edit().putString(KEY, HistoryCodec.encode(entries)).apply()
    }

    private companion object {
        const val KEY = "calculos"
    }
}
