package ru.edu.pr07;

public class DeliveryService {
    private final DeliveryPolicyFactory factory;

    public DeliveryService(DeliveryPolicyFactory f) {
        factory = f;
    }

    public double calculate(DeliveryRequest r) {
        DeliveryPolicy policy = factory.get(r.type());
        if (!policy.supports(r)) throw new IllegalArgumentException("Unsupported delivery");
        return policy.calculateCost(r);
    }

    public double addMinWeight() {
        double courierMin = Math.min(StandardCourierPolicy.MIN_WEIGHT, ExpressPolicy.MIN_WEIGHT);
        double pickupMin = 0.0;
        return Math.min(courierMin, pickupMin);
    }
}
