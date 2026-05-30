package com.info.kaloritakip;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Random;

public class RegisterActivity extends AppCompatActivity {

    private EditText editKayitIsim, editKayitEmail, editKayitSifre;
    private Button btnKayitOl;
    private TextView textGirisYapYonlendir;

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        editKayitIsim = findViewById(R.id.editKayitIsim);
        editKayitEmail = findViewById(R.id.editKayitEmail);
        editKayitSifre = findViewById(R.id.editKayitSifre);
        btnKayitOl = findViewById(R.id.btnKayitOl);
        textGirisYapYonlendir = findViewById(R.id.textGirisYapYonlendir);

        btnKayitOl.setOnClickListener(v -> {
            String isim = editKayitIsim.getText().toString().trim();
            String email = editKayitEmail.getText().toString().trim();
            String sifre = editKayitSifre.getText().toString().trim();

            if (isim.isEmpty() || email.isEmpty() || sifre.isEmpty()) {
                Toast.makeText(this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.emailVarMi(email)) {
                Toast.makeText(this, "Bu e-posta zaten kayıtlı! Lütfen Giriş Yapın.", Toast.LENGTH_LONG).show();
                return;
            }

            int dogrulamaKodu = new Random().nextInt(900000) + 100000;

            gercekMailGonder(isim, email, String.valueOf(dogrulamaKodu));

            Intent intent = new Intent(RegisterActivity.this, VerificationActivity.class);
            intent.putExtra("isim", isim);
            intent.putExtra("email", email);
            intent.putExtra("sifre", sifre);
            intent.putExtra("dogrulamaKodu", String.valueOf(dogrulamaKodu));
            startActivity(intent);
        });

        textGirisYapYonlendir.setOnClickListener(v -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void gercekMailGonder(String aliciIsim, String aliciEmail, String kod) {
        String url = "https://api.emailjs.com/api/v1.0/email/send";

        try {
            JSONObject parametreler = new JSONObject();

            parametreler.put("service_id", BuildConfig.EMAILJS_SERVICE_ID);
            parametreler.put("template_id", BuildConfig.EMAILJS_TEMPLATE_ID);
            parametreler.put("user_id", BuildConfig.EMAILJS_USER_ID);
            parametreler.put("accessToken", BuildConfig.EMAILJS_ACCESS_TOKEN);

            JSONObject templateParams = new JSONObject();
            templateParams.put("isim", aliciIsim);
            templateParams.put("email", aliciEmail);
            templateParams.put("kod", kod);

            parametreler.put("template_params", templateParams);

            RequestQueue queue = Volley.newRequestQueue(this);
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, parametreler,
                    response -> Log.d("MAIL_DURUM", "Mail Başarıyla Gönderildi!"),
                    error -> {
                        String hataDetayi = "Bilinmeyen Hata";
                        if (error.networkResponse != null && error.networkResponse.data != null) {
                            hataDetayi = new String(error.networkResponse.data);
                        }
                        Log.e("MAIL_HATASI", "Detaylı Hata: " + hataDetayi);
                    }
            ) {
                @Override
                public java.util.Map<String, String> getHeaders() {
                    java.util.Map<String, String> headers = new java.util.HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(request);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}