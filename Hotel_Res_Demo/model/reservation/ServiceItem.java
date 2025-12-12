package model.reservation;

public class ServiceItem {

    private String name;
    private double price;

    public ServiceItem() {}

    public ServiceItem(String name, double price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    private String format(double amt) {
        return String.format("%.2f", amt);
    }

    @Override
    public String toString() {
        return "ServiceItem { name='" + name + "', price=" + format(price) + " AZN }";
    }
}
