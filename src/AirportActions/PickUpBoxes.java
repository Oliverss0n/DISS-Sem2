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

        // 1. OŠETRENIE ZÁKAZNÍKA BEZ PREPRAVIEK
        if (this.customer.getTotalBoxesAtStart() == 0) {
            simCore.setTakeUpBoxAvailable(this.customer, true);
            simCore.recordSystemTime(this.customer);
            simCore.log("Zákazník #" + customer.getId() + " → odchádza (0 boxov)");

            // Miesto je voľné, pozrieme sa, či v rade čaká ďalší človek
            Customer nextInQueue = simCore.getFirstWaitingAtOutput(this.customer.getAssignedLine());
            if (nextInQueue != null) {
                simCore.removeCustomerFromOutputQueue(nextInQueue);
                simCore.setTakeUpBoxAvailable(nextInQueue, false);
                simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, nextInQueue));
            }
            return;
        }

        // 2. POKUS O ODOBRANIE JEDNEJ PREPRAVKY (iba prvý v rade môže brať)
        Box box = simCore.popFromOutputQueue(this.customer);

        if (box != null) {
            this.customer.incrementFinishedBoxes();
            simCore.log("Zákazník #" + customer.getId() + " odobral 1 prepravku.");

            // REŠTART RÖNTGENU: Uvoľnilo sa miesto na výstupnom páse (max 5)
            Box waitingBox = simCore.getBoxQueueByCustomer(this.customer).poll();
            if (waitingBox != null) {
                simCore.planEvent(new StartXray(this.getTime(), simCore, waitingBox.getOwner(), waitingBox));
            }

            // KONTROLA, ČI MÁ UŽ VŠETKO
            if (this.customer.getFinishedBoxesCount() < this.customer.getTotalBoxesAtStart()) {
                // Ešte nemá všetko -> ostáva na mieste a hneď skúša brať ďalšiu prepravku
                simCore.planEvent(new PickUpBoxes(this.getTime() + 0.001, simCore, this.customer));
            } else {
                // MÁ VŠETKO -> Uvoľňuje miesto a odchádza
                simCore.setTakeUpBoxAvailable(this.customer, true);
                simCore.recordSystemTime(this.customer);
                simCore.log("Zákazník #" + customer.getId() + " → má všetko a odchádza");

                // PREBUDENIE ĎALŠIEHO ČAKAJÚCEHO V RADE
                Customer nextInQueue = simCore.getFirstWaitingAtOutput(this.customer.getAssignedLine());
                if (nextInQueue != null) {
                    simCore.removeCustomerFromOutputQueue(nextInQueue);
                    simCore.setTakeUpBoxAvailable(nextInQueue, false);
                    simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, nextInQueue));
                }
            }
        } else {
            // Prepravka na páse ešte nie je -> zákazník ostáva stáť na mieste (blokuje výstup)
            // a čaká, kým mu EndXray doručí prepravku
            simCore.setCustomerWaitingForBox(this.customer);
            simCore.log("Zákazník #" + customer.getId() + " blokuje výstup a čaká na svoju prepravku.");
        }
    }
}