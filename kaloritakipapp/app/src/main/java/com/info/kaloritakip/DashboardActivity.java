package com.info.kaloritakip;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity implements SensorEventListener {

    private TextView textTarih, textAlinanKaloriOzeti, textYakilanKaloriOzeti;
    private TextView textKalanKalori, textKarbonGram, textProteinGram, textYagGram;
    private ProgressBar progressKalori, progressKarbon, progressProtein, progressYag;

    private TextView textKahvaltiKcal, textOgleKcal, textAksamKcal, textAtistirmalikKcal;
    private Button btnOgunEkleKahvalti, btnOgunEkleOgle, btnOgunEkleAksam, btnOgunEkleAtistirmalik;

    private TextView textAktiviteIsmi, textYakilanKalori;
    private Button btnAktiviteEkle;

    private TextView textHedefSu, textIcilenSu;

    private TextView textAtilanAdim, textAdimKalori;
    private SensorManager sensorManager;
    private Sensor adimSensoru;
    private boolean adimsayarCalisiyor = false;
    private int sistemBaslangicAdimi = 0;
    private static final int IZIN_KODU = 100;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        dbHelper = new DatabaseHelper(this);
        yeniGunKontrolu();

        textTarih = findViewById(R.id.textTarih);
        textAlinanKaloriOzeti = findViewById(R.id.textAlinanKaloriOzeti);
        textYakilanKaloriOzeti = findViewById(R.id.textYakilanKaloriOzeti);

        SimpleDateFormat sdf = new SimpleDateFormat("d MMMM yyyy EEEE", new Locale("tr"));
        String bugunTarih = sdf.format(new Date());
        textTarih.setText(bugunTarih);

        textKalanKalori = findViewById(R.id.textKalanKalori);
        textKarbonGram = findViewById(R.id.textKarbonGram);
        textProteinGram = findViewById(R.id.textProteinGram);
        textYagGram = findViewById(R.id.textYagGram);

        progressKalori = findViewById(R.id.progressKalori);
        progressKarbon = findViewById(R.id.progressKarbon);
        progressProtein = findViewById(R.id.progressProtein);
        progressYag = findViewById(R.id.progressYag);

        textKahvaltiKcal = findViewById(R.id.textKahvaltiKcal);
        textOgleKcal = findViewById(R.id.textOgleKcal);
        textAksamKcal = findViewById(R.id.textAksamKcal);
        textAtistirmalikKcal = findViewById(R.id.textAtistirmalikKcal);

        btnOgunEkleKahvalti = findViewById(R.id.btnOgunEkleKahvalti);
        btnOgunEkleOgle = findViewById(R.id.btnOgunEkleOgle);
        btnOgunEkleAksam = findViewById(R.id.btnOgunEkleAksam);
        btnOgunEkleAtistirmalik = findViewById(R.id.btnOgunEkleAtistirmalik);

        textAktiviteIsmi = findViewById(R.id.textAktiviteIsmi);
        textYakilanKalori = findViewById(R.id.textYakilanKalori);
        btnAktiviteEkle = findViewById(R.id.btnAktiviteEkle);

        textHedefSu = findViewById(R.id.textHedefSu);
        textIcilenSu = findViewById(R.id.textIcilenSu);

        textAtilanAdim = findViewById(R.id.textAtilanAdim);
        textAdimKalori = findViewById(R.id.textAdimKalori);

        btnOgunEkleKahvalti.setOnClickListener(v -> baslatActivity("kahvaltiKalori", "Kahvaltı"));
        btnOgunEkleOgle.setOnClickListener(v -> baslatActivity("ogleKalori", "Öğle Yemeği"));
        btnOgunEkleAksam.setOnClickListener(v -> baslatActivity("aksamKalori", "Akşam Yemeği"));
        btnOgunEkleAtistirmalik.setOnClickListener(v -> baslatActivity("atistirmalikKalori", "Atıştırmalık"));

        btnAktiviteEkle.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, AktiviteEkleActivity.class));
        });

        TextView iconTakvimGit = findViewById(R.id.iconTakvimGit);
        if (iconTakvimGit != null) {
            iconTakvimGit.setOnClickListener(v -> startActivity(new Intent(DashboardActivity.this, GecmisActivity.class)));
        }

        LinearLayout navProfil = findViewById(R.id.navProfil);
        if (navProfil != null) {
            navProfil.setOnClickListener(v -> {
                Intent intent = new Intent(DashboardActivity.this, ProfilActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
            });
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACTIVITY_RECOGNITION}, IZIN_KODU);
        } else {
            adimsayariBaslat();
        }

        LinearLayout navOruc = findViewById(R.id.navOruc);
        if (navOruc != null) {
            navOruc.setOnClickListener(v -> {
                startActivity(new Intent(DashboardActivity.this, OrucActivity.class));
                overridePendingTransition(0, 0);
            });
        }
    }

    private void yeniGunKontrolu() {
        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", new Locale("tr"));
        String bugunTarihFormatli = sdf.format(new Date());
        String sonGirisTarihi = sp.getString("son_giris_tarihi", "");

        if (!sonGirisTarihi.equals(bugunTarihFormatli)) {
            if (!sonGirisTarihi.isEmpty()) {
                String aktifEmail = sp.getString("aktif_kullanici_email", "Bilinmeyen Kullanıcı");
                int dününAlinanKalorisi = sp.getInt("alinanKalori", 0);
                int dününYakilanKalorisi = sp.getInt("yakilanKalori", 0);
                int dününSuyu = sp.getInt("icilenSu", 0);

                dbHelper.gunuKaydet(aktifEmail, sonGirisTarihi, dününAlinanKalorisi, dününYakilanKalorisi, dününSuyu);
            }

            SharedPreferences.Editor editor = sp.edit();
            editor.putInt("alinanKalori", 0);
            editor.putFloat("alinanKarbon", 0f);
            editor.putFloat("alinanProtein", 0f);
            editor.putFloat("alinanYag", 0f);

            editor.putInt("kahvaltiKalori", 0);
            editor.putInt("ogleKalori", 0);
            editor.putInt("aksamKalori", 0);
            editor.putInt("atistirmalikKalori", 0);

            editor.putString("kahvaltiKalori_liste", "Henüz bir şey eklemedin.");
            editor.putString("ogleKalori_liste", "Henüz bir şey eklemedin.");
            editor.putString("aksamKalori_liste", "Henüz bir şey eklemedin.");
            editor.putString("atistirmalikKalori_liste", "Henüz bir şey eklemedin.");

            editor.putString("kahvaltiKalori_data", "[]");
            editor.putString("ogleKalori_data", "[]");
            editor.putString("aksamKalori_data", "[]");
            editor.putString("atistirmalikKalori_data", "[]");

            editor.putInt("yakilanKalori", 0);
            editor.putInt("icilenSu", 0);
            editor.putString("sonAktiviteIsmi", "Henüz antrenman yapılmadı.");
            editor.putString("son_giris_tarihi", bugunTarihFormatli);
            editor.apply();

            sistemBaslangicAdimi = 0;
        }
    }

    private void baslatActivity(String key, String isim) {
        Intent intent = new Intent(DashboardActivity.this, OgunEkleActivity.class);
        intent.putExtra("ogunKey", key);
        intent.putExtra("ogunIsmi", isim);
        startActivity(intent);
    }

    private void adimsayariBaslat() {
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            adimSensoru = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
            if (adimSensoru != null) {
                sensorManager.registerListener(this, adimSensoru, SensorManager.SENSOR_DELAY_UI);
                adimsayarCalisiyor = true;
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            if (sistemBaslangicAdimi == 0) {
                sistemBaslangicAdimi = (int) event.values[0];
            }
            int guncelAdim = (int) event.values[0] - sistemBaslangicAdimi;
            if(guncelAdim < 0) guncelAdim = 0;

            int yakilanAdimKalorisi = (int) (guncelAdim * 0.04);
            textAtilanAdim.setText(guncelAdim + " Adım");
            textAdimKalori.setText(yakilanAdimKalorisi + " kcal yakıldı 🔥");
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == IZIN_KODU && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            adimsayariBaslat();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        ekraniGuncelle();
        if (!adimsayarCalisiyor && ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) == PackageManager.PERMISSION_GRANTED) {
            adimsayariBaslat();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null && adimsayarCalisiyor) {
            sensorManager.unregisterListener(this);
            adimsayarCalisiyor = false;
        }
    }

    private void ekraniGuncelle() {
        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);

        float kilo = sp.getFloat("kilo", 70);

        int kahvalti = sp.getInt("kahvaltiKalori", 0);
        int ogle = sp.getInt("ogleKalori", 0);
        int aksam = sp.getInt("aksamKalori", 0);
        int atistirmalik = sp.getInt("atistirmalikKalori", 0);

        int alinanKalori = kahvalti + ogle + aksam + atistirmalik;
        sp.edit().putInt("alinanKalori", alinanKalori).apply();

        float alinanKarbon = sp.getFloat("alinanKarbon", 0f);
        float alinanProtein = sp.getFloat("alinanProtein", 0f);
        float alinanYag = sp.getFloat("alinanYag", 0f);

        int hedefKalori = sp.getInt("hedefKalori", 2000);
        int hedefKarbon = (hedefKalori / 2) / 4;
        int hedefProtein = (hedefKalori / 4) / 4;
        int hedefYag = (hedefKalori / 4) / 9;

        int hedefKahvalti = (int) (hedefKalori * 0.25);
        int hedefOgle = (int) (hedefKalori * 0.35);
        int hedefAksam = (int) (hedefKalori * 0.30);
        int hedefAtistirmalik = (int) (hedefKalori * 0.10);

        int toplamYakilan = sp.getInt("yakilanKalori", 0);

        textAlinanKaloriOzeti.setText(String.valueOf(alinanKalori));
        textYakilanKaloriOzeti.setText(String.valueOf(toplamYakilan));

        int kalan = hedefKalori - alinanKalori;
        if(kalan < 0) kalan = 0;

        textKalanKalori.setText(String.valueOf(kalan));
        progressKalori.setProgress(hedefKalori > 0 ? Math.min(alinanKalori * 100 / hedefKalori, 100) : 0);

        textKarbonGram.setText((int)alinanKarbon + " / " + hedefKarbon + " g");
        progressKarbon.setProgress(hedefKarbon > 0 ? Math.min((int)(alinanKarbon * 100f / hedefKarbon), 100) : 0);

        textProteinGram.setText((int)alinanProtein + " / " + hedefProtein + " g");
        progressProtein.setProgress(hedefProtein > 0 ? Math.min((int)(alinanProtein * 100f / hedefProtein), 100) : 0);

        textYagGram.setText((int)alinanYag + " / " + hedefYag + " g");
        progressYag.setProgress(hedefYag > 0 ? Math.min((int)(alinanYag * 100f / hedefYag), 100) : 0);

        textKahvaltiKcal.setText(kahvalti + " / " + hedefKahvalti + " kcal");
        textOgleKcal.setText(ogle + " / " + hedefOgle + " kcal");
        textAksamKcal.setText(aksam + " / " + hedefAksam + " kcal");
        textAtistirmalikKcal.setText(atistirmalik + " / " + hedefAtistirmalik + " kcal");

        String sonSpor = sp.getString("sonAktiviteIsmi", "Henüz antrenman yapılmadı.");

        if (sonSpor.contains("kcal") && sonSpor.contains("Henüz antrenman yapılmadı.")) {
            sonSpor = sonSpor.replace("Henüz antrenman yapılmadı.", "").trim();
            sp.edit().putString("sonAktiviteIsmi", sonSpor).apply();
        }

        textAktiviteIsmi.setText(sonSpor);
        if (toplamYakilan > 0) {
            textYakilanKalori.setText("Toplam: " + toplamYakilan + " kcal 🔥");
        } else {
            textYakilanKalori.setText("Aktivite Ekle!");
        }

        int icilenSuMl = sp.getInt("icilenSu", 0);
        int hedefSuMl = (int) (kilo * 35);
        double icilenLitre = icilenSuMl / 1000.0;
        double hedefLitre = hedefSuMl / 1000.0;

        textHedefSu.setText(String.format(new Locale("tr"), "Hedef: %.2f l.", hedefLitre));
        textIcilenSu.setText(String.format(new Locale("tr"), "%.2f l.", icilenLitre));

        GridLayout gridSuBardaklari = findViewById(R.id.gridSuBardaklari);
        if (gridSuBardaklari != null) {
            gridSuBardaklari.removeAllViews();

            int bardakSayisi = icilenSuMl / 250;
            float scale = getResources().getDisplayMetrics().density;

            int widthPx = (int) (28 * scale + 0.5f);
            int heightPx = (int) (36 * scale + 0.5f);
            int marginPx = (int) (8 * scale + 0.5f);

            for (int i = 0; i < bardakSayisi; i++) {
                ImageView bardak = new ImageView(this);
                bardak.setImageResource(R.drawable.bg_bardak_dolu);

                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = widthPx;
                params.height = heightPx;
                params.setMargins(marginPx, marginPx, marginPx, marginPx);
                bardak.setLayoutParams(params);

                gridSuBardaklari.addView(bardak);
            }

            ImageView btnYeniBardak = new ImageView(this);
            btnYeniBardak.setImageResource(R.drawable.bg_bardak_bos);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = widthPx;
            params.height = heightPx;
            params.setMargins(marginPx, marginPx, marginPx, marginPx);
            btnYeniBardak.setLayoutParams(params);

            btnYeniBardak.setOnClickListener(v -> {
                SharedPreferences sp2 = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
                sp2.edit().putInt("icilenSu", sp2.getInt("icilenSu", 0) + 250).apply();
                ekraniGuncelle();
            });

            gridSuBardaklari.addView(btnYeniBardak);
        }
    }
}