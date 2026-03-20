package Event;

import Core.SimulationCore;

public class EventSimulation extends Event{

    protected Customer customer;

    public EventSimulation(double time, SimulationCore simulationCore, Customer customer) {
        super(time, simulationCore);
        this.customer = customer;
    }

    @Override
    public void execute() {

    }
}
