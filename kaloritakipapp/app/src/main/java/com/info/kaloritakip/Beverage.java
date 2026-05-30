package com.info.kaloritakip;

public class Beverage extends Consumable {
    private double volumeMl;

    public Beverage(int id, String name, double calories, double volumeMl) throws InvalidCalorieException {
        super(id, name, calories);
        this.volumeMl = volumeMl;
    }

    @Override
    public double calculateNutritionalValue() {
        return getCalories() * (volumeMl / 100);
    }
}