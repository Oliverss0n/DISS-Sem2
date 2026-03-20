package Event;

import Core.EventCore;
import Core.SimulationCore;

public class EndOfService extends EventSimulation {

    public EndOfService(double time, EventCore eventCore, Customer customer) {
        super(time, eventCore, customer);
    }

    @Override
    public void execute() {
        SimulationCore sim = (SimulationCore) this.eventCore;
        if (!sim.isQueueEmpty()) {
            Customer nextCustomer = sim.popFirstCustomer();

            StartOfService nextStart = new StartOfService(this.getTime(), sim, nextCustomer);
            sim.planEvent(nextStart);
        } else {
            sim.setAvailable(true);
        }
    }

    @Override
    public String toString() {
        return String.format("%8.2f | KONIEC OBS| Zakaznik #%d opusta system",
                getTime(), customer.getId());
    }
}