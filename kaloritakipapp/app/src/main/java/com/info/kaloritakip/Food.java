package com.info.kaloritakip;

public class Food extends Consumable {
    private double weightGrams;

    public Food(int id, String name, double calories, double weightGrams) throws InvalidCalorieException {
        super(id, name, calories);
        this.weightGrams = weightGrams;
    }

    @Override
    public double calculateNutritionalValue() {
        return getCalories() * (weightGrams / 100);
    }
}