package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class StartXray extends EventSimulation {
    public StartXray(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;
        simCore.log("Zákazník #" + customer.getId() + " prepravka → xray začal");
    }
}
