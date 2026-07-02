package com.example.controleacesso.util

import com.example.controleacesso.data.model.AccessRecord
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

object AccessFormatters {
    private val locale = Locale.forLanguageTag("pt-BR")
    private const val MAX_VISIT_DURATION_MILLIS = 4 * 60 * 60 * 1000L

    fun dateTime(timestamp: Long): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm", locale).format(Date(timestamp))
    }

    fun csvDateTime(timestamp: Long?): String {
        return timestamp?.let { dateTime(it) }.orEmpty()
    }

    fun elapsedTime(start: Long, end: Long? = null): String {
        val diff = max(0L, (end ?: System.currentTimeMillis()) - start)
        val totalMinutes = diff / 60000
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60

        return when {
            hours > 0 -> "${hours}h ${minutes}min"
            minutes > 0 -> "${minutes}min"
            else -> "menos de 1min"
        }
    }

    fun isOverLimit(record: AccessRecord, now: Long = System.currentTimeMillis()): Boolean {
        return record.saidaEm == null && now - record.entradaEm >= MAX_VISIT_DURATION_MILLIS
    }

    fun status(record: AccessRecord): String {
        return if (record.saidaEm == null) "Em visita" else "Finalizado"
    }

    fun openRecord(record: AccessRecord): String {
        return buildString {
            appendLine("${record.nome} (${record.tipoPessoa})")
            appendLine("Documento: ${record.documento}")
            appendLine("Setor: ${record.setorDestino}")
            appendLine("Entrada: ${dateTime(record.entradaEm)}")
            append("Perman\u00eancia: ${elapsedTime(record.entradaEm)}")
        }
    }

    fun historyRecord(record: AccessRecord): String {
        val saida = record.saidaEm?.let { dateTime(it) } ?: "Ainda no pr\u00e9dio"
        val permanencia = elapsedTime(record.entradaEm, record.saidaEm)

        return buildString {
            appendLine("${record.nome} (${record.tipoPessoa})")
            appendLine("Documento: ${record.documento}")
            appendLine("Setor: ${record.setorDestino}")
            appendLine("Motivo: ${record.motivo}")
            appendLine("Entrada: ${dateTime(record.entradaEm)}")
            appendLine("Sa\u00edda: $saida")
            append("Perman\u00eancia: $permanencia")
        }
    }
}
