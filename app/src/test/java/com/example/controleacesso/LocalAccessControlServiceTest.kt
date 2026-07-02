package com.example.controleacesso

import com.example.controleacesso.data.model.AccessRecord
import com.example.controleacesso.data.repository.AccessRepository
import com.example.controleacesso.service.AccessEntryInput
import com.example.controleacesso.service.LocalAccessControlService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalAccessControlServiceTest {
    @Test
    fun registrarEntrada_impedeDocumentoComAcessoAberto() = runBlocking {
        val repository = FakeAccessRepository()
        val service = LocalAccessControlService(repository) { 1_000L }
        val input = AccessEntryInput(
            nome = "Joao Melo",
            documento = "123",
            tipoPessoa = "Visitante",
            setorDestino = "Recepcao",
            motivo = "Atendimento"
        )

        val primeiraEntrada = service.registrarEntrada(input)
        val segundaEntrada = service.registrarEntrada(input)

        assertTrue(primeiraEntrada.success)
        assertFalse(segundaEntrada.success)
        assertEquals(1, repository.records.size)
    }

    @Test
    fun registrarSaida_porRegistroFechaAcessoAberto() = runBlocking {
        val repository = FakeAccessRepository()
        var now = 1_000L
        val service = LocalAccessControlService(repository) { now }

        val entrada = service.registrarEntrada(
            AccessEntryInput(
                nome = "Maria Souza",
                documento = "456",
                tipoPessoa = "Servidor",
                setorDestino = "Gabinete",
                motivo = "Reuniao"
            )
        )
        now = 2_000L

        val saida = service.registrarSaida(entrada.data?.id ?: 0)

        assertTrue(saida.success)
        assertNotNull(saida.data?.saidaEm)
        assertEquals(2_000L, saida.data?.saidaEm)
    }

    private class FakeAccessRepository : AccessRepository {
        val records = mutableListOf<AccessRecord>()
        private var nextId = 1L

        override suspend fun save(record: AccessRecord): AccessRecord {
            val saved = record.copy(id = nextId++)
            records.add(saved)
            return saved
        }

        override suspend fun closeRecord(record: AccessRecord, saidaEm: Long): AccessRecord? {
            val index = records.indexOfFirst { it.id == record.id }
            if (index == -1) return null
            val closed = records[index].copy(saidaEm = saidaEm)
            records[index] = closed
            return closed
        }

        override suspend fun getById(id: Long): AccessRecord? {
            return records.firstOrNull { it.id == id }
        }

        override suspend fun findOpenByDocument(documento: String): AccessRecord? {
            return records.firstOrNull { it.documento == documento && it.saidaEm == null }
        }

        override suspend fun getOpenRecords(): List<AccessRecord> {
            return records.filter { it.saidaEm == null }
        }

        override suspend fun getAllRecords(): List<AccessRecord> {
            return records.sortedByDescending { it.entradaEm }
        }

        override suspend fun search(termo: String): List<AccessRecord> {
            return records.filter {
                it.nome.contains(termo, ignoreCase = true) ||
                    it.documento.contains(termo, ignoreCase = true)
            }
        }

        override suspend fun deleteById(id: Long): Boolean {
            return records.removeIf { it.id == id }
        }
    }
}
