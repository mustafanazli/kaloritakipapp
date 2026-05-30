package com.info.kaloritakip;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class GecmisActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private TextView textToplamAktifGun, textKayitYok;
    private LinearLayout layoutGunlukOzet;
    private TextView textOzetTarih, textOzetAlinan, textOzetYakilan, textOzetSu;

    private DatabaseHelper dbHelper;
    private HashMap<String, int[]> gecmisKayitlar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gecmis);

        findViewById(R.id.btnGeriContainer).setOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        gecmisKayitlar = new HashMap<>();

        calendarView = findViewById(R.id.calendarView);
        textToplamAktifGun = findViewById(R.id.textToplamAktifGun);
        textKayitYok = findViewById(R.id.textKayitYok);
        layoutGunlukOzet = findViewById(R.id.layoutGunlukOzet);
        textOzetTarih = findViewById(R.id.textOzetTarih);
        textOzetAlinan = findViewById(R.id.textOzetAlinan);
        textOzetYakilan = findViewById(R.id.textOzetYakilan);
        textOzetSu = findViewById(R.id.textOzetSu);

        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
        String aktifEmail = sp.getString("aktif_kullanici_email", "");

        int toplamGun = 0;
        Cursor cursor = dbHelper.gecmisGunleriGetir(aktifEmail);
        if (cursor != null && cursor.moveToFirst()) {
            do {
                String tarih = cursor.getString(cursor.getColumnIndexOrThrow("tarih"));
                int alinan = cursor.getInt(cursor.getColumnIndexOrThrow("alinan_kalori"));
                int yakilan = cursor.getInt(cursor.getColumnIndexOrThrow("yakilan_kalori"));
                int su = cursor.getInt(cursor.getColumnIndexOrThrow("icilen_su"));

                gecmisKayitlar.put(tarih, new int[]{alinan, yakilan, su});
                toplamGun++;
            } while (cursor.moveToNext());
            cursor.close();
        }

        textToplamAktifGun.setText((toplamGun + 1) + " gün");

        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", new Locale("tr"));
        String bugun = sdf.format(new Date());
        guneAitBilgileriGoster(bugun, sp);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String secilenTarih = String.format(Locale.getDefault(), "%02d.%02d.%04d", dayOfMonth, month + 1, year);
            guneAitBilgileriGoster(secilenTarih, sp);
        });

        findViewById(R.id.navGunluk).setOnClickListener(v -> {
            Intent intent = new Intent(GecmisActivity.this, DashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });

        findViewById(R.id.navProfil).setOnClickListener(v -> {
            Intent intent = new Intent(GecmisActivity.this, ProfilActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            overridePendingTransition(0, 0);
        });
    }

    private void guneAitBilgileriGoster(String secilenTarih, SharedPreferences sp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", new Locale("tr"));
        String bugun = sdf.format(new Date());

        if (secilenTarih.equals(bugun)) {
            layoutGunlukOzet.setVisibility(View.VISIBLE);
            textKayitYok.setVisibility(View.GONE);

            textOzetTarih.setText("Seçilen Tarih: " + secilenTarih + " (Bugün)");
            textOzetAlinan.setText(sp.getInt("alinanKalori", 0) + " kcal");
            textOzetYakilan.setText(sp.getInt("yakilanKalori", 0) + " kcal");
            textOzetSu.setText(String.format("%.2f L", sp.getInt("icilenSu", 0) / 1000.0));
        }
        else if (gecmisKayitlar.containsKey(secilenTarih)) {
            layoutGunlukOzet.setVisibility(View.VISIBLE);
            textKayitYok.setVisibility(View.GONE);

            int[] data = gecmisKayitlar.get(secilenTarih);
            textOzetTarih.setText("Seçilen Tarih: " + secilenTarih);
            textOzetAlinan.setText(data[0] + " kcal");
            textOzetYakilan.setText(data[1] + " kcal");
            textOzetSu.setText(String.format("%.2f L", data[2] / 1000.0));
        }
        else {
            layoutGunlukOzet.setVisibility(View.GONE);
            textKayitYok.setVisibility(View.VISIBLE);
        }
    }
}