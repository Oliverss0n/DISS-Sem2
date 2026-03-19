package Event;

import Core.SimulationCore;

import java.util.PriorityQueue;

public class SimulationEvent extends Event{


    public SimulationEvent(double time, SimulationCore simulationCore) {
        super(time, simulationCore);
    }

    @Override
    public void execute() {

    }
}
