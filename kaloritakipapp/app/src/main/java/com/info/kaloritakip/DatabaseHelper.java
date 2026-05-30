package com.info.kaloritakip;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "KaloriTakip.db";
    private static final int DATABASE_VERSION = 18;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createKullaniciTablosu = "CREATE TABLE kullanicilar (" +
                "email TEXT PRIMARY KEY, " +
                "isim TEXT, " +
                "sifre TEXT, " +
                "boy INTEGER, " +
                "kilo REAL, " +
                "yas INTEGER, " +
                "hedef_kalori INTEGER)";
        db.execSQL(createKullaniciTablosu);

        String createGunlukTablosu = "CREATE TABLE gunluk_kayitlar (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "email TEXT, " +
                "tarih TEXT, " +
                "alinan_kalori INTEGER, " +
                "yakilan_kalori INTEGER, " +
                "icilen_su INTEGER)";
        db.execSQL(createGunlukTablosu);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS kullanicilar");
        db.execSQL("DROP TABLE IF EXISTS gunluk_kayitlar");
        onCreate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }

    public boolean kullaniciEkle(String isim, String email, String sifre) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("isim", isim);
        cv.put("email", email);
        cv.put("sifre", sifre);
        long sonuc = db.insert("kullanicilar", null, cv);
        db.close();
        return sonuc != -1;
    }

    public boolean kullaniciGirisYap(String email, String sifre) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM kullanicilar WHERE email=? AND sifre=?", new String[]{email, sifre});
        boolean sonuc = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return sonuc;
    }

    public Cursor kullaniciBilgileriniGetir(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM kullanicilar WHERE email=?", new String[]{email});
    }

    public boolean emailVarMi(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM kullanicilar WHERE email=?", new String[]{email});
        boolean sonuc = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return sonuc;
    }

    public void sifreGuncelle(String email, String yeniSifre) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("sifre", yeniSifre);
        db.update("kullanicilar", cv, "email=?", new String[]{email});
        db.close();
    }

    public void profilGuncelle(String email, int boy, float kilo, int yas, int hedefKalori) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("boy", boy);
        cv.put("kilo", kilo);
        cv.put("yas", yas);
        cv.put("hedef_kalori", hedefKalori);
        db.update("kullanicilar", cv, "email=?", new String[]{email});
        db.close();
    }

    public void gunuKaydet(String email, String tarih, int alinanKalori, int yakilanKalori, int icilenSu) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.rawQuery("SELECT * FROM gunluk_kayitlar WHERE email=? AND tarih=?", new String[]{email, tarih});

        ContentValues cv = new ContentValues();
        cv.put("email", email);
        cv.put("tarih", tarih);
        cv.put("alinan_kalori", alinanKalori);
        cv.put("yakilan_kalori", yakilanKalori);
        cv.put("icilen_su", icilenSu);

        if (cursor.getCount() > 0) {
            db.update("gunluk_kayitlar", cv, "email=? AND tarih=?", new String[]{email, tarih});
        } else {
            db.insert("gunluk_kayitlar", null, cv);
        }

        cursor.close();
        db.close();
    }

    public Cursor gecmisGunleriGetir(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM gunluk_kayitlar WHERE email=? ORDER BY id DESC", new String[]{email});
    }
}