package Core;

import AirportActions.ArrivalAP;
import Distributions.ContinuousUniformDist;
import Distributions.DiscreteEmpiricDist;
import Distributions.ExponentialDist;
import Distributions.TriangularDist;
import Event.Box;
import Event.Customer;
import Statistics.Stat;
import Statistics.TimeStat;

import java.util.LinkedList;
import java.util.Random;

public class AirportSimulationCore extends EventCore {

    private Random genSeed;
    private ExponentialDist arrivalGen;
    private double arrivalMean = 15.0;
    private TriangularDist personalCheckTimeGen;
    private DiscreteEmpiricDist boxCountGen;
    private ContinuousUniformDist xrayGen;
    private ContinuousUniformDist metalGen;
    private DiscreteEmpiricDist personalCheckBool;
    private DiscreteEmpiricDist chooseQueue;

    // Linka 1 = lines[0], Linka 2 = lines[1]
    protected ServiceLine[] lines = new ServiceLine[]{new ServiceLine(), new ServiceLine()};

    private int completedReplications = 0;
    private int maxOutputQueueSize = 5;
    private int maxInputBeltSize = 4;

    // Staty
    private Stat systemTimeStat;
    private Stat avgSystemTime = new Stat();
    private TimeStat timeStatXrayQueue;
    private TimeStat timeStatOutputCustQueue;
    private Stat avgXrayQueueLenStat = new Stat();
    private Stat avgOutputCustQueueLenStat = new Stat();
    private TimeStat timeStatInitQueue;
    private Stat avgInitQueueLenStat = new Stat();
    private int servedCustomersCount = 0;
    private Stat avgServedCustomersStat = new Stat();


    public AirportSimulationCore(double max) {
        super(max);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random();
        this.arrivalGen = new ExponentialDist(this.arrivalMean, genSeed);
        this.personalCheckTimeGen = new TriangularDist(10, 120, 35, genSeed);

        double[] probabilities = {0.15, 0.68, 0.17};
        int[] mins = {0, 1, 2};
        int[] maxes = {1, 2, 3};
        this.boxCountGen = new DiscreteEmpiricDist(probabilities, maxes, mins, genSeed);

        this.metalGen = new ContinuousUniformDist(6, 27, genSeed);
        this.xrayGen = new ContinuousUniformDist(9, 46, genSeed);

        double[] personalProbs = {0.19, 0.81};
        int[] personalMins = {1, 0}; //prezistit
        int[] personalMaxes = {2, 1};
        this.personalCheckBool = new DiscreteEmpiricDist(personalProbs, personalMaxes, personalMins, genSeed);

        double[] queueProbs = {0.5, 0.5};
        int[] queueMins = {1, 2};
        int[] queueMaxes = {2, 3};
        this.chooseQueue = new DiscreteEmpiricDist(queueProbs, queueMaxes, queueMins, genSeed);
    }

    @Override
    protected void beforeReplication() {
        super.beforeReplication();

        this.timeStatInitQueue = new TimeStat(this);
        this.timeStatXrayQueue = new TimeStat(this);
        this.timeStatOutputCustQueue = new TimeStat(this);
        this.systemTimeStat = new Stat();
        this.servedCustomersCount = 0;

        // Elegantné prečistenie oboch liniek cez cyklus
        for (ServiceLine line : lines) {
            line.clear();
        }

        Customer firstCustomer = new Customer(0, this.boxCountGen.sample());
        this.planEvent(new ArrivalAP(0, this, firstCustomer));
    }

    @Override
    protected void afterReplication() {
        if (this.running) {
            completedReplications++;

            avgSystemTime.add(systemTimeStat.getMean());
            avgServedCustomersStat.add(servedCustomersCount);

            updateInitQueueStat();
            updateXrayQueueStat();
            updateOutputCustQueueStat();

            avgInitQueueLenStat.add(timeStatInitQueue.getMean());
            avgXrayQueueLenStat.add(timeStatXrayQueue.getMean());
            avgOutputCustQueueLenStat.add(timeStatOutputCustQueue.getMean());
        }
    }

    @Override
    protected void afterSimulation() {
        System.out.println("------ FINALNE STATISTIKY ------");
        System.out.println("Priemerna cakacia doba: " + avgSystemTime.getMean() + " minut");
        System.out.println("Priemerny pocet vybavenych cestujucich: " + avgServedCustomersStat.getMean());
        System.out.println("Priem. dlzka radu (Ludia cakajuci pred RTG): " + avgInitQueueLenStat.getMean());
        System.out.println("Priem. dlzka radu (Ludia cakajuci na boxy): " + avgOutputCustQueueLenStat.getMean());
        System.out.println("--------------------------------");
    }

    public void recordSystemTime(Customer c) {
        double timeInSystemMinutes = (currentTime - c.getArrivalTime()) / 60.0;
        servedCustomersCount++;
        systemTimeStat.add(timeInSystemMinutes);
    }

