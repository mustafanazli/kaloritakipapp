package com.info.kaloritakip;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private RadioGroup rgCinsiyet;
    private EditText editYas, editBoy, editKilo;
    private Spinner spinnerAktivite;
    private Button btnKaydetVeBasla;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
        if (sp.getBoolean("kayitli", false)) {
            startActivity(new Intent(MainActivity.this, DashboardActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        rgCinsiyet = findViewById(R.id.rgCinsiyet);
        editYas = findViewById(R.id.editYas);
        editBoy = findViewById(R.id.editBoy);
        editKilo = findViewById(R.id.editKilo);
        spinnerAktivite = findViewById(R.id.spinnerAktivite);
        btnKaydetVeBasla = findViewById(R.id.btnKaydetVeBasla);

        String[] aktiviteler = {
                "Masa Başı (Çok az hareket)",
                "Az Hareketli (Haftada 1-2 gün egzersiz)",
                "Orta Hareketli (Haftada 3-5 gün egzersiz)",
                "Çok Hareketli (Haftada 6-7 gün egzersiz)"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, aktiviteler);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAktivite.setAdapter(adapter);

        btnKaydetVeBasla.setOnClickListener(v -> hesaplaVeKaydet());
    }

    private void hesaplaVeKaydet() {
        String yasStr = editYas.getText().toString();
        String boyStr = editBoy.getText().toString();
        String kiloStr = editKilo.getText().toString();

        if (yasStr.isEmpty() || boyStr.isEmpty() || kiloStr.isEmpty()) {
            Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
            return;
        }

        int yas = Integer.parseInt(yasStr);
        int boy = Integer.parseInt(boyStr);
        float kilo = Float.parseFloat(kiloStr);

        boolean erkekMi = (rgCinsiyet.getCheckedRadioButtonId() == R.id.rbErkek);

        double bmr;
        if (erkekMi) {
            bmr = (10 * kilo) + (6.25 * boy) - (5 * yas) + 5;
        } else {
            bmr = (10 * kilo) + (6.25 * boy) - (5 * yas) - 161;
        }

        double aktiviteCarpani = 1.2;
        int secilenAktivite = spinnerAktivite.getSelectedItemPosition();
        if (secilenAktivite == 1) aktiviteCarpani = 1.375;
        else if (secilenAktivite == 2) aktiviteCarpani = 1.55;
        else if (secilenAktivite == 3) aktiviteCarpani = 1.725;

        int gunlukHedefKcal = (int) Math.round(bmr * aktiviteCarpani);

        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
        SharedPreferences.Editor editor = sp.edit();

        editor.putBoolean("kayitli", true);
        editor.putFloat("kilo", kilo);
        editor.putInt("boy", boy);
        editor.putInt("yas", yas);
        editor.putInt("hedefKalori", gunlukHedefKcal);

        editor.putInt("alinanKalori", 0);
        editor.putFloat("alinanKarbon", 0f);
        editor.putFloat("alinanProtein", 0f);
        editor.putFloat("alinanYag", 0f);
        editor.putInt("kahvaltiKalori", 0);
        editor.putInt("ogleKalori", 0);
        editor.putInt("aksamKalori", 0);
        editor.putInt("atistirmalikKalori", 0);
        editor.putInt("icilenSu", 0);
        editor.apply();

        String aktifEmail = sp.getString("aktif_kullanici_email", "");
        if (!aktifEmail.isEmpty()) {
            DatabaseHelper dbHelper = new DatabaseHelper(this);
            dbHelper.profilGuncelle(aktifEmail, boy, kilo, yas, gunlukHedefKcal);
        }

        Toast.makeText(this, "Hedefin: " + gunlukHedefKcal + " kcal olarak belirlendi!", Toast.LENGTH_LONG).show();
        startActivity(new Intent(MainActivity.this, DashboardActivity.class));
        finish();
    }
}