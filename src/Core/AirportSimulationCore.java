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

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

public class AirportSimulationCore extends EventCore{

    private Random genSeed;
    private ExponentialDist arrivalGen;
    private TriangularDist personalCheckTimeGen;
    protected LinkedList<Customer> customers;
    private DiscreteEmpiricDist boxCountGen;
    private ContinuousUniformDist xrayGen;
    private ContinuousUniformDist metalGen;
    private DiscreteEmpiricDist personalCheckBool;
    private DiscreteEmpiricDist chooseQueue;

    protected boolean isGiveBox1Available;
    protected boolean isGiveBox2Available;
    protected boolean isMetalCheck1Available;
    protected boolean isMetalCheck2Available;

    protected boolean isBoxCheck1Available;
    protected boolean isBoxCheck2Available;

    protected boolean isTakeUpBox1Available;
    protected boolean isTakeUpBox2Available;


    private Customer waitingOnGiveBox1 = null;
    private Customer waitingOnGiveBox2 = null;


    //queues
    private LinkedList<Customer> queue1;
    private LinkedList<Customer> queue2;

    private LinkedList<Box> xrayQueue1;
    private LinkedList<Box> xrayQueue2;

    private LinkedList<Customer> metalicQueue1;
    private LinkedList<Customer> metalicQueue2;

    private int completedReplications = 0;

    private LinkedList<Box> outputQueue1 = new LinkedList<>();
    private LinkedList<Box> outputQueue2 = new LinkedList<>();

    private LinkedList<Customer> outputCustomerQueue1;
    private LinkedList<Customer> outputCustomerQueue2;

    private int maxOutputQueueSize = 5;

    private Customer waitingForBox1 = null;
    private Customer waitingForBox2 = null;

    //staty
    private Stat systemTimeStat;
    private Stat avgSystemTime = new Stat();

    // Štatistiky pre 1 replikáciu (časovo vážené)
    private TimeStat timeStatXrayQueue;
    private TimeStat timeStatOutputCustQueue;

    // Globálne štatistiky cez všetky replikácie
    private Stat avgXrayQueueLenStat = new Stat();
    private Stat avgOutputCustQueueLenStat = new Stat();

    // Nové štatistiky pre rad zákazníkov pred röntgenom
    private TimeStat timeStatInitQueue;
    private Stat avgInitQueueLenStat = new Stat();
    private int servedCustomersCount = 0;

    // Globálna štatistika cez všetky replikácie
    private Stat avgServedCustomersStat = new Stat();


    public AirportSimulationCore(double max) {
        super(max);
    }

    @Override
    protected void beforeSimulation() {
        this.genSeed = new Random(12345);
        this.arrivalGen = new ExponentialDist(15, genSeed);
        this.personalCheckTimeGen = new TriangularDist(10, 120, 35, genSeed);

        double[] probabilities = {0.15, 0.68, 0.17};
        /*int[] values = {0, 1, 2};
        this.boxCountGen = new DiscreteEmpiricDist(probabilities,values,values, genSeed);*/
        int[] mins  = {0, 1, 2};
        int[] maxes = {1, 2, 3}; // nextInt(0,1)=0, nextInt(1,2)=1, nextInt(2,3)=2
        this.boxCountGen = new DiscreteEmpiricDist(probabilities, maxes, mins, genSeed); // JE TOTO DOBRE?

        this.metalGen= new ContinuousUniformDist(6,27, genSeed);
        this.xrayGen = new ContinuousUniformDist(9, 46, genSeed);
        double[] personalProbs = {0.19, 0.81};
        int[] personalMins = {1, 0}; // 1 = potrebuje prehliadku, 0 = nepotrebuje
        int[] personalMaxes = {2, 1}; // nextInt(1, 2) -> 1, nextInt(0, 1) -> 0
        this.personalCheckBool = new DiscreteEmpiricDist(personalProbs, personalMaxes, personalMins, genSeed);

        // 2. VÝBER RADU: 50 % rad 1, 50 % rad 2
        double[] queueProbs = {0.5, 0.5};
        int[] queueMins = {1, 2};
        int[] queueMaxes = {2, 3}; // nextInt(1, 2) -> 1, nextInt(2, 3) -> 2
        this.chooseQueue = new DiscreteEmpiricDist(queueProbs, queueMaxes, queueMins, genSeed);


        this.isGiveBox1Available = true;
        this.isGiveBox2Available = true;
        isMetalCheck1Available = true;
        isMetalCheck2Available = true;
        isBoxCheck1Available = true;
        isBoxCheck2Available = true;
        this.isTakeUpBox1Available = true;
        this.isTakeUpBox2Available = true;

        this.customers = new LinkedList<>();
        this.queue1 = new LinkedList<>();
        this.queue2 = new LinkedList<>();
        this.xrayQueue1 = new LinkedList<>();
        this.xrayQueue2 = new LinkedList<>();
        this.metalicQueue1 = new LinkedList<>();
        this.metalicQueue2 = new LinkedList<>();
        this.outputQueue1 = new LinkedList<>();
        this.outputQueue2 = new LinkedList<>();
        this.outputCustomerQueue1 = new LinkedList<>();
        this.outputCustomerQueue2 = new LinkedList<>();

    }

