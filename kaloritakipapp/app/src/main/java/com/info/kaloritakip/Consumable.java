package com.info.kaloritakip;

public abstract class Consumable {
    private int id;
    private String name;
    private double calories;

    public Consumable(int id, String name, double calories) throws InvalidCalorieException {
        if (calories < 0) {
            throw new InvalidCalorieException("Hata: Kalori değeri 0'dan küçük olamaz!");
        }
        this.id = id;
        this.name = name;
        this.calories = calories;
    }

    public String getName() { return name; }
    public double getCalories() { return calories; }

    public void setCalories(double calories) throws InvalidCalorieException {
        if (calories < 0) {
            throw new InvalidCalorieException("Hata: Kalori değeri 0'dan küçük olamaz!");
        }
        this.calories = calories;
    }

    public abstract double calculateNutritionalValue();
}