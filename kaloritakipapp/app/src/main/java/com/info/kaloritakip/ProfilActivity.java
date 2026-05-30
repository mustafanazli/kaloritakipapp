package com.info.kaloritakip;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ProfilActivity extends AppCompatActivity {

    private TextView textDuzenle, textProfilAdSoyad;
    private LinearLayout layoutGorunum, layoutDuzenle;
    private TextView tvProfilKilo, tvProfilBoy, tvProfilYas, tvProfilHedef;
    private EditText editProfilKilo, editProfilBoy, editProfilYas, editProfilHedefKalori;
    private Button btnProfilGuncelle, btnCikisYap;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profil);

        dbHelper = new DatabaseHelper(this);

        textDuzenle = findViewById(R.id.textDuzenle);
        textProfilAdSoyad = findViewById(R.id.textProfilAdSoyad);

        layoutGorunum = findViewById(R.id.layoutGorunum);
        layoutDuzenle = findViewById(R.id.layoutDuzenle);
        tvProfilKilo = findViewById(R.id.tvProfilKilo);
        tvProfilBoy = findViewById(R.id.tvProfilBoy);
        tvProfilYas = findViewById(R.id.tvProfilYas);
        tvProfilHedef = findViewById(R.id.tvProfilHedef);
        editProfilKilo = findViewById(R.id.editProfilKilo);
        editProfilBoy = findViewById(R.id.editProfilBoy);
        editProfilYas = findViewById(R.id.editProfilYas);
        editProfilHedefKalori = findViewById(R.id.editProfilHedefKalori);
        btnProfilGuncelle = findViewById(R.id.btnProfilGuncelle);
        btnCikisYap = findViewById(R.id.btnCikisYap);

        bilgileriEkranaYansit();
        kullaniciAdiniYukle();

        textDuzenle.setOnClickListener(v -> {
            if (layoutGorunum.getVisibility() == View.VISIBLE) {
                layoutGorunum.setVisibility(View.GONE);
                layoutDuzenle.setVisibility(View.VISIBLE);
                textDuzenle.setText("İptal ❌");
                textDuzenle.setTextColor(Color.parseColor("#E74C3C"));
            } else {
                layoutGorunum.setVisibility(View.VISIBLE);
                layoutDuzenle.setVisibility(View.GONE);
                textDuzenle.setText("Düzenle ✏️");
                textDuzenle.setTextColor(Color.parseColor("#3498DB"));
            }
        });

        btnCikisYap.setOnClickListener(v -> {
            SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();

            editor.putBoolean("kayitli", false);
            editor.apply();

            Toast.makeText(this, "Çıkış Yapıldı. Görüşürüz! 👋", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(ProfilActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnProfilGuncelle.setOnClickListener(v -> {
            String kiloStr = editProfilKilo.getText().toString().trim();
            String boyStr = editProfilBoy.getText().toString().trim();
            String yasStr = editProfilYas.getText().toString().trim();
            String hedefStr = editProfilHedefKalori.getText().toString().trim();

            if (kiloStr.isEmpty() || boyStr.isEmpty() || yasStr.isEmpty() || hedefStr.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldur!", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();
            editor.putFloat("kilo", Float.parseFloat(kiloStr));
            editor.putInt("boy", Integer.parseInt(boyStr));
            editor.putInt("yas", Integer.parseInt(yasStr));
            editor.putInt("hedefKalori", Integer.parseInt(hedefStr));
            editor.apply();

            String aktifEmail = sp.getString("aktif_kullanici_email", "");
            if (!aktifEmail.isEmpty()) {
                dbHelper.profilGuncelle(aktifEmail, Integer.parseInt(boyStr), Float.parseFloat(kiloStr), Integer.parseInt(yasStr), Integer.parseInt(hedefStr));
            }

            Toast.makeText(this, "Profil güncellendi! 😎", Toast.LENGTH_SHORT).show();
            bilgileriEkranaYansit();
            layoutGorunum.setVisibility(View.VISIBLE);
            layoutDuzenle.setVisibility(View.GONE);
            textDuzenle.setText("Düzenle ✏️");
            textDuzenle.setTextColor(Color.parseColor("#3498DB"));
        });

        LinearLayout navGunluk = findViewById(R.id.navGunluk);
        if (navGunluk != null) {
            navGunluk.setOnClickListener(v -> {
                Intent intent = new Intent(ProfilActivity.this, DashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                overridePendingTransition(0, 0);
            });
        }
    }

    private void kullaniciAdiniYukle() {
        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
        String adSoyad = sp.getString("aktif_kullanici_ad", "Misafir Kullanıcı");

        textProfilAdSoyad.setText(adSoyad);
    }

    private void bilgileriEkranaYansit() {
        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
        tvProfilKilo.setText(sp.getFloat("kilo", 0f) + " kg");
        tvProfilBoy.setText(sp.getInt("boy", 0) + " cm");
        tvProfilYas.setText(String.valueOf(sp.getInt("yas", 0)));
        tvProfilHedef.setText(sp.getInt("hedefKalori", 0) + " kcal");

        editProfilKilo.setText(String.valueOf(sp.getFloat("kilo", 0f)));
        editProfilBoy.setText(String.valueOf(sp.getInt("boy", 0)));
        editProfilYas.setText(String.valueOf(sp.getInt("yas", 0)));
        editProfilHedefKalori.setText(String.valueOf(sp.getInt("hedefKalori", 0)));
    }
}