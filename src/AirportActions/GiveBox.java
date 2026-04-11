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
            posliNaMetalCheck(simCore);
            uvolniGiveBox(simCore);
            return;
        }

        if (simCore.isBoxQueueFull(this.customer)) {
            simCore.setWaitingOnGiveBox(this.customer);
            this.eventCore.log(Core.SimLog.LogType.GIVE_BOX_WAIT, this.customer.getId());
            return;
        }

        Box box = this.customer.giveNextBox();

        if (simCore.isBoxCheckAvailable(this.customer) && !simCore.isOutputQueueFull(this.customer)) {
            simCore.setBoxCheckAvailable(this.customer, false);
            simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, box));
            this.eventCore.log(Core.SimLog.LogType.GIVE_BOX_START, this.customer.getId());
        } else {
            simCore.addToBoxQueue(this.customer, box);
            this.eventCore.log(Core.SimLog.LogType.GIVE_BOX_START, this.customer.getId());
        }

        if (this.customer.hasBoxes()) {
            simCore.planEvent(new GiveBox(this.getTime() + 0.1, simCore, this.customer));
        } else {
            posliNaMetalCheck(simCore);
            uvolniGiveBox(simCore);
        }
    }

    // pomocna metoda implementovane pomocou AI
    private void posliNaMetalCheck(AirportSimulationCore simCore) {
        if (simCore.isMetalicAvailable(this.customer)) {
            simCore.setMetalicAvailable(this.customer, false);
            simCore.planEvent(new StartMetalCheck(this.getTime(), simCore, this.customer));
            this.eventCore.log(Core.SimLog.LogType.GIVE_BOX_DONE, this.customer.getId());
        } else {
            simCore.addCustomerToMETALICQueue(this.customer);
            this.eventCore.log(Core.SimLog.LogType.METAL_CHECK_WAIT, this.customer.getId());
        }
    }

    // pomocna metoda implementovane pomocou AI
    private void uvolniGiveBox(AirportSimulationCore simCore) {
        simCore.setGiveBoxAvailable(this.customer, true);
        Customer next = simCore.popFromInitQueue(this.customer);
        if (next != null) {
            simCore.setGiveBoxAvailable(next, false);
            simCore.planEvent(new GiveBox(this.getTime(), simCore, next));
            this.eventCore.log(Core.SimLog.LogType.GIVE_BOX_NEXT, next.getId());
        }
    }
}