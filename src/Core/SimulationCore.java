package Core;

import Distributions.*;
import Event.Customer;
import Event.*;
import Statistics.Stat;
import Statistics.TimeStat;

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

    private TimeStat queueLenStat;
    private Stat avgQueueLen  = new Stat();
    private Stat avgWaitTime  = new Stat();
    private Stat waitTimeStat;



    public SimulationCore(double max) {
        super(max);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random();
        this.arrivalGen = new ExponentialDist(60, genSeed);
        this.serviceGen = new TriangularDist(10, 60, 35, genSeed);
        this.customers = new LinkedList<>();

        this.queueLenStat = new TimeStat(this);
        this.waitTimeStat = new Stat();
    }


    @Override
    protected void beforeReplication() {
        this.events.clear();
        this.customers.clear();
        this.currentTime = 0;
        this.isAvailable = true;

        this.queueLenStat = new TimeStat(this);
        this.waitTimeStat = new Stat();

        Customer initial = new Customer(0);
        Arrival start = new Arrival(0, this, initial);
        planEvent(start);
    }

    @Override
    protected void afterReplication() {
        avgQueueLen.add(queueLenStat.getMean());
        avgWaitTime.add(waitTimeStat.getMean());
    }

    @Override
    protected void afterSimulation() {
        System.out.printf("Priemerny pocet v rade: %.4f%n", avgQueueLen.getMean());
        // Ak sú tvoje dáta v sekundách, takto dostaneš reálne minúty:
        System.out.printf("Priemerna cakacia doba: %.4f min%n", avgWaitTime.getMean());

    }


    public void addCustomerToQueue(Customer customer) {
        customer.setArrivalTimeInQueue(currentTime);
        customers.add(customer);
        queueLenStat.add(customers.size()); // ← raz, po zmene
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
        if (customers.isEmpty()) return null;
        Customer c = customers.poll();
        queueLenStat.add(customers.size()); // ← raz, po zmene

        double waited = currentTime - c.getArrivalTimeInQueue();
        waitTimeStat.add(waited);
        return c;
    }

    public boolean isQueueEmpty() {
        return this.customers.isEmpty();
    }

    public TimeStat getQueueLenStat() {
        return queueLenStat;
    }
    public Stat getWaitTimeStat() {
        return waitTimeStat;
    }

}

