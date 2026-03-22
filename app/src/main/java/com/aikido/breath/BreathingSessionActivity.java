package com.aikido.breath;

import android.Manifest;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class BreathingSessionActivity extends AppCompatActivity
        implements BreathingAnalyzer.BreathListener {

    // ── Phase constants ──────────────────────────────────────────────────────
    private static final int PHASE_IDLE    = 0;
    private static final int PHASE_INHALE  = 1;
    private static final int PHASE_HOLD    = 2;
    private static final int PHASE_EXHALE  = 3;

    private static final long INHALE_MS = 4000L;
    private static final long HOLD_MS   = 2000L;
    private static final long EXHALE_MS = 6000L;

    private static final int MIC_PERMISSION_CODE = 101;
    private static final int TOTAL_CYCLES = 8;

    // ── Views ────────────────────────────────────────────────────────────────
    private TextView tvPhaseLabel, tvPhaseBig, tvCountdown, tvFeedback;
    private TextView tvCycleCount, tvCorrectCount, tvIncorrectCount, tvSessionAccuracy;
    private ProgressBar progressMic;
    private View breathOrb, orbOuter;
    private Button btnStartStop;

    // ── State ────────────────────────────────────────────────────────────────
    private int currentPhase = PHASE_IDLE;
    private int cycleNumber  = 0;
    private int correctCount = 0;
    private int incorrectCount = 0;
    private boolean sessionActive = false;
    private long sessionId = -1;

    // Per-cycle phase amplitudes
    private float inhaleAvg = 0f, holdAvg = 0f, exhaleAvg = 0f;

    private CountDownTimer phaseTimer;
    private BreathingAnalyzer analyzer;
    private DatabaseHelper db;

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_breathing_session);

        db       = DatabaseHelper.getInstance(this);
        analyzer = new BreathingAnalyzer(this);

        bindViews();
        setupListeners();
        checkMicPermission();

        breathOrb.startAnimation(AnimationUtils.loadAnimation(this, R.anim.orb_pulse));
    }

    private void bindViews() {
        tvPhaseLabel      = findViewById(R.id.tvPhaseLabel);
        tvPhaseBig        = findViewById(R.id.tvPhaseBig);
        tvCountdown       = findViewById(R.id.tvCountdown);
        tvFeedback        = findViewById(R.id.tvFeedback);
        tvCycleCount      = findViewById(R.id.tvCycleCount);
        tvCorrectCount    = findViewById(R.id.tvCorrectCount);
        tvIncorrectCount  = findViewById(R.id.tvIncorrectCount);
        tvSessionAccuracy = findViewById(R.id.tvSessionAccuracy);
        progressMic       = findViewById(R.id.progressMic);
        breathOrb         = findViewById(R.id.breathOrb);
        orbOuter          = findViewById(R.id.orbOuter);
        btnStartStop      = findViewById(R.id.btnStartStop);
    }

    private void setupListeners() {
        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());
        btnStartStop.setOnClickListener(v -> {
            if (!sessionActive) {
                startSession();
            } else {
                stopSession(true);
            }
        });
    }

    // ── Permission ────────────────────────────────────────────────────────────

    private void checkMicPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO}, MIC_PERMISSION_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MIC_PERMISSION_CODE) {
            if (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED) {
                tvFeedback.setTextColor(getColor(R.color.error_red));
                tvFeedback.setText("Microphone permission required for breath detection.");
            }
        }
    }

    // ── Session control ──────────────────────────────────────────────────────

    private void startSession() {
        sessionActive  = true;
        cycleNumber    = 0;
        correctCount   = 0;
        incorrectCount = 0;
        sessionId      = db.startSession();

        btnStartStop.setText("STOP SESSION");
        updateScoreUI();
        analyzer.start();
        startPhase(PHASE_INHALE);
    }

    private void stopSession(boolean manual) {
        sessionActive = false;
        if (phaseTimer != null) phaseTimer.cancel();
        analyzer.stop();

        db.endSession(sessionId, correctCount, incorrectCount);

        currentPhase = PHASE_IDLE;
        btnStartStop.setText("START SESSION");
        tvPhaseLabel.setText("SESSION COMPLETE");
        tvPhaseBig.setText("息");
        tvCountdown.setText("—");

        double acc = (correctCount + incorrectCount) > 0
                ? (correctCount * 100.0 / (correctCount + incorrectCount)) : 0;

        tvFeedback.setTextColor(getColor(R.color.indigo_glow));
        tvFeedback.setText(String.format(Locale.getDefault(),
                "Session complete · %d cycles · %.0f%% accuracy", cycleNumber, acc));
    }

    // ── Phase engine ──────────────────────────────────────────────────────────

    private void startPhase(int phase) {
        currentPhase = phase;
        analyzer.resetPhaseAccumulator();

        long duration;
        String label, kanji;
        int color;

        switch (phase) {
            case PHASE_INHALE:
                label    = "INHALE";
                kanji    = "吸";
                duration = INHALE_MS;
                color    = getColor(R.color.indigo_glow);
                animateOrbExpand();
                break;
            case PHASE_HOLD:
                label    = "HOLD";
                kanji    = "留";
                duration = HOLD_MS;
                color    = getColor(R.color.warning_amber);
                animateOrbStill();
                break;
            case PHASE_EXHALE:
                label    = "EXHALE";
                kanji    = "呼";
                duration = EXHALE_MS;
                color    = getColor(R.color.success_green);
                animateOrbContract();
                break;
            default:
                return;
        }

        tvPhaseLabel.setText(label);
        tvPhaseBig.setTextColor(color);
        tvPhaseBig.setText(kanji);
        tvFeedback.setText("");

        if (phaseTimer != null) phaseTimer.cancel();
        phaseTimer = new CountDownTimer(duration, 100) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secs = (int) Math.ceil(millisUntilFinished / 1000.0);
                tvCountdown.setText(String.valueOf(secs));
            }

            @Override
            public void onFinish() {
                onPhaseFinished(phase);
            }
        }.start();
    }

    private void onPhaseFinished(int finishedPhase) {
        if (!sessionActive) return;

        switch (finishedPhase) {
            case PHASE_INHALE:
                inhaleAvg = analyzer.getPhaseAverageAmplitude();
                startPhase(PHASE_HOLD);
                break;

            case PHASE_HOLD:
                holdAvg = analyzer.getPhaseAverageAmplitude();
                startPhase(PHASE_EXHALE);
                break;

            case PHASE_EXHALE:
                exhaleAvg = analyzer.getPhaseAverageAmplitude();
                evaluateCycle();
                break;
        }
    }

    private void evaluateCycle() {
        cycleNumber++;
        boolean correct = BreathingAnalyzer.evaluateCycle(inhaleAvg, holdAvg, exhaleAvg);

        String notes = buildNotes(inhaleAvg, holdAvg, exhaleAvg);
        db.recordCycle(sessionId, cycleNumber, correct, inhaleAvg, holdAvg, exhaleAvg, notes);

        if (correct) {
            correctCount++;
            tvFeedback.setTextColor(getColor(R.color.success_green));
            tvFeedback.setText("✓ Good cycle — breath aligned with Ki");
        } else {
            incorrectCount++;
            tvFeedback.setTextColor(getColor(R.color.error_red));
            tvFeedback.setText(buildFeedbackHint(inhaleAvg, holdAvg, exhaleAvg));
        }

        tvCycleCount.setText("Cycle " + cycleNumber);
        updateScoreUI();

        if (cycleNumber >= TOTAL_CYCLES) {
            stopSession(false);
        } else {
            // Brief 1s pause before next cycle
            breathOrb.postDelayed(() -> startPhase(PHASE_INHALE), 1200);
        }
    }

    private String buildFeedbackHint(float inhale, float hold, float exhale) {
        if (inhale < BreathingAnalyzer.INHALE_THRESHOLD)
            return "× Inhale deeper through the nose — from the tanden";
        if (hold > BreathingAnalyzer.SILENCE_THRESHOLD)
            return "× Hold phase: keep still, breathe very gently";
        if (exhale < BreathingAnalyzer.EXHALE_THRESHOLD)
            return "× Exhale more fully — soft 'ahhh' sound helps";
        return "× Keep working on breath alignment";
    }

    private String buildNotes(float i, float h, float e) {
        return String.format(Locale.US, "inhale=%.1f hold=%.1f exhale=%.1f", i, h, e);
    }

    private void updateScoreUI() {
        tvCorrectCount.setText(String.valueOf(correctCount));
        tvIncorrectCount.setText(String.valueOf(incorrectCount));
        int total = correctCount + incorrectCount;
        if (total > 0) {
            double acc = (correctCount * 100.0 / total);
            tvSessionAccuracy.setText(String.format(Locale.getDefault(), "%.0f%%", acc));
        } else {
            tvSessionAccuracy.setText("—");
        }
    }

    // ── Mic amplitude callback ────────────────────────────────────────────────

    @Override
    public void onAmplitudeUpdate(int amplitude) {
        progressMic.setProgress(amplitude);
    }

    // ── Orb animations ────────────────────────────────────────────────────────

    private void animateOrbExpand() {
        breathOrb.clearAnimation();
        breathOrb.animate().scaleX(1.4f).scaleY(1.4f)
                .setDuration((long) (INHALE_MS * 0.9)).start();
        orbOuter.animate().alpha(0.9f).setDuration(INHALE_MS).start();
    }

    private void animateOrbStill() {
        breathOrb.animate().scaleX(1.4f).scaleY(1.4f)
                .setDuration(HOLD_MS).start();
    }

    private void animateOrbContract() {
        breathOrb.animate().scaleX(0.8f).scaleY(0.8f)
                .setDuration((long) (EXHALE_MS * 0.9)).start();
        orbOuter.animate().alpha(0.3f).setDuration(EXHALE_MS).start();
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    protected void onPause() {
        super.onPause();
        if (sessionActive) stopSession(true);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        analyzer.stop();
        if (phaseTimer != null) phaseTimer.cancel();
    }
}
