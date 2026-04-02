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

        simCore.log("Zákazník #" + customer.getId() + " prepravka → xray skončil");

        Customer waitingForBox = simCore.getCustomerWaitingForBox(this.customer.getAssignedLine());
        if (waitingForBox != null) {
            simCore.clearCustomerWaitingForBox(this.customer.getAssignedLine());
            waitingForBox.incrementFinishedBoxes();
            simCore.log("Zákazník #" + waitingForBox.getId() + " odobral prepravku rovno");

            if (waitingForBox.getFinishedBoxesCount() < waitingForBox.getTotalBoxesAtStart()) {
                simCore.setCustomerWaitingForBox(waitingForBox);
            } else {
                simCore.setTakeUpBoxAvailable(waitingForBox, true);
                simCore.log("Zákazník #" + waitingForBox.getId() + " → má všetko a odchádza");
            }
        } else {
            simCore.addToOutputQueue(this.customer, this.box);
            simCore.log("Zákazník #" + customer.getId() + " prepravka → výstupný pás");
        }

        Box nextBox = simCore.getBoxQueueByCustomer(this.customer).poll();
        if (nextBox != null) {
            if (!simCore.isOutputQueueFull(this.customer)) {
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, nextBox));
            } else {
                simCore.getBoxQueueByCustomer(this.customer).addFirst(nextBox);
                simCore.log("Výstupný pás plný → xray čaká");
            }
        } else {
            simCore.setBoxCheckAvailable(this.customer, true);
            Customer waitingGiveBox = simCore.getWaitingOnGiveBox(this.customer.getAssignedLine());
            if (waitingGiveBox != null) {
                simCore.clearWaitingOnGiveBox(this.customer.getAssignedLine());
                simCore.planEvent(new GiveBox(this.getTime(), simCore, waitingGiveBox));
            }
        }
    }
}