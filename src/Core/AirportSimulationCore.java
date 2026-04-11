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

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class AirportSimulationCore extends EventCore {

    private Random genSeed;
    private ExponentialDist arrivalGen;
    private double dailyCapacity;
    private double meanArrivalTime;
    private TriangularDist personalCheckTimeGen;
    private DiscreteEmpiricDist boxCountGen;
    private ContinuousUniformDist xrayGen;
    private ContinuousUniformDist metalGen;
    private DiscreteEmpiricDist personalCheckBool;
    private DiscreteEmpiricDist chooseQueue;

    private ServiceLine[] lines = new ServiceLine[] { new ServiceLine(), new ServiceLine() };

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


    public AirportSimulationCore(double max, double warmUpTime) {
        super(max + warmUpTime);
        this.setWarmUpTime(warmUpTime);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random();
        this.arrivalGen = new ExponentialDist(this.meanArrivalTime, genSeed);
        this.personalCheckTimeGen = new TriangularDist(10, 120, 35, genSeed);

        double[] probabilities = {0.15, 0.68, 0.17};
        int[] mins = {0, 1, 2};
        int[] maxes = {1, 2, 3};
        this.boxCountGen = new DiscreteEmpiricDist(probabilities, maxes, mins, genSeed);

        this.metalGen = new ContinuousUniformDist(6, 27, genSeed);
        this.xrayGen = new ContinuousUniformDist(9, 46, genSeed);

        double[] personalProbs = {0.19, 0.81};
        int[] personalMins = {1, 0};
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

        for (ServiceLine line : lines) {
            line.clear();
        }

        if (this.getWarmUpTime() > 0) {
            this.planEvent(new Event.EndWarmUp(this.getWarmUpTime(), this));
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
        if (c.getArrivalTime() >= this.getWarmUpTime()) {
            double timeInSystemMinutes = (currentTime - c.getArrivalTime()) / 60.0;
            servedCustomersCount++;
            systemTimeStat.add(timeInSystemMinutes);
        }
    }

    private ServiceLine getLine(Customer c) {
        return lines[c.getAssignedLine() - 1];
    }

    private ServiceLine getLine(int lineId) {
        return lines[lineId - 1];
    }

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

    public List<Box> getBoxQueueByCustomer(Customer c) {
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

    public List<Box> getOutputQueueByCustomer(Customer c) {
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
        Box vox = getLine(customer).xrayQueue.poll();
        updateXrayQueueStat();
        return vox;
    }

    public void addCustomerToOutputQueue(Customer c) {
        getLine(c).outputCustomerQueue.add(c);
        updateOutputCustQueueStat();
    }

    public void removeCustomerFromOutputQueue(Customer c) {
        getLine(c).outputCustomerQueue.remove(c);
        updateOutputCustQueueStat();
    }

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
            for (ServiceLine line : lines) {
                total += line.xrayQueue.size();
            }
            timeStatXrayQueue.add(total);
        }
    }

    private void updateOutputCustQueueStat() {
        if (timeStatOutputCustQueue != null) {
            int total = 0;
            for (ServiceLine line : lines) {
                total += line.outputCustomerQueue.size() + (line.isTakeUpBoxAvailable ? 0 : 1);
            }
            timeStatOutputCustQueue.add(total);
        }
    }

    public ExponentialDist getArrivalGen() {
        return arrivalGen;
    }
    public TriangularDist getPersonalCheckTimeGen() {
        return personalCheckTimeGen;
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
    public DiscreteEmpiricDist getChooseQueue() {
        return chooseQueue;
    }
    public DiscreteEmpiricDist getPersonalCheckBool() {
        return personalCheckBool;
    }

    public double getAvgSystemTime() {
        return avgSystemTime.getMean();
    }

    public double getSystemTimeCILower() {
        return avgSystemTime.getConfidenceIntervalLower();
    }
    public double getSystemTimeCIUpper() {
        return avgSystemTime.getConfidenceIntervalUpper();
    }

    public double getInitQueueCILower() {
        return avgInitQueueLenStat.getConfidenceIntervalLower();
    }
    public double getInitQueueCIUpper() {
        return avgInitQueueLenStat.getConfidenceIntervalUpper();
    }

    public double getOutputQueueCILower() {
        return avgOutputCustQueueLenStat.getConfidenceIntervalLower();
    }
    public double getOutputQueueCIUpper() {
        return avgOutputCustQueueLenStat.getConfidenceIntervalUpper();
    }


    public double getCurrentInitQueueLen() {
        return timeStatInitQueue != null ? timeStatInitQueue.getMean() : 0.0;
    }
    public double getCurrentOutputQueueLen() {
        return timeStatOutputCustQueue != null ? timeStatOutputCustQueue.getMean() : 0.0;
    }
    public int getServedCustomersCount() {
        return servedCustomersCount;
    }

    public double getGlobalAvgInitQueueLen() {
        return avgInitQueueLenStat.getMean();
    }

    public double getGlobalAvgOutputQueueLen() {
        return avgOutputCustQueueLenStat.getMean();
    }
    public double getGlobalServedCustomers() {
        return avgServedCustomersStat.getMean();
    }
    public double getGlobalServedCILower() {
        return avgServedCustomersStat.getConfidenceIntervalLower();
    }

    public double getGlobalServedCIUpper() {
        return avgServedCustomersStat.getConfidenceIntervalUpper();
    }

    public int getCompletedReplications() {
        return completedReplications;
    }

    public void setMaxInputBeltSize(int size) {
        this.maxInputBeltSize = size;
    }
    public void setMaxOutputBeltSize(int size) {
        this.maxOutputQueueSize = size;
    }

    public List<Customer> getQueue1() {
        return Collections.unmodifiableList(lines[0].initQueue);
    }
    public List<Customer> getQueue2() {
        return Collections.unmodifiableList(lines[1].initQueue);
    }
    public List<Box> getXrayQueue1() {
        return Collections.unmodifiableList(lines[0].xrayQueue);
    }
    public List<Box> getXrayQueue2() {
        return Collections.unmodifiableList(lines[1].xrayQueue);
    }
    public List<Customer> getMetalicQueue1() {
        return Collections.unmodifiableList(lines[0].metalicQueue);
    }
    public List<Customer> getMetalicQueue2() {
        return Collections.unmodifiableList(lines[1].metalicQueue);
    }
    public List<Box> getOutputBoxQueue1() {
        return Collections.unmodifiableList(lines[0].outputBoxQueue);
    }
    public List<Box> getOutputBoxQueue2() {
        return Collections.unmodifiableList(lines[1].outputBoxQueue);
    }
    public List<Customer> getOutputCustomersQueue1() {
        return Collections.unmodifiableList(lines[0].outputCustomerQueue);
    }
    public List<Customer> getOutputCustomersQueue2() {
        return Collections.unmodifiableList(lines[1].outputCustomerQueue);
    }

    public int getQueue1Size() {
        return lines[0].initQueue.size();
    }

    public int getQueue2Size() {
        return lines[1].initQueue.size();
    }
    public int getXrayQueue1Size() {
        return lines[0].xrayQueue.size();
    }
    public int getXrayQueue2Size() {
        return lines[1].xrayQueue.size();
    }
    public int getMetalicQueue1Size() {
        return lines[0].metalicQueue.size();
    }
    public int getMetalicQueue2Size() {
        return lines[1].metalicQueue.size();
    }
    public int getOutputQueue1Size() {
        return lines[0].outputBoxQueue.size();
    }
    public int getOutputQueue2Size() {
        return lines[1].outputBoxQueue.size();
    }
    public int getOutputCustomerQueue1() {
        return lines[0].outputCustomerQueue.size();
    }
    public int getOutputCustomerQueue2() {
        return lines[1].outputCustomerQueue.size();
    }

    public double getCurrentAvgSystemTime() {
        return systemTimeStat != null ? systemTimeStat.getMean() : 0.0;
    }

    public boolean isMetalFree(int lineIndex) {
        if (!lines[lineIndex].isPersonalCheckAvailable) {
            return true;
        }
        return lines[lineIndex].isMetalCheckAvailable;
    }

    public boolean isPersonalFree(int lineIndex) {
        return lines[lineIndex].isPersonalCheckAvailable;
    }
    public void setPersonalAvailable(Customer c, boolean available) {
        getLine(c).isPersonalCheckAvailable = available;
    }



    public void setDailyCapacity(double capacity) {
        this.dailyCapacity = capacity;
        this.meanArrivalTime = 86400.0 / capacity;
    }


    @Override
    public void resetStatistics() {
        this.systemTimeStat = new Stat();
        this.servedCustomersCount = 0;

        if (this.timeStatInitQueue != null) {
            this.timeStatInitQueue.clear(this.currentTime);
        }
        if (this.timeStatXrayQueue != null) {
            this.timeStatXrayQueue.clear(this.currentTime);
        }
        if (this.timeStatOutputCustQueue != null) {
            this.timeStatOutputCustQueue.clear(this.currentTime);
        }

    }

}