package Core;

import Distributions.*;
import Event.Customer;
import Event.*;

import java.util.PriorityQueue;
import java.util.Random;

public class SimulationCore extends EventCore {

    protected PriorityQueue<Customer> customers;
    protected boolean isAvailable;
    Random genSeed = new Random();
    private ExponentialDist arrivalGen = new ExponentialDist(5, genSeed);
    private ExponentialDist serviceGen = new ExponentialDist(10, genSeed);

    public SimulationCore(double max, PriorityQueue<Event> events) {
        super(max, events);
    }

    @Override
    protected void beforeReplication() {
        this.reset();

        this.customers = new PriorityQueue<>();
        this.isAvailable = true;

        Customer prvy = new Customer();
        Arrival start = new Arrival(0, this, prvy);
        planEvent(start);
    }


    public void addCustomerToQueue(Customer customer) {
        customers.add(customer);
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public ExponentialDist getArrivalGen() {
        return arrivalGen;
    }

    public ExponentialDist getServiceGen() {
        return serviceGen;
    }

    public Customer getFirstCustomer() {
        return this.customers.poll();
    }

    public boolean isQueueEmpty() {
        return this.customers.isEmpty();
    }

    public int getQueueSize() {
        return this.customers.size();
    }


}

