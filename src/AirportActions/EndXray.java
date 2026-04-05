package AirportActions;

import Core.AirportSimulationCore;
import Core.EventCore;
import Event.Box;
import Event.Customer;
import Event.EventSimulation;

import java.util.List;

public class EndXray extends EventSimulation {
    private Box box;

    public EndXray(double time, EventCore eventcore, Customer customer, Box box) {
        super(time, eventcore, customer);
        this.box = box;
    }

    @Override
    public void execute() {
        AirportSimulationCore simCore = (AirportSimulationCore) eventCore;

        this.eventCore.log(Core.SimLog.LogType.XRAY_END, this.customer.getId());

        // 1. KONTROLA, ČI ZÁKAZNÍK UŽ ČAKÁ NA VÝSTUPE
        Customer waitingForBox = simCore.getCustomerWaitingForBox(this.customer.getAssignedLine());

        if (waitingForBox != null && waitingForBox.getId() == this.box.getOwner().getId()) {
            // Zákazník tam stojí a toto je jeho box
            simCore.clearCustomerWaitingForBox(this.customer.getAssignedLine());
            waitingForBox.incrementFinishedBoxes();
            this.eventCore.log(Core.SimLog.LogType.PICKUP_BOX, waitingForBox.getId());

            if (waitingForBox.getFinishedBoxesCount() < waitingForBox.getTotalBoxesAtStart()) {
                // Ešte nemá všetko, musí tam čakať ďalej
                simCore.setCustomerWaitingForBox(waitingForBox);
            } else {
                // MÁ VŠETKO A ODCHÁDZA
                simCore.setTakeUpBoxAvailable(waitingForBox, true);
                simCore.recordSystemTime(waitingForBox); // ZÁPIS ŠTATISTIKY
                this.eventCore.log(Core.SimLog.LogType.DEPARTURE, waitingForBox.getId());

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
            this.eventCore.log(Core.SimLog.LogType.BOX_TO_OUTPUT_BELT, this.box.getOwner().getId());
        }

        // 2. SKÚSME SPUSTIŤ RÖNTGEN PRE ĎALŠIU PREPRAVKU
        simCore.setBoxCheckAvailable(this.customer, true); // Stroj je teraz fyzicky prázdny

        List<Box> bQueue = simCore.getBoxQueueByCustomer(this.customer);
        Box nextBox = null;

        if (!bQueue.isEmpty()) {
            nextBox = bQueue.get(0); // Toto je ekvivalent k peek()
        }

        if (nextBox != null) {
            if (!simCore.isOutputQueueFull(this.customer)) {
                // Výstup má miesto, môžeme bezpečne skenovať
                simCore.pollFromBoxQueue(this.customer);
                simCore.setBoxCheckAvailable(this.customer, false);  // Znova obsadíme stroj
                simCore.planEvent(new StartXray(this.getTime(), simCore, this.customer, nextBox));
            } else {
                this.eventCore.log(Core.SimLog.LogType.XRAY_WAIT_FULL_OUTPUT);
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