    @Override
    protected void beforeReplication() {
        super.beforeReplication();

        this.timeStatInitQueue = new TimeStat(this);
        this.servedCustomersCount = 0;
        logQueue.clear();
        systemTimeStat = new Stat();
        this.timeStatXrayQueue = new TimeStat(this);
        this.timeStatOutputCustQueue = new TimeStat(this);

        this.outputCustomerQueue1.clear();
        this.outputCustomerQueue2.clear();
        this.waitingOnGiveBox1 = null;
        this.waitingOnGiveBox2 = null;
        this.waitingForBox1 = null;
        this.waitingForBox2 = null;

        this.isTakeUpBox1Available = true;
        this.isTakeUpBox2Available = true;

        this.isGiveBox1Available = true;
        this.isGiveBox2Available = true;
        isBoxCheck1Available = true;
        isBoxCheck2Available = true;
        isMetalCheck1Available = true;
        isMetalCheck2Available = true;
        this.queue1.clear();
        this.queue2.clear();
        this.xrayQueue1.clear();
        this.xrayQueue2.clear();
        this.metalicQueue1.clear();
        this.metalicQueue2.clear();
        this.outputQueue1.clear();
        this.outputQueue2.clear();
        if (this.customers != null) {
            this.customers.clear();
        }

        Customer firstCustomer = new Customer(0, this.boxCountGen.sample());
        this.planEvent(new ArrivalAP(0, this, firstCustomer));
    }

