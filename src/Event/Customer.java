package Event;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private final int id;

    //atribút navrhnutý AI
    private double arrivalTimeInQueue;

    private List<Box> boxes;

    public Customer(int id, int boxesCount) {
        this.id = id;
        this.boxes = new ArrayList<>();;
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

    public Iterable<Box> getBoxes() {
        return boxes;
    }

    public int getBoxesCount() {
        return boxes.size();
    }

}