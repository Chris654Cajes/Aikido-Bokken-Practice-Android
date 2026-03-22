package com.aikido.breath;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = DatabaseHelper.getInstance(this);

        Button btnStart   = findViewById(R.id.btnStartSession);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnGuide   = findViewById(R.id.btnGuide);
        TextView tvDate   = findViewById(R.id.tvDate);

        // Date
        String date = new SimpleDateFormat("MMM d", Locale.getDefault()).format(new Date());
        tvDate.setText(date);

        btnStart.setOnClickListener(v ->
                startActivity(new Intent(this, BreathingSessionActivity.class)));

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        btnGuide.setOnClickListener(v ->
                startActivity(new Intent(this, GuideActivity.class)));

        // Entrance animation
        findViewById(R.id.heroOrbOuter).startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.orb_pulse));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStats();
    }

    private void refreshStats() {
        TextView tvToday    = findViewById(R.id.tvSessionsToday);
        TextView tvAccuracy = findViewById(R.id.tvAccuracy);
        TextView tvStreak   = findViewById(R.id.tvStreak);

        int today = db.getTodaySessionCount();
        double acc = db.getOverallAccuracy();
        int streak = db.getBestStreak();

        tvToday.setText(String.valueOf(today));
        tvAccuracy.setText(acc > 0 ? String.format(Locale.getDefault(), "%.0f%%", acc) : "—");
        tvStreak.setText(String.valueOf(streak));
    }
}
