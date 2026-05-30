package com.info.kaloritakip;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.ByteArrayOutputStream;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class OgunEkleActivity extends AppCompatActivity {

    private EditText editYemekArama, editGramaj;
    private Button btnYemekKaydet;
    private ListView listViewSonuclar, listViewYenilenler;
    private TextView textOgunBaslik;

    private View btnAiKameraContainer;

    private static final int CAMERA_PERMISSION_CODE = 101;
    private static final int REQUEST_IMAGE_CAPTURE = 1;

    private String hedefOgunKey = "kahvaltiKalori";
    private String hedefOgunIsmi = "Yemek";

    private ArrayList<String> bulunanYemeklerListesi, yenilenlerDisplayListesi;
    private ArrayList<Double> yemekKaloriListesi;
    private ArrayList<Double> karbonListesi = new ArrayList<>();
    private ArrayList<Double> proteinListesi = new ArrayList<>();
    private ArrayList<Double> yagListesi = new ArrayList<>();

    private ArrayAdapter<String> adapterSonuclar, adapterYenilenler;
    private double secilenYemek100gKalori = 0;
    private int secilenPozisyon = -1;

    private final String CLIENT_ID = BuildConfig.FATSECRET_CLIENT_ID;
    private final String CLIENT_SECRET = BuildConfig.FATSECRET_CLIENT_SECRET;
    private String accessToken = "";

    private Handler aramaZamanlayici = new Handler(Looper.getMainLooper());
    private Runnable aramaGorevi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ogun_ekle);

        findViewById(R.id.btnGeriContainer).setOnClickListener(v -> finish());

        editYemekArama = findViewById(R.id.editYemekArama);
        editGramaj = findViewById(R.id.editGramaj);
        btnYemekKaydet = findViewById(R.id.btnYemekKaydet);
        listViewSonuclar = findViewById(R.id.listViewSonuclar);
        listViewYenilenler = findViewById(R.id.listViewYenilenler);
        textOgunBaslik = findViewById(R.id.textOgunBaslik);

        btnAiKameraContainer = findViewById(R.id.btnAiKameraContainer);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("ogunKey")) {
            hedefOgunKey = intent.getStringExtra("ogunKey");
            hedefOgunIsmi = intent.getStringExtra("ogunIsmi");
            textOgunBaslik.setText(hedefOgunIsmi + " Ekle");
        }

        bulunanYemeklerListesi = new ArrayList<>();
        yemekKaloriListesi = new ArrayList<>();
        yenilenlerDisplayListesi = new ArrayList<>();

        adapterSonuclar = new ArrayAdapter<String>(this, R.layout.liste_elemani, bulunanYemeklerListesi) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView textView = (TextView) view;
                if (position == secilenPozisyon) {
                    textView.setBackgroundColor(Color.parseColor("#2ECC71"));
                    textView.setTextColor(Color.BLACK);
                } else {
                    textView.setBackgroundColor(Color.TRANSPARENT);
                    textView.setTextColor(Color.WHITE);
                }
                return view;
            }
        };
        listViewSonuclar.setAdapter(adapterSonuclar);

        adapterYenilenler = new ArrayAdapter<>(this, R.layout.liste_elemani, yenilenlerDisplayListesi);
        listViewYenilenler.setAdapter(adapterYenilenler);
        yenenleriYukle();

        listViewYenilenler.setOnItemLongClickListener((parent, view, position, id) -> {
            yenenYemegiSil(position);
            return true;
        });

        btnAiKameraContainer.setOnClickListener(v -> checkCameraPermissionAndOpen());

        editYemekArama.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (aramaGorevi != null) aramaZamanlayici.removeCallbacks(aramaGorevi);
            }

            @Override
            public void afterTextChanged(Editable s) {
                final String arananKelime = s.toString().trim();
                if (arananKelime.length() < 3) {
                    temizleListeleri();
                    return;
                }
                aramaGorevi = () -> {
                    if (accessToken.isEmpty()) {
                        getTokenVeAra(arananKelime);
                    } else {
                        fatSecretAramaYap(arananKelime);
                    }
                };
                aramaZamanlayici.postDelayed(aramaGorevi, 800);
            }
        });

        listViewSonuclar.setOnItemClickListener((parent, view, position, id) -> {
            if (bulunanYemeklerListesi.get(position).contains("Sonuç bulunamadı")) return;

            secilenPozisyon = position;
            secilenYemek100gKalori = yemekKaloriListesi.get(position);
            adapterSonuclar.notifyDataSetChanged();
            String isim = bulunanYemeklerListesi.get(position).split("\n")[0];
            Toast.makeText(OgunEkleActivity.this, "Seçildi: " + isim, Toast.LENGTH_SHORT).show();
        });

        btnYemekKaydet.setOnClickListener(v -> {
            String gramStr = editGramaj.getText().toString();
            if (gramStr.isEmpty() || secilenPozisyon == -1) {
                Toast.makeText(OgunEkleActivity.this, "Yemek seçin ve gramaj girin!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double girilenGram = Double.parseDouble(gramStr);
                String yemekIsmi = bulunanYemeklerListesi.get(secilenPozisyon).split("\n")[0];
                double yuzGramKalorisi = yemekKaloriListesi.get(secilenPozisyon);

                Consumable yenenYemek = new Food(secilenPozisyon, yemekIsmi, yuzGramKalorisi, girilenGram);
                int yeniKalori = (int) yenenYemek.calculateNutritionalValue();

                double carpan = girilenGram / 100.0;
                float yeniKarbon = (float) (karbonListesi.get(secilenPozisyon) * carpan);
                float yeniProtein = (float) (proteinListesi.get(secilenPozisyon) * carpan);
                float yeniYag = (float) (yagListesi.get(secilenPozisyon) * carpan);

                SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
                SharedPreferences.Editor editor = sp.edit();

                try {
                    JSONArray array = new JSONArray(sp.getString(hedefOgunKey + "_data", "[]"));
                    JSONObject item = new JSONObject();
                    item.put("isim", yenenYemek.getName());
                    item.put("gram", (int)girilenGram);
                    item.put("kcal", yeniKalori);
                    item.put("carb", (double)yeniKarbon);
                    item.put("prot", (double)yeniProtein);
                    item.put("fat", (double)yeniYag);
                    array.put(item);

                    editor.putString(hedefOgunKey + "_data", array.toString());
                } catch (Exception e) { e.printStackTrace(); }

                editor.putInt(hedefOgunKey, sp.getInt(hedefOgunKey, 0) + yeniKalori);
                editor.putInt("alinanKalori", sp.getInt("alinanKalori", 0) + yeniKalori);
                editor.putFloat("alinanKarbon", sp.getFloat("alinanKarbon", 0f) + yeniKarbon);
                editor.putFloat("alinanProtein", sp.getFloat("alinanProtein", 0f) + yeniProtein);
                editor.putFloat("alinanYag", sp.getFloat("alinanYag", 0f) + yeniYag);
                editor.apply();

                Toast.makeText(OgunEkleActivity.this, hedefOgunIsmi + " eklendi!", Toast.LENGTH_SHORT).show();
                finish();

            } catch (InvalidCalorieException e) {
                Toast.makeText(OgunEkleActivity.this, "Kayıt Hatası: " + e.getMessage(), Toast.LENGTH_LONG).show();
            } catch (NumberFormatException e) {
                Toast.makeText(OgunEkleActivity.this, "Lütfen geçerli bir rakam girin!", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(OgunEkleActivity.this, "Beklenmeyen bir hata oluştu!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void yenenleriYukle() {
        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
        String json = sp.getString(hedefOgunKey + "_data", "[]");
        yenilenlerDisplayListesi.clear();
        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                yenilenlerDisplayListesi.add("• " + obj.getString("isim") + " (" + obj.getInt("gram") + "g) ➔ " + obj.getInt("kcal") + " kcal");
            }
            if (array.length() == 0) {
                yenilenlerDisplayListesi.add("Henüz bir şey eklemedin.");
            }
        } catch (Exception e) { e.printStackTrace(); }
        adapterYenilenler.notifyDataSetChanged();
    }

    private void yenenYemegiSil(int position) {
        SharedPreferences sp = getSharedPreferences("KullaniciVerileri", MODE_PRIVATE);
        try {
            JSONArray array = new JSONArray(sp.getString(hedefOgunKey + "_data", "[]"));
            if (array.length() == 0) return;

            JSONObject item = array.getJSONObject(position);

            int kcal = item.getInt("kcal");
            float carb = (float) item.getDouble("carb");
            float prot = (float) item.getDouble("prot");
            float fat = (float) item.getDouble("fat");

            sp.edit()
                    .putInt(hedefOgunKey, Math.max(0, sp.getInt(hedefOgunKey, 0) - kcal))
                    .putInt("alinanKalori", Math.max(0, sp.getInt("alinanKalori", 0) - kcal))
                    .putFloat("alinanKarbon", Math.max(0f, sp.getFloat("alinanKarbon", 0f) - carb))
                    .putFloat("alinanProtein", Math.max(0f, sp.getFloat("alinanProtein", 0f) - prot))
                    .putFloat("alinanYag", Math.max(0f, sp.getFloat("alinanYag", 0f) - fat))
                    .apply();

            array.remove(position);
            sp.edit().putString(hedefOgunKey + "_data", array.toString()).apply();

            yenenleriYukle();
            Toast.makeText(this, "Yemek silindi ve kaloriler düşüldü! 🗑️", Toast.LENGTH_SHORT).show();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            openCamera();
        }
    }

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
        } else {
            Toast.makeText(this, "Kamera açılamadı!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Yapay zeka için kamera izni gerekli! 📸", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK && data != null) {
            Bundle extras = data.getExtras();
            Bitmap imageBitmap = (Bitmap) extras.get("data");

            Toast.makeText(this, "Fotoğraf Çekildi! 🤖 Yapay Zeka Analiz Ediyor...", Toast.LENGTH_LONG).show();
            yapayZekayaGonder(imageBitmap);
        }
    }

    private void temizleListeleri() {
        bulunanYemeklerListesi.clear();
        yemekKaloriListesi.clear();
        karbonListesi.clear();
        proteinListesi.clear();
        yagListesi.clear();
        secilenPozisyon = -1;
        adapterSonuclar.notifyDataSetChanged();
    }

    private void getTokenVeAra(final String arananKelime) {
        String tokenUrl = "https://oauth.fatsecret.com/connect/token";
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.POST, tokenUrl,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        accessToken = jsonObject.getString("access_token");
                        fatSecretAramaYap(arananKelime);
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(OgunEkleActivity.this, "Bağlantı Hatası!", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("grant_type", "client_credentials");
                params.put("scope", "basic");
                return params;
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                String credentials = CLIENT_ID + ":" + CLIENT_SECRET;
                String auth = "Basic " + Base64.encodeToString(credentials.getBytes(), Base64.NO_WRAP);
                headers.put("Authorization", auth);
                return headers;
            }
        };
        queue.add(request);
    }

    private void fatSecretAramaYap(final String arananKelime) {
        String encoded = "";
        try {
            encoded = URLEncoder.encode(arananKelime, "UTF-8");
        } catch (Exception e) {
            encoded = arananKelime;
        }

        String url = "https://platform.fatsecret.com/rest/server.api?method=foods.search&search_expression=" + encoded + "&format=json&max_results=10&language=tr&region=TR";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        temizleListeleri();
                        JSONObject foodsObj = response.optJSONObject("foods");
                        if (foodsObj != null) {
                            JSONArray foodArray = foodsObj.optJSONArray("food");
                            if (foodArray != null) {
                                for (int i = 0; i < foodArray.length(); i++) {
                                    listeyeYemekEkle(foodArray.getJSONObject(i));
                                }
                            } else {
                                JSONObject tekYemek = foodsObj.optJSONObject("food");
                                if (tekYemek != null) listeyeYemekEkle(tekYemek);
                            }
                        }

                        if (bulunanYemeklerListesi.isEmpty()) {
                            bulunanYemeklerListesi.add("Sonuç bulunamadı 😕");
                            yemekKaloriListesi.add(0.0);
                            karbonListesi.add(0.0);
                            proteinListesi.add(0.0);
                            yagListesi.add(0.0);
                        }

                        adapterSonuclar.notifyDataSetChanged();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(OgunEkleActivity.this, "Arama Hatası!", Toast.LENGTH_SHORT).show()) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + accessToken);
                return headers;
            }
        };
        queue.add(request);
    }

    private void listeyeYemekEkle(JSONObject yemek) {
        String isim = yemek.optString("food_name", "Bilinmeyen İsim");
        String aciklama = yemek.optString("food_description", "");

        double kalori = 0, karbon = 0, protein = 0, yag = 0;

        String[] parcalar = aciklama.split("\\|");
        for (String parca : parcalar) {
            try {
                String t = parca.toLowerCase();
                String safRakamAlani = t;

                if (t.contains(":")) {
                    String[] kisimlar = t.split(":");
                    safRakamAlani = kisimlar[kisimlar.length - 1];
                } else if (t.contains("-")) {
                    String[] kisimlar = t.split("-");
                    safRakamAlani = kisimlar[kisimlar.length - 1];
                }

                String rakamStr = safRakamAlani.replaceAll("[^0-9,.]", "");

                if (rakamStr.contains(".") && rakamStr.contains(",")) {
                    rakamStr = rakamStr.replace(".", "").replace(",", ".");
                } else {
                    rakamStr = rakamStr.replace(",", ".");
                }

                if (!rakamStr.isEmpty() && !rakamStr.equals(".")) {
                    double deger = Double.parseDouble(rakamStr);
                    if (t.contains("kcal") || t.contains("calorie") || t.contains("kalori")) kalori = deger;
                    else if (t.contains("carb") || t.contains("karb")) karbon = deger;
                    else if (t.contains("protein") || t.contains("prot")) protein = deger;
                    else if (t.contains("fat") || t.contains("yağ") || t.contains("yag")) yag = deger;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        bulunanYemeklerListesi.add(isim + "\n(" + (int)kalori + " kcal)");
        yemekKaloriListesi.add(kalori);
        karbonListesi.add(karbon);
        proteinListesi.add(protein);
        yagListesi.add(yag);
    }

    private void yapayZekayaGonder(Bitmap imageBitmap) {
        Toast.makeText(this, "Yapay Zeka Görüntüyü İnceliyor... 🕵️‍♂️", Toast.LENGTH_LONG).show();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        imageBitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);
        byte[] imageBytes = baos.toByteArray();
        String base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP);

        String apiKey = BuildConfig.GEMINI_API_KEY;
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + apiKey;

        JSONObject payload = new JSONObject();
        try {
            JSONArray contentsArray = new JSONArray();
            JSONObject contentsObj = new JSONObject();
            JSONArray partsArray = new JSONArray();

            JSONObject textPart = new JSONObject();
            textPart.put("text", "Bu yemek fotoğrafını analiz et. Lütfen SADECE geçerli bir JSON objesi döndür. Markdown KULLANMA. JSON anahtarları şunlar olmalı: \"isim\" (String, yemeğin adı), \"kalori\" (int, 100 gramı için kalori), \"karbon\" (float), \"protein\" (float), \"yag\" (float).");
            partsArray.put(textPart);

            JSONObject imagePart = new JSONObject();
            JSONObject inlineData = new JSONObject();
            inlineData.put("mime_type", "image/jpeg");
            inlineData.put("data", base64Image);
            imagePart.put("inline_data", inlineData);
            partsArray.put(imagePart);

            contentsObj.put("parts", partsArray);
            contentsArray.put(contentsObj);
            payload.put("contents", contentsArray);
        } catch (Exception e) {
            e.printStackTrace();
        }

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, payload,
                response -> {
                    try {
                        String textResponse = response.getJSONArray("candidates")
                                .getJSONObject(0)
                                .getJSONObject("content")
                                .getJSONArray("parts")
                                .getJSONObject(0)
                                .getString("text");

                        textResponse = textResponse.replace("```json", "").replace("```", "").trim();

                        JSONObject aiResult = new JSONObject(textResponse);
                        String isim = aiResult.getString("isim");
                        int kalori = aiResult.getInt("kalori");
                        float karbon = (float) aiResult.getDouble("karbon");
                        float protein = (float) aiResult.getDouble("protein");
                        float yag = (float) aiResult.getDouble("yag");

                        temizleListeleri();
                        bulunanYemeklerListesi.add("🤖 AI Buldu: " + isim + "\n(" + kalori + " kcal / 100g)");
                        yemekKaloriListesi.add((double) kalori);
                        karbonListesi.add((double) karbon);
                        proteinListesi.add((double) protein);
                        yagListesi.add((double) yag);

                        adapterSonuclar.notifyDataSetChanged();
                        Toast.makeText(this, "Hedef Tespit Edildi! 🎯", Toast.LENGTH_SHORT).show();

                    } catch (Exception e) {
                        Toast.makeText(this, "Yapay zeka tabağı tam anlayamadı 😕", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Yapay Zeka Bağlantı Hatası!", Toast.LENGTH_SHORT).show()
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };
        queue.add(request);
    }
}