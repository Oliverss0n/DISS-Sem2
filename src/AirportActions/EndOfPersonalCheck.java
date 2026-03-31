package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class EndOfPersonalCheck extends EventSimulation {
    public EndOfPersonalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        simCore.log("Zákazník #" + customer.getId() + " → osobná prehliadka skončila");

        Customer next = simCore.popFromMetalicQueue(this.customer);
        if (next != null) {
            simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, next));
            simCore.log("Zákazník #" + next.getId() + " → nastupuje na metalcheck");
        } else {
            simCore.setMetalicAvailable(this.customer, true);
        }

        if (simCore.isTakeUpBoxAvailable(this.customer)) {
            simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
            simCore.setTakeUpBoxAvailable(this.customer, false);
        } else {
            simCore.addCustomerToOutputQueue(this.customer);
        }
    }
}