    // --- POMOCNÁ METÓDA PRE PRÍSTUP K LINKE ---
    private ServiceLine getLine(Customer c) {
        return lines[c.getAssignedLine() - 1];
    }

    private ServiceLine getLine(int lineId) {
        return lines[lineId - 1];
    }

    // --- UNIVERZÁLNE METÓDY PRE ZÁKAZNÍKOV A BOXY ---

    public Customer popFromInitQueue(Customer c) {
        Customer popped = getLine(c).initQueue.poll();
        updateInitQueueStat();
        return popped;
    }

    public void addCustomerToInitQueue(Customer c) {
        getLine(c).initQueue.add(c);
        updateInitQueueStat();
    }

    public Customer popFromMetalicQueue(Customer c) {
        return getLine(c).metalicQueue.poll();
    }

    public void addCustomerToMETALICQueue(Customer c) {
        getLine(c).metalicQueue.add(c);
    }

    public boolean isGiveBoxAvailable(Customer c) {
        return getLine(c).isGiveBoxAvailable;
    }

    public void setGiveBoxAvailable(Customer c, boolean available) {
        getLine(c).isGiveBoxAvailable = available;
    }

    public LinkedList<Box> getBoxQueueByCustomer(Customer c) {
        return getLine(c).xrayQueue;
    }

    public boolean isBoxQueueFull(Customer c) {
        return getLine(c).xrayQueue.size() >= maxInputBeltSize;
    }

    public boolean isMetalicAvailable(Customer c) {
        return getLine(c).isMetalCheckAvailable;
    }

    public void setMetalicAvailable(Customer c, boolean available) {
        getLine(c).isMetalCheckAvailable = available;
    }

    public boolean isBoxCheckAvailable(Customer c) {
        return getLine(c).isBoxCheckAvailable;
    }

    public void setBoxCheckAvailable(Customer c, boolean available) {
        getLine(c).isBoxCheckAvailable = available;
    }

    public Customer getWaitingOnGiveBox(int line) {
        return getLine(line).waitingOnGiveBox;
    }

    public void setWaitingOnGiveBox(Customer c) {
        getLine(c).waitingOnGiveBox = c;
        updateInitQueueStat();
    }

    public void clearWaitingOnGiveBox(int line) {
        getLine(line).waitingOnGiveBox = null;
        updateInitQueueStat();
    }

    public boolean isOutputQueueFull(Customer c) {
        return getLine(c).outputBoxQueue.size() >= maxOutputQueueSize;
    }

    public void addToOutputQueue(Customer c, Box box) {
        getLine(c).outputBoxQueue.add(box);
    }

    public Box popFromOutputQueue(Customer c) {
        return getLine(c).outputBoxQueue.poll();
    }

    public LinkedList<Box> getOutputQueueByCustomer(Customer c) {
        return getLine(c).outputBoxQueue;
    }

    public boolean isTakeUpBoxAvailable(Customer c) {
        return getLine(c).isTakeUpBoxAvailable;
    }

    public void setTakeUpBoxAvailable(Customer c, boolean available) {
        getLine(c).isTakeUpBoxAvailable = available;
        updateOutputCustQueueStat();
    }

    public Customer getFirstWaitingAtOutput(int line) {
        return getLine(line).outputCustomerQueue.peek();
    }

    public void setCustomerWaitingForBox(Customer c) {
        getLine(c).waitingForBox = c;
    }

    public Customer getCustomerWaitingForBox(int line) {
        return getLine(line).waitingForBox;
    }

    public void clearCustomerWaitingForBox(int line) {
        getLine(line).waitingForBox = null;
    }

    public void addToBoxQueue(Customer customer, Box box) {
        getLine(customer).xrayQueue.add(box);
        updateXrayQueueStat();
    }

    public Box pollFromBoxQueue(Customer customer) {
        Box b = getLine(customer).xrayQueue.poll();
        updateXrayQueueStat();
        return b;
    }

    public void addFirstToBoxQueue(Customer customer, Box box) {
        getLine(customer).xrayQueue.addFirst(box);
        updateXrayQueueStat();
    }

    public void addCustomerToOutputQueue(Customer c) {
        getLine(c).outputCustomerQueue.add(c);
        updateOutputCustQueueStat();
    }

    public void removeCustomerFromOutputQueue(Customer c) {
        getLine(c).outputCustomerQueue.remove(c);
        updateOutputCustQueueStat();
    }

    // --- ZJEDNODUŠENÉ AKTUALIZÁCIE ŠTATISTÍK CEZ CYKLUS ---
    private void updateInitQueueStat() {
        if (timeStatInitQueue != null) {
            int total = 0;
            for (ServiceLine l : lines) {
                total += l.initQueue.size() + (l.waitingOnGiveBox != null ? 1 : 0);
            }
            timeStatInitQueue.add(total);
        }
    }

