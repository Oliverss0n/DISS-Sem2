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
                simCore.log("Zákazník #" + customer.getId() + " nemá prepravky → metalcheck ihneď");
            } else {
                simCore.addCustomerToMETALICQueue(this.customer);
                simCore.log("Zákazník #" + customer.getId() + " nemá prepravky → čaká na metalcheck");
            }
            uvolniGiveBox(simCore);
            return;
        }

        while (this.customer.hasBoxes()) {
            if (simCore.isBoxQueueFull(this.customer)) {
                simCore.setWaitingOnGiveBox(this.customer);
                simCore.log("Zákazník #" + customer.getId() + " xray fronta plná → čaká");
                break;
            }
            if (simCore.isBoxCheckAvailable(this.customer)) {
                simCore.setBoxCheckAvailable(this.customer, false);
                Box box = this.customer.giveNextBox(); // ← vyber tu
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, box));
                simCore.log("Zákazník #" + customer.getId() + " prepravka → xray ihneď");
            } else {
                Box box = this.customer.giveNextBox();
                simCore.addToBoxQueue(this.customer, box);
                simCore.log("Zákazník #" + customer.getId() + " prepravka → čaká v xray fronte");
            }
        }

        if (!this.customer.hasBoxes()) {
            if (simCore.isMetalicAvailable(this.customer)) {
                simCore.setMetalicAvailable(this.customer, false);
                simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, this.customer));
                simCore.log("Zákazník #" + customer.getId() + " všetky prepravky odovzdané → metalcheck ihneď");
            } else {
                simCore.addCustomerToMETALICQueue(this.customer);
                simCore.log("Zákazník #" + customer.getId() + " všetky prepravky odovzdané → čaká na metalcheck");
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
            simCore.log("GiveBox linka " + customer.getAssignedLine() + " → zákazník #" + next.getId() + " nastupuje");
        }
    }
}