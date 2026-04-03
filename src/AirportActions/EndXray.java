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

        this.eventCore.log("Zákazník #" + customer.getId() + " prepravka → xray skončil");

        // 1. KONTROLA, ČI ZÁKAZNÍK UŽ ČAKÁ NA VÝSTUPE
        Customer waitingForBox = simCore.getCustomerWaitingForBox(this.customer.getAssignedLine());

        if (waitingForBox != null && waitingForBox.getId() == this.box.getOwner().getId()) {
            // Zákazník tam stojí a toto je jeho box
            simCore.clearCustomerWaitingForBox(this.customer.getAssignedLine());
            waitingForBox.incrementFinishedBoxes();
            this.eventCore.log("Zákazník #" + waitingForBox.getId() + " odobral prepravku (stál pri páse)");

            if (waitingForBox.getFinishedBoxesCount() < waitingForBox.getTotalBoxesAtStart()) {
                // Ešte nemá všetko, musí tam čakať ďalej
                simCore.setCustomerWaitingForBox(waitingForBox);
            } else {
                // MÁ VŠETKO A ODCHÁDZA
                simCore.setTakeUpBoxAvailable(waitingForBox, true);
                simCore.recordSystemTime(waitingForBox); // ZÁPIS ŠTATISTIKY
                this.eventCore.log("Zákazník #" + waitingForBox.getId() + " → má všetko a odchádza");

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
            this.eventCore.log("Zákazník #" + box.getOwner().getId() + " prepravka → výstupný pás");
        }

        // 2. SKÚSME SPUSTIŤ RÖNTGEN PRE ĎALŠIU PREPRAVKU
        simCore.setBoxCheckAvailable(this.customer, true); // Stroj je teraz fyzicky prázdny

        Box nextBox = simCore.getBoxQueueByCustomer(this.customer).peek(); // IBA PEEK (pozeráme, neberieme)!
        if (nextBox != null) {
            if (!simCore.isOutputQueueFull(this.customer)) {
                // Výstup má miesto, môžeme bezpečne skenovať
                simCore.pollFromBoxQueue(this.customer);
                simCore.setBoxCheckAvailable(this.customer, false);  // Znova obsadíme stroj
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, nextBox));
            } else {
                this.eventCore.log("Výstupný pás plný → xray stojí prázdny a čaká na miesto");
            }
        }

        // TOTO MUSÍ BYŤ MIMO ELSE!
        // Skontrolujeme, či na vstupe niekto čaká a či je na páse už voľné miesto
        Customer waitingGiveBox = simCore.getWaitingOnGiveBox(this.customer.getAssignedLine());
        if (waitingGiveBox != null && !simCore.isBoxQueueFull(this.customer)) {
            simCore.clearWaitingOnGiveBox(this.customer.getAssignedLine());
            simCore.planEvent(new GiveBox(this.getTime(), simCore, waitingGiveBox));
        }
    }
}