package ru.edu.pr07;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SelfCheck {

    private static int passed;
    private static int failed;

    @FunctionalInterface
    private interface Action { void run() throws Exception; }

    private static void test(String title, Action action) {
        try {
            action.run();
            passed++;
            System.out.println("PASS " + title);
        } catch (Exception | AssertionError ex) {
            failed++;
            System.out.println("FAIL " + title + ": " + ex.getMessage());
        }
    }

    private static void expect(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected " + expected + ", got " + actual);
        }
    }

    private static void near(double expected, double actual) {
        if (!Double.isFinite(actual) || Math.abs(expected - actual) > 0.000001) {
            throw new AssertionError("expected " + expected + ", got " + actual);
        }
    }

    private static void error(Class<? extends Exception> type, String message, Action action) throws Exception {
        try {
            action.run();
        } catch (Exception ex) {
            if (!type.isInstance(ex) || (message != null && !ex.getMessage().contains(message))) {
                throw new AssertionError("unexpected exception: " + ex, ex);
            }
            return;
        }
        throw new AssertionError("expected " + type.getSimpleName());
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--interactive")) {
            interactive();
            return;
        }
        unit();
        dataDriven();
        System.out.printf("PASS=%d FAIL=%d%n", passed, failed);
        if (failed != 0) System.exit(1);
    }

    private static final DeliveryPolicyFactory FACTORY = new DeliveryPolicyFactory();
    private static final DeliveryService SERVICE = new DeliveryService(FACTORY);
    private static final DeliveryPolicy STANDARD = FACTORY.get(DeliveryType.STANDARD);
    private static final DeliveryPolicy EXPRESS = FACTORY.get(DeliveryType.EXPRESS);
    private static final DeliveryPolicy PICKUP = FACTORY.get(DeliveryType.PICKUP);

    private static DeliveryRequest req(DeliveryType type, double distance, double weight, double amount) {
        return new DeliveryRequest(type, distance, weight, amount);
    }

    private static void unit() {
        test("01 Pickup supports", () -> expect(true, PICKUP.supports(req(DeliveryType.PICKUP, 0, 10, 1000))));
        test("02 Pickup cost", () -> near(0, PICKUP.calculateCost(req(DeliveryType.PICKUP, 50, 30, 50000))));
        test("03 Standard supports 15 кг", () -> expect(true, STANDARD.supports(req(DeliveryType.STANDARD, 12, 15, 1000))));
        test("04 Standard отклоняет EXPRESS", () -> expect(false, STANDARD.supports(req(DeliveryType.EXPRESS, 12, 5, 1000))));
        test("05 Standard отклоняет 25 кг", () -> expect(false, STANDARD.supports(req(DeliveryType.STANDARD, 12, 25, 1000))));
        test("06 Standard: 12 км", () -> near(600, STANDARD.calculateCost(req(DeliveryType.STANDARD, 12, 4.5, 12000))));
        test("07 Standard: минимум", () -> near(500, STANDARD.calculateCost(req(DeliveryType.STANDARD, 5, 1, 500))));
        test("08 Express supports 5 кг", () -> expect(true, EXPRESS.supports(req(DeliveryType.EXPRESS, 5, 5, 4000))));
        test("09 Express отклоняет 15 кг", () -> expect(false, EXPRESS.supports(req(DeliveryType.EXPRESS, 5, 15, 4000))));
        test("10 Express: страхование 40", () -> near(1040, EXPRESS.calculateCost(req(DeliveryType.EXPRESS, 5, 1.2, 4000))));
        test("11 Express: 20 км", () -> near(2100, EXPRESS.calculateCost(req(DeliveryType.EXPRESS, 20, 5, 10000))));
        test("12 Factory STANDARD", () -> expect(true, FACTORY.get(DeliveryType.STANDARD) instanceof StandardCourierPolicy));
        test("13 Factory EXPRESS", () -> expect(true, FACTORY.get(DeliveryType.EXPRESS) instanceof ExpressPolicy));
        test("14 Factory PICKUP", () -> expect(true, FACTORY.get(DeliveryType.PICKUP) instanceof PickupPolicy));
        test("15 Service STANDARD", () -> near(600, SERVICE.calculate(req(DeliveryType.STANDARD, 12, 4.5, 12000))));
        test("16 Service неподдерживаемый запрос", () -> error(IllegalArgumentException.class, "Unsupported delivery",
            () -> SERVICE.calculate(req(DeliveryType.STANDARD, 12, 25, 1000))));
        test("17 Service PICKUP", () -> near(0, SERVICE.calculate(req(DeliveryType.PICKUP, 0, 10, 8000))));
        test("18 Service EXPRESS", () -> near(1040, SERVICE.calculate(req(DeliveryType.EXPRESS, 5, 1.2, 4000))));
        test("19 вариант 29А: вес 0.09", () -> expect(false, STANDARD.supports(req(DeliveryType.STANDARD, 1, 0.09, 100))));
        test("20 вариант 29А: вес 0.1", () -> expect(true, STANDARD.supports(req(DeliveryType.STANDARD, 1, 0.1, 100))));
        test("21 вариант 29Б: минимальный вес среди всех", () -> near(0, SERVICE.addMinWeight()));
        test("22 вариант 29Б: минимумы соответствуют политикам", () -> {
            expect(true, STANDARD.supports(req(DeliveryType.STANDARD, 1, StandardCourierPolicy.MIN_WEIGHT, 100)));
            expect(true, EXPRESS.supports(req(DeliveryType.EXPRESS, 1, ExpressPolicy.MIN_WEIGHT, 100)));
            expect(true, PICKUP.supports(req(DeliveryType.PICKUP, 0, SERVICE.addMinWeight(), 100)));
            expect(false, EXPRESS.supports(req(DeliveryType.EXPRESS, 1, 0.09, 100)));
        });
        test("23 верхние границы 20 и 10", () -> {
            expect(true, STANDARD.supports(req(DeliveryType.STANDARD, 1, 20, 100)));
            expect(true, EXPRESS.supports(req(DeliveryType.EXPRESS, 1, 10, 100)));
        });
        test("24 фабрика отклоняет null", () -> error(IllegalArgumentException.class, "type is null", () -> FACTORY.get(null)));
        test("Допвопрос 2: контракт интерфейса", () -> {
            DeliveryPolicy[] policies = {STANDARD, EXPRESS, PICKUP};
            for (DeliveryPolicy policy : policies) {
                System.out.println("DeliveryPolicy <- " + policy.getClass().getSimpleName());
                expect(true, policy instanceof DeliveryPolicy);
            }
        });
    }

    private static DeliveryRequest parse(String[] p) {
        if (p.length != 4) throw new IllegalArgumentException("expected type;distanceKm;weightKg;orderAmount");
        for (String field : p) if (!field.equals(field.strip())) throw new IllegalArgumentException("surrounding spaces");
        DeliveryType type = DeliveryType.valueOf(p[0]);
        double distance = Double.parseDouble(p[1]), weight = Double.parseDouble(p[2]), amount = Double.parseDouble(p[3]);
        if (!Double.isFinite(distance) || !Double.isFinite(weight) || !Double.isFinite(amount)
            || distance < 0 || weight < 0 || amount < 0) {
            throw new IllegalArgumentException("invalid distance, weight or order amount");
        }
        return req(type, distance, weight, amount);
    }

    private static void dataDriven() throws Exception {
        int number = 0;
        for (String line : Files.readAllLines(Path.of("data/sample.csv"))) {
            number++;
            if (line.isBlank() || line.startsWith("#") || line.startsWith("type;")) continue;
            test("data/" + number, () -> {
                String[] p = line.split(";", -1);
                expect(5, p.length);
                DeliveryRequest request = parse(Arrays.copyOf(p, 4));
                if (p[4].startsWith("OK:cost=")) {
                    near(Double.parseDouble(p[4].substring("OK:cost=".length())), SERVICE.calculate(request));
                } else {
                    error(IllegalArgumentException.class, "Unsupported delivery", () -> SERVICE.calculate(request));
                    double min = request.type() == DeliveryType.STANDARD ? StandardCourierPolicy.MIN_WEIGHT : ExpressPolicy.MIN_WEIGHT;
                    double max = request.type() == DeliveryType.STANDARD ? StandardCourierPolicy.MAX_WEIGHT : ExpressPolicy.MAX_WEIGHT;
                    String reason = request.weightKg() < min ? "SKIP:weight below minimum"
                        : request.weightKg() > max ? "SKIP:weight exceeds limit" : "SKIP:unsupported";
                    expect(p[4], reason);
                }
            });
        }
    }

    private static void interactive() {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Введите STANDARD;12;4.5;12000 (type;distance;weight;order), min или exit.");
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine();
                if (line.isBlank() || line.equalsIgnoreCase("exit")) return;
                try {
                    if (line.equalsIgnoreCase("min")) System.out.println("MIN WEIGHT=" + SERVICE.addMinWeight());
                    else {
                        String[] parts = line.contains(";") ? line.split(";", -1) : line.strip().split("\\s+");
                        System.out.printf(Locale.ROOT, "OK:cost=%.2f%n", SERVICE.calculate(parse(parts)));
                    }
                } catch (IllegalArgumentException ex) { System.out.println("ERROR: " + ex.getMessage()); }
            }
        }
    }
}
