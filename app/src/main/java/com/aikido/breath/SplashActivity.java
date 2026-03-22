package com.aikido.breath;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        View ringOuter = findViewById(R.id.ringOuter);
        View orbCenter = findViewById(R.id.orbCenter);
        TextView tvKokyu = findViewById(R.id.tvKokyu);
        TextView tvSub   = findViewById(R.id.tvSubtitle);
        TextView tvName  = findViewById(R.id.tvAppName);

        // Start pulse animation on the orb
        ringOuter.startAnimation(AnimationUtils.loadAnimation(this, R.anim.orb_pulse));

        // Staggered fade-in for text elements
        tvName.setAlpha(0f);
        tvKokyu.setAlpha(0f);
        tvSub.setAlpha(0f);

        tvName.animate().alpha(1f).setDuration(800).setStartDelay(200).start();
        tvKokyu.animate().alpha(1f).setDuration(800).setStartDelay(400).start();
        tvSub.animate().alpha(1f).setDuration(800).setStartDelay(600).start();

        // Orb center fade in
        orbCenter.setAlpha(0f);
        orbCenter.animate().alpha(1f).setDuration(1200).setStartDelay(100).start();

        // Navigate after 2.4 seconds
        new Handler().postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, 2400);
    }
}
