package Event;

import Core.EventCore;
import Core.SimulationCore;

public class EndOfService extends EventSimulation {

    public EndOfService(double time, EventCore eventCore, Customer customer) {
        super(time, eventCore, customer);
    }

    @Override
    public void execute() {
        SimulationCore simCore = (SimulationCore) this.eventCore;
        if (!simCore.isQueueEmpty()) {
            Customer nextCustomer = simCore.getNextCustomer();

            StartOfService nextStart = new StartOfService(this.getTime(), simCore, nextCustomer);
            simCore.planEvent(nextStart);
        } else {
            simCore.setAvailable(true);
        }
    }

    //pomocny vypis vygenerovany AI
    @Override
    public String toString() {
        return String.format("%8.2f | KONIEC OBS| Zakaznik #%d opusta system",
                getTime(), customer.getId());
    }
}