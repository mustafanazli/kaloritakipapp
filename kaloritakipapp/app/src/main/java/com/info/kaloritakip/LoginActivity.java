package com.info.kaloritakip;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText editGirisEmail, editGirisSifre;
    private Button btnGirisYap;
    private TextView textKayitOlYonlendir, textSifremiUnuttum;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);

        editGirisEmail = findViewById(R.id.editGirisEmail);
        editGirisSifre = findViewById(R.id.editGirisSifre);
        btnGirisYap = findViewById(R.id.btnGirisYap);
        textKayitOlYonlendir = findViewById(R.id.textKayitOlYonlendir);
        textSifremiUnuttum = findViewById(R.id.textSifremiUnuttum);

        textSifremiUnuttum.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });

        btnGirisYap.setOnClickListener(v -> {
            String email = editGirisEmail.getText().toString().trim();
            String sifre = editGirisSifre.getText().toString().trim();

            if (email.isEmpty() || sifre.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.kullaniciGirisYap(email, sifre)) {

                SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
                String oncekiEmail = sp.getString("aktif_kullanici_email", "");
                SharedPreferences.Editor editor = sp.edit();

                if (!oncekiEmail.equals(email)) {
                    editor.clear();
                }
                editor.putString("aktif_kullanici_email", email);
                editor.apply();

                Cursor cursor = null;
                try {
                    cursor = dbHelper.kullaniciBilgileriniGetir(email);
                    if (cursor != null && cursor.moveToFirst()) {

                        int isimIdx = cursor.getColumnIndex("isim");
                        if (isimIdx >= 0) {
                            String adSoyad = cursor.getString(isimIdx);
                            if (adSoyad != null && !adSoyad.isEmpty()) {
                                editor.putString("aktif_kullanici_ad", adSoyad);
                            }
                        }

                        int boyIdx = cursor.getColumnIndex("boy");
                        int boy = boyIdx >= 0 ? cursor.getInt(boyIdx) : 0;

                        if (boy > 0) {
                            int kiloIdx    = cursor.getColumnIndex("kilo");
                            int yasIdx     = cursor.getColumnIndex("yas");
                            int hedefIdx   = cursor.getColumnIndex("hedef_kalori");

                            float kilo       = kiloIdx  >= 0 ? cursor.getFloat(kiloIdx)  : 70f;
                            int   yas        = yasIdx   >= 0 ? cursor.getInt(yasIdx)    : 25;
                            int   hedefKalori= hedefIdx >= 0 ? cursor.getInt(hedefIdx)  : 2000;

                            editor.putBoolean("kayitli", true);
                            editor.putInt("boy", boy);
                            editor.putFloat("kilo", kilo);
                            editor.putInt("yas", yas);
                            editor.putInt("hedefKalori", hedefKalori);
                            editor.apply();

                            Toast.makeText(this, "Tekrar Hoş Geldin!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                            finish();
                            return;
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (cursor != null) cursor.close();
                }

                editor.apply();
                Toast.makeText(this, "Giriş Başarılı! Profilini tamamla.", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this, MainActivity.class));
                finish();

            } else {
                Toast.makeText(this, "Hatalı E-Posta veya Şifre!", Toast.LENGTH_LONG).show();
            }
        });

        textKayitOlYonlendir.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            finish();
        });
    }
}