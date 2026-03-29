package Core;

import AirportActions.ArrivalAP;
import Distributions.ContinuousUniformDist;
import Distributions.DiscreteEmpiricDist;
import Distributions.ExponentialDist;
import Distributions.TriangularDist;
import Event.Box;
import Event.Customer;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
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
    protected boolean isMetalCheck1Available;
    protected boolean isMetalCheck2Available;

    protected boolean isBoxCheck1Available;
    protected boolean isBoxCheck2Available;



    //queues
    private LinkedList<Customer> queue1;
    private LinkedList<Customer> queue2;

    private LinkedList<Box> xrayQueue1;
    private LinkedList<Box> xrayQueue2;

    private LinkedList<Customer> metalicQueue1;
    private LinkedList<Customer> metalicQueue2;

    private int completedReplications = 0;




    public AirportSimulationCore(double max) {
        super(max);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random();
        this.arrivalGen = new ExponentialDist(50, genSeed);
        this.personalCheckGen = new TriangularDist(10, 120, 35, genSeed);

        double[] probabilities = {0.15, 0.68, 0.17};
        /*int[] values = {0, 1, 2};
        this.boxCountGen = new DiscreteEmpiricDist(probabilities,values,values, genSeed);*/
        int[] mins  = {0, 1, 2};
        int[] maxes = {1, 2, 3}; // nextInt(0,1)=0, nextInt(1,2)=1, nextInt(2,3)=2
        this.boxCountGen = new DiscreteEmpiricDist(probabilities, maxes, mins, genSeed);

        this.metalGen= new ContinuousUniformDist(6,27, genSeed);
        this.xrayGen = new ContinuousUniformDist(9, 46, genSeed);
        this.personalCheckBool = new Random(genSeed.nextLong());
        this.chooseQueue = new Random(genSeed.nextLong());


        this.isGiveBox1Available = true;
        this.isGiveBox2Available = true;
        isMetalCheck1Available = true;
        isMetalCheck2Available = true;
        isBoxCheck1Available = true;
        isBoxCheck2Available = true;

        this.customers = new LinkedList<>();
        this.queue1 = new LinkedList<>();
        this.queue2 = new LinkedList<>();
        this.xrayQueue1 = new LinkedList<>();
        this.xrayQueue2 = new LinkedList<>();
        this.metalicQueue1 = new LinkedList<>();
        this.metalicQueue2 = new LinkedList<>();

    }

    @Override
    protected void beforeReplication() {
        this.currentTime = 0;
        this.events.clear();

        this.isGiveBox1Available = true;
        this.isGiveBox2Available = true;
        isBoxCheck1Available = true;
        isBoxCheck2Available = true;
        isMetalCheck1Available= true;
        isMetalCheck2Available = true;
        this.queue1.clear();
        this.queue2.clear();
        this.xrayQueue1.clear();
        this.xrayQueue2.clear();
        this.metalicQueue1.clear();
        this.metalicQueue2.clear();
        if (this.customers != null) {
            this.customers.clear();
        }

        Customer firstCustomer = new Customer(0, this.boxCountGen.sample());
        this.planEvent(new ArrivalAP(0, this, firstCustomer));

    }

    @Override
    protected void afterReplication() {
        completedReplications++;
        notifyDelegates();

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

    public Customer popFromInitQueue(Customer c) {
        LinkedList<Customer> queue = (c.getAssignedLine() == 1) ? queue1 : queue2;
        return queue.poll(); // vráti null ak je prázdna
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

    public void addCustomerToMETALICQueue(Customer customer) {
        int queueNum = customer.getAssignedLine();

        if (queueNum == 1) {
            metalicQueue1.add(customer);
        } else if (queueNum == 2) {
            metalicQueue2.add(customer);
        } else {
            throw new IllegalStateException("Zákazník ID " + customer.getId() + " nemá priradenú linku!");
        }
    }


    //mozno namiesto customer dat box
    public void addToBoxQueue(Customer customer, Box box) {
        int queueNum = customer.getAssignedLine();

        if (queueNum == 1) {
            xrayQueue1.add(box);
        } else if (queueNum == 2) {
            xrayQueue2.add(box);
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


    public LinkedList<Box> getBoxQueueByCustomer(Customer c) {
        return (c.getAssignedLine() == 1) ? xrayQueue1 : xrayQueue2;
    }


    public boolean isBoxQueueFull(Customer c) {
        return getBoxQueueByCustomer(c).size() >= 4;
    }

    public boolean isMetalicAvailable(Customer c) {
        return (c.getAssignedLine() == 1) ? isMetalCheck1Available : isMetalCheck2Available;
    }

    public void setMetalicAvailable(Customer c, boolean available) {
        if (c.getAssignedLine() == 1) isMetalCheck1Available = available;
        else isMetalCheck2Available = available;
    }


    public boolean isBoxCheckAvailable(Customer c) {
        return (c.getAssignedLine() == 1) ? isBoxCheck1Available : isBoxCheck2Available;
    }

    public void setBoxCheckAvailable(Customer c, boolean available) {
        if (c.getAssignedLine() == 1) isBoxCheck1Available = available;
        else isBoxCheck2Available = available;
    }
/*  GETTERY!!!
 */


    public int getQueue1Size() { return queue1.size(); }
    public int getQueue2Size() { return queue2.size(); }
    public int getXrayQueue1Size() { return xrayQueue1.size(); }
    public int getXrayQueue2Size() { return xrayQueue2.size(); }
    public int getMetalicQueue1Size() { return metalicQueue1.size(); }
    public int getMetalicQueue2Size() { return metalicQueue2.size(); }
    public boolean isGiveBox1Available() { return isGiveBox1Available; }
    public boolean isGiveBox2Available() { return isGiveBox2Available; }
    public boolean isMetalCheck1Available() { return isMetalCheck1Available; }
    public boolean isMetalCheck2Available() { return isMetalCheck2Available; }
    public boolean isBoxCheck1Available() { return isBoxCheck1Available; }
    public boolean isBoxCheck2Available() { return isBoxCheck2Available; }
    public int getCompletedReplications() { return completedReplications; }
    public double getAvgWaitTime() { return 0.0; }
    public double getAvgQueueLen() { return 0.0; }

    // gettery pre metalic fronty (zoznamy, nie len veľkosť):
    public LinkedList<Customer> getMetalicQueue1() { return metalicQueue1; }
    public LinkedList<Customer> getMetalicQueue2() { return metalicQueue2; }


    public void log(String message) {
        logQueue.add(String.format("[%8.2f] %s", currentTime, message));
    }


    // v AirportSimulationCore:
    private final LinkedList<String> logQueue = new LinkedList<>();



    public List<String> drainLogs() {
        List<String> logs = new ArrayList<>(logQueue);
        logQueue.clear();
        return logs;
    }

}
