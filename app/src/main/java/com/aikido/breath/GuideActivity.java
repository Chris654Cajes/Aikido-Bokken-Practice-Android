package com.aikido.breath;

import android.os.Bundle;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;

public class GuideActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guide);

        findViewById(R.id.btnBack).setOnClickListener(v -> onBackPressed());

        // Stagger card animations
        int[] cards = {R.id.cardIntro, R.id.cardInhale, R.id.cardHold,
                R.id.cardExhale, R.id.cardTips};
        for (int i = 0; i < cards.length; i++) {
            final int delay = i * 100;
            android.view.View card = findViewById(cards[i]);
            card.setAlpha(0f);
            card.setTranslationY(30f);
            card.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(200 + delay)
                .start();
        }
    }
}
