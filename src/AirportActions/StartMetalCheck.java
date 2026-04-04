package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class StartMetalCheck extends EventSimulation {
    public StartMetalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        this.eventCore.log(Core.SimLog.LogType.METAL_CHECK_START, this.customer.getId());

        double duration = simCore.getMetalGen().sample();
        double endTime = this.getTime() + duration;

        EndMetalCheck endEvent = new EndMetalCheck(endTime, simCore, this.customer);

        simCore.planEvent(endEvent);
    }
}