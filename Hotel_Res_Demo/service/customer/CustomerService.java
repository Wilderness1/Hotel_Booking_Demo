package service.customer;

import model.customer.Customer;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class CustomerService {

    private static final CustomerService SINGLETON = new CustomerService();

    private final Map<String, Customer> customers = new HashMap<>();

    private CustomerService() {}

    public static CustomerService getSingleton() {
        return SINGLETON;
    }

    public void addCustomer(final String email, final String firstName, final String lastName) {
        String normalizedEmail = email.toLowerCase();
        customers.put(normalizedEmail, new Customer(firstName, lastName, normalizedEmail));
    }

    public Customer getCustomer(final String email) {
        return customers.get(email.toLowerCase());
    }

    public Collection<Customer> getAllCustomers() {
        return customers.values();
    }
}
