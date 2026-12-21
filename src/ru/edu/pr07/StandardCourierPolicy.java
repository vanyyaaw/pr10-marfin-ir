package ru.edu.pr07;

public class StandardCourierPolicy implements DeliveryPolicy {
    public static final double MIN_WEIGHT = 0.1;
    public static final double MAX_WEIGHT = 20.0;

    @Override
    public boolean supports(DeliveryRequest req) {
        return req.type() == DeliveryType.STANDARD
            && req.weightKg() >= MIN_WEIGHT && req.weightKg() <= MAX_WEIGHT;
    }

    @Override
    public double calculateCost(DeliveryRequest req) {
        return Math.max(500.0, req.distanceKm() * 50.0);
    }
}
