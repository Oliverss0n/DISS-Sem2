package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

public class PickUpBoxes extends EventSimulation {
    public PickUpBoxes(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        // zákazník bez prepraviek → rovno odchádza
        if (this.customer.getTotalBoxesAtStart() == 0) {
            simCore.setTakeUpBoxAvailable(this.customer, true);
            simCore.log("Zákazník #" + customer.getId() + " → odchádza (bez prepraviek)");
            return;
        }

        Box box = simCore.popFromOutputQueue(this.customer);

        if (box != null) {
            this.customer.incrementFinishedBoxes();
            simCore.log("Zákazník #" + customer.getId() + " odobral prepravku.");


            if (this.customer.getFinishedBoxesCount() < this.customer.getTotalBoxesAtStart()) {
                simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
            } else {
                simCore.setTakeUpBoxAvailable(this.customer, true);
                simCore.log("Zákazník #" + customer.getId() + " → má všetko a odchádza");
            }
        } else {
            simCore.setCustomerWaitingForBox(this.customer);
            simCore.log("Zákazník #" + customer.getId() + " čaká pri prázdnom páse.");
        }
    }
}