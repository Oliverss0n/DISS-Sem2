package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

public class EndXray extends EventSimulation {
    private Box box;
    public EndXray(double time, EventCore eventcore, Customer customer, Box box) {
        super(time, eventcore, customer);
        this.box = box;
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        // box ide na výstupný pás
        simCore.addToOutputQueue(this.customer, this.box);
        simCore.log("Zákazník #" + customer.getId() + " prepravka → výstupný pás");

        // vyber ďalší box z xray fronty — ale len ak výstupný pás nie je plný
        Box nextBox = simCore.getBoxQueueByCustomer(this.customer).poll();
        if (nextBox != null) {
            if (!simCore.isOutputQueueFull(this.customer)) {
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, nextBox));
            } else {
                // výstupný pás plný → box zostáva na vstupnom páse (vráť ho späť)
                simCore.getBoxQueueByCustomer(this.customer).addFirst(nextBox);
                simCore.log("Výstupný pás plný → xray čaká");
            }
        } else {
            simCore.setBoxCheckAvailable(this.customer, true);
            Customer waiting = simCore.getWaitingOnGiveBox(this.customer.getAssignedLine());
            if (waiting != null) {
                simCore.clearWaitingOnGiveBox(this.customer.getAssignedLine());
                simCore.planEvent(new GiveBox(this.getTime(), simCore, waiting));
            }
        }
    }
}
