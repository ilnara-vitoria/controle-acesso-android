package com.example.controleacesso.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.controleacesso.data.model.AccessRecord
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvReportExporter {
    private val locale = Locale.forLanguageTag("pt-BR")

    fun export(context: Context, records: List<AccessRecord>): Uri {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val fileName = "relatorio_acessos_${
            SimpleDateFormat("yyyyMMdd_HHmmss", locale).format(Date())
        }.csv"
        val reportFile = File(reportsDir, fileName)

        val csv = buildString {
            appendLine(
                listOf(
                    "Nome",
                    "Documento",
                    "Tipo",
                    "Setor",
                    "Motivo",
                    "Entrada",
                    "Saida",
                    "Permanencia",
                    "Status",
                    "Foto"
                ).joinToString(";")
            )
            records.forEach { record ->
                appendLine(
                    listOf(
                        record.nome,
                        record.documento,
                        record.tipoPessoa,
                        record.setorDestino,
                        record.motivo,
                        AccessFormatters.csvDateTime(record.entradaEm),
                        AccessFormatters.csvDateTime(record.saidaEm),
                        AccessFormatters.elapsedTime(record.entradaEm, record.saidaEm),
                        AccessFormatters.status(record),
                        record.fotoUri.orEmpty()
                    ).joinToString(";") { escape(it) }
                )
            }
        }
        reportFile.writeText(csv, Charsets.UTF_8)

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            reportFile
        )
    }

    private fun escape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.contains(";") || escaped.contains("\n") || escaped.contains("\"")) {
            "\"$escaped\""
        } else {
            escaped
        }
    }
}
