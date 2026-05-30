package com.info.kaloritakip;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // UI Elemanlarını bul (Animasyon için)
        View mainLayout = findViewById(android.R.id.content);
        
        // Basit bir fade-in efekti
        mainLayout.setAlpha(0f);
        mainLayout.animate()
                .alpha(1f)
                .setDuration(1000)
                .setListener(null);

        // 2.5 saniye sonra LoginActivity'ye yönlendir
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }
        }, 2500);
    }
}