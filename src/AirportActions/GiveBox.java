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

        Box currentBox = this.customer.takeNextBox();

        if(currentBox != null) {
            if(!simCore.isBoxQueueFull(this.customer) && simCore.isGiveBoxAvailable(this.customer)) {
                simCore.setGiveBoxAvailable(this.customer, false);
                GiveBox givebox = new GiveBox(this.getTime(), simCore, this.customer);
                simCore.planEvent(givebox);
            } else {
                simCore.addCustomerToBoxQueue(this.customer);
            }
        }
    }
}
