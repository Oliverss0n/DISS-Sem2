package Event;

import java.util.ArrayList;
import java.util.List;

public class Customer {
    private final int id;
    private final List<Box> boxes;
    private final int totalBoxesAtStart; // Užitočné pre štatistiky a kontrolu

    private double arrivalTimeInQueue;
    private int assignedLine;

    // 1. POČÍTADLO VYBAVENÝCH PREPRAVIEK (pre synchronizáciu pri odchode)
    private int finishedBoxesCount = 0;

    // 2. STAV DETEKTORA KOVOV
    private boolean passedMetalDetector = false;

    public Customer(int id, int boxesCount) {
        this.id = id;
        this.totalBoxesAtStart = boxesCount;
        this.boxes = new ArrayList<>();
        for (int i = 0; i < boxesCount; i++) {
            boxes.add(new Box(this.id, this));
        }
    }

    // --- ZAPÚZDRENÉ MANIPULÁCIE S BOXAMI ---

    public Box giveNextBox() {
        if (this.boxes.isEmpty()) {
            return null;
        }
        return this.boxes.remove(0);
    }

    public boolean hasBoxes() {
        return !this.boxes.isEmpty();
    }

    // --- SYNCHRONIZÁCIA KONCA SIMULÁCIE ---

    public void incrementFinishedBoxes() {
        this.finishedBoxesCount++;
    }

    public void setPassedMetalDetector(boolean state) {
        this.passedMetalDetector = state;
    }

    // Cestujúci môže odísť z letiska len ak:
    // a) Prešiel detektorom
    // b) Všetky jeho prepravky prešli röntgenom a boli odobraté z pásu
    public boolean canLeaveAirport() {
        return passedMetalDetector && (finishedBoxesCount == totalBoxesAtStart);
    }

    // --- GETTERY A SETTERY ---

    public int getId() {
        return id;
    }

    public void setArrivalTimeInQueue(double time) {
        this.arrivalTimeInQueue = time;
    }

    public double getArrivalTimeInQueue() {
        return arrivalTimeInQueue;
    }

    private double arrivalTime;
    public void setArrivalTime(double time) {
        this.arrivalTime = time;
    }
    public double getArrivalTime() {
        return arrivalTime;
    }

    public int getAssignedLine() {
        return assignedLine;
    }

    public void setAssignedLine(int assignedLine) {
        this.assignedLine = assignedLine;
    }

    public int getTotalBoxesAtStart() {
        return totalBoxesAtStart;
    }

    public int getFinishedBoxesCount() {
        return finishedBoxesCount;
    }
    public int getRemainingBoxes() {
        return totalBoxesAtStart - finishedBoxesCount;
    }

    public List<Box> getBoxes() {
        return boxes;
    }

    @Override
    public String toString() { return String.valueOf(id); }

}