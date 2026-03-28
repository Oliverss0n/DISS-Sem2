package AirportActions;

import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class StartMetalCheck extends EventSimulation {
    public StartMetalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {

    }
}
