package com.example.controleacesso.service

import com.example.controleacesso.data.model.AccessRecord
import com.example.controleacesso.data.repository.AccessRepository
import java.util.Calendar

class LocalAccessControlService(
    private val repository: AccessRepository,
    private val now: () -> Long = { System.currentTimeMillis() }
) : AccessControlService {
    private val maxVisitDurationMillis = 4 * 60 * 60 * 1000L

    override suspend fun garantirHistoricoFicticio() {
        if (repository.getAllRecords().isNotEmpty()) {
            return
        }

        historicoFicticio().forEach { record ->
            repository.save(record)
        }
    }

    override suspend fun registrarEntrada(
        input: AccessEntryInput
    ): AccessOperationResult<AccessRecord> {
        val nome = input.nome.trim()
        val documento = input.documento.trim()
        val setorDestino = input.setorDestino.trim()
        val motivo = input.motivo.trim().ifBlank { "N\u00e3o informado" }

        if (nome.isBlank() || documento.isBlank() || setorDestino.isBlank()) {
            return AccessOperationResult(
                success = false,
                message = "Preencha nome, documento e setor de destino."
            )
        }

        val registroAberto = repository.findOpenByDocument(documento)
        if (registroAberto != null) {
            return AccessOperationResult(
                success = false,
                message = "J\u00e1 existe uma entrada aberta para este documento."
            )
        }

        val record = repository.save(
            AccessRecord(
                nome = nome,
                documento = documento,
                tipoPessoa = input.tipoPessoa,
                setorDestino = setorDestino,
                motivo = motivo,
                fotoUri = input.fotoUri,
                entradaEm = now()
            )
        )

        return AccessOperationResult(
            success = true,
            message = "Entrada registrada com sucesso.",
            data = record
        )
    }

    override suspend fun registrarSaida(documento: String): AccessOperationResult<AccessRecord> {
        val documentoLimpo = documento.trim()
        if (documentoLimpo.isBlank()) {
            return AccessOperationResult(
                success = false,
                message = "Informe o documento para registrar a sa\u00edda."
            )
        }

        val registroAberto = repository.findOpenByDocument(documentoLimpo)
            ?: return AccessOperationResult(
                success = false,
                message = "Nenhuma entrada aberta encontrada para este documento."
            )

        val registroFechado = repository.closeRecord(registroAberto, now())
            ?: return AccessOperationResult(
                success = false,
                message = "N\u00e3o foi poss\u00edvel registrar a sa\u00edda."
            )

        return AccessOperationResult(
            success = true,
            message = "Sa\u00edda registrada com sucesso.",
            data = registroFechado
        )
    }

    override suspend fun registrarSaida(recordId: Long): AccessOperationResult<AccessRecord> {
        val registroAberto = repository.getById(recordId)
            ?: return AccessOperationResult(
                success = false,
                message = "Registro de entrada n\u00e3o encontrado."
            )

        if (registroAberto.saidaEm != null) {
            return AccessOperationResult(
                success = false,
                message = "Este acesso j\u00e1 foi finalizado."
            )
        }

        val registroFechado = repository.closeRecord(registroAberto, now())
            ?: return AccessOperationResult(
                success = false,
                message = "N\u00e3o foi poss\u00edvel registrar a sa\u00edda."
            )

        return AccessOperationResult(
            success = true,
            message = "Sa\u00edda registrada com sucesso.",
            data = registroFechado
        )
    }

    override suspend fun listarAcessosAbertos(): List<AccessRecord> {
        return repository.getOpenRecords()
    }

    override suspend fun listarHistorico(): List<AccessRecord> {
        return repository.getAllRecords()
    }

    override suspend fun pesquisarHistorico(termo: String): List<AccessRecord> {
        val termoLimpo = termo.trim()
        return if (termoLimpo.isBlank()) {
            repository.getAllRecords()
        } else {
            repository.search(termoLimpo)
        }
    }

    override suspend fun obterResumoDiario(): AccessDailySummary {
        val agora = now()
        val inicioDoDia = Calendar.getInstance().apply {
            timeInMillis = agora
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val fimDoDia = Calendar.getInstance().apply {
            timeInMillis = inicioDoDia
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis

        val abertos = repository.getOpenRecords()
        val historico = repository.getAllRecords()
        val entradasHoje = historico.count { it.entradaEm in inicioDoDia until fimDoDia }
        val saidasHoje = historico.count {
            it.saidaEm?.let { saidaEm -> saidaEm in inicioDoDia until fimDoDia } == true
        }
        val acimaDoLimite = abertos.count { agora - it.entradaEm >= maxVisitDurationMillis }

        return AccessDailySummary(
            openCount = abertos.size,
            entriesToday = entradasHoje,
            exitsToday = saidasHoje,
            overLimitCount = acimaDoLimite
        )
    }

    private fun historicoFicticio(): List<AccessRecord> {
        val agora = now()
        val hoje = inicioDoDia(agora)
        val ontem = hoje - UM_DIA_MILLIS
        val anteontem = hoje - (2 * UM_DIA_MILLIS)

        return listOf(
            AccessRecord(
                nome = "Jo\u00e3o Pedro Alves",
                documento = "023.653.616-84",
                tipoPessoa = "Visitante",
                setorDestino = "Financeiro",
                motivo = "Atendimento agendado",
                entradaEm = hoje + hora(8, 5),
                saidaEm = hoje + hora(8, 42)
            ),
            AccessRecord(
                nome = "Ana Carolina Costa",
                documento = "48.219.774-0",
                tipoPessoa = "Fornecedor",
                setorDestino = "Tecnologia da Informa\u00e7\u00e3o",
                motivo = "Entrega de equipamentos",
                entradaEm = hoje + hora(9, 20),
                saidaEm = hoje + hora(10, 5)
            ),
            AccessRecord(
                nome = "Maria Eduarda Lima",
                documento = "102.884.339-11",
                tipoPessoa = "Servidor",
                setorDestino = "Recursos Humanos",
                motivo = "Reuni\u00e3o administrativa",
                entradaEm = ontem + hora(9, 10),
                saidaEm = ontem + hora(10, 35)
            ),
            AccessRecord(
                nome = "Roberto Nunes",
                documento = "31.665.442-5",
                tipoPessoa = "Terceirizado",
                setorDestino = "Transporte Escolar",
                motivo = "Manuten\u00e7\u00e3o preventiva",
                entradaEm = anteontem + hora(14, 10),
                saidaEm = anteontem + hora(16, 40)
            ),
            AccessRecord(
                nome = "Patr\u00edcia Almeida",
                documento = "075.991.430-02",
                tipoPessoa = "Respons\u00e1vel",
                setorDestino = "Documenta\u00e7\u00e3o",
                motivo = "Solicita\u00e7\u00e3o de hist\u00f3rico escolar",
                entradaEm = agora - (45 * 60 * 1000L),
                saidaEm = null
            ),
            AccessRecord(
                nome = "Diego Martins",
                documento = "057.472.118-70",
                tipoPessoa = "Visitante",
                setorDestino = "Gabinete",
                motivo = "Reuni\u00e3o com a coordena\u00e7\u00e3o",
                entradaEm = agora - (5 * 60 * 60 * 1000L) - (15 * 60 * 1000L),
                saidaEm = null
            )
        )
    }

    private fun inicioDoDia(timestamp: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun hora(hour: Int, minute: Int): Long {
        return ((hour * 60L) + minute) * 60 * 1000L
    }

    companion object {
        private const val UM_DIA_MILLIS = 24 * 60 * 60 * 1000L
    }
}
