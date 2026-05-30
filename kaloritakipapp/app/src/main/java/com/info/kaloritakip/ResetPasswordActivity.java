package com.info.kaloritakip;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class ResetPasswordActivity extends AppCompatActivity {

    private EditText editYeniSifre, editYeniSifreTekrar;
    private Button btnSifreyiKaydet;
    private String userEmail;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        dbHelper = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("email");

        editYeniSifre = findViewById(R.id.editYeniSifre);
        editYeniSifreTekrar = findViewById(R.id.editYeniSifreTekrar);
        btnSifreyiKaydet = findViewById(R.id.btnSifreyiKaydet);

        btnSifreyiKaydet.setOnClickListener(v -> {
            String yeniSifre = editYeniSifre.getText().toString().trim();
            String yeniSifreTekrar = editYeniSifreTekrar.getText().toString().trim();

            if (yeniSifre.isEmpty() || yeniSifreTekrar.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!yeniSifre.equals(yeniSifreTekrar)) {
                Toast.makeText(this, "Şifreler uyuşmuyor!", Toast.LENGTH_SHORT).show();
                return;
            }

            dbHelper.sifreGuncelle(userEmail, yeniSifre);

            Toast.makeText(this, "Şifren başarıyla güncellendi! Giriş yapabilirsin. 😎", Toast.LENGTH_LONG).show();

            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}