package model.reservation;

import java.util.LinkedHashMap;
import java.util.Map;

public class Bill {

    private final Map<String, Double> charges = new LinkedHashMap<>();

    private static final double TAX_RATE = 0.10;

    public Bill() {}

    public void addCharge(String description, double amount) {
        charges.put(description, amount);
    }

    public void clear() {
        charges.clear();
    }

    public Map<String, Double> getCharges() {
        return charges;
    }

    public double getSubtotal() {
        return charges.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();
    }

    public double getTax() {
        return getSubtotal() * TAX_RATE;
    }

    public double getTotal() {
        return getSubtotal() + getTax();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("\n--- BILL DETAILS ---\n");

        charges.forEach((desc, amt) ->
                sb.append(desc).append(": ").append(format(amt)).append(" AZN\n")
        );

        sb.append("Subtotal: ").append(format(getSubtotal())).append(" AZN\n");
        sb.append("Tax (10%): ").append(format(getTax())).append(" AZN\n");
        sb.append("TOTAL: ").append(format(getTotal())).append(" AZN\n");

        return sb.toString();
    }

    private String format(double amount) {
        return String.format("%.2f", amount);
    }
}
