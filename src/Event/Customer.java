package Event;

public class Customer {
    private final int id;

    //atribút navrhnutý AI
    private double arrivalTimeInQueue;

    public Customer(int id) {
        this.id = id;
    }

    public void setArrivalTimeInQueue(double time) {
        this.arrivalTimeInQueue = time;
    }

    public double getArrivalTimeInQueue() {
        return arrivalTimeInQueue;
    }

    public int getId() {
        return id;
    }
}