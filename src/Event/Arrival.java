package Event;

import Core.EventCore;
import Core.SimulationCore;

public class Arrival extends EventSimulation {



    public Arrival(double time, EventCore eventCore, Customer customer) {
        super(time, eventCore, customer);
    }


    @Override
    public void execute() {
        SimulationCore sim = (SimulationCore) this.eventCore;

        double nextTime = this.getTime() + sim.getArrivalGen().sample();
        Arrival nextArrival = new Arrival(nextTime, sim, new Customer());
        sim.planEvent(nextArrival);

        if (sim.isAvailable()) {
            sim.setAvailable(false);

            StartOfService start = new StartOfService(this.getTime(), sim, this.customer);
            sim.planEvent(start);
        } else {
            sim.addCustomerToQueue(this.customer);
        }
    }

}