    private void updateXrayQueueStat() {
        if (timeStatXrayQueue != null) {
            int total = 0;
            for (ServiceLine l : lines) {
                total += l.xrayQueue.size();
            }
            timeStatXrayQueue.add(total);
        }
    }

    private void updateOutputCustQueueStat() {
        if (timeStatOutputCustQueue != null) {
            int total = 0;
            for (ServiceLine l : lines) {
                total += l.outputCustomerQueue.size() + (l.isTakeUpBoxAvailable ? 0 : 1);
            }
            timeStatOutputCustQueue.add(total);
        }
    }

    // --- ZÁKLADNÉ GETTERY PRE SIMULÁCIU ---
    public ExponentialDist getArrivalGen() { return arrivalGen; }
    public Random getGenSeed() { return genSeed; }
    public TriangularDist getPersonalCheckTimeGen() { return personalCheckTimeGen; }
    public DiscreteEmpiricDist getBoxCountGen() { return boxCountGen; }
    public ContinuousUniformDist getXrayGen() { return xrayGen; }
    public ContinuousUniformDist getMetalGen() { return metalGen; }
    public DiscreteEmpiricDist getChooseQueue() { return chooseQueue; }
    public DiscreteEmpiricDist getPersonalCheckBool() { return personalCheckBool; }

    public double getAvgSystemTime() { return avgSystemTime.getMean(); }
    public double getSystemTimeCILower() { return avgSystemTime.getConfidenceIntervalLower(); }
    public double getSystemTimeCIUpper() { return avgSystemTime.getConfidenceIntervalUpper(); }

    public double getCurrentInitQueueLen() { return timeStatInitQueue != null ? timeStatInitQueue.getMean() : 0.0; }
    public double getCurrentOutputQueueLen() { return timeStatOutputCustQueue != null ? timeStatOutputCustQueue.getMean() : 0.0; }
    public int getServedCustomersCount() { return servedCustomersCount; }

    public double getGlobalAvgInitQueueLen() { return avgInitQueueLenStat.getMean(); }
    public double getGlobalAvgOutputQueueLen() { return avgOutputCustQueueLenStat.getMean(); }
    public double getGlobalServedCustomers() { return avgServedCustomersStat.getMean(); }
    public int getCompletedReplications() { return completedReplications; }

    public void setMaxInputBeltSize(int size) { this.maxInputBeltSize = size; }
    public void setMaxOutputBeltSize(int size) { this.maxOutputQueueSize = size; }

    // =========================================================================
    // LEGACY GETTERY (Ponechané výlučne kvôli kompatibilite s GUI Presenterom)
    // Tieto gettery len preposielajú dáta z poľa lines, aby si nemusel prepísať GUI.
    // =========================================================================
    public LinkedList<Customer> getQueue1() { return lines[0].initQueue; }
    public LinkedList<Customer> getQueue2() { return lines[1].initQueue; }
    public LinkedList<Box> getXrayQueue1() { return lines[0].xrayQueue; }
    public LinkedList<Box> getXrayQueue2() { return lines[1].xrayQueue; }
    public LinkedList<Customer> getMetalicQueue1() { return lines[0].metalicQueue; }
    public LinkedList<Customer> getMetalicQueue2() { return lines[1].metalicQueue; }
    public LinkedList<Box> getOutputBoxQueue1() { return lines[0].outputBoxQueue; }
    public LinkedList<Box> getOutputBoxQueue2() { return lines[1].outputBoxQueue; }
    public LinkedList<Customer> getOutputCustomersQueue1() { return lines[0].outputCustomerQueue; }
    public LinkedList<Customer> getOutputCustomersQueue2() { return lines[1].outputCustomerQueue; }

    public int getQueue1Size() { return lines[0].initQueue.size(); }
    public int getQueue2Size() { return lines[1].initQueue.size(); }
    public int getXrayQueue1Size() { return lines[0].xrayQueue.size(); }
    public int getXrayQueue2Size() { return lines[1].xrayQueue.size(); }
    public int getMetalicQueue1Size() { return lines[0].metalicQueue.size(); }
    public int getMetalicQueue2Size() { return lines[1].metalicQueue.size(); }
    public int getOutputQueue1Size() { return lines[0].outputBoxQueue.size(); }
    public int getOutputQueue2Size() { return lines[1].outputBoxQueue.size(); }
    public int getOutputCustomerQueue1() { return lines[0].outputCustomerQueue.size(); }
    public int getOutputCustomerQueue2() { return lines[1].outputCustomerQueue.size(); }

    public double getCurrentAvgSystemTime() {
        return systemTimeStat != null ? systemTimeStat.getMean() : 0.0;
    }

    // Nová metóda na nastavenie dennej kapacity
    public void setDailyCapacity(int expectedPassengersPerDay) {
        if (expectedPassengersPerDay > 0) {
            // Vypočíta priemerný čas medzi príchodmi v sekundách (maxTime / počet ľudí)
            this.arrivalMean = this.maxTime / expectedPassengersPerDay;
        }
    }

}