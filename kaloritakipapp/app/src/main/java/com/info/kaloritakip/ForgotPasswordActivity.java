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

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText editSifreSifirlaEmail;
    private Button btnKodGonder;
    private TextView textGeriDon;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        dbHelper = new DatabaseHelper(this);
        editSifreSifirlaEmail = findViewById(R.id.editSifreSifirlaEmail);
        btnKodGonder = findViewById(R.id.btnKodGonder);
        textGeriDon = findViewById(R.id.textGeriDon);

        btnKodGonder.setOnClickListener(v -> {
            String email = editSifreSifirlaEmail.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(this, "Lütfen e-posta adresinizi girin!", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.emailVarMi(email)) {
                int dogrulamaKodu = new Random().nextInt(900000) + 100000;

                sifreSifirlamaMailiGonder("Değerli Kullanıcımız", email, String.valueOf(dogrulamaKodu));

                Intent intent = new Intent(ForgotPasswordActivity.this, VerificationActivity.class);
                intent.putExtra("email", email);
                intent.putExtra("dogrulamaKodu", String.valueOf(dogrulamaKodu));
                intent.putExtra("isFromForgotPassword", true);
                startActivity(intent);

            } else {
                Toast.makeText(this, "Bu e-posta adresi sistemde kayıtlı değil!", Toast.LENGTH_LONG).show();
            }
        });

        textGeriDon.setOnClickListener(v -> finish());
    }

    private void sifreSifirlamaMailiGonder(String aliciIsim, String aliciEmail, String kod) {
        String url = "https://api.emailjs.com/api/v1.0/email/send";

        try {
            JSONObject parametreler = new JSONObject();
            parametreler.put("service_id", "service_f63hye4");
            parametreler.put("template_id", "template_x6s4e5b");
            parametreler.put("user_id", "k8PWfI2sZMDXsjw6T");
            parametreler.put("accessToken", "Sx2kJZ_Jy5YJvL78aVYe7");

            JSONObject templateParams = new JSONObject();
            templateParams.put("isim", aliciIsim);
            templateParams.put("email", aliciEmail);
            templateParams.put("kod", kod);

            parametreler.put("template_params", templateParams);

            RequestQueue queue = Volley.newRequestQueue(this);
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, parametreler,
                    response -> Log.d("MAIL_DURUM", "Şifre sıfırlama maili başarıyla gönderildi!"),
                    error -> Log.e("MAIL_HATASI", "Hata oluştu!")
            );

            queue.add(request);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}