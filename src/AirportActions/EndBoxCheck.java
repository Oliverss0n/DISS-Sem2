package AirportActions;

import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class EndBoxCheck extends EventSimulation {
    public EndBoxCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {

    }
}
