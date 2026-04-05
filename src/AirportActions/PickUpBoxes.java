package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

import java.util.LinkedList;
import java.util.List;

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
            this.eventCore.log(Core.SimLog.LogType.DEPARTURE, this.customer.getId());

            // Miesto je voľné, pozrieme sa, či v rade čaká ďalší človek
            Customer nextInQueue = simCore.getFirstWaitingAtOutput(this.customer.getAssignedLine());
            if (nextInQueue != null) {
                simCore.removeCustomerFromOutputQueue(nextInQueue);
                simCore.setTakeUpBoxAvailable(nextInQueue, false);
                simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, nextInQueue));
            }
            return;
        }

        // 2. POKUS O ODOBRANIE JEDNEJ PREPRAVKY
        // Zákazník prehľadá pás a zoberie IBA svoju prepravku

        // Získame rad prepraviek na výstupe
        List<Box> outQueue = simCore.getOutputQueueByCustomer(this.customer);
        Box box = null;

        // Overíme, či tam vôbec nejaká prepravka je
        if (!outQueue.isEmpty()) {
            Box firstBox = outQueue.get(0); // Pozrieme sa na prvú prepravku

            // Pre istotu (defenzívne) overíme, či je naozaj jeho
            if (firstBox.getOwner().getId() == this.customer.getId()) {
                box = firstBox;
            }
        }

        if (box != null) {
            outQueue.remove(box); // Zoberie ju z pása

            this.customer.incrementFinishedBoxes();
            this.eventCore.log(Core.SimLog.LogType.PICKUP_BOX, this.customer.getId());

            // 3. BEZPEČNÝ REŠTART RÖNTGENU
            // Najprv zistíme, či je voľný, aby sme prepravku nevymazali zbytočne
            if (simCore.isBoxCheckAvailable(this.customer)) {
                // Až teraz prepravku reálne zoberieme z radu
                Box waitingBox = simCore.pollFromBoxQueue(this.customer);

                if (waitingBox != null) {
                    // Stroj okamžite obsadíme
                    simCore.setBoxCheckAvailable(this.customer, false);

                    simCore.planEvent(new StartXray(this.getTime(), simCore, waitingBox.getOwner(), waitingBox));

                    // Prebudenie GiveBox: zo vstupného pása zmizol box, voláme ďalšieho
                    Customer waitingGiveBox = simCore.getWaitingOnGiveBox(this.customer.getAssignedLine());
                    if (waitingGiveBox != null) {
                        simCore.clearWaitingOnGiveBox(this.customer.getAssignedLine());
                        simCore.planEvent(new GiveBox(this.getTime(), simCore, waitingGiveBox));
                    }
                }
            }

            // 4. KONTROLA, ČI MÁ ZÁKAZNÍK UŽ VŠETKO
            if (this.customer.getFinishedBoxesCount() < this.customer.getTotalBoxesAtStart()) {
                // Ešte nemá všetko -> ostáva na mieste a hneď skúša brať ďalšiu prepravku
                simCore.planEvent(new PickUpBoxes(this.getTime(), simCore, this.customer));
            } else {
                // MÁ VŠETKO -> Uvoľňuje miesto a odchádza
                simCore.setTakeUpBoxAvailable(this.customer, true);
                simCore.recordSystemTime(this.customer);
                this.eventCore.log(Core.SimLog.LogType.DEPARTURE, this.customer.getId());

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
            this.eventCore.log(Core.SimLog.LogType.OUTPUT_BLOCK_WAIT, this.customer.getId());
        }
    }
}