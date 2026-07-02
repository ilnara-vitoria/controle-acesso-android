package com.example.controleacesso.service

import com.example.controleacesso.data.model.AccessRecord

data class AccessEntryInput(
    val nome: String,
    val documento: String,
    val tipoPessoa: String,
    val setorDestino: String,
    val motivo: String,
    val fotoUri: String? = null
)

data class AccessDailySummary(
    val openCount: Int,
    val entriesToday: Int,
    val exitsToday: Int,
    val overLimitCount: Int
)

data class AccessOperationResult<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

interface AccessControlService {
    suspend fun garantirHistoricoFicticio()
    suspend fun registrarEntrada(input: AccessEntryInput): AccessOperationResult<AccessRecord>
    suspend fun registrarSaida(documento: String): AccessOperationResult<AccessRecord>
    suspend fun registrarSaida(recordId: Long): AccessOperationResult<AccessRecord>
    suspend fun listarAcessosAbertos(): List<AccessRecord>
    suspend fun listarHistorico(): List<AccessRecord>
    suspend fun pesquisarHistorico(termo: String): List<AccessRecord>
    suspend fun obterResumoDiario(): AccessDailySummary
}
