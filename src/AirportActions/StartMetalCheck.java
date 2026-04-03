package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EndOfService;
import Event.EventSimulation;

public class StartMetalCheck extends EventSimulation {
    public StartMetalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;


        this.eventCore.log("Zákazník #" + customer.getId() + " → metalcheck začal");

        double duration = simCore.getMetalGen().sample();
        double endTime = this.getTime() + duration;

        EndMetalCheck endEvent = new EndMetalCheck(endTime, simCore, this.customer);

        simCore.planEvent(endEvent);
    }
}
