package Core;

import AirportActions.ArrivalAP;
import Distributions.ContinuousUniformDist;
import Distributions.DiscreteEmpiricDist;
import Distributions.ExponentialDist;
import Distributions.TriangularDist;
import Event.Customer;

import java.util.LinkedList;
import java.util.Random;

public class AirportSimulationCore extends EventCore{

    private Random genSeed;
    private ExponentialDist arrivalGen;
    private TriangularDist personalCheckGen;
    protected LinkedList<Customer> customers;
    private DiscreteEmpiricDist boxCountGen;
    private ContinuousUniformDist xrayGen;
    private ContinuousUniformDist metalGen;
    private Random personalCheckBool;
    private Random chooseQueue;

    protected boolean isGiveBox1Available;
    protected boolean isGiveBox2Available;


    //queues
    private LinkedList<Customer> queue1;
    private LinkedList<Customer> queue2;

    private LinkedList<Customer> xrayQueue1;
    private LinkedList<Customer> xrayQueue2;

    private LinkedList<Customer> boxQueue1;
    private LinkedList<Customer> boxQueue2;


    public AirportSimulationCore(double max) {
        super(max);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random();
        this.arrivalGen = new ExponentialDist(50, genSeed);
        this.personalCheckGen = new TriangularDist(10, 120, 35, genSeed);

        double[] probabilities = {0.15, 0.68, 0.17};
        int[] values = {0, 1, 2};
        this.boxCountGen = new DiscreteEmpiricDist(probabilities,values,values, genSeed);

        this.metalGen= new ContinuousUniformDist(6,27, genSeed);
        this.xrayGen = new ContinuousUniformDist(9, 46, genSeed);
        this.personalCheckBool = new Random(genSeed.nextLong());
        this.chooseQueue = new Random(genSeed.nextLong());


        this.isGiveBox1Available = true;
        this.isGiveBox2Available = true;

        this.customers = new LinkedList<>();
        this.queue1 = new LinkedList<>();
        this.queue2 = new LinkedList<>();
        this.xrayQueue1 = new LinkedList<>();
        this.xrayQueue2 = new LinkedList<>();
        this.boxQueue1 = new LinkedList<>();
        this.boxQueue2 = new LinkedList<>();

    }

    @Override
    protected void beforeReplication() {
        this.currentTime = 0;
        this.events.clear();

        this.isGiveBox1Available = true;
        this.isGiveBox2Available = true;
        this.queue1.clear();
        this.queue2.clear();
        this.xrayQueue1.clear();
        this.xrayQueue2.clear();
        this.boxQueue1.clear();
        this.boxQueue2.clear();
        if (this.customers != null) {
            this.customers.clear();
        }

        Customer firstCustomer = new Customer(0, this.boxCountGen.sample());
        this.planEvent(new ArrivalAP(0, this, firstCustomer));

    }

    @Override
    protected void afterReplication() {

    }

    @Override
    protected void afterSimulation() {

    }


    public int getQueueSize() {
        return 0;
    }

    //----------------------GENERATORY-----------------------------

    public ExponentialDist getArrivalGen() {
        return arrivalGen;
    }

    public Random getGenSeed() {
        return genSeed;
    }

    public TriangularDist getPersonalCheckGen() {
        return personalCheckGen;
    }

    public Iterable<Customer> getCustomers() {
        return customers;
    }

    public DiscreteEmpiricDist getBoxCountGen() {
        return boxCountGen;
    }

    public ContinuousUniformDist getXrayGen() {
        return xrayGen;
    }

    public ContinuousUniformDist getMetalGen() {
        return metalGen;
    }

    public Random getPersonalCheckBool() {
        return personalCheckBool;
    }

    public Random getChooseQueue() {
        return chooseQueue;
    }

    //----------------------GENERATORY-----------------------------



    public LinkedList<Customer> getQueue1() {
        return queue1;
    }

    public LinkedList<Customer> getQueue2() {
        return queue2;
    }


    public void addCustomerToInitQueue(Customer customer) {
        int queueNum = customer.getAssignedLine();

        if (queueNum == 1) {
            queue1.add(customer);
        } else if (queueNum == 2) {
            queue2.add(customer);
        } else {
            throw new IllegalStateException("Zákazník ID " + customer.getId() + " nemá priradenú linku!");
        }
    }

    public void addToBoxQueue(Customer customer) {
        int queueNum = customer.getAssignedLine();

        if (queueNum == 1) {
            queue1.add(customer);
        } else if (queueNum == 2) {
            queue2.add(customer);
        } else {
            throw new IllegalStateException("Zákazník ID " + customer.getId() + " nemá priradenú linku!");
        }
    }

    public LinkedList<Customer> getQueueByCustomer(Customer c) {
        return (c.getAssignedLine() == 1) ? queue1 : queue2;
    }

    //ROZPISAT NA NORMALNY TVAR
    public boolean isGiveBoxAvailable(Customer c) {
        return (c.getAssignedLine() == 1) ? isGiveBox1Available : isGiveBox2Available;
    }

    public void setGiveBoxAvailable(Customer c, boolean available) {
        if (c.getAssignedLine() == 1) isGiveBox1Available = available;
        else isGiveBox2Available = available;
    }


    public LinkedList<Customer> getBoxQueueByCustomer(Customer c) {
        return (c.getAssignedLine() == 1) ? boxQueue1 : boxQueue2;
    }


    public boolean isBoxQueueFull(Customer c) {
        return getBoxQueueByCustomer(c).size() >= 4;
    }

}
