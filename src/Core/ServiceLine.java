package Core;

import Event.Box;
import Event.Customer;
import java.util.LinkedList;

public class ServiceLine {
    public LinkedList<Customer> initQueue = new LinkedList<>();
    public LinkedList<Box> xrayQueue = new LinkedList<>();
    public LinkedList<Customer> metalicQueue = new LinkedList<>();
    public LinkedList<Box> outputBoxQueue = new LinkedList<>();
    public LinkedList<Customer> outputCustomerQueue = new LinkedList<>();

    public boolean isGiveBoxAvailable = true;
    public boolean isMetalCheckAvailable = true;
    public boolean isBoxCheckAvailable = true;
    public boolean isTakeUpBoxAvailable = true;
    public boolean isPersonalCheckAvailable = true;

    public Customer waitingOnGiveBox = null;
    public Customer waitingForBox = null;

    public void clear() {
        initQueue.clear();
        xrayQueue.clear();
        metalicQueue.clear();
        outputBoxQueue.clear();
        outputCustomerQueue.clear();

        isGiveBoxAvailable = true;
        isMetalCheckAvailable = true;
        isBoxCheckAvailable = true;
        isTakeUpBoxAvailable = true;
        isPersonalCheckAvailable = true;

        waitingOnGiveBox = null;
        waitingForBox = null;
    }
}