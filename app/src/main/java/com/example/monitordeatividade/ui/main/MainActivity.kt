package com.example.monitordeatividade.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.monitordeatividade.databinding.ActivityMainBinding
import com.example.monitordeatividade.ui.grupos.GruposActivity
import com.example.monitordeatividade.ui.monitoramento.MonitoramentoActivity
import com.example.monitordeatividade.ui.ranking.RankingActivity

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btMonitoramento.setOnClickListener {
            btMonitoramentoOnClick()
        }
        binding.btRanking.setOnClickListener {
            btRankingOnClick()
        }
        binding.btGrupos.setOnClickListener {
            btGruposOnClick()
        }
    }

    private fun btMonitoramentoOnClick() {
        val intent = Intent(this, MonitoramentoActivity::class.java)
        startActivity(intent)
    }

    private fun btRankingOnClick() {
        val intent = Intent(this, RankingActivity::class.java)
        startActivity(intent)
    }

    private fun btGruposOnClick() {
        val intent = Intent(this, GruposActivity::class.java)
        startActivity(intent)
    }
}
