package com.example.controleacesso

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var etNome: EditText
    private lateinit var etDocumento: EditText
    private lateinit var spTipoPessoa: Spinner
    private lateinit var btnEntrada: Button
    private lateinit var btnSaida: Button
    private lateinit var btnHistorico: Button
    private lateinit var tvRegistros: TextView

    private val listaRegistros = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etNome = findViewById(R.id.etNome)
        etDocumento = findViewById(R.id.etDocumento)
        spTipoPessoa = findViewById(R.id.spTipoPessoa)
        btnEntrada = findViewById(R.id.btnEntrada)
        btnSaida = findViewById(R.id.btnSaida)
        btnHistorico = findViewById(R.id.btnHistorico)
        tvRegistros = findViewById(R.id.tvRegistros)

        val tipos = listOf("Servidor", "Visitante", "Terceirizado")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipos)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spTipoPessoa.adapter = adapter

        btnEntrada.setOnClickListener {
            registrarMovimento("Entrada")
        }

        btnSaida.setOnClickListener {
            registrarMovimento("Saída")
        }

        btnHistorico.setOnClickListener {
            val intent = Intent(this, HistoricoActivity::class.java)
            startActivity(intent)
        }
    }

    private fun registrarMovimento(tipoMovimento: String) {
        val nome = etNome.text.toString().trim()
        val documento = etDocumento.text.toString().trim()
        val tipoPessoa = spTipoPessoa.selectedItem.toString()

        if (nome.isEmpty() || documento.isEmpty()) {
            Toast.makeText(this, "Preencha nome e documento", Toast.LENGTH_SHORT).show()
            return
        }

        val horario = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        val registro = "$nome ($tipoPessoa) - $tipoMovimento - $horario"

        listaRegistros.add(0, registro)
        tvRegistros.text = listaRegistros.joinToString("\n")

        Toast.makeText(this, "$tipoMovimento registrado com sucesso", Toast.LENGTH_SHORT).show()

        etNome.text.clear()
        etDocumento.text.clear()
        spTipoPessoa.setSelection(0)
    }
}