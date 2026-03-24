package Core;

import Distributions.*;
import Event.Customer;
import Event.*;
import Statistics.Stat;
import Statistics.TimeStat;

import java.util.LinkedList;
import java.util.Random;

public class SimulationCore extends EventCore {

    protected LinkedList<Customer> customers; //!!!!!!!!
    protected boolean isAvailable;
    private Random genSeed;
    private ExponentialDist arrivalGen;
    private TriangularDist serviceGen;

    private TimeStat queueLenStat;
    private Stat waitTimeStat;



    public SimulationCore(double max) {
        super(max);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random();
        //this.arrivalGen = new ExponentialDist(120, genSeed);
        //this.serviceGen = new TriangularDist(10, 120, 35, genSeed);
        this.arrivalGen = new ExponentialDist(50, genSeed);
        this.serviceGen = new TriangularDist(20, 40, 30, genSeed);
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

        Customer initial = new Customer(0);
        Arrival start = new Arrival(0, this, initial);
        planEvent(start);
    }

    @Override
    protected void afterReplication() {

    }

    @Override
    protected void afterSimulation() {
        System.out.println("Priemerny pocet v rade: " + queueLenStat.getMean());
        System.out.println("Priemerna cakacia doba: " + waitTimeStat.getMean() + " sekund");
    }


    public void addCustomerToQueue(Customer customer) {
        customer.setArrivalTimeInQueue(currentTime);
        customers.add(customer);
        queueLenStat.add(customers.size());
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

    public Customer getNextCustomer() {
        if (customers.isEmpty()) {
            return null;
        }
        Customer customer = customers.poll();
        queueLenStat.add(customers.size());
        return customer;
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

