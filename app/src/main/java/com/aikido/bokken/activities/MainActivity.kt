package com.aikido.bokken.activities

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.aikido.bokken.R
import com.aikido.bokken.adapters.CategoryAdapter
import com.aikido.bokken.databinding.ActivityMainBinding
import com.aikido.bokken.databinding.ItemStatCardBinding
import com.aikido.bokken.data.models.Technique
import com.aikido.bokken.data.models.TechniqueRepository
import com.aikido.bokken.viewmodels.MainViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeStats()

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        binding.rvTechniques.layoutManager = LinearLayoutManager(this)
        binding.rvTechniques.adapter = CategoryAdapter(TechniqueRepository.categories) { technique ->
            val intent = Intent(this, PracticeActivity::class.java)
            intent.putExtra(PracticeActivity.EXTRA_TECHNIQUE_ID, technique.id)
            startActivity(intent)
        }
    }

    private fun observeStats() {
        // Use the included layout bindings directly via their view IDs
        val cardSessionsBinding  = ItemStatCardBinding.bind(binding.cardSessions.root)
        val cardCorrectBinding   = ItemStatCardBinding.bind(binding.cardCorrect.root)
        val cardAccuracyBinding  = ItemStatCardBinding.bind(binding.cardAccuracy.root)

        cardSessionsBinding.tvLabel.text  = "SESSIONS"
        cardCorrectBinding.tvLabel.text   = "CORRECT"
        cardAccuracyBinding.tvLabel.text  = "ACCURACY"

        viewModel.totalSessions.observe(this) { count ->
            cardSessionsBinding.tvValue.text = count?.toString() ?: "0"
        }
        viewModel.totalCorrect.observe(this) { count ->
            cardCorrectBinding.tvValue.text = count?.toString() ?: "0"
        }
        viewModel.overallAccuracy.observe(this) { acc ->
            cardAccuracyBinding.tvValue.text = "${acc ?: 0}%"
            cardAccuracyBinding.tvValue.setTextColor(
                when {
                    (acc ?: 0) >= 70 -> 0xFF00E676.toInt()
                    (acc ?: 0) >= 40 -> 0xFFFFD54F.toInt()
                    else             -> 0xFFFF1744.toInt()
                }
            )
        }
    }
}