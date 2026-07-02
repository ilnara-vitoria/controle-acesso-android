package com.example.controleacesso.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "access_records")
data class AccessRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val documento: String,
    val tipoPessoa: String,
    val setorDestino: String,
    val motivo: String,
    val fotoUri: String? = null,
    val entradaEm: Long,
    val saidaEm: Long? = null
)
