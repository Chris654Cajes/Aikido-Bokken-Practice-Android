package com.aikido.bokken.camera

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.camera.core.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions
import com.aikido.bokken.data.models.LandmarkPoint
import com.aikido.bokken.data.models.PoseResult
import com.aikido.bokken.data.models.Technique
import kotlin.math.*

class AikidoPoseAnalyzer(
    private val onPoseDetected: (PoseResult) -> Unit
) : ImageAnalysis.Analyzer {

    private val options = AccuratePoseDetectorOptions.Builder()
        .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE).build()
    private val detector = PoseDetection.getClient(options)
    private var currentTechnique: Technique? = null

    fun setTechnique(technique: Technique?) { currentTechnique = technique }

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image ?: run { imageProxy.close(); return }
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        detector.process(image)
            .addOnSuccessListener { pose ->
                val landmarks = pose.allPoseLandmarks
                if (landmarks.isEmpty()) {
                    onPoseDetected(PoseResult(emptyMap(), false, 0f, "", "No pose detected", false))
                    return@addOnSuccessListener
                }
                val map = landmarks.associate { lm ->
                    landmarkName(lm.landmarkType) to LandmarkPoint(lm.position.x, lm.position.y, lm.position3D.z, lm.inFrameLikelihood)
                }
                val avg = landmarks.map { it.inFrameLikelihood }.average().toFloat()
                if (avg > 0.5f) {
                    val (correct, feedback, phase) = evaluate(map, currentTechnique)
                    onPoseDetected(PoseResult(map, true, avg, phase, feedback, correct))
                } else {
                    onPoseDetected(PoseResult(map, false, avg, "", "Position yourself in frame", false))
                }
            }
            .addOnCompleteListener { imageProxy.close() }
    }

    private fun evaluate(lm: Map<String, LandmarkPoint>, t: Technique?): Triple<Boolean, String, String> {
        if (t == null) return Triple(false, "Select a technique to begin", "")
        val lw = lm["LEFT_WRIST"]; val rw = lm["RIGHT_WRIST"]
        val ls = lm["LEFT_SHOULDER"]; val rs = lm["RIGHT_SHOULDER"]
        val lh = lm["LEFT_HIP"]; val rh = lm["RIGHT_HIP"]
        return when (t.id) {
            "suburi_1" -> {
                if (lw==null||rw==null||ls==null||rs==null) return Triple(false,"Full body in frame","")
                val up = lw.y < ls.y && rw.y < rs.y
                val aligned = abs(lw.x - rw.x) < 0.15f
                when { up && aligned -> Triple(true,"✓ Excellent overhead cut position!","Overhead")
                       up -> Triple(false,"Align both hands on the center line","Overhead")
                       else -> Triple(false,"Raise the bokken fully overhead!","Rising") }
            }
            "suburi_2" -> {
                if (lw==null||rw==null||ls==null) return Triple(false,"Step into frame","")
                val inJodan = lw.y < ls.y && (rw.y < (rs?.y ?: 1f))
                if (inJodan) Triple(true,"✓ Jodan-no-kamae — perfect high guard!","Jodan")
                else Triple(false,"Raise to jodan — sword above head","Rising")
            }
            "suburi_6" -> {
                val le = lm["LEFT_ELBOW"]; val re = lm["RIGHT_ELBOW"]
                if (lw==null||rw==null||le==null||re==null) return Triple(false,"Full upper body in frame","")
                val extended = abs(lw.x - le.x) < 0.08f && abs(rw.x - re.x) < 0.08f
                if (extended) Triple(true,"✓ Perfect thrust extension!","Thrust")
                else Triple(false,"Extend both arms fully forward for the thrust","Extending")
            }
            "happo_giri" -> {
                if (ls==null||rs==null) return Triple(false,"Full body needed","")
                val angle = Math.toDegrees(atan2((rs.y-ls.y).toDouble(),(rs.x-ls.x).toDouble())).toFloat()
                if (abs(angle) > 20f) Triple(true,"✓ Happo-giri rotation — maintaining center!","Rotating")
                else Triple(false,"Pivot fully to practice all eight directions","Center")
            }
            else -> {
                if (lw==null||rw==null||ls==null) return Triple(false,"Full body in frame","")
                val handsActive = lw.y < ls.y || rw.y < (rs?.y ?: 1f)
                if (handsActive) Triple(true,"✓ Good form — keep moving!","Active")
                else Triple(false,"Raise your arms into position","Ready")
            }
        }
    }

    private fun landmarkName(type: Int) = when(type) {
        PoseLandmark.NOSE -> "NOSE"
        PoseLandmark.LEFT_SHOULDER -> "LEFT_SHOULDER"; PoseLandmark.RIGHT_SHOULDER -> "RIGHT_SHOULDER"
        PoseLandmark.LEFT_ELBOW -> "LEFT_ELBOW";       PoseLandmark.RIGHT_ELBOW -> "RIGHT_ELBOW"
        PoseLandmark.LEFT_WRIST -> "LEFT_WRIST";       PoseLandmark.RIGHT_WRIST -> "RIGHT_WRIST"
        PoseLandmark.LEFT_HIP -> "LEFT_HIP";           PoseLandmark.RIGHT_HIP -> "RIGHT_HIP"
        PoseLandmark.LEFT_KNEE -> "LEFT_KNEE";         PoseLandmark.RIGHT_KNEE -> "RIGHT_KNEE"
        PoseLandmark.LEFT_ANKLE -> "LEFT_ANKLE";       PoseLandmark.RIGHT_ANKLE -> "RIGHT_ANKLE"
        else -> "LANDMARK_$type"
    }
}

