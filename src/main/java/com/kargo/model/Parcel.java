package com.kargo.model;

import com.kargo.exception.InvalidParcelException;

import java.util.Locale;

public class Parcel {
    public static final double HEAVY_THRESHOLD_KG = 30.0;

    private final int id;
    private final String barcode;
    private final City city;
    private final double weightKg;
    private final double widthCm;
    private final double heightCm;
    private final double lengthCm;

    public Parcel(int id, String barcode, City city, double weightKg,
                  double widthCm, double heightCm, double lengthCm) {
        if (id <= 0) {
            throw new InvalidParcelException("Koli id pozitif olmali");
        }
        if (barcode == null || barcode.isBlank()) {
            throw new InvalidParcelException("Barkod bos olamaz");
        }
        if (city == null) {
            throw new InvalidParcelException("Sehir bos olamaz");
        }
        if (!isPositiveFinite(weightKg) || !isPositiveFinite(widthCm)
                || !isPositiveFinite(heightCm) || !isPositiveFinite(lengthCm)) {
            throw new InvalidParcelException("Agirlik ve boyutlar pozitif sonlu sayi olmali");
        }
        this.id = id;
        this.barcode = barcode.trim();
        this.city = city;
        this.weightKg = weightKg;
        this.widthCm = widthCm;
        this.heightCm = heightCm;
        this.lengthCm = lengthCm;
    }

    private static boolean isPositiveFinite(double value) {
        return Double.isFinite(value) && value > 0;
    }

    public int getId() {
        return id;
    }

    public String getBarcode() {
        return barcode;
    }

    public City getCity() {
        return city;
    }

    public double getWeightKg() {
        return weightKg;
    }

    public double getWidthCm() {
        return widthCm;
    }

    public double getHeightCm() {
        return heightCm;
    }

    public double getLengthCm() {
        return lengthCm;
    }

    public boolean isHeavy() {
        return weightKg > HEAVY_THRESHOLD_KG;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "#%d %s -> %s (%s/%s, %.2f kg%s)",
                id, barcode, city.getDisplayName(), city.getGateId(), city.getBeltId(),
                weightKg, isHeavy() ? ", AGIR" : "");
    }
}
