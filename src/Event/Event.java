package Event;

import Core.EventCore;
import Core.SimulationCore;

public abstract class Event {

    private double time;
    protected SimulationCore simulationCore;

    public Event(double time, SimulationCore simulationCore) {
        this.time = time;
        this.simulationCore = simulationCore;
    }

    public double getTime() {
        return time;
    }

    public void setTime(double time) {
        this.time = time;
    }

    public abstract void execute();

}
