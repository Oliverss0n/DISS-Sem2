package Event;

import Core.EventCore;
import Core.SimulationCore;

public abstract class EventSimulation extends Event{

    protected Customer customer;

    public EventSimulation(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore);
        this.customer = customer;
    }

    @Override
    public abstract void execute();
}
