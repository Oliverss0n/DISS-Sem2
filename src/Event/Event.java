package Event;

import Core.EventCore;
import Core.SimulationCore;

public abstract class Event implements Comparable<Event> {
    //comparable

    private double time;
    protected EventCore eventCore;

    public Event(double time, EventCore eventCore) {
        this.time = time;
        this.eventCore = eventCore;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public abstract void execute();

    @Override
    public int compareTo(Event o) {
        return Double.compare(this.time, o.getTime());
    }


}
