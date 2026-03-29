package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

public class GiveBox extends EventSimulation {
    public GiveBox(double time, EventCore eventcore, Customer customer) {
        super(time, eventcore, customer);
    }


    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        if (!this.customer.hasBoxes()) {
            if (simCore.isMetalicAvailable(this.customer)) {
                simCore.setMetalicAvailable(this.customer, false);
                simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, this.customer));
            } else {
                simCore.addCustomerToMETALICQueue(this.customer);
            }
            uvolniGiveBox(simCore);
            return;
        }

        while (this.customer.hasBoxes()) {
            if (simCore.isBoxQueueFull(this.customer)) {
                break;
            }
            if (simCore.isBoxCheckAvailable(this.customer)) {
                // StartXray si vezme box sám cez giveNextBox()
                simCore.setBoxCheckAvailable(this.customer, false);
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer));
            } else {
                Box box = this.customer.giveNextBox(); // vyber až tu
                simCore.addToBoxQueue(this.customer, box);
            }
        }

        if (!this.customer.hasBoxes()) {
            if (simCore.isMetalicAvailable(this.customer)) {
                simCore.setMetalicAvailable(this.customer, false);
                simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, this.customer));
            } else {
                simCore.addCustomerToMETALICQueue(this.customer);
            }
            uvolniGiveBox(simCore);
        }
    }

    private void uvolniGiveBox(AirportSimulationCore simCore) {
        simCore.setGiveBoxAvailable(this.customer, true);
        Customer next = simCore.popFromInitQueue(this.customer);
        if (next != null) {
            simCore.setGiveBoxAvailable(next, false);
            simCore.planEvent(new GiveBox(this.getTime(), simCore, next));
        }
    }
}
