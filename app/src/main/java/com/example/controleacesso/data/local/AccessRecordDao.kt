package com.example.controleacesso.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.controleacesso.data.model.AccessRecord

@Dao
interface AccessRecordDao {
    @Insert
    suspend fun insert(record: AccessRecord): Long

    @Query("UPDATE access_records SET saidaEm = :saidaEm WHERE id = :id")
    suspend fun closeRecord(id: Long, saidaEm: Long): Int

    @Query("SELECT * FROM access_records WHERE id = :id")
    suspend fun getById(id: Long): AccessRecord?

    @Query("DELETE FROM access_records WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query(
        """
        SELECT * FROM access_records
        WHERE saidaEm IS NULL
        AND documento = :documento
        ORDER BY entradaEm DESC
        LIMIT 1
        """
    )
    suspend fun findOpenByDocument(documento: String): AccessRecord?

    @Query("SELECT * FROM access_records WHERE saidaEm IS NULL ORDER BY entradaEm DESC")
    suspend fun getOpenRecords(): List<AccessRecord>

    @Query("SELECT * FROM access_records ORDER BY entradaEm DESC")
    suspend fun getAllRecords(): List<AccessRecord>

    @Query(
        """
        SELECT * FROM access_records
        WHERE nome LIKE '%' || :termo || '%'
        OR documento LIKE '%' || :termo || '%'
        OR tipoPessoa LIKE '%' || :termo || '%'
        OR setorDestino LIKE '%' || :termo || '%'
        OR motivo LIKE '%' || :termo || '%'
        ORDER BY entradaEm DESC
        """
    )
    suspend fun search(termo: String): List<AccessRecord>
}
