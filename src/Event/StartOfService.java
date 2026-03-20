package Event;

import Core.SimulationCore;
import Distributions.ExponentialDist;

import java.util.Random;

public class StartOfService extends EventSimulation {


    public StartOfService(double time, SimulationCore simulationCore, Customer customer) {
        super(time, simulationCore,customer);
    }

    @Override
    public void execute() {

        double duration = simulationCore.getServiceGen().sample();
        double endTime = this.getTime() + duration;

        EndOfService endEvent = new EndOfService(endTime, simulationCore, this.customer);

        simulationCore.planEvent(endEvent);
    }


}
