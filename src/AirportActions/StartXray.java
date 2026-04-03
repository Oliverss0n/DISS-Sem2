package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EndOfService;
import Event.EventSimulation;

public class StartXray extends EventSimulation {

    private Box box;

    public StartXray(double time, EventCore eventcore, Customer customer, Box box) {
        super(time, eventcore, customer);
        this.box = box;
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;
        double endTime = this.getTime() + simCore.getXrayGen().sample();
        simCore.planEvent(new EndXray(endTime, simCore, this.customer, this.box));
        this.eventCore.log("Zákazník #" + customer.getId() + " prepravka → xray začal");
    }
}
