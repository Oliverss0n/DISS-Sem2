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

        this.eventCore.log(Core.SimLog.LogType.PERSONAL_CHECK_START, this.customer.getId());

        simCore.setPersonalAvailable(this.customer, false);

        double duration = simCore.getPersonalCheckTimeGen().sample();
        double endTime = this.getTime() + duration;

        simCore.planEvent(new EndOfPersonalCheck(endTime, simCore, this.customer));
    }
}