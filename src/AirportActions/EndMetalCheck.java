package AirportActions;

import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class EndMetalCheck extends EventSimulation {
    public EndMetalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {

    }
}