    @Override
    protected void afterReplication() {
        // 1. KONTROLA DOKONČENIA: Započítavame len replikácie, ktoré dobehli do konca
        // Ak používateľ stlačil STOP, 'running' bude false a štatistiky sa neuložia.
        if (this.running) {
            completedReplications++;

            // 2. ŠTANDARDNÉ ŠTATISTIKY
            avgSystemTime.add(systemTimeStat.getMean());
            avgServedCustomersStat.add(servedCustomersCount);

            // 3. DOPÍSANIE POSLEDNÉHO ÚSEKU ČASU (Integrál do konca maxTime)
            // Musíme zavolať update metódy, aby TimeStat vedel, že tento stav trval až doteraz
            updateInitQueueStat();
            updateXrayQueueStat();
            updateOutputCustQueueStat();

            // 4. ULOŽENIE PRIEMEROV REPLIKÁCIE DO GLOBÁLNYCH ŠTATISTÍK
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
        double timeInSystemSeconds = currentTime - c.getArrivalTime();
        double timeInSystemMinutes = timeInSystemSeconds / 60.0;

        //System.out.println("Zákazník " + c.getId() + " odchádza, čas: " + timeInSystemMinutes + " min.");

        servedCustomersCount++;
        // Ukladaj do štatistiky už prekonvertované minúty
        systemTimeStat.add(timeInSystemMinutes);
    }

    public double getAvgSystemTime() { return avgSystemTime.getMean(); }
    public double getSystemTimeCILower() { return avgSystemTime.getConfidenceIntervalLower(); }
    public double getSystemTimeCIUpper() { return avgSystemTime.getConfidenceIntervalUpper(); }


    //----------------------GENERATORY-----------------------------

    public ExponentialDist getArrivalGen() {
        return arrivalGen;
    }

    public Random getGenSeed() {
        return genSeed;
    }

    public TriangularDist getPersonalCheckTimeGen() {
        return personalCheckTimeGen;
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



    public DiscreteEmpiricDist getChooseQueue() {
        return chooseQueue;
    }

    public DiscreteEmpiricDist getPersonalCheckBool() {
        return personalCheckBool;
    }

    //----------------------GENERATORY-----------------------------



    public LinkedList<Customer> getQueue1() {
        return queue1;
    }

    public LinkedList<Customer> getQueue2() {
        return queue2;
    }

    /*public Customer popFromInitQueue(Customer c) {
        LinkedList<Customer> queue = (c.getAssignedLine() == 1) ? queue1 : queue2;
        return queue.poll(); // vráti null ak je prázdna
    }*/
    public Customer popFromInitQueue(Customer c) {
        LinkedList<Customer> queue = (c.getAssignedLine() == 1) ? queue1 : queue2;
        Customer popped = queue.poll();
        updateInitQueueStat(); // <--- PRIDANÉ SEM
        return popped;
    }
    public Customer popFromMetalicQueue(Customer c) {
        LinkedList<Customer> queue = (c.getAssignedLine() == 1) ? metalicQueue1 : metalicQueue2;
        return queue.poll();
    }

    /*public void addCustomerToInitQueue(Customer customer) {
        int queueNum = customer.getAssignedLine();

        if (queueNum == 1) {
            queue1.add(customer);
        } else if (queueNum == 2) {
            queue2.add(customer);
        } else {
            throw new IllegalStateException("Zákazník ID " + customer.getId() + " nemá priradenú linku!");
        }
    }*/
    public void addCustomerToInitQueue(Customer customer) {
        int queueNum = customer.getAssignedLine();
        if (queueNum == 1) {
            queue1.add(customer);
        } else if (queueNum == 2) {
            queue2.add(customer);
        } else {
            throw new IllegalStateException("Zákazník ID " + customer.getId() + " nemá priradenú linku!");
        }
        updateInitQueueStat(); // <--- PRIDANÉ SEM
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

        //updateInitQueueStat(); // <--- PRIDANÉ: Zaznamenaj zmenu pre TimeStat!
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
    public double getAvgWaitTime() {
        return avgSystemTime.getMean();
    }
    public double getAvgQueueLen() { return 0.0; }

    // gettery pre metalic fronty (zoznamy, nie len veľkosť):
    public LinkedList<Customer> getMetalicQueue1() { return metalicQueue1; }
    public LinkedList<Customer> getMetalicQueue2() { return metalicQueue2; }


    /*public void log(String message) {
        synchronized (logQueue) {
            logQueue.add(String.format("[%8.2f] %s", currentTime, message));
        }
    }*/

    // v AirportSimulationCore:
    private final LinkedList<String> logQueue = new LinkedList<>();



    public List<String> drainLogs() {
        // Synchronizujeme prístup k logQueue
        synchronized (logQueue) {
            if (logQueue.isEmpty()) {
                return new ArrayList<>();
            }
            List<String> copy = new ArrayList<>(logQueue);
            logQueue.clear();
            return copy;
        }
    }



    public Customer getWaitingOnGiveBox(int line) {
        return line == 1 ? waitingOnGiveBox1 : waitingOnGiveBox2;
    }

    public void setWaitingOnGiveBox(Customer c) {
        if (c.getAssignedLine() == 1) waitingOnGiveBox1 = c;
        else waitingOnGiveBox2 = c;
        updateInitQueueStat(); // <--- PRIDAŤ TOTO
    }

    public void clearWaitingOnGiveBox(int line) {
        if (line == 1) waitingOnGiveBox1 = null;
        else waitingOnGiveBox2 = null;
        updateInitQueueStat(); // <--- PRIDAŤ TOTO
    }



    public boolean isOutputQueueFull(Customer c) {
        return getOutputQueueByCustomer(c).size() >= maxOutputQueueSize;
    }

    public void addToOutputQueue(Customer c, Box box) {
        getOutputQueueByCustomer(c).add(box);
    }

    public Box popFromOutputQueue(Customer c) {
        return getOutputQueueByCustomer(c).poll();
    }

    public LinkedList<Box> getOutputQueueByCustomer(Customer c) {
        return c.getAssignedLine() == 1 ? outputQueue1 : outputQueue2;
    }

    public int getOutputQueue1Size() {
        return outputQueue1.size();
    }
    public int getOutputQueue2Size() {
        return outputQueue2.size();
    }

    public boolean isTakeUpBoxAvailable(Customer c) {
        return (c.getAssignedLine() == 1) ? isTakeUpBox1Available : isTakeUpBox2Available;
    }


    // Pridanie zákazníka, ktorý práve prešiel detektorom


    // Získanie prvého zákazníka, ktorý čaká na svoje veci
    public Customer getFirstWaitingAtOutput(int line) {
        LinkedList<Customer> q = (line == 1) ? outputCustomerQueue1 : outputCustomerQueue2;
        return q.peek(); // peek() vráti prvého, ale neodstráni ho (ešte nemá veci!)
    }


    // Gettery pre GUI (aby si vedel, koľko ľudí tam stojí)
    public int getOutputCustomerQueue1() {
        return outputCustomerQueue1.size();
    }
    public int getOutputCustomerQueue2() {
        return outputCustomerQueue2.size();
    }
    public LinkedList<Customer> getOutputQueue1() {
        return outputCustomerQueue1;
    }
    public LinkedList<Customer> getOutputQueue2() {
        return outputCustomerQueue2;
    }

    public void setCustomerWaitingForBox(Customer c) {
        if (c.getAssignedLine() == 1) waitingForBox1 = c;
        else waitingForBox2 = c;
    }

    public Customer getCustomerWaitingForBox(int line) {
        return line == 1 ? waitingForBox1 : waitingForBox2;
    }

    public void clearCustomerWaitingForBox(int line) {
        if (line == 1) waitingForBox1 = null;
        else waitingForBox2 = null;
    }

    public LinkedList<Box> getXrayQueue1() {
        return xrayQueue1;
    }
    public LinkedList<Box> getXrayQueue2() {
        return xrayQueue2;
    }

    public LinkedList<Box>      getOutputBoxQueue1()          { return outputQueue1; }
    public LinkedList<Box>      getOutputBoxQueue2()          { return outputQueue2; }
    public LinkedList<Customer> getOutputCustomersQueue1()    { return outputCustomerQueue1; }
    public LinkedList<Customer> getOutputCustomersQueue2()    { return outputCustomerQueue2; }


    // Bezpečné gettery pre GUI
    public LinkedList<Customer> getQueue1Safe() {
        synchronized (queue1) {
            return new LinkedList<>(queue1);
        }
    }

    public LinkedList<Customer> getQueue2Safe() {
        synchronized (queue2) {
            return new LinkedList<>(queue2);
        }
    }

    public LinkedList<Box> getXrayQueue1Safe() {
        synchronized (xrayQueue1) {
            return new LinkedList<>(xrayQueue1);
        }
    }

    public LinkedList<Box> getXrayQueue2Safe() {
        synchronized (xrayQueue2) {
            return new LinkedList<>(xrayQueue2);
        }
    }

    public LinkedList<Customer> getMetalicQueue1Safe() {
        synchronized (metalicQueue1) {
            return new LinkedList<>(metalicQueue1);
        }
    }

    public LinkedList<Customer> getMetalicQueue2Safe() {
        synchronized (metalicQueue2) {
            return new LinkedList<>(metalicQueue2);
        }
    }

    // Pomocné metódy na aktualizáciu štatistiky
    private void updateXrayQueueStat() {
        if (timeStatXrayQueue != null) {
            // Sčítavame veľkosti radov z oboch liniek dokopy
            timeStatXrayQueue.add(xrayQueue1.size() + xrayQueue2.size());
        }
    }

    // --- UPRAVENÉ METÓDY (Vždy po zmene radu volajú update) ---

    public void addToBoxQueue(Customer customer, Box box) {
        int queueNum = customer.getAssignedLine();
        if (queueNum == 1) xrayQueue1.add(box);
        else if (queueNum == 2) xrayQueue2.add(box);
        updateXrayQueueStat(); // Zaznamenaj novú veľkosť!
    }

    // NOVÁ METÓDA pre výber z radu
    public Box pollFromBoxQueue(Customer customer) {
        Box b = getBoxQueueByCustomer(customer).poll();
        updateXrayQueueStat(); // Zaznamenaj novú veľkosť!
        return b;
    }

    // NOVÁ METÓDA pre vrátenie na začiatok radu
    public void addFirstToBoxQueue(Customer customer, Box box) {
        getBoxQueueByCustomer(customer).addFirst(box);
        updateXrayQueueStat(); // Zaznamenaj novú veľkosť!
    }

    public void addCustomerToOutputQueue(Customer c) {
        if (c.getAssignedLine() == 1) outputCustomerQueue1.add(c);
        else outputCustomerQueue2.add(c);
        updateOutputCustQueueStat(); // Zaznamenaj novú veľkosť!
    }

    public void removeCustomerFromOutputQueue(Customer c) {
        if (c.getAssignedLine() == 1) outputCustomerQueue1.remove(c);
        else outputCustomerQueue2.remove(c);
        updateOutputCustQueueStat(); // Zaznamenaj novú veľkosť!
    }

    private void updateInitQueueStat() {
        if (timeStatInitQueue != null) {
            // Ľudia fyzicky stojaci v zástupe
            int inQueue = queue1.size() + queue2.size();

            // Ľudia stojaci pri pultoch, ktorí sú ZABLOKOVANÍ (pás je plný)
            int blocked1 = (waitingOnGiveBox1 != null) ? 1 : 0;
            int blocked2 = (waitingOnGiveBox2 != null) ? 1 : 0;

            // Zaznamenáme čistý rad + zablokovaných ľudí
            timeStatInitQueue.add(inQueue + blocked1 + blocked2);
        }
    }
    private void updateOutputCustQueueStat() {
        if (timeStatOutputCustQueue != null) {
            // Ludia stojaci v zástupe (v rade)
            int inQueue = outputCustomerQueue1.size() + outputCustomerQueue2.size();

            // Ludia, ktorí práve stoja priamo pri pásoch a čakajú na tašky
            int atBelt1 = isTakeUpBox1Available ? 0 : 1;
            int atBelt2 = isTakeUpBox2Available ? 0 : 1;

            // Zaznamenáme ich všetkých dokopy
            timeStatOutputCustQueue.add(inQueue + atBelt1 + atBelt2);
        }
    }

    public void setTakeUpBoxAvailable(Customer c, boolean available) {
        if (c.getAssignedLine() == 1) {
            isTakeUpBox1Available = available;
        } else {
            isTakeUpBox2Available = available;
        }
        updateOutputCustQueueStat(); // <--- PRIDANE: Zaznamenaj zmenu pre TimeStat!
    }

    // --- GETTERY PRE GUI (Aktuálny stav bežiacej replikácie) ---
    public double getCurrentInitQueueLen() {
        return timeStatInitQueue != null ? timeStatInitQueue.getMean() : 0.0;
    }

    public double getCurrentOutputQueueLen() {
        return timeStatOutputCustQueue != null ? timeStatOutputCustQueue.getMean() : 0.0;
    }

    public int getServedCustomersCount() {
        return servedCustomersCount;
    }

    // --- GLOBÁLNE ŠTATISTIKY CEZ VŠETKY REPLIKÁCIE ---
    public double getGlobalAvgInitQueueLen() {
        return avgInitQueueLenStat.getMean();
    }

    public double getGlobalAvgOutputQueueLen() {
        return avgOutputCustQueueLenStat.getMean();
    }

    public double getGlobalServedCustomers() {
        return avgServedCustomersStat.getMean();
    }
}
