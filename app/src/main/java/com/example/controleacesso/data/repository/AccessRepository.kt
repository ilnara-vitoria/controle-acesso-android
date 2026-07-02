package com.example.controleacesso.data.repository

import com.example.controleacesso.data.model.AccessRecord

interface AccessRepository {
    suspend fun save(record: AccessRecord): AccessRecord
    suspend fun closeRecord(record: AccessRecord, saidaEm: Long): AccessRecord?
    suspend fun getById(id: Long): AccessRecord?
    suspend fun findOpenByDocument(documento: String): AccessRecord?
    suspend fun getOpenRecords(): List<AccessRecord>
    suspend fun getAllRecords(): List<AccessRecord>
    suspend fun search(termo: String): List<AccessRecord>
    suspend fun deleteById(id: Long): Boolean
}
