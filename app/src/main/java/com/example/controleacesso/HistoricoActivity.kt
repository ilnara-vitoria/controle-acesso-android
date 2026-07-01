package com.example.controleacesso

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class HistoricoActivity : AppCompatActivity() {

    private lateinit var etPesquisa: EditText
    private lateinit var btnFiltrar: Button
    private lateinit var btnVoltar: Button
    private lateinit var tvHistorico: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historico)

        etPesquisa = findViewById(R.id.etPesquisa)
        btnFiltrar = findViewById(R.id.btnFiltrar)
        btnVoltar = findViewById(R.id.btnVoltar)
        tvHistorico = findViewById(R.id.tvHistorico)

        btnFiltrar.setOnClickListener {
            val pesquisa = etPesquisa.text.toString().trim()

            if (pesquisa.isEmpty()) {
                Toast.makeText(this, "Digite algo para pesquisar", Toast.LENGTH_SHORT).show()
            } else {
                tvHistorico.text =
                    "Resultado para: $pesquisa\n\nJoão Silva (Servidor) - Entrada - 08:10"
            }
        }

        btnVoltar.setOnClickListener {
            finish()
        }
    }
}