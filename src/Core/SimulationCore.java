package Core;

import Distributions.*;
import Event.Customer;
import Event.*;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Random;

public class SimulationCore extends EventCore {

    protected LinkedList<Customer> customers; //!!!!!!!!
    protected boolean isAvailable;
    private Random genSeed;
    private ExponentialDist arrivalGen;
    private TriangularDist serviceGen;



    public SimulationCore(double max) {
        super(max);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random();
        this.arrivalGen = new ExponentialDist(60, genSeed);
        this.serviceGen = new TriangularDist(10, 120, 35, genSeed);
        this.customers = new LinkedList<>();
    }


    @Override
    protected void beforeReplication() {
        this.events.clear();
        this.customers.clear();
        this.currentTime = 0;
        this.isAvailable = true;


        Customer initial = new Customer(0);
        Arrival start = new Arrival(0, this, initial);
        planEvent(start);
    }

    @Override
    protected void afterReplication() {

    }

    @Override
    protected void afterSimulation() {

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

    public TriangularDist getServiceGen() {
        return serviceGen;
    }

    public Customer popFirstCustomer() {
        return this.customers.poll();
    }

    public boolean isQueueEmpty() {
        return this.customers.isEmpty();
    }


}

