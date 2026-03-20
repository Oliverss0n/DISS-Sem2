package Event;

import Core.EventCore;
import Core.SimulationCore;

public class StartOfService extends EventSimulation {

    public StartOfService(double time, EventCore eventCore, Customer customer) {
        super(time, eventCore, customer);
    }

    @Override
    public void execute() {
        SimulationCore sim = (SimulationCore) this.eventCore;

        double duration = sim.getServiceGen().sample();
        double endTime = this.getTime() + duration;

        EndOfService endEvent = new EndOfService(endTime, sim, this.customer);

        sim.planEvent(endEvent);
    }
}