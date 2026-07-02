package com.example.controleacesso.data.repository

import com.example.controleacesso.data.local.AccessRecordDao
import com.example.controleacesso.data.model.AccessRecord

class RoomAccessRepository(
    private val dao: AccessRecordDao
) : AccessRepository {
    override suspend fun save(record: AccessRecord): AccessRecord {
        val id = dao.insert(record)
        return record.copy(id = id)
    }

    override suspend fun closeRecord(record: AccessRecord, saidaEm: Long): AccessRecord? {
        val updatedRows = dao.closeRecord(record.id, saidaEm)
        return if (updatedRows > 0) record.copy(saidaEm = saidaEm) else null
    }

    override suspend fun getById(id: Long): AccessRecord? {
        return dao.getById(id)
    }

    override suspend fun findOpenByDocument(documento: String): AccessRecord? {
        return dao.findOpenByDocument(documento)
    }

    override suspend fun getOpenRecords(): List<AccessRecord> {
        return dao.getOpenRecords()
    }

    override suspend fun getAllRecords(): List<AccessRecord> {
        return dao.getAllRecords()
    }

    override suspend fun search(termo: String): List<AccessRecord> {
        return dao.search(termo)
    }

    override suspend fun deleteById(id: Long): Boolean {
        return dao.deleteById(id) > 0
    }
}
