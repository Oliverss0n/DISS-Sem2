package Core;

import Event.*;
import Distributions.*;

import java.util.PriorityQueue;

public abstract class EventCore extends MonteCarloCore {

    protected PriorityQueue<Event> events;
    protected double currentTime;
    private double maxTime;


    public EventCore(double max) {
        this.maxTime = max;
        this.events = new PriorityQueue<>();
    }

    public void planEvent(Event event) {
        if (event.getTime() >= this.currentTime) {
            events.add(event);
        }
    }



    protected abstract void beforeSimulation();

    protected abstract void beforeReplication();

    protected abstract void afterReplication();

    protected abstract void afterSimulation();

    @Override
    protected void doReplication() {

        while(this.running && !events.isEmpty()) {
            Event current = events.poll();
            currentTime = current.getTime();

            if(currentTime > maxTime) {
                break;
            }

            current.execute();
            System.out.println(current.toString());
        }

    }

    public double getCurrentTime() {
        return currentTime;
    }


}
