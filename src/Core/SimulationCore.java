package Core;

import Distributions.ExponentialDist;
import Event.Customer;

import java.util.PriorityQueue;

public class SimulationCore {

    protected PriorityQueue<Customer> customers;
    protected boolean isAvailable;

    private ExponentialDist exp;


    public PriorityQueue<Customer> getCustomers() {
        return customers;
    }

    public void setCustomers(PriorityQueue<Customer> customers) {
        this.customers = customers;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }
}
