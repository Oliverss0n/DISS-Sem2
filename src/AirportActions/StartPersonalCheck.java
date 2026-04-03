package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class StartPersonalCheck extends EventSimulation {
    public StartPersonalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        this.eventCore.log("Zákazník #" + customer.getId() + " → osobná prehliadka začala");

        double duration = simCore.getPersonalCheckTimeGen().sample();
        double endTime = this.getTime() + duration;

        simCore.planEvent(new EndOfPersonalCheck(endTime, simCore, this.customer));
    }

}
