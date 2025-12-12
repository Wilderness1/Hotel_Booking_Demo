package model.reservation;

public class Penalty {

    private String reason;
    private double amount;

    public Penalty() {}

    public Penalty(String reason, double amount) {
        this.reason = reason;
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public double getAmount() {
        return amount;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    private String format(double amt) {
        return String.format("%.2f", amt);
    }

    @Override
    public String toString() {
        return "Penalty { reason='" + reason + "', amount=" + format(amount) + " AZN }";
    }
}
