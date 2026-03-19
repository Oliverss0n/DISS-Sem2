package Core;


import Distributions.ExponentialDist;
import Event.Event;

import java.util.PriorityQueue;

public class EventCore extends MonteCarloCore {

    private PriorityQueue<Event> events;
    private double currentTime;
    private double maxTime;




    public EventCore(double max, PriorityQueue<Event> events) {
        this.maxTime = max;
        this.events = events;
    }

    public void planEvent(Event event) {
        if(event.getTime() < this.currentTime) {
            events.add(event);
        }
    }


    @Override
    protected void beforeSimulation() {

    }

    @Override
    protected void beforeReplication() {

    }

    @Override
    protected void doReplication() {
        /*actualEvent event = prioritný_front.getFirst();
	current_time = event.getTime();
	if (current_time > max_time) break;

	event.execute();*/

        while(this.running && !events.isEmpty()) {
            Event current = events.poll();
            currentTime = current.getTime();

            if(currentTime > maxTime) {
                break;
            }

            current.execute();

        }

    }

    public double getCurrentTime() {
        return currentTime;
    }

    @Override
    protected void afterReplication() {

    }

    @Override
    protected void afterSimulation() {

    }
}
