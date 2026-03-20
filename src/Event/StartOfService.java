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

    @Override
    public String toString() {
        return String.format("%8.2f | START OBS | Zakaznik #%d ide na rad",
                getTime(), customer.getId());
    }
}