package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Customer;
import Event.EventSimulation;

public class EndMetalCheck extends EventSimulation {
    public EndMetalCheck(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        this.customer.setPassedMetalDetector(true);

        double shouldStartPersonalCheck = simCore.getPersonalCheckBool().nextDouble();

        if (shouldStartPersonalCheck < 0.50) { //DOCASNE NA 50 Z 19
            simCore.planEvent(new StartPersonalCheck(this.getTime(), simCore, this.customer));
            simCore.log("Zákazník #" + customer.getId() + " → nastupuje na osobnú prehliadku");
        } else {
            Customer next = simCore.popFromMetalicQueue(this.customer);
            if (next != null) {
                simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, next));
                simCore.log("Zákazník #" + next.getId() + " → nastupuje na metalcheck");
            } else {
                simCore.setMetalicAvailable(this.customer, true);
            }

            if (simCore.isTakeUpBoxAvailable(this.customer)) {
                PickUpBoxes pickUpBoxesEvent = new PickUpBoxes(this.getTime(), simCore, this.customer);
                simCore.planEvent(pickUpBoxesEvent);
                simCore.setTakeUpBoxAvailable(this.customer, false);
            } else {
                simCore.addCustomerToOutputQueue(this.customer);
            }
        }
    }
}
