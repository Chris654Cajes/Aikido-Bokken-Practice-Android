package com.aikido.bokken.activities

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Size
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.aikido.bokken.R
import com.aikido.bokken.adapters.KeyPointsAdapter
import com.aikido.bokken.camera.AikidoPoseAnalyzer
import com.aikido.bokken.data.models.TechniqueRepository
import com.aikido.bokken.databinding.ActivityPracticeBinding
import com.aikido.bokken.viewmodels.PracticeViewModel
import java.util.concurrent.Executors

class PracticeActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TECHNIQUE_ID = "technique_id"
    }

    private lateinit var binding: ActivityPracticeBinding
    private val viewModel: PracticeViewModel by viewModels()
    private val cameraExecutor = Executors.newSingleThreadExecutor()
    private var lastRecordTime = 0L

    private val requestPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPracticeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val techniqueId = intent.getStringExtra(EXTRA_TECHNIQUE_ID) ?: run { finish(); return }
        val technique   = TechniqueRepository.getById(techniqueId) ?: run { finish(); return }

        viewModel.startSession(technique)

        // Toolbar
        binding.tvTechniqueName.text     = technique.name
        binding.tvTechniqueJapanese.text = technique.japaneseName
        binding.tvDifficulty.text        = "LVL ${technique.difficulty}"

        // Key points panel
        binding.rvKeyPoints.layoutManager = LinearLayoutManager(this)
        binding.rvKeyPoints.adapter       = KeyPointsAdapter(technique.keyPoints)

        binding.fabKeyPoints.setOnClickListener {
            val visible = binding.keyPointsPanel.visibility == View.VISIBLE
            binding.keyPointsPanel.visibility = if (visible) View.GONE else View.VISIBLE
        }

        binding.btnBack.setOnClickListener { finish() }

        observeViewModel()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            requestPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun observeViewModel() {
        viewModel.poseResult.observe(this) { result ->
            result ?: return@observe

            // Update skeleton overlay
            binding.skeletonOverlay.updatePose(result, true)

            // Update feedback bar
            val icon = when {
                !result.isValid      -> "👁"
                result.isCorrectForm -> "✓"
                else                 -> "→"
            }
            binding.tvFeedbackIcon.text    = icon
            binding.tvFeedbackMessage.text = result.feedbackMessage.ifEmpty { "Hold position…" }
            binding.tvPhase.text           = if (result.detectedPhase.isNotEmpty()) "Phase: ${result.detectedPhase}" else ""
            binding.tvConfidence.text      = "${(result.confidenceScore * 100).toInt()}%"
            binding.tvConfidence.setTextColor(
                if (result.isCorrectForm) 0xFF00E676.toInt() else 0xFF536DFE.toInt()
            )

            // Throttled recording every 2s
            val now = System.currentTimeMillis()
            if (result.isValid && now - lastRecordTime > 2000) {
                lastRecordTime = now
                viewModel.recordAttempt(result.isCorrectForm, result.confidenceScore)
            }
        }

        viewModel.attemptCount.observe(this) { binding.tvAttempts.text = it.toString() }
        viewModel.correctCount.observe(this) { binding.tvCorrect.text  = it.toString() }
        viewModel.correctCount.observe(this) {
            binding.tvAccuracy.text = "${viewModel.getAccuracy()}%"
            binding.tvAccuracy.setTextColor(
                when {
                    viewModel.getAccuracy() >= 70 -> 0xFF00E676.toInt()
                    viewModel.getAccuracy() >= 40 -> 0xFFFFD54F.toInt()
                    else                          -> 0xFFFF1744.toInt()
                }
            )
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()

            val preview = Preview.Builder().build()
                .also { it.setSurfaceProvider(binding.cameraPreview.surfaceProvider) }

            val analyzer = AikidoPoseAnalyzer { result ->
                runOnUiThread { viewModel.updatePose(result) }
            }.also { it.setTechnique(viewModel.currentTechnique) }

            val analysis = ImageAnalysis.Builder()
                .setTargetResolution(Size(640, 480))
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { it.setAnalyzer(cameraExecutor, analyzer) }

            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
