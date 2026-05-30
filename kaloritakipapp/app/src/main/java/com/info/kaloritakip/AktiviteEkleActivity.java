package com.info.kaloritakip;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class AktiviteEkleActivity extends AppCompatActivity {

    private EditText editSureDakika;
    private ListView listViewAktiviteler;
    private Button btnAktiviteKaydet;

    private ArrayList<String> aktiviteIsimleri;
    private ArrayList<Integer> aktiviteKalorileri;

    private int secilenPozisyon = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_aktivite_ekle);

        editSureDakika = findViewById(R.id.editSureDakika);
        listViewAktiviteler = findViewById(R.id.listViewAktiviteler);
        btnAktiviteKaydet = findViewById(R.id.btnAktiviteKaydet);

        findViewById(R.id.btnGeriContainer).setOnClickListener(v -> finish());

        aktiviteIsimleri = new ArrayList<>();
        aktiviteKalorileri = new ArrayList<>();

        aktiviteIsimleri.add("💪 Güç Antrenmanı / Ağırlık"); aktiviteKalorileri.add(400);
        aktiviteIsimleri.add("🤸‍♂️ Calisthenics / Vücut Ağırlığı"); aktiviteKalorileri.add(450);
        aktiviteIsimleri.add("🏃‍♂️ Koşu (Orta Tempo)"); aktiviteKalorileri.add(500);
        aktiviteIsimleri.add("🏃‍♂️ Koşu (Hızlı / Sprint)"); aktiviteKalorileri.add(700);
        aktiviteIsimleri.add("🚶‍♂️ Yürüyüş (Tempolu)"); aktiviteKalorileri.add(300);
        aktiviteIsimleri.add("🚴‍♂️ Bisiklet Sürmek"); aktiviteKalorileri.add(450);
        aktiviteIsimleri.add("🏊‍♂️ Yüzme (Serbest)"); aktiviteKalorileri.add(600);
        aktiviteIsimleri.add("🥊 Boks / Dövüş Sanatları"); aktiviteKalorileri.add(700);
        aktiviteIsimleri.add("🧘‍♂️ Yoga / Esneme"); aktiviteKalorileri.add(200);

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, R.layout.liste_elemani, aktiviteIsimleri) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView text = (TextView) view;

                if (position == secilenPozisyon) {
                    text.setBackgroundColor(Color.parseColor("#9B59B6"));
                    text.setTextColor(Color.WHITE);
                } else {
                    text.setBackgroundColor(Color.TRANSPARENT);
                    text.setTextColor(Color.WHITE);
                }
                return view;
            }
        };

        listViewAktiviteler.setAdapter(adapter);

        listViewAktiviteler.setOnItemClickListener((parent, view, position, id) -> {
            secilenPozisyon = position;
            adapter.notifyDataSetChanged();
        });

        btnAktiviteKaydet.setOnClickListener(v -> {
            if (secilenPozisyon == -1) {
                Toast.makeText(this, "Önce listeden bir spor seçmelisin!", Toast.LENGTH_SHORT).show();
                return;
            }

            String dakikaStr = editSureDakika.getText().toString().trim();
            if (dakikaStr.isEmpty()) {
                Toast.makeText(this, "Kaç dakika yaptığını yazmalısın!", Toast.LENGTH_SHORT).show();
                return;
            }

            int dakika = Integer.parseInt(dakikaStr);
            int saatlikKalori = aktiviteKalorileri.get(secilenPozisyon);
            int yakilanKalori = (int) ((saatlikKalori / 60.0) * dakika);
            String secilenSporIsmi = aktiviteIsimleri.get(secilenPozisyon);

            SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);

            int mevcutAlinan = sp.getInt("alinanKalori", 0);
            int yeniAlinan = mevcutAlinan - yakilanKalori;
            if(yeniAlinan < 0) yeniAlinan = 0;

            int toplamYakilan = sp.getInt("yakilanKalori", 0) + yakilanKalori;

            String yeniGiris = secilenSporIsmi + " (" + dakika + " dk) ➔ " + yakilanKalori + " kcal";
            String eskiSporlar = sp.getString("sonAktiviteIsmi", "Antrenman Yok");
            String yeniSporListesi;

            if (eskiSporlar.equals("Antrenman Yok") || eskiSporlar.isEmpty() || eskiSporlar.equals("Henüz antrenman yapılmadı.")) {
                yeniSporListesi = "• " + yeniGiris;
            } else {
                yeniSporListesi = eskiSporlar + "\n• " + yeniGiris;
            }

            sp.edit()
                    .putInt("alinanKalori", yeniAlinan)
                    .putInt("yakilanKalori", toplamYakilan)
                    .putString("sonAktiviteIsmi", yeniSporListesi)
                    .apply();

            Toast.makeText(this, "Tebrikler! " + yakilanKalori + " kcal yaktın 🔥", Toast.LENGTH_LONG).show();
            finish();
        });
    }
}