package AirportActions;

import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class GiveBox extends EventSimulation {
    public GiveBox(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {

    }
}
