package com.info.kaloritakip;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class OrucActivity extends AppCompatActivity {

    private TextView textKalanSure, textOrucDurumu;
    private Button btnOrucBaslat;
    private ProgressBar progressOruc;
    private CountDownTimer countDownTimer;
    private boolean orucCalisiyor = false;
    private long orucBitisZamani;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_oruc);

        textKalanSure = findViewById(R.id.textKalanSure);
        textOrucDurumu = findViewById(R.id.textOrucDurumu);
        btnOrucBaslat = findViewById(R.id.btnOrucBaslat);
        progressOruc = findViewById(R.id.progressOruc);

        SharedPreferences sp = getSharedPreferences("OrucVerileri", MODE_PRIVATE);
        orucBitisZamani = sp.getLong("bitisZamani", 0);

        long suan = System.currentTimeMillis();
        if (orucBitisZamani > suan) {
            sayaciBaslat(orucBitisZamani - suan);
        }

        btnOrucBaslat.setOnClickListener(v -> {
            if (!orucCalisiyor) {
                long onAltiSaat = 16 * 60 * 60 * 1000;
                orucBitisZamani = System.currentTimeMillis() + onAltiSaat;
                sp.edit().putLong("bitisZamani", orucBitisZamani).apply();
                sayaciBaslat(onAltiSaat);
            } else {
                if (countDownTimer != null) countDownTimer.cancel();
                orucCalisiyor = false;
                sp.edit().putLong("bitisZamani", 0).apply();
                textKalanSure.setText("16:00:00");
                textOrucDurumu.setText("BAŞLAMADI");
                btnOrucBaslat.setText("ORUCU ŞİMDİ BAŞLAT");
                progressOruc.setProgress(0);
            }
        });

        findViewById(R.id.navGunluk).setOnClickListener(v -> {
            Intent intent = new Intent(OrucActivity.this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        findViewById(R.id.navProfil).setOnClickListener(v -> {
            Intent intent = new Intent(OrucActivity.this, ProfilActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }

    private void sayaciBaslat(long sure) {
        orucCalisiyor = true;
        btnOrucBaslat.setText("ORUCU DURDUR");
        textOrucDurumu.setText("ORUÇTASIN 🔥");

        countDownTimer = new CountDownTimer(sure, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int hours = (int) (millisUntilFinished / (1000 * 60 * 60));
                int minutes = (int) (millisUntilFinished / (1000 * 60)) % 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;

                String formatliSure = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
                textKalanSure.setText(formatliSure);

                long toplamSure = 16 * 60 * 60 * 1000;
                int yuzde = (int) ((toplamSure - millisUntilFinished) * 100 / toplamSure);
                progressOruc.setProgress(yuzde);
            }

            @Override
            public void onFinish() {
                textKalanSure.setText("00:00:00");
                textOrucDurumu.setText("YEMEK VAKTİ! 🍽️");
                btnOrucBaslat.setText("ORUCU BAŞLAT");
                orucCalisiyor = false;
            }
        }.start();
    }
}