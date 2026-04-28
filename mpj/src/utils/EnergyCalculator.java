package utils;

public class EnergyCalculator {

    private EnergyCalculator() {}

    public static double calculateKWh(double watts, double hours) {
        if (watts < 0 || hours < 0) throw new IllegalArgumentException("Values must be non-negative.");
        return (watts * hours) / 1000.0;
    }

    public static double calculateCost(double kWh) {
        return kWh * AppConstants.RATE_PER_KWH;
    }

    public static double calculateCostDirect(double watts, double hours) {
        return calculateCost(calculateKWh(watts, hours));
    }

    public static String formatKWh(double kWh) {
        if (kWh >= 1000) return String.format("%.2f MWh", kWh / 1000.0);
        return String.format("%.2f kWh", kWh);
    }

    public static String formatCost(double cost) {
        return String.format("INR %.2f", cost);
    }

    public static boolean isHighConsumption(double kWh) {
        return kWh >= AppConstants.HIGH_THRESHOLD_KWH;
    }

    public static String getLevel(double kWh) {
        if (kWh >= AppConstants.CRITICAL_THRESHOLD_KWH) return "CRITICAL";
        if (kWh >= AppConstants.HIGH_THRESHOLD_KWH)     return "HIGH";
        if (kWh >= 2.0)                                  return "MODERATE";
        return "NORMAL";
    }

    public static double estimateCO2(double kWh) {
        return kWh * 0.82; // kg CO2 per kWh (India grid average)
    }
}
