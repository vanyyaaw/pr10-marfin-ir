package ru.edu.pr07;

public class ExpressPolicy implements DeliveryPolicy {
    public static final double MIN_WEIGHT = 0.1;
    public static final double MAX_WEIGHT = 10.0;

    @Override
    public boolean supports(DeliveryRequest req) {
        return req.type() == DeliveryType.EXPRESS
            && req.weightKg() >= MIN_WEIGHT && req.weightKg() <= MAX_WEIGHT;
    }

    @Override
    public double calculateCost(DeliveryRequest req) {
        return Math.max(1000.0, req.distanceKm() * 100.0) + req.orderAmount() * 0.01;
    }
}
