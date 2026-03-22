package com.aikido.bokken.activities

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.aikido.bokken.adapters.BreakdownAdapter
import com.aikido.bokken.adapters.SessionAdapter
import com.aikido.bokken.databinding.ActivityHistoryBinding
import com.aikido.bokken.viewmodels.HistoryViewModel

class HistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHistoryBinding
    private val viewModel: HistoryViewModel by viewModels()

    private val sessionAdapter   = SessionAdapter()
    private val breakdownAdapter = BreakdownAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.rvSessions.layoutManager  = LinearLayoutManager(this)
        binding.rvSessions.adapter        = sessionAdapter

        binding.rvBreakdown.layoutManager = LinearLayoutManager(this)
        binding.rvBreakdown.adapter       = breakdownAdapter

        observeViewModel()
    }

    private fun observeViewModel() {
        viewModel.totalSessions.observe(this) { binding.tvTotalSessions.text = it?.toString() ?: "0" }
        viewModel.totalCorrect.observe(this)  { binding.tvTotalCorrect.text  = it?.toString() ?: "0" }

        viewModel.overallAccuracy.observe(this) { acc ->
            val a = acc ?: 0
            binding.tvOverallAccuracy.text = "$a%"
            binding.tvOverallAccuracy.setTextColor(
                when {
                    a >= 70 -> 0xFF00E676.toInt()
                    a >= 40 -> 0xFFFFD54F.toInt()
                    else    -> 0xFFFF1744.toInt()
                }
            )
            binding.progressAccuracy.progress = a
            binding.progressAccuracy.progressTintList = android.content.res.ColorStateList.valueOf(
                when {
                    a >= 70 -> 0xFF00E676.toInt()
                    a >= 40 -> 0xFFFFD54F.toInt()
                    else    -> 0xFFFF1744.toInt()
                }
            )
        }

        viewModel.recentSessions.observe(this) { sessions ->
            sessionAdapter.submitList(sessions ?: emptyList())
        }

        viewModel.techniqueBreakdown.observe(this) { breakdown ->
            breakdownAdapter.submitList((breakdown ?: emptyList()).take(8))
        }
    }
}
