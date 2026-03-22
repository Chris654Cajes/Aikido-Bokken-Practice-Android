package com.aikido.breath;

import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;

/**
 * BreathingAnalyzer uses the device microphone to detect breathing phases.
 *
 * Detection logic:
 *   - Samples raw PCM audio at 44100 Hz in 16-bit mono.
 *   - Computes RMS amplitude of each buffer read (~10ms windows).
 *   - Exposes a smoothed amplitude value for the UI progress bar.
 *   - Classifies each window as BREATH (above threshold) or SILENCE (below).
 *
 * Breath phase scoring (called from BreathingSessionActivity):
 *   - INHALE phase: expects a moderately audible breath (RMS > INHALE_THRESHOLD)
 *   - HOLD phase:   expects near-silence (RMS < SILENCE_THRESHOLD)
 *   - EXHALE phase: expects audible breath, slightly louder than inhale
 *     (RMS > EXHALE_THRESHOLD, which may also detect a soft vocalization)
 */
public class BreathingAnalyzer {

    public interface BreathListener {
        /** Called ~10 times/sec on the main thread with current smoothed amplitude 0–100. */
        void onAmplitudeUpdate(int amplitude);
    }

    // ── Thresholds (tunable) ─────────────────────────────────────────────────
    // Values are normalized RMS 0–100.
    public static final int SILENCE_THRESHOLD = 8;
    public static final int INHALE_THRESHOLD  = 20;
    public static final int EXHALE_THRESHOLD  = 18;

    private static final int SAMPLE_RATE   = 44100;
    private static final int CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO;
    private static final int AUDIO_FORMAT  = AudioFormat.ENCODING_PCM_16BIT;

    private AudioRecord audioRecord;
    private Thread recordThread;
    private volatile boolean isRecording = false;
    private BreathListener listener;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Smoothed amplitude (exponential moving average)
    private float smoothedAmp = 0f;
    private static final float SMOOTH_ALPHA = 0.3f;

    // Phase amplitude accumulators (reset each phase)
    private float phaseAmpSum = 0f;
    private int   phaseAmpCount = 0;

    public BreathingAnalyzer(BreathListener listener) {
        this.listener = listener;
    }

    public void start() {
        if (isRecording) return;
        int bufferSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT);
        audioRecord = new AudioRecord(MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT, bufferSize * 4);
        audioRecord.startRecording();
        isRecording = true;

        recordThread = new Thread(() -> {
            short[] buffer = new short[bufferSize];
            while (isRecording) {
                int read = audioRecord.read(buffer, 0, buffer.length);
                if (read > 0) {
                    float rms = computeRms(buffer, read);
                    float normalized = Math.min(100f, rms / 32768f * 400f);
                    smoothedAmp = SMOOTH_ALPHA * normalized + (1 - SMOOTH_ALPHA) * smoothedAmp;
                    phaseAmpSum += smoothedAmp;
                    phaseAmpCount++;
                    final int amp = (int) smoothedAmp;
                    mainHandler.post(() -> {
                        if (listener != null) listener.onAmplitudeUpdate(amp);
                    });
                }
                try { Thread.sleep(50); } catch (InterruptedException ignored) {}
            }
        }, "BreathRecorder");
        recordThread.start();
    }

    public void stop() {
        isRecording = false;
        if (audioRecord != null) {
            audioRecord.stop();
            audioRecord.release();
            audioRecord = null;
        }
        if (recordThread != null) {
            recordThread.interrupt();
            recordThread = null;
        }
    }

    /** Call at the start of each new breath phase to reset accumulation. */
    public void resetPhaseAccumulator() {
        phaseAmpSum = 0f;
        phaseAmpCount = 0;
    }

    /** Returns average amplitude recorded during the last phase (0–100). */
    public float getPhaseAverageAmplitude() {
        if (phaseAmpCount == 0) return 0f;
        return phaseAmpSum / phaseAmpCount;
    }

    /** Evaluates whether the INHALE phase was performed correctly. */
    public boolean evaluateInhale() {
        return getPhaseAverageAmplitude() >= INHALE_THRESHOLD;
    }

    /** Evaluates whether the HOLD phase was performed correctly (silence). */
    public boolean evaluateHold() {
        return getPhaseAverageAmplitude() < SILENCE_THRESHOLD;
    }

    /** Evaluates whether the EXHALE phase was performed correctly. */
    public boolean evaluateExhale() {
        return getPhaseAverageAmplitude() >= EXHALE_THRESHOLD;
    }

    /**
     * Evaluates a complete cycle (inhale avg, hold avg, exhale avg).
     * A cycle is CORRECT when all three phases pass their threshold.
     */
    public static boolean evaluateCycle(float inhaleAvg, float holdAvg, float exhaleAvg) {
        boolean inhaleOk = inhaleAvg >= INHALE_THRESHOLD;
        boolean holdOk   = holdAvg < SILENCE_THRESHOLD;
        boolean exhaleOk = exhaleAvg >= EXHALE_THRESHOLD;
        return inhaleOk && holdOk && exhaleOk;
    }

    public int getCurrentAmplitude() {
        return (int) smoothedAmp;
    }

    private float computeRms(short[] buffer, int length) {
        double sum = 0;
        for (int i = 0; i < length; i++) {
            sum += buffer[i] * buffer[i];
        }
        return (float) Math.sqrt(sum / length);
    }
}
