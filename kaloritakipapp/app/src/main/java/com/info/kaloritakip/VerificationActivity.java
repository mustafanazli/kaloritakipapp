package com.info.kaloritakip;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class VerificationActivity extends AppCompatActivity {

    private TextView textDogrulamaBilgi, textTekrarGonder;
    private EditText editDogrulamaKodu;
    private Button btnKoduOnayla;

    private String gelenIsim, gelenEmail, gelenSifre, beklenenKod;
    private boolean isFromForgotPassword = false;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        dbHelper = new DatabaseHelper(this);
        textDogrulamaBilgi = findViewById(R.id.textDogrulamaBilgi);
        editDogrulamaKodu = findViewById(R.id.editDogrulamaKodu);
        btnKoduOnayla = findViewById(R.id.btnKoduOnayla);
        textTekrarGonder = findViewById(R.id.textTekrarGonder);

        Intent intent = getIntent();
        if (intent != null) {
            gelenIsim = intent.getStringExtra("isim");
            gelenEmail = intent.getStringExtra("email");
            gelenSifre = intent.getStringExtra("sifre");
            beklenenKod = intent.getStringExtra("dogrulamaKodu");
            isFromForgotPassword = intent.getBooleanExtra("isFromForgotPassword", false);

            textDogrulamaBilgi.setText(gelenEmail + " adresine 6 haneli bir doğrulama kodu gönderdik.");
        }

        btnKoduOnayla.setOnClickListener(v -> {
            String girilenKod = editDogrulamaKodu.getText().toString().trim();

            if (girilenKod.equals(beklenenKod)) {

                if (isFromForgotPassword) {
                    Intent resetIntent = new Intent(VerificationActivity.this, ResetPasswordActivity.class);
                    resetIntent.putExtra("email", gelenEmail);
                    startActivity(resetIntent);
                    finish();

                } else {
                    if (dbHelper.kullaniciEkle(gelenIsim, gelenEmail, gelenSifre)) {

                        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
                        sp.edit()
                                .clear()
                                .putString("aktif_kullanici_email", gelenEmail)
                                .putString("aktif_kullanici_ad", gelenIsim)
                                .apply();

                        Toast.makeText(this, "Doğrulama Başarılı! Hoş Geldin 😎", Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(VerificationActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Veritabanı hatası oluştu!", Toast.LENGTH_SHORT).show();
                    }
                }
            } else {
                Toast.makeText(this, "Hatalı kod girdiniz! Lütfen tekrar deneyin.", Toast.LENGTH_SHORT).show();
            }
        });

        textTekrarGonder.setOnClickListener(v -> {
            beklenenKod = String.valueOf(new Random().nextInt(900000) + 100000);
            Toast.makeText(this, "YENİ TEST KODU: " + beklenenKod, Toast.LENGTH_LONG).show();
            textDogrulamaBilgi.setText("Yeni kod " + gelenEmail + " adresine gönderildi!");
            editDogrulamaKodu.setText("");
        });
    }
}