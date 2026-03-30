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
        simCore.setMetalicAvailable(this.customer, true);

        if (this.customer.canLeaveAirport()) {
            simCore.log("Zákazník #" + customer.getId() + " → opustil letisko");
        }

        Customer next = simCore.popFromMetalicQueue(this.customer);
        if (next != null) {
            simCore.setMetalicAvailable(this.customer, false);
            simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, next));
            simCore.log("Zákazník #" + next.getId() + " → nastupuje na metalcheck");
        } else {
            simCore.setMetalicAvailable(this.customer, true);
        }

        double shouldStartPersonalCheck = simCore.getPersonalCheckBool().nextDouble();

        if(shouldStartPersonalCheck < 0.19) {
            simCore.planEvent(new StartPersonalCheck(this.getTime(), simCore, this.customer));
            simCore.log("Zákazník #" + customer.getId() + " → nastupuje na osobní prohlídku");
        }
        else {
            if (this.customer.canLeaveAirport()) {
                simCore.log("Zákazník #" + customer.getId() + " → opustil letisko");
            } else {

            }
        }

        if (this.customer.getTotalBoxesAtStart() > 0) {
            simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
        }


    }
}
