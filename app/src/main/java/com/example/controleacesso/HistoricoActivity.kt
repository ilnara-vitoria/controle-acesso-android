package com.example.controleacesso

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.controleacesso.data.model.AccessRecord
import com.example.controleacesso.service.AccessControlService
import com.example.controleacesso.ui.AccessRecordAdapter
import com.example.controleacesso.util.CsvReportExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoricoActivity : AppCompatActivity() {
    private lateinit var etPesquisa: EditText
    private lateinit var btnFiltrar: Button
    private lateinit var btnLimpar: Button
    private lateinit var btnExportarCsv: Button
    private lateinit var btnVoltar: Button
    private lateinit var tvTotalHistorico: TextView
    private lateinit var tvHistoricoVazio: TextView
    private lateinit var rvHistorico: RecyclerView
    private lateinit var service: AccessControlService
    private lateinit var historicoAdapter: AccessRecordAdapter
    private var registrosAtuais: List<AccessRecord> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico)

        service = ServiceLocator.accessControlService(applicationContext)

        etPesquisa = findViewById(R.id.etPesquisa)
        btnFiltrar = findViewById(R.id.btnFiltrar)
        btnLimpar = findViewById(R.id.btnLimpar)
        btnExportarCsv = findViewById(R.id.btnExportarCsv)
        btnVoltar = findViewById(R.id.btnVoltar)
        tvTotalHistorico = findViewById(R.id.tvTotalHistorico)
        tvHistoricoVazio = findViewById(R.id.tvHistoricoVazio)
        rvHistorico = findViewById(R.id.rvHistorico)

        historicoAdapter = AccessRecordAdapter()
        rvHistorico.layoutManager = LinearLayoutManager(this)
        rvHistorico.adapter = historicoAdapter

        btnFiltrar.setOnClickListener {
            carregarHistorico(etPesquisa.text.toString())
        }

        btnLimpar.setOnClickListener {
            etPesquisa.text.clear()
            carregarHistorico()
        }

        btnExportarCsv.setOnClickListener {
            exportarCsv()
        }

        btnVoltar.setOnClickListener {
            finish()
        }

        carregarHistorico()
    }

    private fun carregarHistorico(termo: String = "") {
        lifecycleScope.launch {
            setLoading(true)
            try {
                service.garantirHistoricoFicticio()
                val registros = service.pesquisarHistorico(termo)
                atualizarHistorico(registros)
            } catch (exception: Exception) {
                Toast.makeText(
                    this@HistoricoActivity,
                    "N\u00e3o foi poss\u00edvel carregar o hist\u00f3rico.",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun atualizarHistorico(registros: List<AccessRecord>) {
        registrosAtuais = registros
        tvTotalHistorico.text = when (registros.size) {
            0 -> getString(R.string.history_count_empty)
            else -> resources.getQuantityString(
                R.plurals.history_records_found,
                registros.size,
                registros.size
            )
        }

        tvHistoricoVazio.isVisible = registros.isEmpty()
        rvHistorico.isVisible = registros.isNotEmpty()
        historicoAdapter.submitList(registros)
    }

    private fun exportarCsv() {
        if (registrosAtuais.isEmpty()) {
            Toast.makeText(this, R.string.export_empty, Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            setLoading(true)
            try {
                val uri = withContext(Dispatchers.IO) {
                    CsvReportExporter.export(this@HistoricoActivity, registrosAtuais)
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(Intent.createChooser(shareIntent, getString(R.string.share_report_title)))
            } catch (exception: Exception) {
                Toast.makeText(this@HistoricoActivity, R.string.export_error, Toast.LENGTH_SHORT).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        btnFiltrar.isEnabled = !isLoading
        btnLimpar.isEnabled = !isLoading
        btnExportarCsv.isEnabled = !isLoading
        btnVoltar.isEnabled = !isLoading
    }
}