class SkeletonOverlayView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private var poseResult: PoseResult? = null
    private var isFrontCamera = true

    private val bonePaint = Paint().apply { color = Color.argb(220,100,255,218); strokeWidth = 6f; style = Paint.Style.STROKE; isAntiAlias = true; strokeCap = Paint.Cap.ROUND }
    private val correctPaint = Paint().apply { color = Color.argb(255,0,230,118); strokeWidth = 7f; style = Paint.Style.STROKE; isAntiAlias = true; strokeCap = Paint.Cap.ROUND }
    private val glowPaint = Paint().apply { color = Color.argb(60,83,109,254); strokeWidth = 18f; style = Paint.Style.STROKE; isAntiAlias = true; strokeCap = Paint.Cap.ROUND }
    private val jointPaint = Paint().apply { color = Color.argb(255,255,110,64); style = Paint.Style.FILL; isAntiAlias = true }

    private val connections = listOf(
        "LEFT_SHOULDER" to "RIGHT_SHOULDER","LEFT_SHOULDER" to "LEFT_HIP","RIGHT_SHOULDER" to "RIGHT_HIP","LEFT_HIP" to "RIGHT_HIP",
        "LEFT_SHOULDER" to "LEFT_ELBOW","LEFT_ELBOW" to "LEFT_WRIST","RIGHT_SHOULDER" to "RIGHT_ELBOW","RIGHT_ELBOW" to "RIGHT_WRIST",
        "LEFT_HIP" to "LEFT_KNEE","LEFT_KNEE" to "LEFT_ANKLE","RIGHT_HIP" to "RIGHT_KNEE","RIGHT_KNEE" to "RIGHT_ANKLE",
        "LEFT_SHOULDER" to "NOSE","RIGHT_SHOULDER" to "NOSE"
    )

    fun updatePose(result: PoseResult, front: Boolean = true) {
        poseResult = result; isFrontCamera = front; invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val result = poseResult ?: return
        if (!result.isValid) return
        val lm = result.landmarks
        val active = if (result.isCorrectForm) correctPaint else bonePaint
        for ((a, b) in connections) {
            val s = lm[a] ?: continue; val e = lm[b] ?: continue
            val sx = mx(s.x); val sy = s.y * height; val ex = mx(e.x); val ey = e.y * height
            canvas.drawLine(sx, sy, ex, ey, glowPaint)
            canvas.drawLine(sx, sy, ex, ey, active)
        }
        for ((_, p) in lm) { if (p.inFrameLikelihood < 0.5f) continue; canvas.drawCircle(mx(p.x), p.y * height, 10f, jointPaint) }
    }

    private fun mx(nx: Float) = if (isFrontCamera) (1f - nx) * width else nx * width
}
