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

        // 1. KONTROLA, ČI ZÁKAZNÍK UŽ ČAKÁ NA VÝSTUPE
        Customer waitingForBox = simCore.getCustomerWaitingForBox(this.customer.getAssignedLine());

        if (waitingForBox != null && waitingForBox.getId() == this.box.getOwner().getId()) {
            // Zákazník tam stojí a toto je jeho box
            simCore.clearCustomerWaitingForBox(this.customer.getAssignedLine());
            waitingForBox.incrementFinishedBoxes();
            simCore.log("Zákazník #" + waitingForBox.getId() + " odobral prepravku (stál pri páse)");

            if (waitingForBox.getFinishedBoxesCount() < waitingForBox.getTotalBoxesAtStart()) {
                // Ešte nemá všetko, musí tam čakať ďalej
                simCore.setCustomerWaitingForBox(waitingForBox);
            } else {
                // MÁ VŠETKO A ODCHÁDZA
                simCore.setTakeUpBoxAvailable(waitingForBox, true);
                simCore.recordSystemTime(waitingForBox); // ZÁPIS ŠTATISTIKY
                simCore.log("Zákazník #" + waitingForBox.getId() + " → má všetko a odchádza");

                // PREBUDENIE ĎALŠIEHO ZÁKAZNÍKA V RADE NA ODBER
                Customer nextInQueue = simCore.getFirstWaitingAtOutput(waitingForBox.getAssignedLine());
                if (nextInQueue != null) {
                    simCore.removeCustomerFromOutputQueue(nextInQueue);
                    simCore.setTakeUpBoxAvailable(nextInQueue, false);
                    simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, nextInQueue));
                }
            }
        } else {
            // Zákazník tu ešte nie je, box ide na pás
            simCore.addToOutputQueue(this.customer, this.box);
            simCore.log("Zákazník #" + box.getOwner().getId() + " prepravka → výstupný pás");
        }

        // 2. SKÚSME SPUSTIŤ RÖNTGEN PRE ĎALŠIU PREPRAVKU
        Box nextBox = simCore.getBoxQueueByCustomer(this.customer).poll();
        if (nextBox != null) {
            if (!simCore.isOutputQueueFull(this.customer)) {
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, nextBox));
            } else {
                // Pás plný, vrátime box na začiatok fronty
                simCore.getBoxQueueByCustomer(this.customer).addFirst(nextBox);
                simCore.log("Výstupný pás plný → xray stojí");
            }
        } else {
            // Röntgen je voľný, môže brať boxy od nových ľudí
            simCore.setBoxCheckAvailable(this.customer, true);

            // PREBUDENIE ZÁKAZNÍKA, KTORÝ ČAKÁ NA VLOŽENIE BOXU (GiveBox)
            Customer waitingGiveBox = simCore.getWaitingOnGiveBox(this.customer.getAssignedLine());
            if (waitingGiveBox != null) {
                simCore.clearWaitingOnGiveBox(this.customer.getAssignedLine());
                simCore.planEvent(new GiveBox(this.getTime(), simCore, waitingGiveBox));
            }
        }
    }
}