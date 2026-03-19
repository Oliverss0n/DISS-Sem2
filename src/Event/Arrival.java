package Event;

import Core.SimulationCore;
import Distributions.ExponentialDist;

public class Arrival extends SimulationEvent {

    protected SimulationEvent simulationEvent;

    public Arrival(double time, SimulationCore simulationCore) {
        super(time, simulationCore);
    }


    @Override
    public void execute() {


    }

}
