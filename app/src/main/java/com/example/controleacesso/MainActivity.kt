package com.example.controleacesso

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.controleacesso.data.model.AccessRecord
import com.example.controleacesso.service.AccessControlService
import com.example.controleacesso.service.AccessEntryInput
import com.example.controleacesso.ui.AccessRecordAdapter
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    private lateinit var etNome: EditText
    private lateinit var etDocumento: EditText
    private lateinit var etMotivo: EditText
    private lateinit var spTipoPessoa: Spinner
    private lateinit var spSetorDestino: Spinner
    private lateinit var ivFotoVisitante: ImageView
    private lateinit var btnCapturarFoto: Button
    private lateinit var btnRemoverFoto: Button
    private lateinit var btnEntrada: Button
    private lateinit var btnHistorico: Button
    private lateinit var tvResumoAbertos: TextView
    private lateinit var tvResumoDia: TextView
    private lateinit var tvResumoAlerta: TextView
    private lateinit var tvAcessosVazios: TextView
    private lateinit var rvAcessosAbertos: RecyclerView
    private lateinit var service: AccessControlService
    private lateinit var accessRecordAdapter: AccessRecordAdapter
    private var fotoUri: String? = null

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            abrirCamera()
        } else {
            Toast.makeText(this, R.string.camera_permission_denied, Toast.LENGTH_SHORT).show()
        }
    }

    private val photoCaptureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            fotoUri = result.data?.getStringExtra(PhotoCaptureActivity.EXTRA_PHOTO_URI)
            atualizarPreviewFoto()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        service = ServiceLocator.accessControlService(applicationContext)

        etNome = findViewById(R.id.etNome)
        etDocumento = findViewById(R.id.etDocumento)
        etMotivo = findViewById(R.id.etMotivo)
        spTipoPessoa = findViewById(R.id.spTipoPessoa)
        spSetorDestino = findViewById(R.id.spSetorDestino)
        ivFotoVisitante = findViewById(R.id.ivFotoVisitante)
        btnCapturarFoto = findViewById(R.id.btnCapturarFoto)
        btnRemoverFoto = findViewById(R.id.btnRemoverFoto)
        btnEntrada = findViewById(R.id.btnEntrada)
        btnHistorico = findViewById(R.id.btnHistorico)
        tvResumoAbertos = findViewById(R.id.tvResumoAbertos)
        tvResumoDia = findViewById(R.id.tvResumoDia)
        tvResumoAlerta = findViewById(R.id.tvResumoAlerta)
        tvAcessosVazios = findViewById(R.id.tvAcessosVazios)
        rvAcessosAbertos = findViewById(R.id.rvAcessosAbertos)

        configurarSpinners()
        configurarLista()

        btnEntrada.setOnClickListener {
            registrarEntrada()
        }

        btnCapturarFoto.setOnClickListener {
            solicitarFoto()
        }

        btnRemoverFoto.setOnClickListener {
            fotoUri = null
            atualizarPreviewFoto()
        }

        btnHistorico.setOnClickListener {
            startActivity(Intent(this, HistoricoActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        carregarPainel()
    }

    private fun configurarSpinners() {
        val tipos = listOf(
            "Servidor",
            "Visitante",
            "Terceirizado",
            "Fornecedor",
            "Respons\u00e1vel"
        )
        spTipoPessoa.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            tipos
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        val setores = listOf(
            "Recep\u00e7\u00e3o",
            "Gabinete",
            "Recursos Humanos",
            "Financeiro",
            "Inspe\u00e7\u00e3o Escolar",
            "Documenta\u00e7\u00e3o",
            "Transporte Escolar",
            "Tecnologia da Informa\u00e7\u00e3o",
            "Outro"
        )
        spSetorDestino.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            setores
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
    }

    private fun configurarLista() {
        accessRecordAdapter = AccessRecordAdapter { record ->
            confirmarSaida(record)
        }
        rvAcessosAbertos.layoutManager = LinearLayoutManager(this)
        rvAcessosAbertos.adapter = accessRecordAdapter
    }

    private fun registrarEntrada() {
        lifecycleScope.launch {
            setLoading(true)
            try {
                val result = service.registrarEntrada(
                    AccessEntryInput(
                        nome = etNome.text.toString(),
                        documento = etDocumento.text.toString(),
                        tipoPessoa = spTipoPessoa.selectedItem.toString(),
                        setorDestino = spSetorDestino.selectedItem.toString(),
                        motivo = etMotivo.text.toString(),
                        fotoUri = fotoUri
                    )
                )

                Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_SHORT).show()
                if (result.success) {
                    limparFormulario()
                    carregarPainel()
                }
            } catch (exception: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "N\u00e3o foi poss\u00edvel registrar a entrada.",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun confirmarSaida(record: AccessRecord) {
        AlertDialog.Builder(this)
            .setTitle(R.string.confirm_exit_title)
            .setMessage(getString(R.string.confirm_exit_message, record.nome, record.setorDestino))
            .setNegativeButton(R.string.confirm_exit_negative, null)
            .setPositiveButton(R.string.confirm_exit_positive) { _, _ ->
                registrarSaida(record.id)
            }
            .show()
    }

    private fun registrarSaida(recordId: Long) {
        lifecycleScope.launch {
            setLoading(true)
            try {
                val result = service.registrarSaida(recordId)
                Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_SHORT).show()
                if (result.success) {
                    carregarPainel()
                }
            } catch (exception: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    "N\u00e3o foi poss\u00edvel registrar a sa\u00edda.",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun carregarPainel() {
        lifecycleScope.launch {
            try {
                service.garantirHistoricoFicticio()
                val resumo = service.obterResumoDiario()
                val registros = service.listarAcessosAbertos()

                tvResumoAbertos.text = when (resumo.openCount) {
                    0 -> getString(R.string.summary_empty_people)
                    else -> resources.getQuantityString(
                        R.plurals.people_in_building,
                        resumo.openCount,
                        resumo.openCount
                    )
                }
                val entradasHoje = resources.getQuantityString(
                    R.plurals.entries_today,
                    resumo.entriesToday,
                    resumo.entriesToday
                )
                val saidasHoje = resources.getQuantityString(
                    R.plurals.exits_today,
                    resumo.exitsToday,
                    resumo.exitsToday
                )
                tvResumoDia.text = getString(
                    R.string.summary_today_joined,
                    entradasHoje,
                    saidasHoje
                )
                tvResumoAlerta.text = if (resumo.overLimitCount > 0) {
                    resources.getQuantityString(
                        R.plurals.over_limit_alerts,
                        resumo.overLimitCount,
                        resumo.overLimitCount
                    )
                } else {
                    getString(R.string.summary_no_alert)
                }
                tvResumoAlerta.setTextColor(
                    ContextCompat.getColor(
                        this@MainActivity,
                        if (resumo.overLimitCount > 0) R.color.red_exit else R.color.teal_support
                    )
                )

                tvAcessosVazios.isVisible = registros.isEmpty()
                rvAcessosAbertos.isVisible = registros.isNotEmpty()
                accessRecordAdapter.submitList(registros)
            } catch (exception: Exception) {
                tvResumoAbertos.text = getString(R.string.summary_load_error)
                tvResumoDia.text = getString(R.string.retry_later)
                tvResumoAlerta.text = ""
                tvAcessosVazios.isVisible = true
                rvAcessosAbertos.isVisible = false
            }
        }
    }

    private fun solicitarFoto() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            abrirCamera()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun abrirCamera() {
        photoCaptureLauncher.launch(Intent(this, PhotoCaptureActivity::class.java))
    }

    private fun atualizarPreviewFoto() {
        if (fotoUri.isNullOrBlank()) {
            ivFotoVisitante.setImageResource(R.drawable.ic_person_placeholder)
        } else {
            ivFotoVisitante.setImageURI(fotoUri?.toUri())
        }
    }

    private fun limparFormulario() {
        etNome.text.clear()
        etDocumento.text.clear()
        etMotivo.text.clear()
        spTipoPessoa.setSelection(0)
        spSetorDestino.setSelection(0)
        fotoUri = null
        atualizarPreviewFoto()
    }

    private fun setLoading(isLoading: Boolean) {
        btnEntrada.isEnabled = !isLoading
        btnCapturarFoto.isEnabled = !isLoading
        btnRemoverFoto.isEnabled = !isLoading
        btnHistorico.isEnabled = !isLoading
    }
}
